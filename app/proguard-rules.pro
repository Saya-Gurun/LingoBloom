# R8 / ProGuard rules for LingoBloom

# Keep Kotlin Serialization generated serializers & @Serializable navigation/backup models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class com.example.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclasseswithmembers class com.example.ui.navigation.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.example.model.LingoBloomBackup** { *; }
-keep class com.example.model.Backup** { *; }

# Keep Room entities & database classes
-keep class com.example.data.local.** { *; }

# Google Mobile Ads SDK safety rules
-keep class com.google.android.gms.ads.** { public *; }
-dontwarn com.google.android.gms.ads.**
