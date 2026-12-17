# Ruzhan — Project Handoff

**Last updated:** 2026-12-17  
**Purpose:** Current source-of-truth handoff for continuing work from another account or session.

## 1. Repository and branch state
- Repository: https://github.com/suremey768-create/Android-app
- Current documentation branch: `docs/event-data-contract` (created from `experiment/room-ksp-spike`; documentation changes only).
- Calendar implementation branch: `experiment/jalali-engine-evaluation`; its last known baseline before the Room spike was `a995799a23fce7c5c9fd4ac12a3880372a8453e5`.
- Isolated Room/KSP experiment: `experiment/room-ksp-spike`, commit `48775870fd75ba2188d4af0e022d911d90326736`.
- Fetch live branch heads before every change; do not rely on pinned SHAs in this handoff.
- `main` must remain untouched. No merge, release, or PR is authorized by this documentation change.
- GitHub is the canonical source of project files, decisions, and progress.

Before changing files, fetch the destination branch head and verify it matches the expected SHA. Use an expected-SHA guard when updating the branch. Never force-push.

## 2. Product direction
- Working name: Ruzhan (روژان).
- Android first; Iran is the initial launch priority.
- Jalali is the primary calendar, independent of device calendar preference.
- Persian RTL and Persian numerals are core requirements.
- Calendar correctness must not depend on AI or network access.
- The Product Charter and some product decisions remain provisional. Do not silently promote Proposed/Open decisions to Confirmed.

## 3. Implemented and verified
- Kotlin / Jetpack Compose Android application.
- Pure Kotlin Jalali engine, accepted with constraints under ADR-003; supported range 1178–3000 AP.
- Jalali month grid, month navigation, day selection, today state, and return-to-today behavior.
- Gregorian equivalent conversion through the shared JDN model.
- Selected-date details and Persian date formatting.
- Persistent System / Light / Dark appearance preference.
- Stable-signed debug APK workflow and physical in-place update verification.
- UI-05 date-details flow passed CI and owner-confirmed physical-device checks.
- UI-06 weekday header/font-scale layout passed owner-confirmed physical checks: full weekday names at normal font size, no clipping/overlap at maximum system font size, and no unintended horizontal scrolling on a narrow portrait screen.

CI evidence:
- Run #43 failed due to unsupported `Density.copy()`; it was not rerun.
- [Run #44](https://github.com/suremey768-create/Android-app/actions/runs/49992428653) passed JVM tests, lint, stable-signed debug APK build, signature verification, and artifact upload.
- [Room/KSP spike Run #1](https://github.com/suremey768-create/Android-app/actions/runs/50000659134) passed dependency resolution, KSP code generation, generated-code compilation, JVM test, and lint. It did not build an APK or test runtime persistence/migrations/backup.

Current app version: 0.1.2 (versionCode 3).

## 4. Event design status
- Technical proposal is documented in [ADR-004](adr/ADR-004-local-event-storage.md) and [docs/events](events/EVENT_DATA_MODEL.md).
- Proposed model: one Room `events` table; UUID text ID; title max 80 grapheme clusters; description max 2,000; JDN civil date; local wall-clock minute values; UTC epoch-millisecond record metadata.
- All-day events have no times. Timed events require a start; optional end must be later. No overnight, multi-day, recurrence, reminders, or cloud sync in this CRUD slice.
- No production event code or schema has been implemented.
- Android system backup/device-transfer policy concept has owner approval, but its implementation and Product Charter wording must be reconciled before release.
- Room/KSP spike is compile-time evidence only. Remove spike-only probe classes before production integration.

## 5. Immediate next engineering steps
1. Review/approve ADR-004 and the event data contract.
2. Resolve the Product Charter wording for Android system backup/device transfer and approve the Persian disclosure text.
3. Inspect the existing production dependency/lifecycle setup; remove the spike-only probe and implement the real Room schema/repository only after the data contract is approved.
4. Export Room schema and add migration/repository tests before UI CRUD integration.
5. Keep reminders as a separate product and scheduling decision; do not infer them from event CRUD.

## 6. Build and signing safety
- CI runs JVM tests, Android lint, stable-signed debug APK build, certificate verification, and artifact upload on configured development branches.
- The stable signing key and passwords are secrets; never expose or commit them.
- Debug APK artifacts are test/update candidates, not Play Store releases.
- Batch related code changes to avoid unnecessary CI runs. Documentation-only commits do not need Android CI.
- Do not increment versionCode for ordinary code changes; reserve increments for deliberate install/update candidates.

## 7. Operating rules
- Inspect current repository state before every change.
- Keep changes narrowly scoped and update relevant documentation in the same docs-only commit when possible.
- Diagnose actual failing CI logs; do not guess or make speculative fixes.
- Do not modify `main`, merge, create a release, or change signing/secrets without explicit owner approval.
