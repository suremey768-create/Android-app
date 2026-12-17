# Event Data Model — MVP v1

**Status:** Proposed technical contract  
**Date:** 2026-12-17

## 1. Scope

Supported in this slice:
- Single-day all-day events.
- Single-day timed events.
- Multiple events on one date.
- Create, read, update, and delete.

Not included:
- Multi-day or overnight events.
- Recurrence.
- Reminders/notifications.
- Categories, attendees, attachments, or shared events.
- Cloud sync or accounts.

This is the event CRUD slice, not a rewrite of the entire provisional Product Charter. Reminder requirements remain a separate product decision.

## 2. Initial Room table

Table: `events`. Initial production database version: `1`, provided implementation confirms there is no pre-existing production database version to preserve.

| Column | SQLite type | Null | Contract |
|---|---|---:|---|
| `id` | TEXT | No | Canonical lowercase hyphenated UUID, primary key |
| `title` | TEXT | No | Trimmed; 1–80 grapheme clusters |
| `description` | TEXT | Yes | Null if blank; otherwise trimmed, max 2,000 grapheme clusters |
| `date_jdn` | INTEGER | No | Civil date validated through calendar core (1178–3000 AP) |
| `event_type` | TEXT | No | `ALL_DAY` or `TIMED` |
| `start_minute` | INTEGER | Yes | TIMED only; 0–1439 |
| `end_minute` | INTEGER | Yes | Optional TIMED end; 0–1439 and greater than start |
| `created_at` | INTEGER | No | UTC epoch milliseconds; immutable after insert |
| `updated_at` | INTEGER | No | UTC epoch milliseconds; updated after edits |

JDN is a day identifier, not a timestamp. Never convert it through local midnight or a time zone.

Minute-of-day is a local wall-clock value. Example: 09:30 is 570. It is not a UTC offset or epoch time.

## 3. Invariants

### ALL_DAY
- Both time columns must be null.

### TIMED
- Start is required and lies in 0..1439.
- End is optional; when present it lies in 0..1439 and is strictly greater than start.
- Equal start/end and end-before-start are invalid.
- Overnight intervals are not supported.

### Shared
- ID and created_at are immutable.
- updated_at must be greater than or equal to created_at.
- Title is non-empty after trimming.
- Blank description normalizes to null.
- Date validity is delegated to the shared calendar core; do not duplicate Jalali arithmetic in data code.

Cross-field invariants must be enforced by one domain validator used by every repository write path. UI validation is supplementary, not authoritative.

## 4. Text length and normalization

Count Unicode grapheme clusters, not UTF-16 code units, code points, or bytes.

- Title: 80 grapheme clusters maximum.
- Description: 2,000 grapheme clusters maximum.
- Trim leading/trailing Unicode whitespace.
- Preserve meaningful internal whitespace; do not collapse all repeated spaces.
- Reject blank title; normalize blank description to null.

Use Android ICU character BreakIterator at runtime (minSdk is currently 24, subject to the still-open minimum-Android decision). Verify behavior for Persian combining marks, ZWNJ, emoji, and joined emoji sequences. Tests must assert the exact boundary: 80 accepted/81 rejected; 2,000 accepted/2,001 rejected.

Return typed validation errors for ordinary invalid input; do not use exceptions as normal form validation.

## 5. IDs and timestamps

Generate UUIDs in the repository/domain creation path. Timestamps are UTC epoch milliseconds for record metadata only; they do not represent event start/end instants.

On update, preserve created_at and set updated_at to at least the maximum of current wall-clock time, created_at, and previous updated_at + 1 ms. This ensures per-record update ordering if the device clock moves backward; it is not a trusted security clock.

## 6. Index and ordering

Add a non-unique index on `date_jdn`. Do not add speculative indexes before query evidence requires them.

For a selected date, order deterministically:
1. ALL_DAY first.
2. TIMED by start_minute ascending.
3. created_at ascending as tie-breaker.
4. id ascending as final tie-breaker.

Never rely on implicit SQLite row order.

## 7. Repository boundary

Required application-facing operations:
- Observe events for one JDN.
- Read events for one JDN.
- Create event, returning created record or typed validation/persistence error.
- Update by ID while preserving ID and created_at; missing ID returns not-found and must not insert.
- Delete by ID.

Use the project's existing ViewModel/lifecycle async conventions. Do not add coroutine or DI dependencies merely to match this document without checking the current dependency graph and architecture first.

## 8. UI contract

- Selected date shows only records with matching date_jdn.
- All-day records appear before timed records.
- Timed records use stable chronological ordering.
- Tapping a record opens details/edit.
- Delete requires explicit confirmation.
- Empty state contains no fabricated/sample records.
- Persian RTL labels and accessible validation messages are required.
