# Ruzhan (روژان)

Ruzhan is an Android-first, Persian/Jalali calendar application for the Iranian market.

> **Current status (2026-12-17):** Calendar foundation and the first calendar experience are implemented on experiment branches. UI-06 weekday-header/font-scaling behavior has passed owner-confirmed physical-device checks. Product scope and several platform/data decisions remain open.

## Product direction
- Persian-first, right-to-left experience with Persian numerals.
- Jalali is the primary calendar, independent of the device calendar preference.
- Calendar calculations work locally and do not depend on AI or network access.
- Date correctness takes priority over decorative features.
- Holiday data, Hijri dates, reminders, accounts, and cloud sync are not represented as implemented features.

## Current implementation
- Native Android app using Kotlin and Jetpack Compose.
- Jalali calendar engine selected under [ADR-003](docs/adr/ADR-003-jalali-calendar-engine.md), with verified range 1178–3000 AP.
- Jalali month grid, month navigation, day selection, return-to-today behavior, and Persian date descriptions.
- Gregorian equivalent for the selected date, calculated through the shared JDN conversion core.
- Light / Dark / System appearance preference persisted locally.
- Stable signing identity configured for repeatable debug APK installation and update testing. This is not a Play Store release.
- Current app version: 0.1.2 (versionCode 3).

## CI and device verification
- [CI Run #44](https://github.com/suremey768-create/Android-app/actions/runs/49992428653) succeeded: JVM unit tests, Android lint, stable-signed debug APK build, signature verification, and artifact upload.
- Earlier Run #43 failed due to an unsupported `Density.copy()` call and was intentionally not rerun. The corrected implementation was validated by Run #44.
- The owner confirmed on a physical device: weekday names do not overlap at normal font size; maximum system font size causes no clipping/overlap; and narrow portrait layout has no unintended horizontal scrolling.
- Owner-confirmed checks also cover System/Light/Dark appearance persistence, in-place debug update, UI-05 date details, Persian RTL/digits, small-screen access, and basic TalkBack operation.

## Current UI verification
- Weekday names remain complete and use explicit two-line labels where needed.
- Calendar content alone caps system font scaling at 1.3x; other screens are not globally capped.
- UI-06 physical verification is accepted based on the owner-confirmed checks above.

## Room/KSP compatibility experiment
The isolated [Room/KSP spike](docs/experiments/ROOM_KSP_SPIKE.md) passed CI run [#1](https://github.com/suremey768-create/Android-app/actions/runs/50000659134). It proves Room 2.8.5/KSP 2.3.15 code-generation and compile-time compatibility in the tested toolchain only. It does not prove production event persistence, migrations, backup/restore, or physical-device behavior.

## Important open decisions
- Minimum Android version (minSdk 24 remains a provisional build assumption; D-012 is open).
- Authoritative Iranian holiday data source (D-014).
- Hijri convention and source (D-013).
- Reminder scheduling and distribution policy (D-019).
- Production event schema, migrations, and backup implementation (ADR-004 remains proposed).

## Project documents
- [Product Charter](docs/PRODUCT_CHARTER.md)
- [Decision Register](docs/DECISION_REGISTER.md)
- [Risk Register](docs/RISK_REGISTER.md)
- [Roadmap](docs/ROADMAP.md)
- [UI Design Specification](docs/UI_DESIGN_SPEC.md)
- [Installation and Updates](docs/INSTALLATION_AND_UPDATES.md)
- [Project Handoff](docs/PROJECT_HANDOFF.md)
- [ADR-003: Jalali calendar engine](docs/adr/ADR-003-jalali-calendar-engine.md)
- [ADR-004: Local event storage](docs/adr/ADR-004-local-event-storage.md)
- [Event data model](docs/events/EVENT_DATA_MODEL.md)
- [Event data lifecycle](docs/events/DATA_LIFECYCLE.md)
- [Event acceptance tests](docs/events/ACCEPTANCE_TEST_PLAN.md)

## Development and safety
GitHub is the canonical source of project state. Development and CI use experiment branches. Keep `main` unchanged; keep any pull request Draft until separately reviewed and explicitly authorized. CI builds are quality gates and test artifacts, not releases. Never commit signing keys, passwords, API keys, or other credentials.
