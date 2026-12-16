# Experiment: First Android APK via GitHub Actions CI

- **Status:** Verified — CI build and one physical-device install/launch confirmed
- **Branch:** `experiment/first-android-apk`
- **Date:** 2026-12-17
- **Roadmap item:** Phase 1 — "Build a minimal cloud Android app and produce a repeatable debug APK"
- **Related risks:** R-005 (cloud workflow cannot produce Android artifacts), R-006 (scope expansion)

## 1. Purpose

Answer one question with evidence: **can the selected browser-based, cloud-assisted workflow (D-003) turn this repository into a real, installable Android APK without any local Android Studio setup?**

This is a build-pipeline spike, not product development. Nothing on this branch commits the project to a product or architecture decision.

## 2. What this spike proves — and what it does not

**Proves (with the recorded evidence):**

1. The repository builds end to end in GitHub Actions: toolchain resolution, Kotlin compilation, Compose UI, resources, and packaging.
2. JVM unit tests run and pass in CI without a device or emulator.
3. Android lint runs in CI.
4. A debug APK is produced and uploaded as a downloadable workflow artifact.
5. The APK installs and launches on at least one physical Android device; the Persian welcome screen is visible.
6. The process is reproducible from a clean checkout: no local state, no secrets, all versions pinned.

**Does not prove:**

- Calendar correctness — no calendar code exists on this branch, by design.
- Compatibility across Android versions/devices; only one device has been smoke-tested.
- That release signing or distribution works — out of scope, and signing credentials do not belong in this repository.
- Any minimum-Android-version decision (D-012 stays open; see section 6).

## 3. Toolchain selection and rationale

All versions are pinned in `gradle/libs.versions.toml` and in the Gradle wrapper properties. Selection rule: **current stable releases that are mutually compatible per official compatibility documentation** (checked 2026-12-17).

| Component | Version | Why this version | Source |
|---|---|---|---|
| Android Gradle Plugin | 9.5.3 | Current stable patch of the AGP 9.5 line (Nov 2026); supports up to API 37; requires Gradle >= 9.6.0 and JDK >= 17 | AGP 9.5.0 release notes — developer.android.com/build/releases/agp-9-5-0-release-notes |
| Gradle | 9.9.4 | Latest stable Gradle (released 2026-12-10); satisfies AGP 9.5's minimum; distribution SHA-256 pinned in `gradle-wrapper.properties` | gradle.org/releases, docs.gradle.org/9.9.4/release-notes.html |
| Kotlin (KGP / Compose plugin) | 2.4.21 | Latest stable bug-fix release of the 2.4 line (2026-10-08); deliberately conservative over the newer 2.5.0 for a reproducibility spike; >= 2.2.10 required by AGP built-in Kotlin | kotlinlang.org/docs/releases.html |
| Compose BOM | 2026.12.00 | Current BOM (December 2026); maps Compose UI 1.13.x, whose AAR metadata requires compiling against API 37.1 | developer.android.com/develop/ui/compose/bom/bom-mapping |
| Activity Compose | 1.13.0 | The activity-compose release aligned with the Compose 1.13 line | Compose BOM mapping (same page) |
| JUnit | 4.13.2 | Stable, dependency-light JVM test framework, sufficient for the spike's plain unit tests | junit.org |

**Built-in Kotlin note.** AGP 9.0+ enables built-in Kotlin for every module that applies AGP (developer.android.com/build/migrate-to-built-in-kotlin). This is why no `org.jetbrains.kotlin.android` plugin is declared anywhere in the build: built-in Kotlin replaces it. The Compose compiler plugin (`org.jetbrains.kotlin.plugin.compose`, 2.4.21) **remains** and must be declared, which is what the module build script does; declaring it at >= 2.2.10 also aligns the built-in KGP to that version automatically.

**SDK levels.** `compileSdk = 37.1` (AGP minor-level DSL) because Compose 1.13.x AAR metadata requires compiling against Android 17 QPR1 (API 37.1; `SDK_INT` stays 37); `targetSdk = 37` (Android 17); `minSdk = 24` — see section 6.

## 4. Application content (deliberately minimal)

- One activity (`MainActivity`) hosting a Compose Material 3 surface.
- Persian welcome screen: app name «روژان» and the message «به روژان خوش آمدید».
- RTL is forced via `LocalLayoutDirection provides LayoutDirection.Rtl`, so the spike renders identically regardless of device locale; `android:supportsRtl="true"` is set in the manifest, and the launcher label is the Persian app name.
- One pure-Kotlin object (`AppStrings`) holds the app name and the welcome-message function — the only logic in the app, chosen so the unit tests are meaningful and deterministic without any Android framework.

