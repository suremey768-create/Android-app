# ADR-004 — Local Event Storage

- **Status:** Proposed for product implementation
- **Date:** 2026-12-17
- **Scope:** Personal single-day events, MVP CRUD slice

## Context

Ruzhan is an Android-first, Jalali-first, offline-capable calendar. Personal events need reliable local persistence. Their civil date must not shift when the device time zone changes. The Room/KSP spike on `experiment/room-ksp-spike` passed dependency resolution, annotation processing, generated-code compilation, JVM test, and lint in CI run [#1](https://github.com/suremey768-create/Android-app/actions/runs/50000659134). That experiment proves build-time compatibility only; it does not prove production schema, runtime persistence, migrations, backup, or device behavior.

## Decision proposal

1. Use AndroidX Room over SQLite for the production event store, subject to a production integration review.
2. Begin with one `events` table.
3. Store the civil date as an integer JDN, validated by the shared Jalali calendar core.
4. Store optional start/end times as integer minutes since local midnight. They represent local wall-clock values, not UTC instants.
5. Keep all event access behind an `EventRepository`; UI/ViewModels must not call DAOs directly.
6. Keep event contents out of app-server requests, analytics, crash breadcrumbs, and ordinary logs.
7. Keep this implementation slice to single-day all-day and timed CRUD. Multi-day, overnight, recurring events, reminders, categories, and cloud sync are out of this slice.
8. Export Room schema snapshots and use explicit tested migrations.
9. Never use destructive migration fallback for user event data.
10. Configure Android cloud backup and device-transfer rules separately, with a clear Persian disclosure. The policy concept has owner approval, but implementation must reconcile the still-provisional Product Charter's privacy wording before release.

## Alternatives

### JSON or SharedPreferences
Not selected for structured event records: no indexed date query or robust relational migration path.

### Direct SQLite
Not selected because Room adds compile-time query validation and generated mappings while retaining SQLite.

### UTC timestamp for civil date and wall-clock time
Rejected for this event model. A user-entered local calendar date/time must not silently shift when the device time zone changes. If reminders are later approved, their trigger-instant policy must be designed separately.

### Cloud-first storage
Rejected for this slice because it adds account, service, privacy, and operational costs and conflicts with the local-first direction.

## Consequences and limits

- JDN and minute-of-day preserve the entered civil date/time across time-zone changes.
- A timed event is displayed as a local wall-clock value; it is not a promise of a fixed global instant.
- Cross-midnight and multi-day intervals need a future product and schema decision.
- Android backup/transfer is best-effort platform behavior, not a universal guarantee across OEMs, settings, and migration paths.
- Room/KSP spike success does not authorize shipping the spike probe classes as production schema.

## Required evidence before implementation is accepted

- Production Entity/DAO/Repository and exported schema.
- Domain validation and DAO/repository tests.
- Explicit non-destructive migrations and migration tests.
- Manifest backup rules reviewed for Android 11 and below and Android 12+.
- Physical-device CRUD, offline, reboot, time-zone, and feasible backup/transfer tests.
- Privacy inspection proving event content is absent from logs and analytics.

## Migration and rollback

Every schema change increments the Room database version, exports the new schema, supplies explicit migrations, and tests every supported upgrade path. If safe migration is unavailable, do not ship the schema change. Destructive fallback is prohibited.
