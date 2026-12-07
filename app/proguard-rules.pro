# Moshi (KotlinJsonAdapterFactory usa reflexion)
-keep class kotlin.Metadata { *; }
-keepclassmembers class * { @com.squareup.moshi.Json <fields>; }
-keep class com.zeba.rancho.**.model.** { *; }

# Retrofit
-keepattributes Signature, *Annotation*, InnerClasses, EnclosingMethod
-keep,allowobfuscation interface * { @retrofit2.http.* <methods>; }
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*
