# Ruzhan — Pre-release Implementation Package

**Status:** Execution package prepared; feature implementation is not authorized by this document alone  
**Date:** 2026-12-18  
**Target branch:** `feature/pre-release-calendar-enhancements`  
**Repository:** `suremey768-create/Android-app`

## 1. Objective

Deliver one coherent, offline-first pre-release calendar build with safer event management, user-defined categories, reminders, recurring events, a persistent Jalali date notification, and a reviewed Iranian holiday dataset.

Preserve all existing personal event data. Keep `main` unchanged. Do not merge PRs, close the existing draft PR, or publish a release without explicit owner approval.

## 2. Current implementation baseline (verified from target branch)

- Native Android app using Kotlin, Jetpack Compose, Room, and a shared Jalali/JDN calendar core.
- `MainActivity` currently opens `CalendarScreen` directly; a multi-screen navigation structure is not yet present.
- `EventEntity` currently stores title, description, JDN date, all-day/timed type, start/end local minutes, and timestamps. It has no category, recurrence, or reminder fields.
- `EventDao` currently supports selected-date observation/read, lookup by ID, insert, update, and delete. There is no all-events query or title search.
- `RuzhanDatabase` is Room version 1 and currently contains only `EventEntity`.
- `LocalEventRepository` is local-only and maps directly between entity and domain. It currently exposes CRUD for one-off events.
- The current calendar screen already has return-to-today behavior. The owner says it works; the requested change is to make the control easy to see in the calendar header whenever it is needed, not to rebuild its logic.
- The current event list is a `LazyColumn`; the event editor dialog has internal scrolling. Preserve these bounded scrolling behaviors.
- The current Gradle file includes ICU4J as an app implementation dependency, while ADR-003 says ICU4J should be test-only. Audit actual runtime references before changing dependency scope.
- Current Manifest sets `allowBackup=false`; event lifecycle documentation and roadmap still contain backup/device-transfer policy questions.
- The branch roadmap still contains an older statement allowing whole-screen vertical scrolling. Reconcile it with the more specific approved UX requirement: no whole-calendar-screen scrolling; only event list/dialog content may scroll.
- ADR-005 exists at `docs/ADR-005-PERSISTENT-JALALI-DATE-NOTIFICATION.md` and is already accepted for implementation. Follow its opt-in, low-importance, inexact-refresh, reboot/time-change, and permission-denial requirements; do not recreate or re-approve it.

## 3. Product decisions already approved

### Categories
- Three protected built-ins with stable IDs: Personal (blue), Work (orange), Family (green).
- Users can create custom categories and edit their names/colors.
- Keep an Uncategorized state.
- Built-ins cannot be deleted.
- Deleting a custom category must require choosing a destination category (including Uncategorized), reassign all affected events transactionally, and only then delete the category. Never cascade-delete events.

### Screens
- Calendar screen: month/day browsing and quick event creation.
- Event Management screen: all personal events, title search, filters, event details/edit/delete.
- Category Management screen: create, rename, recolor, and delete custom categories.
- Event Management and Category Management are separate screens.

### Recurrence
- Approved monthly edge rule: if the requested day does not exist in a Jalali month, skip that month's occurrence; preserve the original requested day and resume in the next eligible month.
- Weekly recurrence supports one or multiple selected weekdays (0=Saturday through 6=Friday).
- Approved yearly edge rule: if the original Jalali month/day is invalid in a target year (for example, 30 Esfand in a non-leap year), skip that year's occurrence; preserve the original month/day for later years.
- Do not clamp a day-31 monthly series or a 30 Esfand yearly series to another date.

### Privacy and platform
- Keep event data local/offline. No accounts, cloud sync, analytics, or server dependency.
- Keep the persistent Jalali date notification separate from event reminders.
- Do not use exact alarms for the persistent date notification.

## 4. Implementation workstreams and order

