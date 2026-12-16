# Ruzhan Roadmap

**Status:** Provisional — sequence may change after technical spikes.

## Phase 0 — Product and technical foundation
- [x] Create project workspace.
- [x] Draft product charter, decision register, risk register, and roadmap.
- [x] Record initial architecture directions.
- [ ] Owner review and approval of the charter.
- [ ] Resolve high-impact open questions.

**Exit gate:** MVP scope, date-data policy, and cloud build workflow are approved.

## Phase 1 — Feasibility spikes
- [ ] Build a minimal Android app in the selected cloud workflow.
- [ ] Produce a repeatable debug APK or equivalent installable artifact.
- [ ] Evaluate Jalali date libraries/implementations and licenses.
- [ ] Build a date-conversion test corpus covering leap years and boundaries.
- [ ] Verify a real-device notification proof of concept.
- [ ] Select minimum Android version based on evidence.

**Exit gate:** A reproducible build exists and the date engine passes its reference tests.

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
