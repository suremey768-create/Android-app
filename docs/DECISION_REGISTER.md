# Decision Register

**Status:** Provisional  
**Last updated:** 2026-12-18

| ID | Decision | Current position | Status | Revisit when |
|---|---|---|---|---|
| D-001 | Product name | Ruzhan (روژان), working name | Provisional | Trademark/store-name review |
| D-002 | Platform | Android first | Confirmed by owner | Validated cross-platform demand appears |
| D-003 | Development workflow | Browser-based and cloud-assisted | Confirmed by owner | Build/test limitations require a change |
| D-004 | Primary calendar | Jalali | Confirmed by owner intent | Not expected |
| D-005 | Additional calendars | Gregorian and Hijri | Provisional scope | Hijri method and UX are validated |
| D-006 | Architecture principle | Offline-first | Proposed | Concrete requirement disproves it |
| D-007 | Core date logic | Independent, tested calendar module | Proposed | Integration reveals constraints |
| D-008 | Events storage | Local-first database; Room is the proposed persistence layer | Proposed | Production schema, migration, and privacy review |
| D-009 | Cloud accounts/sync | Excluded from current event CRUD slice | Proposed | User research demonstrates a must-have need |
| D-010 | Monetization | Defer until core value is validated | Proposed | User testing and cost analysis |
| D-011 | Widgets | Post-MVP candidate | Proposed | MVP scope review |
| D-012 | Minimum Android version | Not decided | Open | Compatibility research |
| D-013 | Hijri calculation/source | Not decided | Open | Source and policy review |
| D-014 | Holiday data source | University of Tehran Institute of Geophysics Calendar Center; 1405 PDF selected by owner | Source selected; rights review open | Written reuse permission or documented legal basis for redistribution |
| D-015 | Repository | Existing Android-app repository used as initial workspace | Provisional | Rename/move after owner confirmation |
| D-016 | Initial market | Iran first; international-ready architecture retained | Confirmed by owner | Revisit after first-release validation |
| D-017 | Android stack | Kotlin + Jetpack Compose, Gradle, AndroidX/Room candidate | Proposed pending production integration | Build or compatibility evidence changes trade-off |
| D-018 | Jalali engine | Pure Kotlin MIT-derived implementation selected under ADR-003; range 1178–3000 AP | Accepted with constraints | New independent evidence, license change, or range change |
| D-019 | Reminder scheduling | Permission-aware; exact alarms only if justified and policy-eligible | Proposed | Distribution channel and reminder requirements confirmed |
| D-020 | Room/KSP toolchain experiment | Room 2.8.5 and KSP 2.3.15 generated/compiled successfully in isolated spike | Verified experiment; not production acceptance | Production runtime/migration/device tests are completed |
| D-021 | Persistent Jalali date notification | Optional ongoing low-importance notification, off by default; no exact-alarm permission | Accepted for implementation under ADR-005 | Device testing reveals unacceptable visibility, battery, or OEM limitations |

## D-018 evidence note

CI for commit `c37a5d540e942089c02782e325c54eb546d10f74` passed 15 JVM tests, including ICU4J 79.1 comparison across the supported range and the 293-year University of Tehran reference table. The bundled daily dataset is from the same upstream project as the implementation and is not independent evidence. See ADR-003 for limits.

## D-020 evidence note

The isolated Room/KSP CI run [#1](https://github.com/suremey768-create/Android-app/actions/runs/50000659134) passed dependency resolution, KSP processing, generated implementation compilation, JVM test, and Android lint. It does not validate production schema, CRUD, migrations, backup/restore, or device behavior. See [ROOM_KSP_SPIKE](experiments/ROOM_KSP_SPIKE.md).

## Change policy

- Confirmed decisions require explicit owner approval to change.
- Proposed decisions may change after evidence or a technical spike.
- Open decisions must not be silently treated as settled.
- Material changes should record reason, alternatives, consequences, and date in an ADR.