### Workstream 0 — Stabilization and documentation reconciliation
1. Confirm the exact base/head relationship and keep work isolated to this feature branch.
2. Run current JVM, instrumentation, lint, and debug build workflows before feature changes; preserve baseline results.
3. Fix the calendar header placement for the existing Return to Today control. It must remain visible and reachable on narrow portrait screens when the selected date/month differs from today.
4. Verify calendar screen has no whole-screen scroll; event list and editor dialog may scroll internally.
5. Verify the 24-hour Material 3 time picker and its minute conversion.
6. Reconcile roadmap and lifecycle docs with the approved scroll and backup/privacy behavior.
7. Audit ICU4J runtime references and dependency scope; do not remove or move it until code usage and tests are confirmed.
8. Implement persistent date notifications according to the already accepted `docs/ADR-005-PERSISTENT-JALALI-DATE-NOTIFICATION.md`; keep it separate from event reminders.

**Exit gate:** Baseline and revised CI green; existing event CRUD and physical-device smoke tests remain green; documentation no longer contradicts approved UX.

### Workstream 1 — Data foundation, categories, and navigation
1. Add a `categories` Room table with stable ID, display name, color representation/token, built-in/protected flag, and deterministic ordering.
2. Add a nullable category foreign key/reference to events, or another explicitly justified referential design. Preserve existing rows with a non-destructive migration and assign a safe default (Uncategorized or an approved built-in).
3. Seed the three built-ins idempotently; avoid duplicate seeds on database reopen.
4. Define deletion/reassignment as one database transaction. Enforce protected built-ins in repository/domain logic, not only in UI.
5. Add explicit Room migration(s), exported schema snapshots, and migration tests from the currently shipped version 1 database. No destructive fallback.
6. Introduce app navigation for Calendar, Event Management, and Category Management. Do not introduce a navigation framework unless dependency and project-size analysis justifies it; a small explicit navigation state may be sufficient for this app.
7. Add category selection to event create/edit flows and show category color/name consistently in event rows and management filters.
8. Add repository operations for observing/listing categories, creating/updating/deleting custom categories, and safely reassigning events.

**Exit gate:** Existing event data survives migration; built-ins seed exactly once; category CRUD, color display, reassignment, and protected-category rules pass unit, DAO, migration, and UI tests.

### Workstream 2 — Event Management and title search
1. Add bounded all-events observation/query with deterministic sorting and pagination or date-window filtering if data volume warrants it.
2. Add local/offline title search with defined normalization (trim, case/diacritic policy, Persian/Arabic character normalization decision) and no logging of query/event text.
3. Add category and date filters; provide clear empty, no-results, and loading/error states.
4. Support open/edit/delete from the management screen; delete requires confirmation.
5. Keep calendar quick-add and selected-day list behavior intact.

**Exit gate:** Search/filter results are correct, stable, local-only, and tested with Persian text, ZWNJ, empty queries, duplicate titles, and large result sets.

### Workstream 3 — Persistent Jalali date notification
1. Follow accepted ADR-005: off by default, low-importance silent channel, inexact refresh, permission-denial handling, reboot/time-change recovery, and explicit in-app toggle.
2. Implement as a separate notification subsystem, not inside event reminder scheduling.
3. Use a silent/low-importance channel and inexact next-midnight refresh; do not request exact-alarm permission.
4. Handle Android 13+ notification permission denial, app update, reboot, time-zone changes, and manual system date/time changes.
5. Tapping the notification opens the app. A user setting turns it on/off; disabling it cancels the notification and scheduled refresh.

**Exit gate:** Unit tests plus physical-device checks for permission grant/denial, reboot, date/time/time-zone change, next-day refresh, tap behavior, and disable/cancel.

### Workstream 4 — Recurring events
1. Model a recurring series separately from generated occurrences. Do not create an unbounded set of copied event rows.
2. Define frequency (daily/weekly/monthly/yearly), interval, start date, optional end date/count, weekly weekday selection, and exception/override semantics.
3. Use the shared Jalali calendar core and JDN; never duplicate Jalali arithmetic in repository/UI code.
4. Bound occurrence expansion to a requested visible/query date range.
5. Preserve the approved monthly skip rule.
6. Yearly invalid-day behavior is approved: skip the invalid year without clamping; preserve the original month/day.
7. Ensure editing/deleting one occurrence versus the whole series is explicit and transaction-safe.

