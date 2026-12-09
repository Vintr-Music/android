# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

-dontwarn org.slf4j.impl.StaticLoggerBinder
-dontwarn java.lang.management.ManagementFactory
-dontwarn java.lang.management.RuntimeMXBean
-dontwarn org.slf4j.impl.StaticMDCBinder
-dontwarn org.slf4j.impl.StaticMarkerBinder

# Gson — Signature is required for generic types like PageDto<TrackDto>
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses

-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# Keep @SerializedName fields (and their declaring classes)
-keepclassmembers,allowobfuscation class * {
  @com.google.gson.annotations.SerializedName <fields>;
}

# PageDto has no @SerializedName — R8 was stripping data/count (Gson uses reflection).
# Keep all network/DTO models that Gson binds reflectively.
-keep class pw.vintr.music.core.data.pagination.PageDto { <fields>; }
-keep class pw.vintr.music.core.data.**Dto { <fields>; }
-keep class pw.vintr.music.core.data.**.**Dto { <fields>; }
-keep class pw.vintr.music.data.**.**Dto { <fields>; }
-keep class pw.vintr.music.data.**Dto { <fields>; }

# Kotlin / R8
-keep class kotlin.** { *; }

# Coil: PlatformContext is a Kotlin typealias on some versions; keep for R8 safety.
-dontwarn coil3.PlatformContext
