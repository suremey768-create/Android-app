# ADR-002: Offline-First Data Architecture

- **Status:** Proposed — consistent with the accepted web-first delivery direction
- **Date:** 2026-12-18

## Context

A calendar is a daily utility. Date display, saved events, and core calendar data should remain useful when the device is offline or the user has no account. Ruzhan starts as a PWA and is later packaged for Android, so storage and offline behavior must be designed for both browser and packaged environments.

## Decision direction

Adopt an offline-first architecture for the MVP:
- Calendar calculations run locally in a deterministic, platform-independent module.
- Holiday/occasion data is bundled as a versioned local dataset.
- Personal events are stored locally; IndexedDB is the leading PWA storage candidate.
- A service worker caches the application shell and required static resources.
- Android packaging must preserve local-first behavior; any native storage adapter must conform to the same domain contracts.
- Network access is not required for core calendar tasks.
- No account or cloud sync is required in the MVP.

## Data separation

Keep these domains separate:
1. **Calendar engine:** deterministic civil-date arithmetic and conversion.
2. **Calendar data:** holidays and occasions with source/version metadata.
3. **Personal events:** user-created records and reminder settings.
4. **Persistence adapters:** browser storage first; Android-specific adapter only where required.
5. **Presentation:** UI state and formatting; it must not contain date algorithms.
6. **Platform capabilities:** notifications and lifecycle integration behind a platform adapter.

## Important browser limitations

- Browser storage can be cleared by the user or evicted under storage pressure; persistence guarantees must not be overstated.
- PWA service workers can be stopped by the browser and are not a general-purpose always-running background process.
- Notification support and scheduling behavior vary by browser, OS version, installation mode, and permissions.
- Therefore, dependable Android reminders must be verified in the packaged Android app using an appropriate native capability. The PWA must communicate its limitations honestly.

## Consequences

- Core calendar use remains available offline and has low infrastructure cost.
- Dataset updates require a deliberate versioned update mechanism, which can initially be tied to app releases.
- Cloud backup/sync is deferred and must be opt-in if introduced.
- Export/restore and browser storage loss expectations must be documented before release.
- Storage adapters and migrations require automated tests across web and packaged Android targets.