**Exit gate:** Deterministic domain tests for leap years, month lengths, Nowruz/year boundaries, unsupported 1178–3000 AP engine bounds, interval rules, exceptions, and single-occurrence versus series edits.

### Workstream 5 — Event reminders
1. APPROVED defaults: timed events 10 minutes before; all-day events at 09:00 local time. Global defaults are customizable, and each event can inherit, define multiple custom reminders, or disable reminders.
2. Convert civil date plus local wall-clock time to a trigger instant using the device time zone at scheduling time. Document daylight-saving and time-zone-change behavior.
3. Prefer inexact scheduling unless minute-exact delivery is explicitly approved after weighing exact-alarm permission friction and OEM restrictions.
4. Reconcile schedules after reboot, app update, event create/edit/delete, recurrence change, permission changes, and time-zone/date changes.
5. Keep event reminder channels/settings independent from the persistent date notification. Use a separate Room-backed settings model with INHERIT/CUSTOM/DISABLED modes and multiple reminder rows per event.
6. Approved delivery is inexact by default; do not request exact-alarm permission. All-day reminder time is local wall-clock time; re-evaluate schedules after time-zone/date changes.
6. Do not promise delivery at an exact minute on all Android/OEM devices unless the platform design and permissions actually support it.

**Exit gate:** Automated tests and physical-device tests cover permission denial, reboot, edits/deletes, recurring instances, time-zone changes, delivery tolerance, and duplicate prevention.

### Workstream 6 — Iranian holidays and occasions
1. Select and document an authoritative source for official public holidays and a separately identified source for cultural/religious occasions.
2. Record source URL, attribution/license, effective year, dataset version, publication/update date, and correction process.
3. Distinguish official public holidays from non-official occasions in UI.
4. Keep holiday records separate from personal events and calendar arithmetic.
5. Bundle reviewed data for supported years for offline use; updates must be versioned and integrity-checked.
6. Do not invent dates or silently infer future-year holidays from incomplete rules.

**Exit gate:** Source/license review and annual dataset review complete; tests cover data integrity, year boundaries, and classification.

### Workstream 7 — Release candidate
- Run JVM, instrumentation, Room migration, lint, and debug build workflows.
- Verify no personal data loss across upgrade from the existing database.
- Verify narrow screen, larger font, RTL, TalkBack, offline use, notification permission, reboot, and time-zone/date changes.
- Produce a fresh APK only after CI passes.
- Keep PR Draft until owner review. No merge or release without explicit approval.

## 5. Decisions required before the relevant workstream starts

These are blockers, not details to guess during coding:

1. **Weekly recurrence:** APPROVED — one or multiple selected weekdays.
2. **Yearly invalid date:** APPROVED — skip Esfand 30 in non-leap years; preserve the original month/day.
3. **Reminder offsets:** APPROVED — customizable presets and arbitrary positive offsets; multiple reminders per event; timed default 10 minutes before.
4. **All-day reminders:** APPROVED — default 09:00 local time, configurable.
5. **Reminder precision:** APPROVED — inexact scheduling by default; no exact-alarm permission.
6. **Holiday source:** APPROVED — primary source is the annual official calendar published by the University of Tehran Institute of Geophysics Calendar Center (calendar.ut.ac.ir). Each year's imported dataset must record the exact source document URL, year, retrieval date, source version/hash where practical, and review status. Other websites/repositories may be used only for cross-checking, never as the authority when they conflict with the primary calendar. Do not redistribute source PDFs or assume an open-data license; store only the minimum factual date/occasion data needed by the app and record a separate rights review before publishing the dataset.
7. **Backup policy:** keep Android backup disabled, or design a narrow, user-controlled backup/device-transfer path with clear disclosure? Do not change `allowBackup=false` until this is decided.
8. **Search normalization:** should Arabic Yeh/Kaf and Persian Yeh/Kaf be treated as equivalent, and should diacritics be ignored?
9. **Navigation UX:** choose bottom navigation versus another simple navigation pattern after a small-screen layout review.

## 6. Cross-cutting engineering rules

