# Experiment: Room + KSP compatibility

- **Status:** Passed — isolated build-time compatibility experiment
- **Branch:** `experiment/room-ksp-spike`
- **Commit:** `48775870fd75ba2188d4af0e022d911d90326736`
- **Base commit:** `a995799a23fce7c5c9fd4ac12a3880372a8453e5`
- **CI run:** [Run #1](https://github.com/suremey768-create/Android-app/actions/runs/50000659134)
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

The official KSP compatibility page lists KSP 2.3.15 for KGP 2.3.20–2.4.x, AGP 8.13.0 or later, Gradle 8.13 or later, and JDK 17 or later. Kotlin's Gradle compatibility table lists a narrower fully-supported range for KGP 2.4.20–2.4.21 (Gradle up to 9.7.0 and AGP up to 9.3.1). The repository's AGP 9.5.3 / Gradle 9.9.4 combination is outside that table's fully-supported range even though this spike passed. This experiment does not relabel the overall toolchain as officially fully supported.

## 2. What passed

1. Gradle resolved Room 2.8.5 and KSP 2.3.15.
2. KSP processed an Entity, DAO, and Database.
3. Kotlin compilation resolved the generated `RoomKspSpikeDatabase_Impl`.
4. The JVM unit test verified the generated implementation.
5. Android lint completed against the added dependency and probe source.

The dedicated workflow did not build, sign, or upload an APK and did not access signing secrets.

## 3. Deliberate non-goals

- No production event entity or repository.
- No database instance is created at runtime.
- No event CRUD or UI.
- No database migration or restore test.
- No Android device/emulator test.
- No change to AGP, Kotlin, Gradle, minSdk, or targetSdk versions.
- No claim that backup/restore behavior has been validated.

## 4. Conclusion

Room/KSP is viable for a production integration attempt on the tested branch/toolchain, subject to the documented Kotlin/Gradle support caveat and separate runtime, migration, backup, and device tests. This is not production database acceptance.

## 5. Cleanup requirement

Before product implementation, remove this spike-only Entity/DAO/Database and test, then design the real event schema with explicit migration and backup rules. Do not ship the probe table as a product feature.
