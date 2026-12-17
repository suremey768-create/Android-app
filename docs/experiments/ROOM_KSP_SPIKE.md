# Experiment: Room + KSP compatibility

- **Status:** Awaiting CI result
- **Branch:** experiment/room-ksp-spike
- **Base commit:** a995799a23fce7c5c9fd4ac12a3880372a8453e5
- **Purpose:** Verify Room annotation processing and generated adapters against the repository's pinned Android build toolchain.
- **Scope:** Build-system experiment only. No event feature, UI, production database, or migration behavior is implemented.

## 1. Pinned versions under test

| Component | Version |
|---|---:|
| Android Gradle Plugin | 9.5.3 |
| Kotlin Compose plugin / aligned KGP | 2.4.21 |
| Gradle wrapper | 9.9.4 |
| JDK | 21 |
| Room runtime/compiler | 2.8.5 |
| KSP | 2.3.15 |
| minSdk | 24 |
| compileSdk | 37.1 |

The official KSP compatibility page lists KSP 2.3.15 for KGP 2.3.20–2.4.x, AGP 8.13.0 or later, Gradle 8.13 or later, and JDK 17 or later. Kotlin's Gradle compatibility table lists a narrower fully-supported range for KGP 2.4.20–2.4.21 (Gradle up to 9.7.0 and AGP up to 9.3.1). The repository's AGP 9.5.3 / Gradle 9.9.4 combination is outside that table's fully-supported range even though the current baseline CI passes. This spike tests the actual Room/KSP integration; it does not relabel the overall toolchain as officially fully supported.

## 2. What the spike checks

1. Gradle resolves Room 2.8.5 and KSP 2.3.15.
2. KSP loads Room's compiler and processes an Entity, DAO, and Database.
3. Kotlin compilation resolves the generated RoomKspSpikeDatabase_Impl implementation.
4. A JVM unit test verifies that the generated implementation is present.
5. Android lint completes against the added dependency and probe source.

The dedicated workflow does not build, sign, or upload an APK and does not access signing secrets.

## 3. Deliberate non-goals

- No production event entity or repository.
- No database instance is created at runtime.
- No event CRUD or UI.
- No database migration or restore test.
- No Android device/emulator test.
- No change to AGP, Kotlin, Gradle, minSdk, or targetSdk versions.
- No claim that backup/restore behavior has been validated.

## 4. Decision rule

- **Pass:** dependency resolution, KSP processing, generated implementation compilation, unit test, and lint all succeed. Room/KSP may be accepted as technically viable for the current branch, subject to separate migration/backup design and the documented toolchain support caveat.
- **Fail:** preserve the CI logs, identify the exact incompatibility, and evaluate a narrowly-scoped toolchain adjustment on an isolated branch. Do not change the main development branch automatically.

## 5. Cleanup requirement

Before product implementation, remove this spike-only Entity/DAO/Database and test, then design the real event schema with explicit migration and backup rules. Do not ship the probe table as a product feature.