- Keep domain rules in testable Kotlin code; Compose screens should not own persistence, recurrence, or scheduling logic.
- Introduce a ViewModel only where lifecycle/state complexity justifies it; do not add architecture/dependencies mechanically.
- All Room schema changes require explicit non-destructive migrations and migration tests.
- Use transactions for multi-row category deletion/reassignment and recurrence edits.
- Preserve immutable event IDs and created timestamps on update.
- Use stable keys and deterministic sorting in all event lists.
- Keep all personal event/category/search data on-device; never log content.
- Validate at repository/domain boundaries; UI validation is supplementary.
- Avoid unbounded recurrence expansion and unbounded all-event queries.
- Every workstream gets its own focused tests before the next workstream starts.

## 7. Recommended execution batches

1. **Batch A:** stabilization, header UX, scroll/time-picker regression tests, docs/dependency audit.
2. **Batch B:** category schema/migration, category repository, built-in seeding, category management screen.
3. **Batch C:** navigation and Event Management screen, search, filters, edit/delete.
4. **Batch D:** persistent Jalali date notification implemented against accepted ADR-005.
5. **Batch E:** recurrence model and UI after weekly/yearly rules are approved.
6. **Batch F:** event reminders after offset/all-day/precision decisions are approved.
7. **Batch G:** holiday dataset after source/license approval.
8. **Batch H:** combined regression, physical-device verification, and release-candidate APK.

Do not begin a later batch while an earlier batch's exit gate is failing.

## Implementation progress — Batch C

- Event management screen is implemented and reachable from the calendar header.
- Event list supports title search, category filtering, and an inclusive Jalali date range.
- Events can be edited (including Jalali date and category) or deleted with confirmation.
- Calendar event creation/editing now supports category assignment; unassigned events remain supported.
- Invalid date-range input produces no results rather than silently dropping the filter.
- Latest Batch C commit: `d6f394c0c9488c28c9b247813696c722993126a2`.
- Local Event Storage Validation passed (run `50331297421`); Room schema export, JVM tests, and lint passed.
- Android Debug Build passed (run `50331297370`); JVM tests, lint, stable signing, APK signature verification, and artifact upload passed.
- Batch C exit gate is satisfied for automated CI. Physical-device verification remains deferred until the complete pre-release package.


## Decision update — Batch E

- Weekly recurrence: users may select one or multiple weekdays; Jalali weekday indices are Saturday=0 through Friday=6.
- Yearly recurrence: invalid Jalali month/day combinations are skipped for that year without clamping; the original month/day remains the series anchor.
- Monthly recurrence retains the previously approved skip-without-clamping behavior.
- Editing/deleting a recurring event must offer two scopes: this occurrence only, or the entire series.
- A one-occurrence edit/delete must be stored as a series exception; it must not mutate the recurrence rule or sibling occurrences.
- Recurrence must use the shared Jalali calendar core and bounded date windows. Generated occurrences are virtual; do not materialize an unbounded set of copied event rows.
- Batch D automated exit gate: both workflows passed on commit `574115a135f615b55c60d66982fcdbd5f088b105` (Local Event Storage Validation run `50334805772`; Android Debug Build run `50334805535`). Physical-device verification remains deferred to Batch H.


## Decision update — recurring occurrence operations

- Approved scope choices for editing/deleting a recurring event:
  1. This occurrence only.
  2. Entire series.
- The occurrence-only path must preserve the series rule and all sibling occurrences. Store a durable exception keyed by the series ID and the original occurrence JDN.
- Deleting one occurrence creates a cancellation exception; editing one occurrence creates an override exception containing the edited event values. Do not silently convert an override into a new unrelated event.
- Deleting the entire series removes its recurrence rule and its exception records transactionally. Preserve unrelated standalone events.
- A series-level edit applies to all occurrences: past, current, and future. Preserve the original occurrence JDN anchors for exceptions.
- Series-level edits retain already-recorded exceptions by default; only reset them when the user explicitly requests an exception reset.


## Decision update — scope of series-wide edits

- Approved: editing the entire recurring series applies to all occurrences, including past, current, and future.
- Existing one-occurrence exceptions remain attached to their original occurrence JDN and are preserved by default.
- Exception reset is a separate explicit user choice; it must never happen implicitly during a series-wide edit.
