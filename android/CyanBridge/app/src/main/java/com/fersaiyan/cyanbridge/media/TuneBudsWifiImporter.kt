package com.fersaiyan.cyanbridge.media

import android.annotation.SuppressLint
import android.content.Context
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.annotation.RequiresApi
import com.fersaiyan.cyanbridge.devices.tunebuds.TuneBudsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class ImportProgressState(
    val isRunning: Boolean = false,
    val statusText: String = "Готов к импорту",
    val currentFileIndex: Int = 0,
    val totalFiles: Int = 0,
    val currentFilePercent: Int = 0,
    val downloadedCount: Int = 0,
    val error: String? = null,
)

class TuneBudsWifiImporter private constructor(private val context: Context) {
    companion object {
        private val MEDIA_REGEX = Regex(
            """([A-Za-z0-9_\-./]+\.(?:jpg|jpeg|png|mp4|mov))""",
            RegexOption.IGNORE_CASE,
        )

        @Volatile
        private var instance: TuneBudsWifiImporter? = null

        fun getInstance(context: Context): TuneBudsWifiImporter =
            instance ?: synchronized(this) {
                instance ?: TuneBudsWifiImporter(context.applicationContext).also { instance = it }
            }
    }

    // Отключаем пул Keep-Alive соединений — сервер очков закрывает сокет после каждого файла
    private val httpClient = OkHttpClient.Builder()
        .connectionPool(ConnectionPool(0, 1, TimeUnit.SECONDS))
        .retryOnConnectionFailure(true)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()

    private val _state = MutableStateFlow(ImportProgressState())
    val state: StateFlow<ImportProgressState> = _state.asStateFlow()

    fun getMediaDir(): File {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        return File(base, "AiBudsMedia").apply { mkdirs() }
    }

    suspend fun startImport(tuneBuds: TuneBudsManager) {
        if (_state.value.isRunning) return
        if (!tuneBuds.isConnected()) {
            _state.value = ImportProgressState(error = "Сначала подключи очки по Bluetooth")
            return
        }

        _state.value = ImportProgressState(
            isRunning = true,
            statusText = "Запуск Wi-Fi точки доступа...",
        )

        var closeHotspot: (() -> Unit)? = null
        try {
            val hotspot = startLocalHotspot()
            closeHotspot = hotspot.closeHandle

            _state.value = _state.value.copy(
                statusText = "Подключение очков к ${hotspot.ssid}...",
            )

            val baseUrl = tuneBuds.startFileManager(
                hotspotSsid = hotspot.ssid,
                hotspotPassword = hotspot.password,
                timeoutMs = 35_000L,
            )?.trimEnd('/') ?: throw IllegalStateException("Очки не вернули адрес Wi-Fi сервера")

            _state.value = _state.value.copy(statusText = "Получение списка файлов с очков...")

            val remoteFiles = fetchFileList(baseUrl)
            if (remoteFiles.isEmpty()) {
                _state.value = ImportProgressState(
                    isRunning = false,
                    statusText = "Новых фото и видео на очках не найдено",
                )
                return
            }

            val targetDir = getMediaDir()
            var downloaded = 0
            var failedCount = 0

            remoteFiles.forEachIndexed { index, remotePath ->
                val cleanPath = remotePath.trimStart('/')
                val fileName = cleanPath.substringAfterLast('/')
                val outFile = File(targetDir, fileName)

                _state.value = _state.value.copy(
                    statusText = "Скачивание ${index + 1} из ${remoteFiles.size}: $fileName",
                    currentFileIndex = index + 1,
                    totalFiles = remoteFiles.size,
                    currentFilePercent = 0,
                )

                if (outFile.exists() && outFile.length() > 0L) {
                    _state.value = _state.value.copy(currentFilePercent = 100)
                    return@forEachIndexed
                }

                val fileUrl = if (remotePath.startsWith("http", ignoreCase = true)) {
                    remotePath
                } else {
                    "$baseUrl/$cleanPath"
                }

                val ok = downloadFileWithRetry(fileUrl, outFile, maxAttempts = 3) { pct ->
                    _state.value = _state.value.copy(currentFilePercent = pct)
                }
                if (ok) downloaded++ else failedCount++
                delay(350L)
            }

            _state.value = ImportProgressState(
                isRunning = false,
                statusText = if (failedCount == 0) {
                    "Готово! Скачано: $downloaded (всего на очках: ${remoteFiles.size})"
                } else {
                    "Скачано: $downloaded, не удалось: $failedCount (нажми ещё раз для докачки)"
                },
                downloadedCount = downloaded,
                totalFiles = remoteFiles.size,
                currentFileIndex = remoteFiles.size,
                currentFilePercent = 100,
            )
        } catch (err: Throwable) {
            _state.value = ImportProgressState(
                isRunning = false,
                statusText = "Ошибка импорта",
                error = err.message ?: "Неизвестная ошибка Wi-Fi переноса",
            )
        } finally {
            runCatching { tuneBuds.finishTransferBlocking() }
            runCatching { closeHotspot?.invoke() }
        }
    }

