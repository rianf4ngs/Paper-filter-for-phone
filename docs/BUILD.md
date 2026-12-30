# Building Paper Filter

## Requirements

- **Android Studio Hedgehog or newer** (recommended), or
- **JDK 17** + Android SDK with platforms;android-34 and build-tools 34.0.0

## Debug build

```bash
cd android
./gradlew :app:assembleDebug
```

APK: `android/app/build/outputs/apk/debug/app-debug.apk`

Install:

```bash
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

## Release build

Debug APKs are signed with the auto-generated debug key. For something you keep on your phone,
create a release keystore and wire it up:

```bash
keytool -genkey -v -keystore paperfilter.jks \
  -keyalg RSA -keysize 2048 -validity 10000 -alias paperfilter
```

Then in `android/app/build.gradle.kts`:

```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file("paperfilter.jks")
            storePassword = "..."
            keyAlias = "paperfilter"
            keyPassword = "..."
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}
```

Build:

```bash
./gradlew :app:assembleRelease
```

APK: `android/app/build/outputs/apk/release/app-release.apk`

> Never commit the keystore or its passwords to the repository. Put them in
> `~/.gradle/gradle.properties` or CI secrets instead.

## CI (GitHub Actions)

`.github/workflows/android.yml` builds the debug APK on every push and uploads it as the
`paper-filter-debug-apk` artifact.

To publish it as a release asset manually:

```bash
gh run list                      # find the run id
gh run download <run-id> paper-filter-debug-apk -D dist
gh release create v1.0.0 dist/app-debug.apk --title "Paper Filter 1.0.0" --notes "First build"
```

## Version map used

| Component | Version |
| --- | --- |
| Android Gradle Plugin | 8.5.2 |
| Gradle | 8.7 |
| Kotlin | 2.0.21 |
| Compose BOM | 2024.09.03 |
| compileSdk / targetSdk | 34 |
| minSdk | 24 (Android 7.0) |
# CI build test trigger
