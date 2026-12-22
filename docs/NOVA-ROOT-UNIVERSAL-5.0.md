# NOVA ROOT UNIVERSAL — Version 5.0.0

## Product identity
- Display name: NOVA ROOT UNIVERSAL
- Android application ID: com.temproot.nova (kept for upgrade compatibility)
- Planned version: 5.0.0
- Existing repository: zyvexzen1/TemprootNovasafe

## Scope
NOVA ROOT UNIVERSAL is a device-information and root-status inspection utility. It must not claim to grant root access or perform privileged changes unless a separately reviewed, safe implementation and reliable verification exist.

## Core modules
1. Dashboard — device model, Android version, API level, memory/storage overview, and last scan time.
2. Root Status — passive checks for common root-management indicators. Results must be labelled as detected, not detected, or inconclusive; absence of an indicator is not proof that a device is unrooted.
3. Device Information — Android build, ABI, screen, memory, storage, and battery information available through public Android APIs.
4. Security Center — app permissions, install-source information when available, integrity notices, and privacy explanation.
5. Backup Center — user-selected app-exportable files and settings only; clearly explain Android storage and app-data restrictions.
6. Recovery Guide — educational, device-neutral guidance with warnings. No automated bootloader, kernel, partition, or recovery modifications.
7. Update Center — show app version and release notes; do not claim an update is installed until verified.

## Safety and accuracy requirements
- No exploit, temporary-root, privilege-escalation, authorization-bypass, or root-hiding functionality.
- No writes to boot, recovery, kernel, partition, or private root-manager databases.
- Never request, collect, or store superuser passwords, SuperKeys, or private authorization tokens.
- Ask for explicit user confirmation before any future operation that changes device state.
- Do not display fabricated real-time data. If a value is unavailable, show “Tidak tersedia”.
- Root detection is heuristic and can produce false positives and false negatives.
- Keep user data local by default. Explain clearly before any network request.
- Use Android public APIs and runtime permission checks.

## Release acceptance checklist
- Gradle build completes successfully.
- APK installs on the declared minimum Android version and current target test devices.
- Dashboard and every navigation destination open without crashes.
- Permission-denied and unavailable-data states are handled.
- Root scan labels heuristic results accurately.
- No privileged operation runs in the background.
- Version name/code and APK artifact name match release notes.
- APK is not described as tested until an actual install/runtime test has been completed.