    private data class HotspotCredentials(
        val ssid: String,
        val password: String,
        val closeHandle: () -> Unit,
    )

    private suspend fun startLocalHotspot(): HotspotCredentials {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            throw IllegalStateException("Wi-Fi импорт медиа требует Android 8.0 или выше (LocalOnlyHotspot)")
        }
        return Api26HotspotHelper.start(context)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private object Api26HotspotHelper {
        @SuppressLint("MissingPermission")
        suspend fun start(context: Context): HotspotCredentials = suspendCancellableCoroutine { cont ->
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val activeReservation = java.util.concurrent.atomic.AtomicReference<WifiManager.LocalOnlyHotspotReservation?>(null)
            cont.invokeOnCancellation {
                runCatching { activeReservation.getAndSet(null)?.close() }
            }
            wifiManager.startLocalOnlyHotspot(
                object : WifiManager.LocalOnlyHotspotCallback() {
                    override fun onStarted(reservation: WifiManager.LocalOnlyHotspotReservation) {
                        if (!cont.isActive) {
                            runCatching { reservation.close() }
                            return
                        }
                        activeReservation.set(reservation)
                        val ssid: String?
                        val pass: String?
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            val cfg = reservation.softApConfiguration
                            ssid = cfg.ssid
                            pass = cfg.passphrase
                        } else {
                            @Suppress("DEPRECATION")
                            val cfg = reservation.wifiConfiguration
                            ssid = cfg?.SSID
                            pass = cfg?.preSharedKey
                        }

                        if (ssid.isNullOrBlank() || pass.isNullOrBlank()) {
                            activeReservation.getAndSet(null)?.close()
                            if (cont.isActive) {
                                cont.resumeWithException(IllegalStateException("Не удалось получить SSID/пароль точки доступа"))
                            }
                            return
                        }
                        if (cont.isActive) {
                            activeReservation.set(null)
                            cont.resume(HotspotCredentials(ssid, pass) { reservation.close() })
                        } else {
                            activeReservation.getAndSet(null)?.close()
                        }
                    }

                    override fun onFailed(reason: Int) {
                        if (cont.isActive) {
                            cont.resumeWithException(IllegalStateException("Не удалось поднять точку доступа (код $reason). Проверь геолокацию и Wi-Fi."))
                        }
                    }
                },
                Handler(Looper.getMainLooper()),
            )
        }
    }

    private suspend fun fetchFileList(baseUrl: String): List<String> = withContext(Dispatchers.IO) {
        val candidates = listOf(
            baseUrl,
            "$baseUrl/files",
            "$baseUrl/list",
            "$baseUrl/media.config",
        )
        for (url in candidates) {
            val body = runCatching {
                val req = Request.Builder()
                    .url(url)
                    .header("Connection", "close")
                    .get()
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) resp.body?.string().orEmpty() else ""
                }
            }.getOrDefault("")

            if (body.isNotBlank()) {
                val found = MEDIA_REGEX.findAll(body)
                    .map { it.groupValues[1] }
                    .distinct()
                    .toList()
                if (found.isNotEmpty()) return@withContext found
            }
        }
        emptyList()
    }

    private suspend fun downloadFileWithRetry(
        url: String,
        dest: File,
        maxAttempts: Int,
        onPercent: (Int) -> Unit,
    ): Boolean {
        repeat(maxAttempts) { attempt ->
            val ok = runCatching { downloadFile(url, dest, onPercent) }.isSuccess
            if (ok) return true
            if (attempt < maxAttempts - 1) delay(700L)
        }
        return false
    }

    private suspend fun downloadFile(
        url: String,
        dest: File,
        onPercent: (Int) -> Unit,
    ) = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url(url)
            .header("Connection", "close")
            .get()
            .build()
        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code} при скачивании ${dest.name}")
            val body = resp.body ?: throw IllegalStateException("Пустой ответ для ${dest.name}")
            val total = body.contentLength()
            val tmp = File(dest.parentFile, "${dest.name}.part")
            try {
                body.byteStream().use { input ->
                    FileOutputStream(tmp).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var readTotal = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            readTotal += read
                            if (total > 0L) {
                                onPercent(((readTotal * 100L) / total).toInt().coerceIn(0, 100))
                            }
                        }
                    }
                }
                if (dest.exists() && !dest.delete()) {
                    throw IllegalStateException("Не удалось заменить существующий файл ${dest.name}")
                }
                if (!tmp.renameTo(dest)) {
                    tmp.copyTo(dest, overwrite = true)
                    tmp.delete()
                }
                onPercent(100)
            } catch (err: Throwable) {
                runCatching { if (tmp.exists()) tmp.delete() }
                throw err
            }
        }
    }
}
