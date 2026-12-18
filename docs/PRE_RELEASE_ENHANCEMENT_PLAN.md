# Ruzhan — Pre-release Enhancement Plan

**Status:** Owner-approved planning baseline; implementation not yet authorized feature-by-feature  
**Date:** 2026-12-18  
**Base:** `fix/event-date-selection` at `bf87603a5300d2c468df141470dacde99254de72`

## 1. Goal

Prepare one coherent pre-release build for another physical-device test. Preserve existing user data, offline-first behavior, Jalali date correctness, and the current draft PR. Do not modify `main`, merge PRs, or publish a release as part of this plan.

## 2. Confirmed scope

### Existing UX corrections to retain and verify
- The calendar screen itself must fit the viewport without whole-page scrolling on the target phone.
- If the event list exceeds available space, only that list may scroll.
- Timed-event start/end values use a 24-hour time picker rather than free-form text entry.
- Keep the event editor internally scrollable when screen height or keyboard requires it.

### New capabilities
1. Return to today from any displayed month.
2. Event categories with user-visible names and colors (initial built-ins: Personal, Work, Family; allow a neutral uncategorized/default category).
3. Search personal events by title.
4. Optional persistent Jalali date notification in Android's notification shade, governed by ADR-005.
5. Recurring events: daily, weekly, monthly, yearly.
6. Event reminders before an occurrence.
7. Iranian official holidays and calendar occasions from a traceable, versioned dataset.

## 3. Architecture findings from the current branch

- Personal events currently use Room behind `LocalEventRepository`.
- Civil dates are stored as JDN; event start/end are local minutes since midnight. This is appropriate for date identity and wall-clock display, but it does not by itself define reminder trigger instants.
- The current event contract explicitly excludes recurrence, reminders, categories, and multi-day events. These must be designed as schema/domain additions, not bolted onto the UI.
- ADR-005 already accepts the optional persistent Jalali date notification for implementation. It explicitly forbids exact-alarm privileges for this date-display feature and requires an inexact next-midnight refresh.
- The Product Charter requires traceable Iranian holiday data and permission-aware reminders, but source/convention details remain open.
- ADR-003 bounds the selected Jalali engine to 1178–3000 AP; new recurrence calculations must stay inside that range and use the shared calendar core.
- The current Manifest sets `android:allowBackup="false"`, while the event lifecycle document discusses system backup/device transfer. This policy mismatch must be resolved explicitly before changing backup behavior.
- The current Gradle file includes ICU4J as an `implementation` dependency, while ADR-003 says ICU4J is test-only. Verify and correct this inconsistency before release; do not silently ship the test oracle in the app.
- The current roadmap says vertical scrolling is allowed when content exceeds the viewport. Update that UX statement to match the owner's more specific requirement: no whole-screen scrolling on the calendar screen; internal event-list/dialog scrolling is allowed.

## 4. Proposed implementation sequence and gates

### Stage A — Stabilize current UX
- Verify the current PR head builds.
- Resolve any compile/import/layout defects.
- Add or update tests for selected-date behavior, bounded layout behavior where testable, and time-picker conversion.
- Confirm the event list is the only scrollable area on the main calendar screen.

**Exit gate:** CI build and tests pass; no regression to event CRUD.

### Stage B — Categories and search (today navigation already exists)
- The current `CalendarScreen.kt` already derives `showReturnToToday` and passes `onReturnToToday` to `DateSummary`; this capability is present and should be regression-tested rather than rebuilt.
- Add a category model/table with stable IDs, display name, color token/value, and default category behavior.
- Add explicit Room migration(s), exported schema, and migration tests. Preserve every existing event and assign it a safe default category.
- Add repository search by normalized title; keep it local/offline and avoid logging query/event content.
- Provide a dedicated Category Management screen separate from Event Management. The Event Management screen owns event search, filters, and CRUD; Category Management owns category CRUD.
- Seed three protected built-ins with stable IDs and default colors: Personal (blue), Work (orange), Family (green). Allow custom categories with user-selected names and colors; retain a neutral Uncategorized state.
- Deleting a custom category must require an explicit destination category (including Uncategorized) and reassign affected events transactionally before removing the category. Never cascade-delete events.

**Exit gate:** Existing records survive migration; category filtering/display and title search pass repository/UI tests.

### Stage C — Persistent Jalali date notification
- Implement ADR-005 as an optional, off-by-default feature.
- Use a low-importance silent channel, no exact-alarm permission, and a user-controlled setting.
- Handle Android 13+ notification permission denial, reboot, time-zone changes, and manual date/time changes.
- Ensure notification scheduling is independent of event reminders.

