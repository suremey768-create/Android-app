# ADR-002: Offline-First Data Architecture

- **Status:** Proposed
- **Date:** 2026-12-16

## Context
A calendar is a daily utility. Date display, saved events, and reminders should remain useful when the device is offline or the user has no account. Network dependence would add operational cost and create an avoidable failure mode.

## Decision
Adopt an offline-first architecture for the MVP:
- Calendar calculations run locally.
- Holiday/occasion data is bundled as a versioned local dataset.
- Personal events are stored locally.
- Reminders are scheduled locally using Android-supported mechanisms.
- Network access is not required for core calendar tasks.
- No account or cloud sync is required in the MVP.

## Data separation
Keep these domains separate:
1. **Calendar engine:** deterministic date arithmetic and conversion.
2. **Calendar data:** holidays and occasions with source/version metadata.
3. **Personal events:** user-created records and reminder settings.
4. **Presentation:** UI state and formatting; it must not contain date algorithms.

## Consequences
- The app remains useful offline and has lower infrastructure cost.
- Calendar dataset updates require a deliberate update mechanism, which can initially be tied to app releases.
- Cloud backup/sync is deferred and must be opt-in if introduced.
- Database migrations and local data-loss expectations must be documented before release.
