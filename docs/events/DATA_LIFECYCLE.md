# Event Data Lifecycle — Backup, Migration, Privacy

**Status:** Proposed implementation contract  
**Date:** 2026-12-17

## 1. Data classification

Event title, description, date, and time are personal user content. Treat all fields as sensitive app data even though the feature does not require special Android permissions.

## 2. Local storage and privacy boundary

- Store events in the app-private Room database.
- Do not send event content to an app backend.
- Do not emit event title, description, date, or time to analytics.
- Do not write event contents to logs, crash breadcrumbs, debug messages, or diagnostic metadata.
- Avoid logging raw SQL bind arguments.
- Do not expose events to external intents unless a future user-initiated feature explicitly requires it.

## 3. Android backup and device transfer

Owner-approved policy concept: Android system backup and supported device-to-device transfer may include the local events database, accompanied by a clear Persian notice. This is not app-operated cloud sync and must not be described as guaranteed restoration.

Implementation requirements:
- Define legacy `fullBackupContent` rules for Android 11 and below.
- Define Android 12+ `dataExtractionRules`, with cloud-backup and device-transfer sections separately.
- Include only reviewed app data paths; do not broadly include unrelated files by accident.
- Validate the exact XML against the project's target SDK and Android documentation during implementation.
- Explain that backup inclusion depends on Android version, user/account settings, device/OEM behavior, and transfer method.
- Keep a user-facing disclosure in Persian in a discoverable place before release.

The Product Charter remains provisional and currently describes personal events as on-device unless the user opts into future backup/sync. Before shipping backup inclusion, reconcile that wording with the owner's accepted Android system-backup policy. Do not silently rewrite the Product Charter in this technical commit.

## 4. Migrations

- Export and commit Room schema JSON.
- Increment the database version for schema changes.
- Supply an explicit migration for every supported upgrade path.
- Use Room migration test support with representative pre-migration databases.
- Assert row count, IDs, title/description, JDN, event type, times, timestamps, and indexes after migration.
- Never use `fallbackToDestructiveMigration()` or any destructive fallback for user event data.
- Do not ship a schema change without a tested migration path.
- Migration failure must not silently delete or recreate the database.

## 5. Restore and conflict behavior

MVP has no cloud sync or merge engine. OS backup restore is not a synchronization service.

A future manual export/import feature must define file format/schema version, integrity validation, duplicate-ID behavior, replace-vs-merge semantics, explicit confirmation before destructive replacement, and a rollback path before implementation.

## 6. Privacy acceptance checks

- Inspect code for event values passed to logging APIs.
- Inspect analytics calls and event payloads.
- Inspect manifest backup rules and included/excluded paths.
- Confirm database is app-private.
- Verify CRUD works in airplane mode.
- Review the Persian backup disclosure before release.
