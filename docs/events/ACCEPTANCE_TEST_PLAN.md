# Event CRUD — Acceptance and Test Plan

**Status:** Proposed  
**Date:** 2026-12-17

## 1. Domain validation tests

Cover:
- Valid all-day event with both time fields null.
- Valid timed event with start only.
- Valid timed event with later end.
- Timed event without start rejected.
- All-day event with any time value rejected.
- Start/end below 0 or above 1439 rejected.
- End equal to or earlier than start rejected.
- Overnight interval rejected.
- Blank title rejected.
- Exactly 80 title grapheme clusters accepted; 81 rejected.
- Exactly 2,000 description grapheme clusters accepted; 2,001 rejected.
- Persian combining marks, ZWNJ, emoji, and joined emoji sequences.
- Outer whitespace trimmed; internal whitespace preserved.
- JDN outside the calendar core supported range rejected.

## 2. DAO and repository tests

- Insert/read all-day and timed records.
- Multiple records on one date are returned.
- Records from another JDN are not returned.
- Deterministic ordering: all-day, start time, created_at, ID.
- Update preserves ID and created_at and advances updated_at.
- Unknown-ID update returns not-found and does not insert.
- Delete affects only the requested ID.
- Failed validation writes no row.
- Reopening the database retains records.
- Exercise simultaneous writes sufficiently to detect partial records or duplicate IDs.

## 3. Migration tests

For every schema transition:
- Create a database from the previous exported schema.
- Insert representative rows.
- Run the migration.
- Verify row count and every persisted field.
- Verify indexes and schema after migration.
- Test each supported upgrade path.
- Prove no silent row loss.

## 4. Physical-device tests

- Create, inspect, edit, and delete an event.
- Verify Persian RTL, digits, long text, and accessible error messages.
- Change selected day/month and verify the displayed event list follows the selected JDN.
- Verify empty/loading/error states.
- Verify persistence after force-stop and reboot.
- Verify stored date and wall-clock minute values remain unchanged after a device time-zone change.
- Verify CRUD in airplane mode.
- Test Android backup/device transfer on available supported hardware; record unavailable paths rather than claiming universal support.

## 5. Initial performance budgets

These are targets to measure, not measured results:
- Query selected date: p95 under 100 ms with 10,000 total seeded records on a representative low-end supported physical device.
- Create/update/delete: p95 under 150 ms for ordinary records on the same device.
- No database I/O on the main thread.
- Smooth list rendering with 100 events on one date.

No artificial hard cap on event count is imposed by this model. If performance misses a target, profile first; add paging or indexes only with evidence.

## 6. Release gate

Do not mark event CRUD complete until domain/repository tests, migration tests, lint and project tests pass; physical-device CRUD/offline/reboot checks pass; event contents are absent from logs and analytics; and the backup policy/disclosure is reconciled with the Product Charter and approved.
