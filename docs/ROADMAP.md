# Ruzhan Roadmap

**Last updated:** 2026-12-18  
**Status:** Working roadmap; product scope and unresolved decisions remain subject to owner approval.

## Phase 0 — Product and technical foundation
- [x] Create project workspace and core project documents.
- [x] Record Iran-first, Android-first, and Jalali-first direction.
- [ ] Owner review and approval of the complete Product Charter.
- [ ] Resolve remaining high-impact product questions.

**Exit gate:** MVP scope, data policy, and distribution assumptions are explicitly approved.

## Phase 1 — Feasibility and calendar engine
- [x] Establish repeatable cloud Android build and CI workflow.
- [x] Produce stable-signed debug APK artifacts.
- [x] Verify repeat installation and in-place update on a physical device.
- [x] Evaluate the pure Kotlin Jalali candidate and preserve its MIT license notice.
- [x] Compare the candidate against ICU4J 79.1 over the supported civil-day range.
- [x] Compare against the 293-year University of Tehran reference table.
- [x] Define and enforce the supported engine range (1178–3000 AP).
- [ ] Verify notification behavior, permission denial, reboot/rescheduling, and time-zone changes when reminder scope is approved.
- [ ] Select minimum Android version based on reach and compatibility evidence.

**Exit gate:** Reproducible CI build and a bounded, independently cross-checked Jalali engine. Calendar-engine work is accepted with constraints under ADR-003.

## Phase 2 — Calendar foundation and core experience
- [x] Integrate the selected Jalali engine behind the calendar core API.
- [x] Implement Jalali-to-Gregorian conversion using the shared JDN model.
- [x] Implement Jalali month grid and month navigation.
- [x] Implement day selection, today state, and return-to-today behavior.
- [x] Implement selected-date details and Gregorian equivalent.
- [x] Add unit tests for engine boundaries, conversion, invalid input, and representative date cases.
- [x] Verify core calendar screen and date details on a physical Android device.
- [x] Owner-confirmed TalkBack basic operation.
- [x] Verify weekday header and 1.3x font-scale behavior on a physical device at normal, maximum system font, and narrow portrait layout.
- [x] Improve source semantics for separate today/selected announcements and mark date details as a heading.
- [x] Keep the calendar screen fixed to the viewport; allow scrolling only inside the event list and long event-editor dialog content.
- [ ] Approve and integrate a traceable Iranian holiday/occasion dataset.
- [ ] Decide whether a Hijri method belongs in MVP and approve its source/convention.

**Exit gate:** The Jalali month and date-detail experience works offline, has bounded date calculations, and passes automated and physical-device checks. Holiday and Hijri data remain excluded until their sources and policies are approved.

## Phase 3 — MVP personal calendar
- [ ] Approve event data model and local persistence/migration strategy (see ADR-004 and docs/events; Room/KSP compatibility spike is evidence only).
- [ ] Implement production event Entity/DAO/Repository and exported schema.
- [ ] Implement event create/edit/delete and selected-date list.
- [ ] Add explicit non-destructive migrations and migration tests.
- [ ] Reconcile and implement Android backup/device-transfer policy and Persian disclosure.
- [ ] Define and implement event reminders only after separate scope and scheduling approval.
- [ ] Implement optional persistent Jalali date notification under ADR-005 (separate from event reminders).
- [ ] Persian RTL, digits, accessibility, and localization review across all MVP flows.
- [ ] End-to-end user-task tests on representative physical devices.

**Exit gate:** Core personal-calendar tasks work reliably offline on supported devices, with tested data preservation and approved privacy behavior.

## Phase 4 — Release candidate
- [ ] Security and privacy review.
- [ ] Performance and battery checks.
- [ ] Compatibility testing and supported Android version decision.
- [ ] Closed user test and defect triage.
- [ ] Distribution requirements, release signing, and release process.
- [ ] Release notes and support process.

## Post-MVP candidates
- Home-screen widgets.
- Cloud sync/accounts (explicit separate opt-in and policy review).
- Recurring events and advanced search, if not included in MVP.
- Additional locales and calendar conventions.
- Premium customization and monetization.
- Optional AI assistance that never controls date correctness.

## Guardrails
- Do not invent holidays, Hijri dates, or event data.
- Do not mark open decisions as settled without owner approval.
- Keep work on experiment/documentation branches; do not modify `main`, merge, or release without explicit authorization.