**Exit gate:** Unit tests plus device checks for permission, next-midnight refresh, reboot, date/time change, and disable/cancel behavior.

### Stage D — Recurrence model
- Design recurring series separately from generated occurrences. Do not create an unbounded set of copied event rows.
- Define frequency, interval, weekly weekday selection, start date, optional end date/count, and exception/override behavior.
- **Approved monthly edge rule:** skip an occurrence when its requested day does not exist in that Jalali month (for example, a monthly day-31 series has no occurrence in a month shorter than 31 days). Resume on day 31 in the next eligible month; never clamp or mutate the series' original day.
- The equivalent yearly edge rule (for example, Esfand 30 in a non-leap year) remains open and must be decided separately before implementation.
- Keep occurrence expansion bounded to the visible/query range and deterministic.
- Add migration and tests for leap years, month lengths, Nowruz/year boundaries, unsupported engine range, and edited/deleted single occurrences.

**Exit gate:** Domain recurrence tests pass across Jalali edge cases; existing one-off events remain unchanged.

### Stage E — Event reminders
- Define reminder offsets and the intended meaning of timed vs all-day reminders.
- Convert each occurrence's civil date and local wall-clock time to a trigger instant using the current device time zone at scheduling time; document behavior after time-zone changes and daylight-saving transitions.
- Use a permission-aware Android scheduling design. Prefer inexact scheduling unless the product explicitly requires minute-exact delivery and the exact-alarm permission trade-off is approved.
- Reconcile pending reminders after reboot, app update, event edit/delete, recurrence change, permission changes, and time-zone/date changes.
- Never conflate reminder notifications with the persistent date notification.

**Exit gate:** Automated scheduling tests and physical-device tests cover permission denial, reboot, edits/deletes, recurrence, time-zone changes, and delivery tolerance.

### Stage F — Holidays and occasions
- Select an authoritative source for official Iranian holidays and a separately identified source for cultural/religious occasions.
- Record attribution/license, effective year, dataset version, publication/update date, and correction process.
- Distinguish official public holidays from non-official occasions in UI.
- Keep holiday data separate from Jalali date arithmetic and personal events; do not fabricate missing data.
- Support offline bundled data for the release's supported years; updates must be integrity-checked and versioned.

**Exit gate:** Source and licensing review complete; dataset reviewed against official annual calendar; tests cover year boundaries and data version.

### Stage G — Release candidate verification
- Run JVM, instrumentation/Room migration, lint, and Android build workflows.
- Produce a fresh APK only after CI passes.
- Physical-device test the full combined feature set, including narrow screen, large font, notification permission, reboot, date/time changes, offline behavior, and persistence.
- Keep PRs Draft until the owner reviews the combined result. No merge or release without explicit approval.

## 5. Data and compatibility guardrails

- Every Room schema change increments the database version, exports the schema, and includes explicit non-destructive migrations and migration tests.
- Never use destructive migration fallback.
- Keep event data local; do not add analytics, server sync, or cloud dependencies.
- JDN remains a civil-date identifier, never a local-midnight timestamp.
- Preserve the current single-day event semantics. Multi-day/overnight events remain out of scope unless separately approved.
- Recurrence is evaluated through the shared Jalali engine and must reject or safely stop outside its supported range.
- Holiday data must be sourced and versioned; date-engine correctness does not validate holiday correctness.
- The date notification and event reminders use separate channels/settings/schedulers.

## 6. Open decisions to settle during detailed design

1. **Categories — resolved:** three protected built-ins (Personal/blue, Work/orange, Family/green), plus user-created categories with editable names/colors; keep Uncategorized. Event Management and Category Management are separate screens. Deleting a custom category requires reassignment of its events; built-ins cannot be deleted.
2. **Monthly recurrence edge rule — resolved:** skip a month when the requested day does not exist; resume on the next month containing that day. **Yearly invalid-day behavior remains open** and must be decided separately.
3. Weekly recurrence: one selected weekday or multiple weekdays?
4. Reminder defaults: which offsets are offered, and what is the default for all-day events?
5. Reminder timing: is approximate delivery acceptable, or is exact delivery a must-have despite permission friction and OEM restrictions?
6. Holiday dataset: which authoritative source and license will be used?
7. Backup policy: keep Android backup disabled, or implement narrowly scoped Android backup/device-transfer with a Persian disclosure? The current docs disagree and must be reconciled.

## 7. Explicit non-goals

- No cloud sync, accounts, shared calendars, analytics, AI features, or home-screen widget in this release slice.
- No arbitrary text injected into the Android system status bar; the supported alternative is the optional notification shade feature in ADR-005.
- No change to `main`, no PR merge, and no public release without explicit owner approval.
