# ADR-001: Web-First Delivery and Android Packaging

- **Status:** Accepted product direction; implementation stack and packaging details remain provisional
- **Date:** 2026-12-18

## Context

Ruzhan is an Android-targeted calendar product, but the owner approved building it first as a browser-based web app and then delivering it as an Android app. The workflow must be browser/cloud-based and free-first; no local Android Studio installation or paid infrastructure is assumed.

The product must remain useful offline, protect personal event data by default, and provide dependable reminders. A PWA can cover much of the calendar experience, but browser background execution and notification behavior are not equivalent to native Android guarantees.

## Decision

Adopt **web app first, Android packaging second** as the product delivery sequence.

1. Build a responsive, installable PWA with a shared, platform-independent calendar/domain core.
2. Make the core calendar, holiday data, and personal events work offline.
3. Validate the PWA on real mobile browsers before adding Android packaging.
4. Evaluate **Capacitor** as the leading Android wrapper after the PWA baseline is stable.
5. Keep platform-specific capabilities behind adapters. Use native Android plugins for capabilities that cannot meet product requirements reliably in the browser, especially reminders.
6. Do not require a backend, account, cloud sync, or AI for core operation.

## Candidate implementation stack (not yet locked)

- TypeScript + React + Vite for the web application.
- Tailwind CSS for styling, subject to accessibility and RTL review.
- IndexedDB for local structured data; browser storage access and quota behavior must be tested.
- Service worker and web app manifest for PWA installation and offline asset/data access.
- Vitest for unit tests and Playwright for browser-level tests.
- GitHub for source control and GitHub Actions for automated checks/builds.
- Static hosting on a suitable free tier only if hosting is needed; local/offline core behavior must not depend on that host.
- Capacitor for Android packaging, pending a proof-of-build and plugin compatibility review.

These are leading candidates, not final technology decisions. Avoid introducing a hosted database or paid service without a demonstrated requirement and owner approval.

## Required feasibility gates

### PWA gate
- Installable on supported Android browsers.
- Calendar navigation and saved events work in airplane mode after first load.
- Service worker update behavior does not corrupt local data.
- RTL, Persian digits, font scaling, accessibility, and responsive layouts are tested.
- IndexedDB persistence, schema migrations, export/restore expectations, and browser storage eviction risks are documented.

### Android packaging gate
- Reproducible cloud build produces an installable Android artifact.
- PWA assets and local data remain functional when packaged.
- Native notification plugin behavior is verified on physical Android devices.
- Permission denial, reboot, app update, time-zone changes, and battery restrictions are tested.
- The chosen distribution channel's signing and policy requirements are understood.

## Consequences

- Web and Android share most product logic and UI, reducing duplicate implementation.
- The team can begin without a local Android toolchain.
- Browser APIs cannot be assumed to provide reliable background reminders; Android-specific work remains necessary.
- A PWA is not automatically equivalent to a native app in installation, background execution, or system integration.
- If the PWA/Capacitor path fails a required capability or build gate, revisit the wrapper or native implementation based on measured evidence.
