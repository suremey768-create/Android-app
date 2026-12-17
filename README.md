# Ruzhan (روژان)

Ruzhan is an Android-first, Persian/Jalali calendar application for the Iranian market.

> **Current status (2026-12-17):** Calendar foundation and the first calendar experience are implemented on the experiment branch. UI-05 date details have passed CI and owner-confirmed physical-device verification. Product scope and several platform/data decisions remain open.

## Product direction
- Persian-first, right-to-left experience with Persian numerals.
- Jalali is the primary calendar, independent of the device calendar preference.
- Calendar calculations work locally and do not depend on AI or network access.
- Date correctness takes priority over decorative features.
- Holiday data, Hijri dates, reminders, accounts, and cloud sync are not represented as implemented features.

## Current implementation
- Native Android app using Kotlin and Jetpack Compose.
- Jalali calendar engine selected under [ADR-003](docs/adr/ADR-003-jalali-calendar-engine.md), with an explicitly verified range of 1178–3000 AP.
- Jalali month grid, month navigation, day selection, return-to-today behavior, and Persian date descriptions.
- Gregorian equivalent for the selected date, calculated through the shared JDN conversion core.
- Light / Dark / System appearance preference persisted locally.
- Stable signing identity configured for repeatable debug APK installation and update testing. This is not a Play Store release.
- Current app version: 0.1.2 (versionCode 3).
- CI runs JVM tests, Android lint, stable-signed debug APK build, signature verification, and artifact upload. The font-scale cap introduced in the latest attempt had a compile error (`Density.copy()`); the failed Run #43 was not rerun. The current branch fix uses the supported `Density` constructor and is awaiting fresh CI validation.

Most recent successful CI before the font-scale change: [Run #42](https://github.com/suremey768-create/Android-app/actions/runs/49937762060), commit `dc02c4a3ce42a5afaa941cacbb6d6ece61acec9c`. The subsequent [Run #43](https://github.com/suremey768-create/Android-app/actions/runs/49947822335) failed at compilation because `Density.copy()` is unavailable; it was not rerun. A corrected implementation is now included on the experiment branch and will be validated by the next push.

Owner-confirmed physical checks:
- System / Light / Dark appearance and persistence after app restart.
- Stable-signed update from 0.1.1 to 0.1.2 without uninstalling; app data and appearance preference persisted.
- UI-05 selected-date details, Gregorian equivalent, Persian digits / RTL, date updates, small-screen access, and light/dark rendering.
- Basic TalkBack operation (owner-confirmed).

## Current UI verification
- Weekday names remain complete and use explicit two-line labels in narrow columns.
- Calendar content alone caps system font scaling at 1.3x; other screens are not globally capped.
- The updated weekday layout and large-font behavior still need physical-device verification.

## Important open decisions
- Minimum Android version (minSdk 24 remains a provisional build assumption; D-012 is open).
- Authoritative Iranian holiday data source (D-014).
- Hijri convention and source (D-013).
- Reminder scheduling and distribution policy (D-019).

## Project documents
- [Product Charter](docs/PRODUCT_CHARTER.md)
- [Decision Register](docs/DECISION_REGISTER.md)
- [Risk Register](docs/RISK_REGISTER.md)
- [Roadmap](docs/ROADMAP.md)
- [UI Design Specification](docs/UI_DESIGN_SPEC.md)
- [Installation and Updates](docs/INSTALLATION_AND_UPDATES.md)
- [Project Handoff](docs/PROJECT_HANDOFF.md)
- [ADR-003: Jalali calendar engine](docs/adr/ADR-003-jalali-calendar-engine.md)

## Development and safety
GitHub is the canonical source of project state. Development and CI use the experiment branch. Keep `main` unchanged; keep any pull request Draft until separately reviewed and explicitly authorized. CI builds are quality gates and test artifacts, not releases. Never commit signing keys, passwords, API keys, or other credentials.
