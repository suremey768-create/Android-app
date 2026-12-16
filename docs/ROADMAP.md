# Ruzhan Roadmap

**Status:** Provisional — sequence may change after technical spikes.

## Phase 0 — Product and technical foundation
- [x] Create project workspace.
- [x] Draft product charter, decision register, risk register, and roadmap.
- [x] Record initial architecture directions.
- [x] Record Iran-first launch market decision.
- [x] Add Jalali engine evaluation ADR.
- [ ] Owner review and approval of the charter.
- [ ] Resolve remaining high-impact open product questions.

**Exit gate:** MVP scope, date-data policy, and cloud build workflow are approved.

## Phase 1 — Feasibility spikes
- [x] Build a minimal Android app in the selected cloud workflow.
- [x] Produce a repeatable debug APK artifact.
- [x] Inspect the pure Kotlin MIT-derived candidate and preserve its license notice.
- [x] Compare the candidate with ICU4J 79.1 for every supported civil day.
- [x] Compare against the 293-year University of Tehran leap-year/Nowruz table.
- [x] Define and enforce the supported engine range (1178–3000 AP).
- [ ] Verify real-device notifications, permission denial, reboot/rescheduling, and time-zone changes.
- [ ] Review exact-alarm permission and target distribution policy before choosing reminder strategy.
- [ ] Select minimum Android version based on reach and compatibility evidence.

**Exit gate:** A reproducible cloud build exists; the Jalali engine is selected within its documented range; remaining reminder/device constraints are documented.

## Phase 2 — Calendar foundation
- [ ] Integrate the selected Jalali engine behind a stable domain API.
- [ ] Implement Jalali/Gregorian conversion and month navigation in the app.
- [ ] Add month-boundary, weekday-grid, and Nowruz UI tests.
- [ ] Integrate the selected Hijri method, if approved.
- [ ] Add versioned holiday/occasion data from a traceable source.
- [ ] Add automated tests and CI checks.

**Exit gate:** Date calculations and calendar data are traceable, bounded, and work offline.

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
