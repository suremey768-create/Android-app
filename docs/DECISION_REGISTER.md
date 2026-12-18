# Decision Register

**Status:** Provisional  
**Last updated:** 2026-12-18

| ID | Decision | Current position | Status | Revisit when |
|---|---|---|---|---|
| D-001 | Product name | Ruzhan (روژان), working name | Provisional | Trademark/store-name review |
| D-002 | Delivery sequence | Web app/PWA first, Android packaging second | Confirmed by owner (2026-12-18) | Required capability or build gate fails |
| D-003 | Development workflow | Browser-based and cloud-assisted | Confirmed by owner | Build/test limitations require a change |
| D-004 | Primary calendar | Jalali | Confirmed by owner intent | Not expected |
| D-005 | Additional calendars | Gregorian and Hijri | Provisional scope | Hijri method and UX are validated |
| D-006 | Architecture principle | Offline-first | Proposed | Only if a concrete requirement disproves it |
| D-007 | Core date logic | Independent, tested calendar module | Proposed | Implementation spike reveals constraints |
| D-008 | Events storage | Local-first browser persistence; IndexedDB is the leading PWA candidate | Proposed | Persistence/migration spike and data-loss review |
| D-009 | Cloud accounts/sync | Excluded from MVP | Proposed | User research demonstrates a must-have need |
| D-010 | Monetization | Defer until core value is validated | Proposed | User testing and cost analysis |
| D-011 | Widgets | Post-MVP candidate | Proposed | MVP scope review |
| D-012 | Minimum Android version | Not decided | Open | Compatibility research |
| D-013 | Hijri calculation/source | Not decided | Open | Source and policy review |
| D-014 | Holiday data source | Not decided | Open | Official source verification |
| D-015 | Repository | Existing Android-app repository used as initial workspace | Provisional | Rename or move repository after owner confirmation |
| D-016 | Initial market | Iran first; international-ready architecture retained | Confirmed by owner | Revisit after first-release validation or explicit strategy change |
| D-017 | Web stack | TypeScript + React + Vite + Tailwind candidate; IndexedDB, Vitest, Playwright | Proposed pending PWA spike | Build, accessibility, performance, or maintainability evidence changes the trade-off |
| D-018 | Jalali engine | No engine selected; evaluate candidates under ADR-003 | Open | Reference tests, source review, and license review complete |
| D-019 | Reminder scheduling | Browser reminders are not assumed reliable; Android native notification adapter to be evaluated with Capacitor | Proposed | Physical-device tests and distribution policy review |\n| D-020 | Android packaging | Capacitor is the leading wrapper candidate after PWA validation | Proposed pending proof-of-build | Plugin, build, or platform capability tests fail |
| D-021 | Backend requirement | No backend/account required for MVP core | Confirmed product constraint | A validated must-have requirement emerges |
| D-022 | Cost constraint | Free-first development; no paid service assumed | Confirmed owner constraint | Explicit budget approval |

## Change policy
- Confirmed decisions require explicit owner approval to change.
- Provisional decisions may change after evidence or a technical spike.
- Open decisions must not be silently treated as settled.
- Material changes should record the reason, alternatives, consequences, and date in an ADR.
