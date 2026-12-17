# Risk Register

**Status:** Initial / provisional  
**Last updated:** 2026-12-17

| ID | Risk | Likelihood | Impact | Mitigation / evidence required |
|---|---|---:|---:|---|
| R-001 | Jalali conversion errors, especially leap years and year boundaries | Low–Medium | Critical | Engine selected under ADR-003; retain ICU4J and authoritative-table regression tests; reject out-of-range dates; require new evidence before widening range |
| R-002 | Hijri dates differ from local moon-sighting or official announcements | High | High | Choose and disclose a convention; separate calculation from official observance data; allow corrections if justified |
| R-003 | Holiday/occasion dataset is incomplete, stale, or incorrectly attributed | Medium | High | Use a traceable source; version data; record effective year and update date; distinguish official holidays from occasions |
| R-004 | Reminder delivery is unreliable due to Android permissions, battery restrictions, or OS behavior | Medium | High | Test on real devices and multiple Android versions; handle permission denial and rescheduling explicitly |
| R-005 | Browser/cloud development workflow cannot produce or test Android artifacts reliably | Low–Medium | High | Cloud build and artifact path demonstrated; continue real-device validation and monitor account quota/retention |
| R-006 | MVP scope expands into a feature-heavy calendar clone | High | High | Keep widgets, sync, AI, and monetization outside initial MVP; require explicit scope changes |
| R-007 | Third-party calendar library is unmaintained, incompatible, or license-restricted | Low–Medium | High | MIT notice retained and license reviewed for selected source; monitor upstream and re-review before major updates |
| R-008 | User events are lost during upgrades, reinstall, migration, or device transfer | Medium | High | Export Room schema; explicit non-destructive migrations; migration tests for every supported path; validate Android backup/transfer rules; disclose platform limitations; future manual export/restore remains a separate feature |
| R-009 | Personal event data is exposed through analytics, logs, backups, or cloud services | Low–Medium | High | Keep event data local; no event payloads in analytics/logs/server calls; inspect backup inclusion rules; show Persian disclosure if Android system backup/device transfer includes the database |
| R-010 | Monetization costs or store/payment constraints make the business model unworkable | Medium | Medium | Defer monetization; investigate distribution and payment rules before implementing paid features |
| R-011 | Exact reminder delivery requires Android special permissions or is constrained by store policy | Medium | High | Decide whether each reminder needs exact timing; evaluate Android USE_EXACT_ALARM eligibility and store policy before declaring it; provide graceful fallback and test permission-denied states |
| R-012 | Iran-first holiday data or distribution assumptions are incorrect or become stale | Medium | High | Verify authoritative calendar sources and target-store requirements; version holiday data; do not assume one distribution channel covers all users |

## Highest-priority pre-mortem

Assume Ruzhan fails after release. The most plausible causes are:
1. Users discover date or holiday inaccuracies and stop trusting it.
2. Reminders do not fire consistently on their devices.
3. The team spends time on widgets, themes, and AI before the basic calendar is dependable.
4. Event data is lost during an upgrade or exposed through diagnostics/backup behavior that users did not understand.
5. The cloud workflow produces builds but lacks a repeatable real-device test loop.

The calendar engine is accepted with constraints for 1178–3000 AP. Room/KSP build compatibility is demonstrated, but production persistence and backup risks remain open until the required evidence is collected.
