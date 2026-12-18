# Ruzhan (روژان)

Ruzhan is a Persian-first calendar product. Development starts as an offline-capable, installable web app (PWA); Android packaging follows after the web experience and shared calendar core are validated.

> **Project status:** Phase 0 — provisional foundation. The owner has approved the web-first/PWA-then-Android product direction. Detailed framework, storage, packaging, and reminder choices remain subject to feasibility spikes.

## Product direction
- Persian-first, right-to-left user experience with Persian digits.
- Jalali as the primary calendar, with Gregorian and a documented Hijri method.
- Offline-first core: date navigation, saved events, and core calendar data do not depend on an account, server, or network connection.
- Installable PWA first; Android package as a subsequent delivery target.
- Accurate, testable date calculations and clearly sourced, versioned holiday data.
- Free-first development using tools and hosting tiers that can be used at no cost; no paid infrastructure is assumed.

## Architecture direction
- Shared, platform-independent calendar/domain logic.
- Web UI delivered as a responsive PWA with a service worker and local browser storage.
- Android packaging evaluated after the PWA baseline, with Capacitor as the leading candidate—not yet selected.
- Native Android capabilities, especially reliable reminders, must be implemented and tested through a platform adapter where browser capabilities are insufficient.
- No mandatory backend, account, sync, or AI dependency in the MVP.

## Phase 0 documents
- [Product Charter](docs/PRODUCT_CHARTER.md)
- [Decision Register](docs/DECISION_REGISTER.md)
- [Risk Register](docs/RISK_REGISTER.md)
- [Roadmap](docs/ROADMAP.md)
- [Technical Feasibility Review](docs/TECHNICAL_REVIEW.md)
- [ADR-001: Web-first delivery and Android packaging](docs/adr/ADR-001-android-technology.md)
- [ADR-002: Offline-first data architecture](docs/adr/ADR-002-offline-first.md)
- [ADR-003: Jalali calendar engine evaluation](docs/adr/ADR-003-jalali-calendar-engine.md)

## Development approach
Source control and project coordination use GitHub. Routine development, checks, and builds should work through browser/cloud tools without requiring Android Studio on the owner's computer. The initial web app should be testable as a PWA; Android build and device validation follow as a separate gate. Real-device testing remains mandatory for notifications, installation, lifecycle behavior, and release readiness.

## Non-goals for the first MVP
- Mandatory account or cloud sign-in.
- Server-dependent calendar calculations or event storage.
- AI features in the core calendar.
- Social feeds or shared public calendars.
- Complex subscription infrastructure before core product validation.

## Current status
A minimal PWA feasibility scaffold is now present on `feat/ruzhan-pwa-feasibility-spike`. It includes a Persian RTL shell, service-worker caching, a manifest, and an IndexedDB note test path. It has not yet been deployed or validated on a physical Android device; see [PWA Feasibility Spike](docs/PWA_FEASIBILITY_SPIKE.md).
