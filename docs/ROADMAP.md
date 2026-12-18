# Ruzhan Roadmap

**Status:** Provisional — sequence may change after technical spikes.

## Phase 0 — Product and technical foundation
- [x] Create project workspace.
- [x] Draft product charter, decision register, risk register, and roadmap.
- [x] Record initial architecture directions.
- [x] Record Iran-first launch market decision.
- [x] Add Jalali engine evaluation ADR.
- [ ] Owner review and approval of the charter.
- [ ] Resolve high-impact open questions.

**Exit gate:** MVP scope, date-data policy, and the web-first/PWA-then-Android delivery direction are approved.

## Phase 1 — PWA and platform feasibility

- [ ] Select and pin the initial web toolchain after a minimal proof-of-build (TypeScript/React/Vite/Tailwind are candidates, not yet locked).
- [x] Create a minimal responsive PWA scaffold with manifest and service worker (physical-device validation pending).
- [ ] Verify installability on supported Android browsers.
- [ ] Verify offline startup and core navigation after first load.
- [ ] Test IndexedDB persistence, schema migration, storage quota/persistence behavior, and export/restore design.
- [ ] Add automated unit and browser tests (Vitest/Playwright candidates).
- [ ] Compare Jalali engine candidates against an independent Iran-relevant reference corpus and review exact licenses.
- [ ] Evaluate Capacitor by packaging the minimal PWA and producing a repeatable Android artifact in cloud CI.
- [ ] Verify native Android notifications, permission denial, reboot/rescheduling, app updates, and time-zone changes on a physical device.
- [ ] Decide the minimum supported Android/browser versions and first distribution channel.

**Exit gate:** A reproducible PWA build works offline; Android packaging produces an installable artifact; platform reminder limits and storage behavior are documented.

## Phase 2 — Calendar foundation
- [ ] Implement the isolated calendar/date module.
- [ ] Implement Jalali/Gregorian conversion and month navigation.
- [ ] Integrate the selected Hijri method, if approved.
- [ ] Add versioned holiday/occasion data.
- [ ] Add automated tests and CI checks.

**Exit gate:** Date and calendar data are correct, traceable, and work offline.

## Phase 3 — MVP experience
- [ ] Month view and day details.
- [ ] Event create/edit/delete.
- [ ] Local persistence and migrations.
- [ ] Reminders and notification permission handling.
- [ ] Persian RTL, digits, accessibility, and localization checks.
- [ ] Basic weekly view only if it does not threaten core quality.

**Exit gate:** End-to-end user tasks pass on real devices.

## Phase 4 — Release candidate
- [ ] Security and privacy review.
- [ ] Performance and battery checks.
- [ ] Compatibility testing.
- [ ] Closed user test and defect triage.
- [ ] Store/distribution requirements and release signing.
- [ ] Release notes and support process.

## Post-MVP candidates
- Home-screen widgets.
- Cloud backup/sync (explicit opt-in).
- Recurring events and advanced search, if not included in MVP.
- Additional locales and calendar conventions.
- Premium customization and monetization.
- Optional AI assistance that never controls date correctness.
