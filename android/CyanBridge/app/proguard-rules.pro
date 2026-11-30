# AiBuds Studio ProGuard / R8 rules
-keepattributes SourceFile,LineNumberTable
-keep class com.fersaiyan.cyanbridge.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
