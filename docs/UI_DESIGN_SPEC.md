# Ruzhan UI Design Specification

**Status:** Owner-approved design direction; implementation staged.
**Version:** 1.2
**Date:** 2026-12-17

## 1. Approved direction

- Visual character: luxurious, calm, refined, and restrained.
- Themes: light and dark, with system appearance as the initial default.
- Calendar density: balanced; prioritize legibility over fitting extra information.
- Language and layout: Persian-first, right-to-left, Persian numerals in the Jalali calendar.
- Platform: native Android UI using the existing Kotlin + Jetpack Compose + Material 3 stack.

"Luxurious" means careful typography, spacing, material contrast, and restrained warm accents. It does not mean heavy gradients, ornamental borders, excessive shadows, or decorative clutter.

## 2. Product principles

1. Calendar correctness takes priority over visual effects.
2. The app's primary calendar remains Jalali regardless of the device's calendar preference.
3. The current civil date is obtained from the device's local time zone; the calendar grid uses the selected Jalali engine and its documented supported range.
4. UI must not invent holidays, events, Hijri dates, or other unverified data.
5. The first calendar screen must remain useful without an account or network.
6. Do not add placeholder destinations or dead controls for features that are not implemented.

## 3. Design tokens

The following are initial design tokens, not a claim of measured accessibility compliance. Verify contrast in implementation and adjust if necessary.

### Light theme

| Token | Value | Use |
|---|---|---|
| Background | #F7F4EE | Main warm ivory canvas |
| Surface | #FFFEFA | Calendar and content surfaces |
| Surface variant | #EEE8DE | Quiet secondary surfaces |
| Primary | #76533D | Main actions and selected date |
| On primary | #FFFFFF | Text/icons on primary |
| Secondary | #687565 | Muted sage accent |
| On background | #29251F | Primary text |
| On surface variant | #6E665C | Secondary text |
| Outline | #DED5C9 | Subtle dividers and borders |

### Dark theme

| Token | Value | Use |
|---|---|---|
| Background | #171614 | Main deep charcoal canvas |
| Surface | #211F1C | Calendar and content surfaces |
| Surface variant | #302C27 | Quiet secondary surfaces |
| Primary | #D6B28A | Warm accent and selected date |
| On primary | #241B14 | Text/icons on primary |
| Secondary | #A9B49F | Muted sage accent |
| On background | #F2EDE5 | Primary text |
| On surface variant | #C2B9AE | Secondary text |
| Outline | #494138 | Subtle dividers and borders |

Avoid using primary color for large areas. Reserve it for hierarchy, selection, and meaningful actions. Do not rely on color alone to communicate selected/today states.

## 4. Typography

- Use the Android system Persian-capable sans-serif fallback initially; do not add a font download or bundled font until glyph coverage, license, APK size, and device rendering are verified.
- Month title: 20–24sp, medium/semibold.
- Today's date / selected date: 14–16sp.
- Weekday labels: 11sp, medium; compound names may use two lines with a 14sp line height.
- Day numbers: 16–18sp, medium for selected/today.
- Supporting labels: 12–14sp.
- Use Persian digits for Jalali day numbers and Jalali year. Avoid forcing Persian digits into identifiers or technical values.

## 5. Main calendar screen

Reading order in RTL:

1. Compact app identity/header ("روژان") with a quiet, consistent visual anchor.
2. Month navigation row: previous month, centered Persian month/year, next month.
3. Today's full Jalali date, clearly secondary to the month title.
4. Seven weekday labels in Jalali order: Saturday through Friday.
5. A stable six-row, seven-column month grid (42 cells), aligned with the engine's 0=Saturday … 6=Friday convention.
6. A restrained bottom support area only when it contains a real action or useful information; do not add decorative filler.

The grid should use balanced spacing and touch targets. Each day cell should be large enough for reliable touch interaction on common phone widths. The layout must avoid horizontal scrolling. It should remain non-scrollable when content fits, but allow vertical scrolling when large system font scaling or a short viewport would otherwise hide content.

Weekday labels retain their full Persian names in seven equal-width columns. Compound names break at explicit word boundaries into at most two lines; the weekday header is 40dp high. On the calendar screen only, system font scaling is capped at 1.3x to prevent collisions in this compact grid. This is a layout safeguard, not a global app font-size restriction.

### Date states

- Normal day: neutral text on the calendar surface.
- Today: visually distinct using a subtle filled treatment or ring plus a non-color cue.
- Selected day: distinct from today, using an outline or secondary emphasis.
- Today and selected on the same date: combine treatments without reducing text contrast.
- Empty grid cell: no touch target and no visible content.
- Dates outside the engine's verified range: never fabricate or silently extrapolate.

Weekends must not be styled as official holidays. Holiday styling is prohibited until an approved, traceable data source exists.

## 6. Interaction behavior

- Previous/next month controls move exactly one Jalali month and disable at verified engine boundaries.
- Tapping a valid day selects it; selection is not the same state as today.
- A clear "امروز" action returns to the month containing today's local civil date and selects today.
- Changing the month must not change the device date or time zone.
- Day selection must not imply that events or reminders exist.
- Controls need accessible labels and meaningful focus/semantics; touch targets should aim for at least 48dp.
- Expose today and selected as separate screen-reader states; mark the date-details title as a heading.
- Allow vertical scrolling when content exceeds the available viewport. The calendar screen caps local font scaling at 1.3x; this cap does not apply globally to other app surfaces.
- Preserve RTL visual and accessibility reading order; verify actual TalkBack traversal on a device.

## 7. Theme behavior

