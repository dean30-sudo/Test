# GFM v2.0.2 — Verification Status and Evidence

## Reported verified results in supplied handoff

The supplied repaired-work-copy handover reports:
- Android Gradle build and debug APK assembly succeeded with the pinned Gradle 8.13 / Android toolchain.
- Kotlin/Room-KSP compilation succeeded.
- Android instrumentation test source compilation succeeded.
- SQLite-only contract suite passed 14/14.
- The SQLite suite uses Python SQLite; it is not a Room instrumentation test.
- The JVM unit-test task was NO-SOURCE (zero JVM unit tests).
- Debug APK was produced: package `com.dean.gamefowlmanager.debug`, versionCode 4, versionName `2.0.2-debug`, minSdk 26, target/compileSdk 36.
- APK SHA-256: `bd959f735a1e830a97f5b9c96e8cc8f383d1df9a0a819c5b76161e762d4a6953`.

## Explicitly not verified in the supplied environment

- No Android device/emulator was attached.
- Room fresh-install and migration instrumentation assertions did not execute.
- Runtime UI launch, visual checks, accessibility/TalkBack/keyboard checks, and end-user workflows did not execute.
- Backup/restore was not verified.
- Burmese/English localization parity remains incomplete.
- C-10 physical-verification evidence and robust independent-person authorization remain unresolved.
- No production release signing key was available or created.
- Google AI Studio was not run as part of the archived GFM handoff.

## Important scope of these claims

These results describe the supplied GFM v2.0.2 repaired work copy and its archived evidence. They do not prove that the FowlFarm project in this repository builds or that GFM has been integrated into it. Run fresh CI and device/emulator tests against the actual integration branch before accepting completion.

## Artifact provenance

Debug APK SHA-256:
`bd959f735a1e830a97f5b9c96e8cc8f383d1df9a0a819c5b76161e762d4a6953`

The archived report distinguishes the historical APK source archive from a later Dropbox snapshot. Do not claim byte-identical historical provenance for a source archive unless its checksum is independently verified.
