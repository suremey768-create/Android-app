# Ruzhan — Project Handoff

**Last updated:** 2026-12-17  
**Purpose:** Current source-of-truth handoff for continuing work from another account or session.

## 1. Repository state
- Repository: https://github.com/suremey768-create/Android-app
- Active branch: `experiment/jalali-engine-evaluation`
- Current branch head: `e99f11e9a2b986ac007f49bfa167c9eb20cbca00`
- `main` must remain untouched.
- Any pull request must remain Draft until separately reviewed and explicitly authorized.
- GitHub is the canonical source of project files, decisions, and progress.

Before changing files, fetch the branch head and verify it matches the expected SHA. Use an expected-SHA guard when updating the branch. Never force-push.

## 2. Product direction
- Working name: Ruzhan (روژان).
- Android first; Iran is the initial launch priority.
- Jalali is the primary calendar, independent of device calendar preference.
- Persian RTL and Persian numerals are core requirements.
- Calendar correctness must not depend on AI or network access.
- Do not add holiday, Hijri, reminder, account, cloud-sync, or release functionality until its scope and data policy are approved.

The Product Charter and some product decisions remain provisional. Do not silently promote Proposed/Open decisions to Confirmed.

## 3. Implemented and verified
- Kotlin / Jetpack Compose Android application.
- Pure Kotlin Jalali engine, accepted with constraints under ADR-003; supported range 1178–3000 AP.
- Jalali month grid, month navigation, day selection, today state, and return-to-today behavior.
- Gregorian equivalent conversion through the shared JDN model.
- Selected-date details and Persian date formatting.
- Persistent System / Light / Dark appearance preference.
- Stable-signed debug APK workflow and physical in-place update verification.
- UI-05 date-details flow passed CI and owner-confirmed physical-device checks: Gregorian date, Persian digits/RTL, state updates after date/month changes, small-screen access, and light/dark rendering.

Latest verified CI run:
- Run #39: https://github.com/suremey768-create/Android-app/actions/runs/49935512965
- Commit: `e99f11e9a2b986ac007f49bfa167c9eb20cbca00`
- Result: success (JVM tests, Android lint, stable-signed APK build, signature verification, artifact uploads).

Current app version: 0.1.2 (versionCode 3). The workflow summary now reads both values dynamically from `app/build.gradle.kts`.

## 4. Key constraints and open decisions
- D-012: minimum Android version is open; minSdk 24 is a provisional build assumption.
- D-013: Hijri convention/source is open.
- D-014: authoritative Iranian holiday/occasion data source is open.
- D-019: reminder scheduling policy is proposed and requires product/distribution review.
- UI-06 source-level fixes expose today/selected semantics separately, mark date details as a heading, and permit vertical scrolling for constrained viewports. Actual TalkBack traversal and large-font behavior still require device verification.
- UI-05 visual/functional device verification is accepted; this does not imply full accessibility certification.

## 5. Immediate next engineering step
Do not start events, reminders, holiday data, or Hijri support by assumption. The next safe step is physical-device verification of the accessibility fixes already applied:
1. Enable TalkBack and traverse the full screen in RTL; confirm month navigation, day cells, selected/today state, and date details are announced in a useful order.
2. Confirm empty calendar cells are not focusable and day cells remain usable.
3. Increase Android font size/display size and confirm the screen scrolls to expose all content.
4. Record any defects before declaring UI-06 accepted.

No instrumented Compose tests or emulator CI were added in this slice: the repository has no existing Android UI test infrastructure, and emulator CI would add recurring workflow cost. Manual TalkBack testing remains essential.

After that, seek owner approval for the next product slice (likely local event management) and settle its data model and persistence before implementation.

## 6. Build and signing safety
- CI runs JVM tests, Android lint, stable-signed debug APK build, certificate verification, and artifact upload.
- The stable signing key and passwords are secrets; never expose or commit them.
- Debug APK artifacts are test/update candidates, not Play Store releases.
- Batch related code changes to avoid unnecessary CI runs. Documentation-only commits do not need Android CI.
- Do not increment versionCode for ordinary code changes; reserve increments for deliberate install/update candidates.

## 7. Operating rules
- Inspect current repository state before every change.
- Keep changes narrowly scoped and update relevant documentation in the same docs-only commit when possible.
- Diagnose actual failing CI logs; do not guess or make speculative fixes.
- Do not modify `main`, merge, create a release, or change signing/secrets without explicit owner approval.
