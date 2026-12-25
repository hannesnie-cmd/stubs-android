# Stubs Android Phone — ProGuard / R8 rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Media3 / ExoPlayer & Jellyfin FFmpeg decoder
-keep class androidx.media3.** { *; }
-keep class org.jellyfin.media3.ffmpeg.** { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**

# Encrypted storage (Tink, pulled in by security-crypto)
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn com.google.crypto.tink.**

# Coil / SVG, Compose and Kotlin metadata need no extra keeps; the join and playlist JSON uses org.json (platform).

# YouTube IFrame JS bridge
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# AppWidget & notification receivers
-keep class com.hannes.stubs.phone.widget.** { *; }
-keep class com.hannes.stubs.phone.core.ReminderScheduler$ReminderReceiver { *; }
-keep class com.hannes.stubs.phone.core.LiveCountdownManager$StopReceiver { *; }
