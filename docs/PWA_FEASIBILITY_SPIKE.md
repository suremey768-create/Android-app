# PWA Feasibility Spike

**Status:** Initial implementation scaffold; not yet executed or validated on a device.

## Purpose

Prove the smallest technical path for Ruzhan's approved web-first delivery direction before selecting a full UI framework or building calendar features.

## Included

- A responsive Persian RTL page.
- A web app manifest and scalable SVG icon.
- A service worker that caches the application shell.
- IndexedDB create/read for a small local note.
- Online/offline status display.
- Persian calendar formatting through the browser's Intl API only as a display smoke test.

This is not the production calendar engine and does not validate Jalali date correctness.

## Deliberately excluded

- React, Tailwind, Vite, and other framework choices.
- Calendar navigation, event recurrence, reminders, and notification permissions.
- Cloud sync, accounts, analytics, or remote APIs.
- Android packaging and release signing.

## Acceptance checklist

### Build and hosting
- [ ] All files load over HTTPS from the intended preview host.
- [ ] Manifest is valid and browser recognizes the app.
- [ ] Service worker installs and activates without cache errors.
- [ ] Browser console has no uncaught errors.

### Android browser
- [ ] Install/add-to-home-screen is offered on the selected supported browser.
- [ ] App launches in standalone display mode where supported.
- [ ] Layout remains usable at narrow mobile widths and Persian text scaling.

### Offline
- [ ] Open the app once while online.
- [ ] Turn on airplane mode and fully close the app/browser tab.
- [ ] Relaunch from the installed icon or browser.
- [ ] App shell opens and shows offline status.
- [ ] A note can be created while offline.

### Persistence
- [ ] A note saved online remains after closing and reopening.
- [ ] A note saved offline remains after closing and reopening.
- [ ] Multiple notes render as text, not injected HTML.
- [ ] Storage errors are surfaced without claiming a successful save.

## Important limitations

- The SVG-only manifest icon is a compatibility probe, not a final installability guarantee. If the target browser requires raster 192px/512px icons, add those assets before acceptance.
- Browser storage can be cleared or evicted. This spike does not prove durable backup.
- Service workers are event-driven and are not a persistent background scheduler.
- No reminder reliability claim can be made from this spike.

## Next gate

Do not lock React/Vite/Tailwind or Capacitor based on this scaffold alone. First deploy/serve it over HTTPS and complete the browser and physical Android checks. Record exact device, Android version, browser version, install path, and outcomes. Then decide whether to add a Vite-based production toolchain and run the separate Capacitor cloud-build proof.
