# Risk Register

**Status:** Initial / provisional  
**Last updated:** 2026-12-16

| ID | Risk | Likelihood | Impact | Mitigation / evidence required |
|---|---|---:|---:|---|
| R-001 | Jalali conversion errors, especially leap years and year boundaries | Medium | Critical | Select a reviewed implementation; build a reference test corpus; test both directions and boundary cases |
| R-002 | Hijri dates differ from local moon-sighting or official announcements | High | High | Choose and disclose a convention; separate calculation from official observance data; allow corrections if justified |
| R-003 | Holiday/occasion dataset is incomplete, stale, or incorrectly attributed | Medium | High | Use a traceable source; version data; record effective year and update date; distinguish official holidays from occasions |
| R-004 | Reminder delivery is unreliable due to Android permissions, battery restrictions, or OS behavior | Medium | High | Test on real devices and multiple Android versions; handle permission denial and rescheduling explicitly |
| R-005 | Browser/cloud workflow cannot produce reproducible PWA and Android artifacts | Medium | High | Prove PWA build first, then a separate Capacitor/cloud Android build; retain reproducible CI artifacts |
| R-006 | MVP scope expands into a feature-heavy calendar clone | High | High | Keep widgets, sync, AI, and monetization outside initial MVP; require explicit scope changes |
| R-007 | Third-party calendar library is unmaintained, incompatible, or license-restricted | Medium | High | Review maintenance, API compatibility, license, timezone behavior, and test coverage before adoption |
| R-008 | User events are lost during upgrades or app reinstall | Medium | High | Define backup expectations honestly; use database migrations and export/restore planning |
| R-009 | Personal event data is exposed through analytics, logs, or cloud services | Low–Medium | High | Minimize collection; do not log event contents; no mandatory account or sync in MVP |
| R-010 | Monetization costs or store/payment constraints make the business model unworkable | Medium | Medium | Defer monetization; investigate distribution and payment rules before implementing paid features |
| R-011 | Exact reminder delivery requires Android special permissions or is constrained by store policy | Medium | High | Decide whether each reminder needs exact timing; evaluate Android USE_EXACT_ALARM eligibility and store policy before declaring it; provide graceful fallback and test permission-denied states |
| R-012 | Iran-first holiday data or distribution assumptions are incorrect or become stale | Medium | High | Verify authoritative calendar sources and target-store requirements; version holiday data; do not assume one distribution channel covers all users |
| R-013 | PWA background execution or browser notifications fail to deliver reminders reliably | High | High | Do not promise reliable background reminders from a PWA; test packaged Android native notifications on physical devices and document browser limitations |
| R-014 | Browser storage is cleared/evicted or a service-worker update affects local user data | Medium | High | Use versioned IndexedDB migrations, test update/rollback paths, communicate persistence limits, and design user-controlled export/restore |
| R-015 | Capacitor plugins or cloud Android build introduce compatibility or signing blockers | Medium | High | Run a minimal wrapper proof-of-build before feature expansion; pin plugin/toolchain versions and test on physical devices |

## Highest-priority pre-mortem
Assume Ruzhan fails after release. The most plausible causes are:
1. Users discover date or holiday inaccuracies and stop trusting it.
2. Reminders do not fire consistently on their devices.
3. The team spends time on widgets, themes, and AI before the basic calendar is dependable.
4. The cloud workflow produces builds but lacks a repeatable real-device test loop.
5. Browser notifications are mistaken for guaranteed Android reminders.
6. Browser storage or a service-worker update causes loss of personal events.

The first engineering milestone must reduce R-001 and R-005 before UI expansion.
