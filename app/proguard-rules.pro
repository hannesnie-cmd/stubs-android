# Stubs Android Phone — ProGuard / R8 rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Media3 / ExoPlayer & Jellyfin FFmpeg decoder
-keep class androidx.media3.** { *; }
-keep class org.jellyfin.media3.ffmpeg.** { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
