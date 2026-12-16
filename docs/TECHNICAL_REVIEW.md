# Ruzhan — Technical Feasibility Review

**Status:** Preliminary research; implementation spikes still required  
**Date:** 2026-12-16  
**Market direction:** Iran first

## 1. Executive conclusion

An Android-native Kotlin application is technically compatible with the selected browser/cloud workflow. GitHub Actions can run Gradle builds on hosted runners, and Android platform setup can be automated. This removes the need for the owner's PC to run Android Studio for every build. It does not remove the need for real-device testing, especially for notifications, OEM battery behavior, RTL rendering, and install/upgrade flows.

**Leading stack candidate:** Kotlin + Jetpack Compose, Gradle, AndroidX architecture components, Room for local event persistence, and GitHub Actions for CI/build artifacts. This remains provisional until a minimal project builds successfully in CI and produces an installable APK.

## 2. Application architecture

Keep the first implementation modular by responsibility, without prematurely splitting into many Gradle modules:

- `calendar-core`: pure Kotlin civil-date model, Jalali/Gregorian conversion, leap-year rules, month boundaries, weekday calculations, and tests. No Android UI, database, network, or timezone APIs in the core arithmetic.
- `calendar-data`: versioned holiday/occasion dataset and source metadata, separate from date arithmetic.
- `events`: event model, local persistence, repositories, and migrations.
- `reminders`: notification permission state, scheduling adapter, reboot/time-change rescheduling, and fallback behavior.
- `ui`: Compose screens, formatting, RTL, Persian digit policy, accessibility, and navigation.

Use repositories as the boundary between UI/domain logic and storage. Keep a single source of truth for UI state and avoid putting date algorithms inside composables or ViewModels.

## 3. Jalali engine research

Candidate comparison is recorded in ADR-003. The key finding is that the platform ICU implementation is not necessarily identical across Android OS releases, while a pinned library can improve reproducibility. A pure Kotlin MIT implementation is a plausible candidate, but upstream verification claims must be independently reproduced before adoption.

Do not confuse the algorithm with the holiday dataset. Even a correct date engine cannot establish which dates are official public holidays or which observances are announced for a given year.

### Required test classes
- Every day around all month boundaries in the supported modern range.
- Every Nowruz transition and Esfand 29/30 behavior.
- Leap-year classification against a trusted, documented reference corpus.
- Jalali → Gregorian → Jalali round trips and Gregorian → Jalali → Gregorian round trips.
- Weekday alignment and month-grid offsets.
- Dates around time-zone transitions and device time-zone changes, ensuring civil dates do not shift.
- Explicit out-of-range behavior.

## 4. Android reminder constraints

Notifications are not a single permission:

- Android 13+ requires the runtime `POST_NOTIFICATIONS` permission for ordinary notifications. The app should explain the value in context and ask only when the user enables a reminder or otherwise expresses intent.
- Exact alarms are a separate capability. Android documents `USE_EXACT_ALARM` for qualifying calendar/alarm-clock use cases, subject to Google Play policy. `SCHEDULE_EXACT_ALARM` is user-granted and may be denied or revoked. Do not assume either is automatically available.
- Use inexact scheduling when the reminder use case tolerates it. Reserve exact scheduling for a genuinely time-critical user-created reminder and only after store-policy review.
- The app must handle notification denial, exact-alarm denial, reboot, time-zone changes, daylight-saving changes, event edits/deletions, and rescheduling without silently claiming guaranteed delivery.

## 5. Cloud build workflow

Proposed initial workflow:
1. Source code and Gradle wrapper live in GitHub.
2. GitHub Actions checks out the repository, sets up a pinned JDK, configures Gradle, installs Android SDK packages, runs unit tests and lint, and builds a debug APK.
3. CI uploads APK and test/lint reports as workflow artifacts.
4. Pull requests and pushes run the same validation workflow.
5. Release signing credentials are not added until release preparation; secrets must never be committed.

GitHub Actions and Gradle publish documented setup actions for Java/Gradle. Android SDK setup can also be automated. Actual runner limits, quotas, and artifact retention must be checked in the account before relying on the workflow for frequent builds.

CI proves compilation and automated tests, not real-device correctness. A physical Android phone is still required for final UX and notification validation.

## 6. Proposed data and time model

- Store all-day events as civil dates, not UTC timestamps.
- Store timed events as a local date-time plus an explicit IANA time-zone identifier and the resolved instant where needed.
- Re-evaluate future reminders when the device time zone changes, and define behavior for daylight-saving gaps/overlaps.
- Keep holiday/occasion records immutable by dataset version; corrections should create a new dataset version.
- Do not derive Iran holiday dates by shifting a generic Gregorian timestamp or by assuming the phone is in Iran.

## 7. Decisions still open

1. Final Jalali engine and supported date range.
2. Minimum Android API level.
3. Exact versus inexact reminder behavior and applicable store policy.
4. Official source and update policy for Iran holidays and occasions.
5. Distribution channel for the first release and its policy/build requirements.
6. Whether Hijri display belongs in MVP; if yes, calculation convention and correction policy.

## 8. Next technical spike

Build the smallest possible Kotlin/Compose Android app in GitHub Actions. It should show one static screen, run one JVM unit test, pass lint, and upload a debug APK. In parallel, create a standalone calendar-core test harness comparing candidate Jalali engines to an independent reference corpus. Do not build the full calendar UI until both feasibility tracks pass.

## 9. Sources reviewed

- Android Developers — exact alarm behavior and calendar-app permission guidance: https://developer.android.com/about/versions/14/changes/schedule-exact-alarms
- Android Developers — notification runtime permission: https://developer.android.com/develop/ui/compose/notifications/notification-permission
- Android Developers — architecture recommendations: https://developer.android.com/topic/architecture/recommendations
- Gradle — GitHub Actions integration: https://docs.gradle.org/current/userguide/github-actions.html
- Android platform ICU PersianCalendar documentation: https://unicode-org.github.io/icu-docs/apidoc/released/icu4j/com/ibm/icu/util/PersianCalendar.html
- Kotlin Jalali implementation candidate and stated license/verification: https://goudarzjafari.com/persian-calendar/implementations/kotlin/
- Calendar library evaluation and license notes: https://goudarzjafari.com/persian-calendar/languages-and-libraries/