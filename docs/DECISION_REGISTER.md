# Decision Register

**Status:** Provisional  
**Last updated:** 2026-12-17

| ID | Decision | Current position | Status | Revisit when |
|---|---|---|---|---|
| D-001 | Product name | Ruzhan (روژان), working name | Provisional | Trademark/store-name review |
| D-002 | Platform | Android first | Confirmed by owner | A validated cross-platform demand appears |
| D-003 | Development workflow | Browser-based and cloud-assisted | Confirmed by owner | Build/test limitations require a change |
| D-004 | Primary calendar | Jalali | Confirmed by owner intent | Not expected |
| D-005 | Additional calendars | Gregorian and Hijri | Provisional scope | Hijri method and UX are validated |
| D-006 | Architecture principle | Offline-first | Proposed | Only if a concrete requirement disproves it |
| D-007 | Core date logic | Independent, tested calendar module | Proposed | Integration reveals constraints |
| D-008 | Events storage | Local-first database | Proposed | Data model and migration review |
| D-009 | Cloud accounts/sync | Excluded from MVP | Proposed | User research demonstrates a must-have need |
| D-010 | Monetization | Defer until core value is validated | Proposed | User testing and cost analysis |
| D-011 | Widgets | Post-MVP candidate | Proposed | MVP scope review |
| D-012 | Minimum Android version | Not decided | Open | Compatibility research |
| D-013 | Hijri calculation/source | Not decided | Open | Source and policy review |
| D-014 | Holiday data source | Not decided | Open | Official source verification |
| D-015 | Repository | Existing Android-app repository used as initial workspace | Provisional | Rename or move repository after owner confirmation |
| D-016 | Initial market | Iran first; international-ready architecture retained | Confirmed by owner | Revisit after first-release validation or explicit strategy change |
| D-017 | Android stack | Kotlin + Jetpack Compose, Gradle, AndroidX/Room candidate | Proposed pending product integration | Build or compatibility evidence changes the trade-off |
| D-018 | Jalali engine | Pure Kotlin MIT-derived implementation selected under ADR-003; supported range 1178–3000 AP | Accepted with constraints | New independent reference evidence, license change, or a range change |
| D-019 | Reminder scheduling | Permission-aware; exact alarms only if justified and policy-eligible | Proposed | Distribution channel and reminder requirements confirmed |

## D-018 evidence note

The CI run for commit `c37a5d540e942089c02782e325c54eb546d10f74` passed all 15 JVM tests, including the ICU4J 79.1 day-by-day comparison across the supported range and the 293-year University of Tehran reference table. The bundled daily dataset is from the same upstream project as the implementation and is not counted as independent evidence. See ADR-003 for scope and limitations.

## Change policy

- Confirmed decisions require explicit owner approval to change.
- Provisional decisions may change after evidence or a technical spike.
- Open decisions must not be silently treated as settled.
- Material changes should record the reason, alternatives, consequences, and date in an ADR.
