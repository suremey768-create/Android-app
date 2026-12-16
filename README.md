# Ruzhan (روژان)

Ruzhan is an Android calendar project focused first on a dependable Persian (Jalali) calendar, with Gregorian and Hijri date support planned.

> **Project status:** Phase 1 feasibility spikes are partly complete. The Jalali engine is selected with constraints under ADR-003. The product charter and several product decisions remain provisional.

## Product direction
- Persian-first, right-to-left user experience.
- Offline-first core: viewing dates, calendar navigation, saved events, and reminders should not depend on an account or network connection.
- Accurate, bounded, testable date calculations and clearly sourced calendar/holiday data.
- A focused first release rather than an overloaded calendar suite.
- UI direction is recorded in [UI Design Specification](docs/UI_DESIGN_SPEC.md): luxurious and restrained, light/dark themes, balanced calendar density.

## Current technical status
- Kotlin/Compose Android project builds in GitHub Actions.
- CI is configured to create a stable-key-signed debug APK for repeat installation testing; this is not a Play Store release.
- The APK identity remains `com.ruzhan.app`; the current build is version 0.1.1 (versionCode 2).
- The Jalali core is selected for 1178–3000 AP under [ADR-003](docs/adr/ADR-003-jalali-calendar-engine.md).
- ICU4J 79.1 is test-only; it is not a production calendar dependency.
- Holiday data, Hijri convention, minimum Android API, and reminder policy remain open.
- Stable signing has been configured; physical-device update installation and data preservation still require verification.

## Project documents
- [Product Charter](docs/PRODUCT_CHARTER.md)
- [Decision Register](docs/DECISION_REGISTER.md)
- [Risk Register](docs/RISK_REGISTER.md)
- [Roadmap](docs/ROADMAP.md)
- [UI Design Specification](docs/UI_DESIGN_SPEC.md)
- [Technical Feasibility Review](docs/TECHNICAL_REVIEW.md)
- [ADR-001: Android technology direction](docs/adr/ADR-001-android-technology.md)
- [ADR-002: Offline-first data architecture](docs/adr/ADR-002-offline-first.md)
- [ADR-003: Jalali calendar engine](docs/adr/ADR-003-jalali-calendar-engine.md)

## Development approach
The development workflow is browser-based and cloud-assisted. Source control is GitHub; builds and automated checks run in cloud CI. A local Android Studio installation is not assumed. Device-level testing remains required before release.

## Non-goals for the first MVP
- Mandatory account or cloud sign-in.
- AI features in the core calendar.
- Social feeds or shared public calendars.
- Complex subscription infrastructure before core product validation.
