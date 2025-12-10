# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep Room entities
-keep class com.emotional.diary.data.local.entity.** { *; }

# Keep Firebase
-keepattributes Signature
-keepattributes *Annotation*

# Keep Compose
-dontwarn androidx.compose.**
