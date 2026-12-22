# NOVA ROOT UNIVERSAL

## Version 6.0.0 — clean rebuild

NOVA ROOT UNIVERSAL is a rebuilt Android device-inspection application informed by structural review of the supplied ROOTNOVA and FinaSU APK packages.

### Project identity
- Android application ID: `com.temproot.nova`
- Version name: `6.0.0`
- Version code: `14`
- Minimum Android: API 23
- Build: Gradle, Kotlin, Java 17

### Scope
- Device dashboard and system information
- Passive, heuristic root-status indicators
- Android build-integrity and security-patch information
- Read-only information about common root-management components
- Existing NOVA modules and video-studio screens in the source project

The supplied ROOTNOVA APK is structurally readable and contains native components associated with temporary-root behavior. The supplied FinaSU APK is incomplete as a ZIP archive, so its full contents could not be validated. This rebuild therefore uses the source project's own implementation and does not transplant opaque binary code.

The application does not implement exploits, temporary-root acquisition, privilege escalation, authorization bypass, root hiding, or modification of boot/kernel/recovery partitions. Root-status checks are indicators only and cannot prove that a device is or is not rooted.

### Build and release
A push to `main` runs the Android release build. If build and signature verification succeed, GitHub publishes `v6.0.0` with the APK asset. The release uses Gradle's automatic debug signing configuration; no private keystore is required.