- Both light and dark palettes are required.
- Initial default follows Android system appearance.
- Theme colors must come from explicit Ruzhan color schemes, not dynamic wallpaper colors, to preserve the product identity.
- A future in-app appearance preference may offer System / Light / Dark. Do not add a non-persistent toggle that appears to be a saved setting.
- Theme preference persistence belongs in the settings implementation stage, not as an untracked temporary state.

## 8. Screen and feature boundaries

### In current UI scope
- Main Jalali month view.
- Previous/next month navigation.
- Today indicator and return-to-today behavior.
- Day selection state.
- Light and dark rendering.
- Persian RTL and numerals.

### Planned event interaction (not implemented)
- Selecting a date will show that date's events in the details area below the calendar.
- Multiple events per date are supported; all-day entries appear first, followed by timed entries in chronological order.
- Tapping an event opens details/edit; deletion requires confirmation.
- The empty state must not contain fabricated sample events.
- This UI direction does not authorize reminders, recurrence, multi-day events, or cloud sync.

### Explicitly deferred
- Holiday and occasion datasets.
- Hijri calendar and its convention.
- Event creation, editing, storage, and reminders until the event implementation phase is approved and built.
- Widgets, accounts, cloud sync, and AI.
- Release signing and distribution work.

## 9. Compose implementation boundaries

- Keep calendar arithmetic in the existing calendar core; UI must not duplicate date conversion logic.
- Put reusable theme definitions under a dedicated UI theme package.
- Keep calendar screen and small visual components separated from MainActivity.
- Keep theme selection and screen state explicit and testable.
- Avoid adding dependencies for icons, fonts, navigation, persistence, or animation unless a concrete requirement justifies them.
- Prefer Material 3 components already present in the project.

## 10. Staged delivery and acceptance

### UI-00 — Design specification
- [x] Record approved visual direction, tokens, screen structure, behavior, and scope.
- [x] Record deferred features and implementation boundaries.

### UI-01 — Theme foundation
- [x] Add explicit light and dark Material 3 color schemes.
- [x] Apply shared typography and the theme wrapper.
- [x] Verify palette text contrast analytically and retain system appearance selection in code.

### UI-02 — Calendar screen composition
- [x] Refactor the screen into maintainable composables.
- [x] Implement the approved hierarchy, balanced spacing, and normal/today date treatments.
- [x] Correct and test the Farvardin 1404 weekday expectation against the engine's weekday convention and Gregorian reference date.

### UI-03 — Calendar interactions
- [x] Add day selection as state separate from today.
- [x] Add a return-to-today action that restores both today's month and selected date.
- [x] Verify month navigation at year and verified-range boundaries.
- [x] Add Persian accessible date descriptions, selected semantics, and 48dp day-cell touch targets.
- [x] Owner-confirmed TalkBack basic operation; no additional TalkBack changes are included in this slice.
- [x] Day semantics now announce today and selected independently; date-details title is a heading.
- [x] Main screen allows vertical scrolling when content exceeds the viewport.

### UI-04 — Appearance preference
- [x] Add System / Light / Dark selection in a real settings surface.
- [x] Persist the preference locally using app-private SharedPreferences.
- [x] Apply explicit light/dark schemes immediately when the preference changes.
- [x] Verify persistence after closing and reopening the app, and inspect all three modes on a physical device (owner-confirmed).

**UI-04 implementation notes**
- The appearance dialog is reachable from the main calendar header and offers System / Light / Dark.
- The selected mode is stored in app-private SharedPreferences; no new dependency or network permission is introduced.
- System mode continues to follow Android system appearance. Light and Dark explicitly override it.
- Owner-confirmed physical-device verification: all three modes render correctly, and the selected preference survives closing and reopening the app.
- UI-04 is accepted.

### UI-05 — Selected-date details
- [x] Add a date-details section for the selected date (or today when no other date is selected).
- [x] Show the weekday in Persian.
- [x] Show the equivalent Gregorian date using Persian month names and Persian numerals.
- [x] Reuse the shared Jalali/Gregorian conversion core; do not duplicate conversion arithmetic in UI.
- [x] Add tests for Nowruz 1404, the final day of leap year 1403, representative JDN preservation, and invalid input.
- [x] CI passed for commit `e99f11e9a2b986ac007f49bfa167c9eb20cbca00`: JVM tests, Android lint, stable-signed APK build, signature verification, and artifact upload.
- [x] Owner-confirmed physical-device verification: Gregorian equivalent, Persian digits and RTL, detail updates after date/month changes, small-screen access, and light/dark rendering.
- [x] UI-05 accepted.

**UI-05 scope note:** Hijri date and official holidays are intentionally omitted until a reliable convention and traceable data source are approved. This acceptance does not imply those features exist.

### UI-06 — Weekday header and large-font layout
- [x] Keep full weekday names, using explicit two-line labels where needed.
- [x] Cap calendar-only font scaling at 1.3x; other app surfaces are not globally capped.
- [x] Preserve semantic descriptions with the original full weekday names.
- [x] Owner-confirmed physical-device check at normal font size: all weekday names visible without overlap.
- [x] Owner-confirmed physical-device check at maximum system font size: no clipping or overlap.
- [x] Owner-confirmed narrow portrait check: no unintended horizontal scrolling.
- [x] Basic TalkBack operation was already owner-confirmed; this slice did not reopen that test.

**UI-06 evidence note:** CI Run #44 passed JVM tests, Android lint, stable-signed debug APK build, signature verification, and artifact upload. No instrumented Compose test or emulator CI was added; the visual acceptance above is based on the owner's physical-device observations.

### Acceptance gate
- JVM tests pass.
- Android lint passes.
- Debug APK assembles.
- Both themes are inspected on a physical device, including small-screen layout and Persian glyph rendering.
- No deferred feature is represented as functional.
- Main remains unchanged; work stays on an experiment branch and any PR remains Draft until separately authorized.
