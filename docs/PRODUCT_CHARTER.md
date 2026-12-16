# Ruzhan — Product Charter

**Status:** Provisional — requires owner review  
**Version:** 0.1  
**Date:** 2026-12-16

## 1. Product vision
Build a dependable, easy-to-use Android calendar for Persian-speaking users, with the Persian Jalali calendar as the primary experience and Gregorian and Hijri dates available when useful.

Ruzhan should earn daily use through correctness, speed, clarity, and dependable reminders—not through a long feature checklist.

## 2. Target users
**Primary:** people in Iran who use the Jalali calendar daily; Persian speakers needing Jalali/Gregorian dates; users wanting local events and reminders without an account.

**Secondary:** Persian speakers outside Iran and users comparing Jalali, Gregorian, and Hijri dates.

These segments are hypotheses, not validated market research.

## 3. User problems
1. Quickly understand today's date and navigate the Jalali calendar.
2. See corresponding Gregorian and, where supported, Hijri dates.
3. Know official holidays and culturally relevant occasions.
4. Save personal events and receive reliable reminders.
5. Keep essential calendar functions available offline.

## 4. Product principles
- **Correctness before decoration:** date calculations and holiday data must be tested and traceable.
- **Offline-first:** core functions work without sign-in or network access.
- **Privacy by default:** personal events remain on-device unless the user explicitly opts into a future backup/sync feature.
- **Persian-first, international-ready:** excellent RTL/Persian UX without hard-coding the whole product to Iran.
- **Accessible and lightweight:** readable typography, sensible contrast, responsive layouts, and modest resource use.
- **No AI dependency:** AI may assist development or optional future features, but must not be required for calendar correctness.

## 5. Proposed MVP scope
### Must have
- Jalali month view and clear "today" state.
- Day details with Jalali and Gregorian date equivalents.
- Gregorian-to-Jalali and Jalali-to-Gregorian conversion.
- A documented Hijri date method, with limitations visible to users.
- Iran holiday/occasion dataset with source, version, and update date recorded.
- Create, edit, and delete personal events.
- Local notifications/reminders with permission-aware behavior.
- Offline operation for all core features.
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

## 6. Date and calendar policy
### Jalali
The Jalali calendar is the primary calendar. The implementation must use a reviewed, tested algorithm or maintained library. We will not write an unverified date-conversion algorithm from scratch.

### Gregorian
Gregorian dates are required for interoperability, storage boundaries, and conversion.

### Hijri
Hijri dates can differ according to calculation convention and local moon-sighting decisions. Before implementation, the project must choose and document a method and decide how to communicate possible one-day differences. Do not promise universal religious-date agreement.

### Holidays and occasions
Holiday data is not the same thing as date arithmetic. It must be maintained as a separate, versioned dataset with source attribution, effective year, and a correction/update process. Official holidays and cultural occasions should be distinguishable.

## 7. Business model hypothesis
Initial hypothesis: free core calendar, with optional premium features only after product usefulness and retention are validated.

No revenue forecast is approved in Phase 0. Ads, subscriptions, and payment providers introduce privacy, policy, and operational costs; they are not MVP requirements.

## 8. Success criteria for MVP
Release readiness requires:
- All date-conversion reference tests pass.
- No known off-by-one errors at month/year boundaries or leap-year transitions.
- Core calendar and saved events work in airplane mode.
- Reminder behavior is tested across supported Android versions and permission states.
- No critical or high-severity defects remain open.
- A small real-user test confirms users can find a date, understand holidays, create an event, and receive a reminder.

Quantitative retention and adoption targets will be set after baseline user testing, not invented in advance.

## 9. Constraints and assumptions
- Development workflow is browser-based and cloud-assisted.
- No local Android Studio setup is assumed.
- Keep infrastructure and recurring costs near zero during development.
- Android device testing is still necessary; cloud builds alone cannot prove real notification behavior or UX quality.
- Market, monetization, minimum Android version, and release channel remain to be validated.

## 10. Open questions
1. Which Hijri convention/source should be used, and should users be able to change it?
2. Which official source will supply Iran's annual holidays and occasions?
3. Is the first release Iran-only, or should the app launch with broader locale/time-zone support?
4. Which minimum Android version gives an acceptable balance of reach and implementation cost?
5. Which cloud coding/build environment will be used, and can it reliably build a signed release artifact?
6. Should events support multiple calendars/categories in the first release?
