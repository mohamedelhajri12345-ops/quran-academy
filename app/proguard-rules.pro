-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.hajr.quranacademy.data.model.** { *; }

# kotlinx.serialization models and generated serializers
-keep,includedescriptorclasses class com.hajr.quranacademy.**$$serializer { *; }
-keepclassmembers class com.hajr.quranacademy.** {
    *** Companion;
}
-keepclasseswithmembers class com.hajr.quranacademy.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class kotlinx.serialization.** { *; }
-dontwarn kotlinx.serialization.**

# Media3 / ExoPlayer and AdMob rely on reflection
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**
-keep class com.google.android.gms.ads.** { *; }
-dontwarn com.google.android.gms.ads.**

# AdMob references newer platform media APIs that minSdk 24 does not ship
-dontwarn android.media.LoudnessCodecController
-dontwarn android.media.LoudnessCodecController$*
-keep class android.media.LoudnessCodecController { *; }