**Explicitly absent (scope guard against R-006):** no calendar arithmetic, no events, no reminders, no database, no network code, no authentication, no analytics, no monetization, no widgets, no signing configuration, and no dependencies beyond the Compose/BOM/JUnit set in section 3.

## 5. Unit tests

`app/src/test/java/com/ruzhan/app/AppStringsTest.kt` — three JVM-only JUnit tests:

1. `welcomeMessage_returnsExpectedPersianText` — exact Persian output.
2. `welcomeMessage_isDeterministic` — repeated calls return equal values.
3. `appName_isRuzhanInPersian` — the app-name constant.

They execute through the standard Gradle `test` task in CI — no device, no emulator, no Robolectric.

## 6. Decisions deliberately NOT made by this spike

| Decision register entry | Status after this spike |
|---|---|
| D-012 (minimum Android version) | **Still open.** `minSdk 24` is a build assumption of the spike only. It was chosen because it also keeps `android.icu` (API 24+) available for the ADR-003 engine comparison. It is not a product decision and must not be silently treated as one. |
| D-017 (Android stack) | Not confirmed by this branch alone. This spike produces the evidence ADR-001 asked for, but ADR-001 stays "Proposed" until the owner reviews the result. |
| D-018 (Jalali engine) | Untouched. No calendar code was written. |

`docs/ROADMAP.md` is intentionally not updated on this branch; roadmap checkboxes should change only as part of the owner's merge review (see section 10).

## 7. CI workflow design (`.github/workflows/android-build.yml`)

- **Triggers:** push to `experiment/first-android-apk`, plus manual `workflow_dispatch`. If this branch is merged, the trigger must be updated before CI is relied upon for the target branch.
- **Runner:** `ubuntu-24.04`; JDK 21 (Temurin) via `actions/setup-java@v6` (AGP 9.5 requires JDK >= 17; 21 is the current LTS).
- **Gradle provisioning:** `gradle/actions/setup-gradle@v6` installs exactly Gradle 9.9.4 (`gradle-version` input), using the open-source `basic` cache backend.
- **Steps:** checkout → JDK → Android SDK 37.1 verification/install → Gradle → wrapper bootstrap + checksum verification → make `gradlew` executable → `./gradlew --version` → `test` → `lintDebug` → `assembleDebug` → metadata → artifacts.
- **Artifacts:** `ruzhan-debug-apk` (the debug APK; `if-no-files-found: error`, so a missing APK fails the run) and `unit-test-results` (JUnit XML).
- **Concurrency:** runs on the same branch are serialized (no auto-cancel), so every completed run's evidence is preserved.

## 8. Gradle wrapper policy (why the JAR is bootstrapped by CI)

The wrapper scripts and `gradle-wrapper.properties` (with the pinned `distributionSha256Sum`) are committed to the repository. The binary `gradle-wrapper.jar` is **not** committed. CI generates it in the runner from the official Gradle 9.9.4 distribution, verifies it, and uses it for the build. It is not pushed back to the branch. Chain of trust:

1. `setup-gradle` downloads Gradle 9.9.4 from services.gradle.org over HTTPS.
2. The bootstrap step generates the wrapper JAR from that distribution in an isolated directory and copies only the JAR into the project.
3. The JAR's SHA-256 is checked against the officially published wrapper-JAR checksum for 9.9.4 (hardcoded in the workflow, from gradle.org/release-checksums) — on **every** run, not just the bootstrap run.
4. When `./gradlew` first downloads the distribution, the wrapper verifies the `distributionSha256Sum` pinned in `gradle-wrapper.properties`.

The workflow uses `permissions: contents: read`; it does not commit, push, or modify the repository.

## 9. CI verification evidence

**Status: CI verified.**

| Run | Commit | Result | Evidence |
|---|---|---|---|
| 1 | `2d794451` | Failed | `gradlew` was not executable (`Permission denied`). |
| 2 | `bd2e24ba` | Failed | Same executable-bit failure. |
| 3 | `32953e32` | Failed | Wrapper shell script had an unterminated quote. |
| 4 | `b9c7139e` | Success | Tests, lint, debug APK build, and both artifact uploads passed. [Actions run](https://github.com/suremey768-create/Android-app/actions/runs/49894655491). APK artifact ID: `17045590677`; SHA-256: `600d659587a41b8c651b3b820e23d033334d8f8aa30b4355df096340f43b99ce`.

## 10. Handoff / next steps

1. Owner reviews this document and the draft pull request and decides whether the Phase 1 cloud-build spike is accepted.
2. Physical-device smoke test completed: APK installed and launched; Persian welcome screen displayed. This is a single-device check, not broad compatibility evidence.
3. ADR-003 engine-comparison spike is now underway on `experiment/jalali-engine-evaluation`; no production engine has been selected.
4. Decide D-012 (minimum Android version) from reach and compatibility evidence, not from this spike's build default.
