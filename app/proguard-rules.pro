# ProGuard / R8 rules for NearLink — Offline Messenger

# Keep domain models for clean stack traces and serialization safety
-keep class com.local.messenger.domain.model.** { *; }

# Keep org.json (bundled in Android SDK)
-keep class org.json.** { *; }
-dontwarn org.json.**

# Preserve coroutines debug / metadata cleanly
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
