# NOVA ROOT UNIVERSAL

## Version 5.0.0 — project refresh

NOVA ROOT UNIVERSAL is a device-information and passive root-status inspection app.

### Current project identity
- Android application ID: `com.temproot.nova` (preserved for upgrade compatibility)
- Version name: `5.0.0`
- Version code: `13`
- Minimum Android version: Android 6.0 (API 23), subject to device testing
- Build system: Gradle, Kotlin, Java 17

### Product direction
- Device dashboard and system information
- Heuristic, passive root-status indicators
- Security and permission information
- User-controlled local backup tools
- Safe recovery information
- Module and video tools already present in the project, pending source review

Root detection is not definitive. The app does not grant root access, bypass authorization, or modify boot, kernel, recovery, or partition data. Features are not described as complete until they are built and tested.

See [the 5.0 scope and acceptance checklist](docs/NOVA-ROOT-UNIVERSAL-5.0.md).


## Build otomatis
Setiap pembaruan pada branch `main` menjalankan workflow Release dan menerbitkan APK jika proses build berhasil. APK Release menggunakan sertifikat debug otomatis Android; tidak memerlukan keystore pribadi.
