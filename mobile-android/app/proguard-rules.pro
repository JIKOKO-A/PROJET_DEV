# Add project specific ProGuard rules here.
# Keep data models
-keep class com.ringsizer.app.data.model.** { *; }

# Keep Retrofit interfaces
-keep interface com.ringsizer.app.data.remote.** { *; }

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**
-keep class com.google.gson.** { *; }

