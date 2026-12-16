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

**Exit gate:** MVP scope, date-data policy, and cloud build workflow are approved.

## Phase 1 — Feasibility spikes
- [ ] Build a minimal Android app in the selected cloud workflow.
- [ ] Produce a repeatable debug APK or equivalent installable artifact.
- [ ] Inspect and compare Android ICU, pinned ICU4J, and pure Kotlin MIT candidate implementations.
- [ ] Verify candidate source, commit history, tests, and exact license obligations.
- [ ] Build an independent Iran-relevant date-conversion corpus covering Nowruz, month boundaries, leap years, and round trips.
- [ ] Compare candidate engines over every date in the supported test window.
- [ ] Build a minimal cloud Android app and produce a repeatable debug APK.
- [ ] Verify real-device notifications, permission denial, reboot/rescheduling, and time-zone changes.
- [ ] Review exact-alarm permission and target distribution policy before choosing reminder strategy.
- [ ] Select minimum Android version based on reach and compatibility evidence.

**Exit gate:** A reproducible cloud build exists; the Jalali engine is selected only after reference tests and license review; reminder limitations are documented.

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
