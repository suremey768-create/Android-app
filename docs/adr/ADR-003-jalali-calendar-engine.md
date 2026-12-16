# ADR-003: Jalali Calendar Engine Evaluation

- **Status:** Evaluation in progress — no implementation selected
- **Date:** 2026-12-16

## Context

Ruzhan targets Iran first. The Jalali calendar is therefore a trust-critical feature. A one-day error around Nowruz, leap years, or month boundaries is a release-blocking defect.

The engine must be local, deterministic, testable, isolated from UI and holiday data, and compatible with a browser/cloud development workflow.

## Candidate approaches

### A. Android platform ICU (android.icu)
- Available on Android API 24+.
- No separate calendar dependency is required.
- ICU implementation and data version depend on the Android OS version, potentially producing different results across devices.
- Unicode ICU documentation explains the astronomical basis, locale/meridian ambiguity, and the modern 33-year rule's limitations over very long ranges.
- Candidate for comparison/reference use; not yet approved as the sole production engine.

### B. Bundled ICU4J
- A pinned version can reduce OS-version-dependent behavior.
- Adds a dependency; Android compatibility, package size, and maintenance must be checked.
- Candidate for deterministic behavior if dependency cost is acceptable.

### C. Pure Kotlin implementation under MIT
- A publicly documented dependency-free Kotlin implementation claims day-by-day verification for 1178–3000 AP and cross-checking against ICU4J.
- Its low dependency footprint is attractive.
- These are upstream claims, not Ruzhan verification. Inspect source, history, tests, license, and reproduce results against an independent reference corpus before adoption.

### D. Existing persian-calendar/calendar Kotlin library
- Public evaluation material reports broad historical and modern coverage.
- Its reported GPL-2.0-or-later license may impose obligations incompatible with a closed-source commercial app.
- Do not adopt unless the project accepts the obligations after legal review.

## Current technical position

Do not implement an unverified 2820-year cycle algorithm. Do not select a library based only on popularity or a few sample dates.

The leading candidate for a spike is the pure Kotlin MIT implementation, with Android ICU and pinned ICU4J used as comparison implementations where practical. This is a test plan, not an approved production dependency.

## Required verification

1. Inspect upstream source, commit history, release/version, tests, and exact license text.
2. Build an independent reference corpus for modern Iranian Jalali dates, including month boundaries, Nowruz transitions, leap years, and known dates from authoritative Iranian calendar data.
3. Compare forward and reverse conversion for every date in the supported test window, not only sample dates.
4. Compare outputs across Android ICU versions/devices if platform ICU remains a candidate.
5. Define the supported date range and behavior outside it.
6. Ensure timezone shifts cannot change the civil date during conversion. Date arithmetic must operate on civil dates, not local-midnight timestamps.
7. Record mismatches and resolve the intended Iranian calendar convention before approval.

## Decision gate

No production calendar engine is approved by this ADR. Update this ADR to Accepted only after the spike, source/license review, and reference tests are complete.