# GalxPlay R8 / ProGuard Rules

# Preserve Kotlin Metadata & Reflection Annotations (Required for quickjs-kt & Gson)
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeInvisibleAnnotations,RuntimeVisibleParameterAnnotations,RuntimeInvisibleParameterAnnotations
-keep class kotlin.Metadata { *; }
# Preserve Kotlin Unit & core stdlib types used by QuickJS JNI converter
-keep class kotlin.Unit { *; }
-keep class kotlin.Pair { *; }
-keep class kotlin.Triple { *; }
-keep class kotlin.collections.** { *; }

-keep class kotlin.reflect.** { *; }
-keep class kotlinx.coroutines.** { *; }

# QuickJS JNI & JS<->Kotlin reflection bindings
-keep class com.dokar.quickjs.** { *; }
-keep interface com.dokar.quickjs.** { *; }
-keepclassmembers class com.dokar.quickjs.** { *; }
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
-keep class com.samir.galxplay.shelf.** { *; }

# Gson TypeToken, OkHttp, Jsoup
-keep class com.google.gson.** { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keep public class * implements java.lang.reflect.Type
-keep class org.jsoup.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.jsoup.**
-dontwarn com.google.gson.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Firebase Crashlytics readable stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
