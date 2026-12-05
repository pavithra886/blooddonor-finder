# Android Release Preparation Guide

Project module: `app/` (`applicationId = "com.example.blooddonorfinder3"`, `minSdk = 26`, `targetSdk = 37`).

---

## 1. Pre-Release Configuration Checklist
- **Backend URL (`ApiClient.kt` & `app/build.gradle.kts`):**
  - Currently `ApiClient.buildBaseUrl()` constructs `http://<host>/blooddonorfinder3/backend/public/` and `AndroidManifest.xml` sets `android:usesCleartextTraffic="true"` for local LAN XAMPP testing.
  - For public Play Store / production release: switch `ApiClient.buildBaseUrl()` to `https://` and set `android:usesCleartextTraffic="false"` (or restrict cleartext only to debug builds via `src/debug/AndroidManifest.xml`).
- **Signing Configuration (Do Not Commit Keystore):**
  - Generate your release keystore outside the Git repository using Android Studio (**Build → Generate Signed Bundle / APK**) or `keytool`.
  - Store keystore path and passwords in `local.properties` or CI secrets—never commit `*.jks` / `*.keystore` files.
- **Debug Logging:**
  - Verified `ApiClient.kt` already sets `HttpLoggingInterceptor.Level.NONE` when `BuildConfig.DEBUG` is `false`.

## 2. Build Commands (Java 21 / Gradle Wrapper)
```powershell
# Debug Kotlin compile check
java -jar gradle\wrapper\gradle-wrapper.jar compileDebugKotlin

# Debug APK (local device testing)
java -jar gradle\wrapper\gradle-wrapper.jar assembleDebug

# Release AAB (after configuring signingConfigs.release in app/build.gradle.kts)
java -jar gradle\wrapper\gradle-wrapper.jar bundleRelease
```
