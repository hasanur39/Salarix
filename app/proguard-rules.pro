# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

-keep class net.zetetic.** { *; }
-dontwarn net.zetetic.**

# Room database & entities
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
}

# Moshi KSP-generated adapters & serialized models
-keep @com.squareup.moshi.JsonClass class * { *; }
-keep class com.example.data.security.EncryptedBackupEnvelope { *; }
-keep class com.example.data.backup.** { *; }
-keep class com.example.data.update.** { *; }
-keep class **JsonAdapter {
    public <init>(com.squareup.moshi.Moshi);
    public <init>(...);
}
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}

# Broadcast receivers invoked by Android system
-keep class com.example.data.notifications.ReminderAlarmReceiver { *; }
-keep class com.example.data.notifications.ReminderBootReceiver { *; }

# Keep stack trace line numbers for crash diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
