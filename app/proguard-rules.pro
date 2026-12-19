# GalxPlay R8 / ProGuard Rules

# QuickJS JNI & JS<->Kotlin reflection bindings
-keep class com.dokar.quickjs.** { *; }
-dontwarn com.dokar.quickjs.**

# Media3 ExoPlayer & Jellyfin FFmpeg JNI decoder
-keep class androidx.media3.** { *; }
-keep class org.jellyfin.media3.** { *; }
-dontwarn androidx.media3.**
-dontwarn org.jellyfin.media3.**

# App Models, Providers & Stores (Gson / JSON reflection safety)
-keep class com.samir.galxplay.domain.model.** { *; }
-keep class com.samir.galxplay.data.** { *; }
-keep class com.samir.galxplay.download.** { *; }
-keep class com.samir.galxplay.engine.** { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

# Gson, OkHttp, Jsoup & Kotlin Coroutines
-keep class com.google.gson.** { *; }
-keep class org.jsoup.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.jsoup.**
-dontwarn com.google.gson.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
