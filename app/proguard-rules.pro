# Educational Wi-Fi Security app - ProGuard rules
# Keep model classes used for local (encrypted) report storage
-keep class com.eduwifi.security.model.** { *; }

# Compose
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**
