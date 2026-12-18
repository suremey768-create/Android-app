# Ruzhan — Technical Feasibility Review

**Status:** Preliminary; PWA and Android packaging spikes still required  
**Date:** 2026-12-18  
**Market direction:** Iran first  
**Delivery direction:** Web/PWA first, Android packaging second

## 1. Executive conclusion

The owner approved a web-first delivery sequence: build an installable, offline-capable PWA, validate it on mobile browsers, then package the same product for Android. This supports browser/cloud development and avoids requiring Android Studio on the owner's computer for routine work.

**Leading web stack candidate (not yet locked):** TypeScript + React + Vite, Tailwind CSS, IndexedDB, service worker, Vitest, and Playwright. GitHub Actions is the leading free-first CI candidate. **Capacitor** is the leading Android packaging candidate, pending a minimal proof-of-build and plugin review.

This path is not automatically equivalent to native Android. In particular, service workers are event-driven and can be stopped; browser notification and background scheduling behavior varies. Reliable reminders must be proven in the packaged Android app using native capabilities.

## 2. Proposed logical architecture

Keep product logic independent from presentation and platform APIs:

- `calendar-core`: pure TypeScript civil-date model, Jalali/Gregorian conversion, leap-year rules, month boundaries, weekday calculations, and tests. No UI, browser storage, network, or Android APIs in core arithmetic.
- `calendar-data`: versioned holiday/occasion dataset and source metadata, separate from date arithmetic.
- `events`: event model, validation, recurrence rules if approved, and repository contracts.
- `persistence`: IndexedDB adapter for the PWA; a compatible local adapter for packaged Android only if required by measured limitations.
- `reminders`: platform-neutral reminder model and scheduling interface; browser and native Android implementations remain separate.
- `ui`: responsive Persian RTL interface, formatting, accessibility, navigation, and application state.
- `platform-adapters`: capability detection and explicit adapters for notifications, app lifecycle, and native-only integration.

Do not put date algorithms in UI components or couple the domain model to a particular storage provider.

## 3. PWA capabilities and limits

The PWA baseline should include:
- A valid web app manifest and service worker.
- Offline caching of the application shell and required static resources.
- Local event persistence using IndexedDB as the leading candidate.
- Responsive mobile-first layouts, Persian RTL, Persian digits, and accessible semantics.
- Clear update behavior so a new service-worker version cannot silently corrupt user data.

Important limitations:
- A service worker is not an always-running background process.
- Browser storage can be cleared or evicted; persistence APIs and quotas vary.
- Notification and scheduling behavior varies by browser, OS, permission state, and whether the app is installed.
- The PWA must not claim guaranteed reminders until the relevant behavior has been demonstrated on supported devices.

## 4. Android packaging and reminders

Capacitor is the leading wrapper candidate, not yet a final commitment. The proof-of-build must establish:
- The PWA can be packaged and installed as an Android app in cloud CI.
- The packaged app can access and preserve local data across app restarts and upgrades.
- A maintained native notification plugin supports required Android versions and lifecycle cases.
- Permission denial, reboot, app update, time-zone changes, and battery restrictions are handled.
- The intended distribution channel permits the selected notification permissions and plugins.

Do not assume browser Notification API behavior is equivalent to native scheduled notifications. Exact timing is a separate requirement and may involve Android special permissions and store policy. Prefer inexact scheduling when product requirements permit it; do not promise exact delivery without explicit eligibility and device tests.

## 5. Data and time model

- Store all-day events as civil dates, not UTC timestamps.
- Store timed events as local date-time plus an explicit IANA time-zone identifier and resolved instant where needed.
- Keep Jalali/Gregorian conversion independent from device locale and physical location.
- Re-evaluate future reminders when time zone or relevant calendar settings change.
- Keep holiday/occasion records immutable by dataset version; corrections create a new dataset version.
- Do not infer official Iran holidays from date arithmetic alone.

## 6. Free-first cloud workflow

Proposed workflow:
1. GitHub stores source, documentation, and versioned changes.
2. GitHub Actions runs lint, unit tests, browser tests where practical, and production PWA builds.
3. PWA preview/deployment uses a suitable static hosting free tier only if required; core functionality remains independent of the host.
4. A separate CI job evaluates Capacitor Android builds and uploads debug artifacts.
5. Release signing credentials are introduced only during release preparation and never committed to the repository.

Free tiers, quotas, artifact retention, and regional accessibility must be checked before depending on any provider. No paid backend or hosted database is assumed.

## 7. Required test classes

### Calendar correctness
- Every day around month boundaries in the supported modern range.
- Nowruz transitions and Esfand 29/30 behavior.
- Leap-year classification against a trusted, documented reference corpus.
- Jalali ↔ Gregorian round trips.
- Weekday alignment and month-grid offsets.
- Explicit out-of-range behavior.
- Civil dates must not shift because of timezone conversion.

### PWA and persistence
- Installability and offline startup on supported Android browsers.
- IndexedDB create/read/update/delete, migration, quota/error handling, and export/restore.
- Service-worker update while local user data exists.
- App restart, browser process termination, and storage persistence behavior.

### Android packaging and reminders
- Install, launch, restart, upgrade, and data preservation.
- Notification permission granted/denied/revoked.
- Reboot and reminder rescheduling.
- Time-zone changes and daylight-saving transitions where applicable.
- Native plugin compatibility across the supported Android API range.
- Physical-device behavior under battery optimization.

## 8. Decisions still open

1. Final web framework/toolchain and exact dependency versions.
2. Final Jalali engine and supported date range.
3. IndexedDB schema, migration strategy, and export/restore format.
4. Whether Capacitor meets packaging, plugin, and distribution requirements.
5. Minimum supported Android and browser versions.
6. Exact versus inexact reminder behavior.
7. Official source and update policy for Iran holidays and occasions.
8. Hijri calculation convention and correction policy.
9. First distribution channel and its signing/policy requirements.

## 9. Next technical spike

Build a minimal PWA that displays a static calendar shell, can be installed on an Android browser, and still opens offline after first load. Add one IndexedDB persistence test and automated CI. In a separate isolated proof, package that same shell with Capacitor and produce a debug Android artifact in cloud CI. Do not begin the full calendar UI until the PWA baseline and Android packaging path are understood.

In parallel, build a standalone date-engine test harness against an independent Iran-relevant reference corpus. Do not select a production calendar engine based only on sample dates or upstream claims.
