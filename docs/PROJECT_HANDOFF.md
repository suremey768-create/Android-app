# Ruzhan — Project Handoff

**Handoff date:** 2026-12-16  
**Purpose:** Continue the project from a second Z.ai account without relying on the first account's chat history or local workspace.

## 1. Source of truth

- Repository: https://github.com/suremey768-create/Android-app
- Current working branch: `experiment/first-android-apk`
- Default branch: `main`
- Existing pull request: [PR #1 — First Android APK feasibility spike](https://github.com/suremey768-create/Android-app/pull/1)
- PR #1 is a Draft. Do not merge it until CI succeeds, the APK artifact is inspected, and the owner reviews the result.

GitHub is the canonical source for project files, decisions, and progress. Z.ai chat history and temporary workspace files are not authoritative project storage.

## 2. Product direction

- Working name: Ruzhan (روژان).
- Android first; Iran is the initial launch priority.
- Persian/Jalali-first calendar experience, with Gregorian and a documented Hijri method where approved.
- Persian RTL presentation and Persian digits are priorities.
- Offline-first is the proposed MVP architecture: calendar calculations, holiday data, personal events, and reminders should work locally.
- Privacy by default; no mandatory account or cloud sync in the MVP.
- AI is not a dependency for calendar correctness.

The Product Charter remains provisional and requires owner review. Iran-first is an owner-confirmed direction, not proof of market demand.

## 3. Current technical foundation

The experiment branch contains a minimal Kotlin/Jetpack Compose Android application, Gradle configuration, a Persian welcome screen, manifest configuration, and JVM unit tests.

Pinned toolchain currently recorded in the branch:
- Android Gradle Plugin 9.5.3
- Gradle 9.9.4
- Kotlin 2.4.21 (AGP built-in Kotlin; Compose compiler plugin remains configured)
- Compose BOM 2026.12.00
- Activity Compose 1.13.0
- JUnit 4.13.2
- JDK 21 for CI
- compileSdk minor level 37.1; targetSdk 37; minSdk 24 as a spike assumption only

**Important:** minSdk 24 is not an owner-approved product decision. Decision D-012 remains open. The Android stack in ADR-001 remains Proposed until the cloud build spike passes.

## 4. First APK feasibility spike — actual status

The spike is intended to prove that a clean cloud checkout can run JVM tests, Android lint, build a debug APK, and publish it as a downloadable artifact.

As of this handoff:
- The source project and spike documentation are in GitHub.
- The final CI workflow is being added at `.github/workflows/android-build.yml`.
- No successful GitHub Actions run has yet been recorded.
- No APK artifact has yet been produced or independently inspected.
- A green CI build will not prove installation, real-device behavior, notification reliability, or calendar correctness.

Do not describe the APK as built until a successful Actions run has uploaded the `ruzhan-debug-apk` artifact.

## 5. CI workflow safety and behavior

The workflow is intentionally restricted to:
- Pushes to `experiment/first-android-apk`
- Manual `workflow_dispatch`
- `ubuntu-24.04`, JDK 21, Gradle 9.9.4
- Android SDK platform 37.1 verification, with installation fallback if absent
- Gradle wrapper JAR bootstrapping in the ephemeral runner only, with SHA-256 verification
- `test`, `lintDebug`, and `assembleDebug`
- Upload of `ruzhan-debug-apk` and `unit-test-results`

Workflow permissions are `contents: read`. It must not commit or push files. The wrapper JAR is temporary in the runner; it is not added to the repository by CI.

If GitHub rejects creation of the workflow because the connected GitHub App lacks the special Workflows permission, do not attempt to bypass that restriction. The repository owner must create the file in GitHub's web UI or grant the app the required permission explicitly.

## 6. Confirmed and open decisions

Owner-confirmed:
- Android first.
- Browser-based/cloud-assisted development.
- Jalali is the primary calendar.
- Iran-first launch priority.

Provisional or proposed:
- Offline-first architecture (ADR-002).
- Kotlin + Compose stack (ADR-001).
- Local persistence approach and Room candidate.
- Product name remains a working name.
- Gregorian and Hijri MVP scope remains provisional.

Open:
- D-012: minimum Android version.
- D-013: Hijri convention/source.
- D-014: authoritative Iranian holidays/occasions source.
- D-018: Jalali engine selection.
- Reminder scheduling policy and distribution-channel requirements.

Do not silently promote Proposed/Open items to Confirmed.

## 7. Immediate next steps

1. Confirm this file and `.github/workflows/android-build.yml` exist on `experiment/first-android-apk`.
2. Connect the second Z.ai account to the same GitHub repository and verify it can read and write the experiment branch.
3. Inspect the workflow file from GitHub, not from a Z.ai temporary path.
4. Trigger or observe the GitHub Actions run caused by the workflow commit.
5. If CI fails, diagnose the first failing step from its actual log; change only what the evidence requires.
6. If CI passes, download `ruzhan-debug-apk`, inspect its metadata/hash, install it on a physical Android device, and smoke-test launch and RTL rendering.
7. Update `docs/experiments/FIRST_APK_SPIKE.md` with the real run ID, commit SHA, result, artifact details, and device-test outcome.
8. Keep PR #1 Draft until the owner reviews the evidence and decides whether to merge.

## 8. Next engineering track after the build spike

Proceed to ADR-003 evaluation only after the APK spike is understood:
- Inspect candidate source, commit history, release/version, tests, and exact license.
- Build an independent Iran-relevant reference corpus covering Nowruz, month boundaries, leap years, and round trips.
- Compare Android ICU, pinned ICU4J, and the pure Kotlin MIT candidate over the supported test window.
- Do not implement an unverified 2820-year cycle algorithm.
- Keep calendar arithmetic separate from the versioned holiday dataset.

## 9. Known documentation cleanup

- `README.md` on this branch still says no application code has been added and that the repository contains documentation only. This is stale: the experiment branch contains a minimal app. Update the README when the first-APK spike status is recorded.
- `docs/experiments/FIRST_APK_SPIKE.md` currently has a future date (2026-12-17) and a contradictory status line ("In verification — CI evidence recorded") while section 9 says the first run is pending. Correct both to the actual status/date when updating the document.
- `docs/ROADMAP.md` has a duplicate minimal-cloud-app item. Remove the duplicate during a deliberate roadmap cleanup, not as part of the CI experiment.
- Roadmap items must not be checked off merely because the workflow file exists; require actual CI and artifact evidence.

## 10. Security and account handoff rules

- Never commit API keys, passwords, access tokens, signing keys, or private credentials.
- Do not put credentials in prompts, source files, screenshots, logs, or handoff documents.
- Use GitHub Secrets only when a future workflow genuinely needs a secret.
- Confirm the second Z.ai account's GitHub installation is authorized for this repository and the required permissions.
- Keep all experimental work on the experiment branch until reviewed.
