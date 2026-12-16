# Ruzhan (روژان)

Ruzhan is an Android calendar project focused first on a dependable Persian (Jalali) calendar, with Gregorian and Hijri date support.

> **Project status:** Phase 0 — provisional foundation. Product and technical decisions are not final until reviewed and approved.

## Product direction
- Persian-first, right-to-left user experience.
- Offline-first core: viewing dates, calendar navigation, saved events, and reminders must not depend on an account or a network connection.
- Accurate, testable date calculations and clearly sourced calendar/holiday data.
- A focused first release rather than an overloaded calendar suite.

## Phase 0 documents
- [Product Charter](docs/PRODUCT_CHARTER.md)
- [Decision Register](docs/DECISION_REGISTER.md)
- [Risk Register](docs/RISK_REGISTER.md)
- [Roadmap](docs/ROADMAP.md)
- [Technical Feasibility Review](docs/TECHNICAL_REVIEW.md)
- [ADR-001: Android technology direction](docs/adr/ADR-001-android-technology.md)
- [ADR-002: Offline-first data architecture](docs/adr/ADR-002-offline-first.md)
- [ADR-003: Jalali calendar engine evaluation](docs/adr/ADR-003-jalali-calendar-engine.md)

## Development approach
The selected workflow is browser-based and cloud-assisted. Source control is GitHub; builds and automated checks should run in cloud CI. A local Android Studio installation is not assumed. Device-level testing will still be required before release.

## Non-goals for the first MVP
- Mandatory account or cloud sign-in.
- AI features in the core calendar.
- Social feeds or shared public calendars.
- Complex subscription infrastructure before core product validation.

## Current status
No application code has been added yet. This repository currently contains the provisional Phase 0 documentation only.
