# ADR-003: Jalali Calendar Engine

- **Status:** Accepted with constraints
- **Decision date:** 2026-12-17
- **Implementation branch:** `experiment/jalali-engine-evaluation`
- **Decision scope:** Jalali civil-date conversion for the supported range 1178–3000 AP

## Context

Ruzhan targets Iran first. A one-day error around Nowruz, leap years, or month boundaries is a release-blocking defect. The calendar core must be deterministic, offline-capable, independent of Android UI and holiday data, and explicit about its supported range.

## Decision

Adopt the pure Kotlin Jalali implementation currently integrated as `JalaliCalendarCandidate`, adapted from Goudarz Jafari's MIT-licensed implementation:

- Upstream implementation: https://goudarzjafari.com/persian-calendar/implementations/kotlin/
- Upstream repository: https://github.com/Goudarz/PersianCalendar
- The imported source retains its MIT copyright and SPDX notice.
- Ruzhan deliberately exposes only 1178–3000 AP, the range covered by the checked astronomical reference dataset. Inputs outside this range are rejected.
- The production calendar core does not depend on ICU4J. ICU4J 79.1 is test-only and is not included in the production APK.

This decision approves the implementation for continued product integration within the stated range. It does not claim correctness for all historical/future years, every regional calendar convention, or holiday/observance data.

## Evidence recorded

The CI run for commit `c37a5d540e942089c02782e325c54eb546d10f74` completed successfully:

- 15 JVM unit tests passed; 0 failures, 0 errors, 0 skipped.
- ICU4J 79.1 comparison passed for every JDN in the supported 1178–3000 range.
- The 293-year University of Tehran leap-year/Nowruz table test passed.
- The bundled daily reference dataset test passed for 665,837 civil days.
- Gregorian conversion, 400-year Gregorian cycle, invalid-input/range, and device time-zone tests passed.
- Android lint and debug APK assembly passed.

### Independence and evidence limits

The ICU4J comparison is a separate implementation-level cross-check. The University of Tehran table is a separate, bounded reference for 1206–1498 AP.

The 665,837-day `years.csv` dataset is bundled from the same upstream project as the candidate implementation. It is useful for exhaustive regression coverage but is **not** an independent third-party oracle. These test results are strong evidence within the tested range, not a mathematical proof.

## Alternatives considered

### Android platform ICU

Not selected as the production source of truth because ICU behavior/data can vary with the Android OS release. It remains a useful device-level comparison if needed.

### Bundled ICU4J

Not selected for production because it increases dependency and package footprint. ICU4J 79.1 remains test-only for reproducible independent comparison.

### Existing calendar libraries with restrictive licenses

Not selected where license obligations may conflict with the intended distribution model. Re-evaluate only after a documented license review.

## Constraints and follow-up

1. Do not silently widen the supported range. A range change requires new authoritative references and boundary tests.
2. Keep ICU4J in `testImplementation`; verify it is absent from the production dependency graph/APK when dependency configuration changes.
3. Keep all-day dates as civil-date values. Do not convert them through local-midnight timestamps.
4. Keep holiday/occasion data separate from date arithmetic. Engine correctness does not certify public-holiday announcements.
5. Before release, run device-level checks on supported Android versions and test the UI's date formatting, month grids, and Nowruz transitions.
6. Preserve the upstream MIT copyright and license notice in derivative source distributions.

## Consequences

- The project can proceed to integrate the Jalali core into the app behind a small, stable API.
- ICU4J does not ship with the app.
- The supported year range is intentionally bounded.
- Holiday data, Hijri calculations, and local observance policy remain separate open decisions.
