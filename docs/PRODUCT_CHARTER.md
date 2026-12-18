# Ruzhan — Product Charter

**Status:** Provisional — requires owner review  
**Version:** 0.1  
**Date:** 2026-12-16

## 1. Product vision
Build a dependable, easy-to-use Persian-first calendar product, delivered first as an installable offline-capable PWA and then packaged for Android. Jalali is primary, with Gregorian and a documented Hijri method available when useful.

Ruzhan should earn daily use through correctness, speed, clarity, and dependable reminders—not through a long feature checklist.

## 2. Target users and launch market
**Launch priority: Iran first.** The first release is designed around the daily needs of users in Iran: Jalali-first navigation, Persian RTL presentation, Persian digits, and a traceable Iranian holidays/occasions dataset.

**Primary:** people in Iran who use the Jalali calendar daily and want dates, holidays, personal events, and reminders in one dependable offline-first app.

**Secondary:** Persian-speaking users outside Iran. The architecture should remain locale- and time-zone-aware so broader support can be added without redesigning the calendar engine.

The market choice is an owner-approved product direction, not evidence of market size or validated demand. User research is still required.

## 3. Iran-first product implications
- Iranian holidays and occasions are a first-release requirement, with source, effective year, version, and update date recorded.
- Persian language, RTL layout, Persian digits, and Iran-relevant defaults are prioritized.
- The Jalali engine must not assume the device is physically in Iran; civil-date calculations and event instants/time zones must be modeled separately.
- Gregorian display and international-ready locale/time-zone handling remain part of the foundation.
- Broader locale, country-specific observances, and alternative calendar conventions are post-launch expansion work.

## 4. User problems
1. Quickly understand today's date and navigate the Jalali calendar.
2. See corresponding Gregorian and, where supported, Hijri dates.
3. Know official holidays and culturally relevant occasions.
4. Save personal events and receive reliable reminders.
5. Keep essential calendar functions available offline.

## 5. Product principles
- **Correctness before decoration:** date calculations and holiday data must be tested and traceable.
- **Offline-first:** core functions work without sign-in, a server, or network access after installation/initial asset availability.
- **Web-first, Android-ready:** share calendar/domain logic across PWA and Android; isolate native capabilities behind platform adapters.
- **Privacy by default:** personal events remain on-device unless the user explicitly opts into a future backup/sync feature.
- **Persian-first, international-ready:** excellent RTL/Persian UX without hard-coding the whole product to Iran.
- **Accessible and lightweight:** readable typography, sensible contrast, responsive layouts, and modest resource use.
- **No AI dependency:** AI may assist development or optional future features, but must not be required for calendar correctness.

## 6. Proposed MVP scope
### Must have
- Jalali month view and clear "today" state.
- Day details with Jalali and Gregorian date equivalents.
- Gregorian-to-Jalali and Jalali-to-Gregorian conversion.
- A documented Hijri date method, with limitations visible to users.
- Iran holiday/occasion dataset with source, version, and update date recorded.
- Create, edit, and delete personal events.
- Local notifications/reminders with permission-aware behavior.
- Installable responsive PWA with a service worker and offline operation for core features.
- Local persistence for personal events, with explicit export/restore and browser storage limitations.
- Android packaging after the PWA baseline, with native reminder integration where required.
- Persian digits and correct RTL layout; support Gregorian/Latin display where appropriate.
- Automated tests for date conversion, month boundaries, leap years, and event persistence.

### Candidate for MVP only if schedule and testing remain manageable
- Basic weekly view.
- Simple recurring events.
- Search across personal events and calendar occasions.

### Explicitly deferred
- Cloud sync and user accounts.
- Shared calendars and collaboration.
- AI assistant.
- Home-screen widgets.
- Advanced themes and extensive customization.
- Monetization and advertising integration.

Deferred does not mean rejected; each item needs evidence and a separate scope decision.

## 7. Date and calendar policy
### Jalali
The Jalali calendar is the primary calendar. The implementation must use a reviewed, tested algorithm or maintained library. We will not write an unverified date-conversion algorithm from scratch.

### Gregorian
Gregorian dates are required for interoperability, storage boundaries, and conversion.

### Hijri
Hijri dates can differ according to calculation convention and local moon-sighting decisions. Before implementation, the project must choose and document a method and decide how to communicate possible one-day differences. Do not promise universal religious-date agreement.

### Holidays and occasions
Holiday data is not the same thing as date arithmetic. It must be maintained as a separate, versioned dataset with source attribution, effective year, and a correction/update process. Official holidays and cultural occasions should be distinguishable.

## 8. Business model hypothesis
Initial hypothesis: free core calendar, with optional premium features only after product usefulness and retention are validated.

No revenue forecast is approved in Phase 0. Ads, subscriptions, and payment providers introduce privacy, policy, and operational costs; they are not MVP requirements.

## 9. Success criteria for MVP
Release readiness requires:
- All date-conversion reference tests pass.
- No known off-by-one errors at month/year boundaries or leap-year transitions.
- Core calendar and saved events work in airplane mode.
- Reminder behavior is tested across supported Android versions and permission states.
- No critical or high-severity defects remain open.
- A small real-user test confirms users can find a date, understand holidays, create an event, and receive a reminder.

Quantitative retention and adoption targets will be set after baseline user testing, not invented in advance.

## 10. Constraints and assumptions
- Development workflow is browser-based and cloud-assisted; free-first tools are preferred.
- No local Android Studio setup is assumed; Android packaging/builds must be proven in cloud CI.
- PWA and Android packaging are separate release gates; browser background execution is not assumed to guarantee reminders.
- Keep infrastructure and recurring costs near zero during development.
- Android device testing is still necessary; cloud builds alone cannot prove real notification behavior or UX quality.
- Market, monetization, minimum Android version, and release channel remain to be validated.

## 11. Open questions
1. Which Hijri convention/source should be used, and should users be able to change it?
2. Which official source will supply Iran's annual holidays and occasions?
3. Which Iran-first distribution channel(s) should be targeted initially, and what are their technical/policy requirements?
4. Which minimum Android version gives an acceptable balance of reach and implementation cost?
5. Which exact web framework/toolchain and free-tier cloud build workflow pass a reproducible PWA and Android packaging spike?
6. Should events support multiple calendars/categories in the first release?
