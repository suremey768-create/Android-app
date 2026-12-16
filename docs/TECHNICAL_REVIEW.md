# Ruzhan — Technical Feasibility Review

**Status:** Android cloud-build spike complete; Jalali engine selected with constraints  
**Date:** 2026-12-17  
**Market direction:** Iran first

## 1. Executive conclusion

The browser/cloud development workflow can build the Android project in GitHub Actions and produce an installable debug APK. The initial APK was installed and launched on a physical phone; at that stage it displayed only a placeholder welcome screen. This confirms the basic build/install path, not calendar UX or device behavior.

The Jalali engine evaluation has passed its defined automated checks. The pure Kotlin implementation adapted from the MIT-licensed Goudarz Jafari implementation is selected for the supported range 1178–3000 AP under ADR-003. The engine has not yet been integrated into a complete calendar UI.

**Current stack:** Kotlin, Jetpack Compose, Gradle, AndroidX, and GitHub Actions. Room remains a candidate for local event persistence. Minimum Android API level remains undecided.

## 2. Application architecture

Keep the first implementation modular by responsibility, without prematurely splitting into many Gradle modules:

- `calendar-core`: pure Kotlin civil-date model, Jalali/Gregorian conversion, leap-year rules, month boundaries, weekday calculations, and tests. No UI, database, network, or holiday data in core arithmetic.
- `calendar-data`: versioned holiday/occasion dataset and source metadata, separate from date arithmetic.
- `events`: event model, local persistence, repositories, and migrations.
- `reminders`: notification permission state, scheduling adapter, reboot/time-change rescheduling, and fallback behavior.
- `ui`: Compose screens, formatting, RTL, Persian digit policy, accessibility, and navigation.

Use repositories as the boundary between UI/domain logic and storage. Keep a single source of truth for UI state and avoid putting date algorithms inside composables or ViewModels.

## 3. Jalali engine verification

ADR-003 records the accepted engine and its limits.

The CI run for commit `c37a5d540e942089c02782e325c54eb546d10f74` passed all 15 JVM tests:

- ICU4J 79.1 matched the candidate for every supported civil day in 1178–3000 AP.
- The 293-year University of Tehran leap-year and Nowruz reference table passed.
- The bundled 665,837-day reference dataset passed. This dataset comes from the same upstream project as the implementation, so it is regression coverage rather than an independent oracle.
- Gregorian conversion, a complete 400-year Gregorian cycle, range rejection, and device-local-date/time-zone behavior passed.
- Android lint and debug APK assembly passed.

This evidence supports integration within the stated range. It does not validate holiday announcements, Hijri conventions, or dates outside that range.

## 4. Android reminder constraints

Notifications are not a single permission:

- Android 13+ requires the runtime `POST_NOTIFICATIONS` permission for ordinary notifications. Ask in context when the user enables a reminder or otherwise expresses intent.
- Exact alarms are a separate capability. Android documents `USE_EXACT_ALARM` for qualifying calendar/alarm-clock use cases, subject to Google Play policy. `SCHEDULE_EXACT_ALARM` is user-granted and may be denied or revoked.
- Use inexact scheduling when the reminder use case tolerates it. Reserve exact scheduling for genuinely time-critical user-created reminders and only after distribution-policy review.
- Handle notification denial, exact-alarm denial, reboot, time-zone changes, daylight-saving changes, event edits/deletions, and rescheduling without claiming guaranteed delivery.

## 5. Cloud build workflow

The current GitHub Actions workflow:

1. Checks out the repository and configures JDK 21 and Gradle 9.9.4.
2. Verifies/installs the required Android SDK platform.
3. Runs JVM unit tests and Android lint.
4. Builds a debug APK.
5. Uploads the APK and JUnit XML test results as workflow artifacts.

The latest recorded run for the Jalali engine commit completed successfully. CI proves compilation and automated tests, not real-device correctness. A physical Android phone is still required for UX, notification, and compatibility validation.

A minor issue remains in the workflow's APK metadata/summary shell step: Markdown backticks are being interpreted by the shell, causing metadata commands to emit errors even though the APK build and artifact upload succeed. Fix this in a separate workflow maintenance change; do not treat the summary as a reliable source for APK hash until fixed.

## 6. Proposed data and time model

- Store all-day events as civil dates, not UTC timestamps.
- Store timed events as a local date-time plus an explicit IANA time-zone identifier and the resolved instant where needed.
- Re-evaluate future reminders when the device time zone changes, and define behavior for daylight-saving gaps/overlaps.
- Keep holiday/occasion records immutable by dataset version; corrections should create a new dataset version.
- Do not derive Iran holiday dates by shifting a generic Gregorian timestamp or by assuming the phone is in Iran.

## 7. Decisions still open

1. Minimum Android API level.
2. Official source and update policy for Iran holidays and occasions.
3. Whether Hijri display belongs in MVP; if yes, calculation convention and correction policy.
4. Exact versus inexact reminder behavior and applicable distribution policy.
5. First distribution channel and its requirements.
6. Final event backup/export expectations.

## 8. Next technical milestone

Integrate the selected Jalali engine into the app through a small domain-facing API, then implement the first real month view. Keep holiday data out of the engine. Add UI tests for month boundaries, weekday alignment, RTL, Persian digits, and Nowruz; validate on the physical phone before expanding scope.

## 9. Sources reviewed

- Android Developers — exact alarm behavior and calendar-app permission guidance: https://developer.android.com/about/versions/14/changes/schedule-exact-alarms
- Android Developers — notification runtime permission: https://developer.android.com/develop/ui/compose/notifications/notification-permission
- Android Developers — architecture recommendations: https://developer.android.com/topic/architecture/recommendations
- Gradle — GitHub Actions integration: https://docs.gradle.org/current/userguide/github-actions.html
- Android platform ICU PersianCalendar documentation: https://unicode-org.github.io/icu-docs/apidoc/released/icu4j/com/ibm/icu/util/PersianCalendar.html
- Kotlin Jalali implementation candidate and stated license/verification: https://goudarzjafari.com/persian-calendar/implementations/kotlin/
- Calendar library evaluation and license notes: https://goudarzjafari.com/persian-calendar/languages-and-libraries/
