# ADR-005: Persistent Jalali date notification

**Status:** Accepted for implementation  
**Date:** 2026-12-18  
**Scope:** Optional, user-controlled date notification in the Android notification shade.

## Context

Android applications cannot add arbitrary text to the system status bar. Ruzhan can, however, provide a persistent notification that displays the current Jalali date while the app is not in the foreground.

The feature must remain separate from event reminders. It must not introduce exact-alarm privileges or become a source of intrusive alerts.

## Decision

Implement an optional persistent notification with these properties:

- Display the current Jalali date and weekday, using Ruzhan's existing date engine and the device's local civil date.
- Use a dedicated low-importance notification channel; no sound, vibration, heads-up behavior, or event-reminder semantics.
- Mark the notification ongoing where supported, while acknowledging that Android versions, OEM customizations, and user notification settings can affect its visibility and dismissibility.
- Tapping the notification opens Ruzhan's calendar.
- Provide an explicit in-app on/off setting. Enabling the feature must explain and request notification permission on Android 13+; disabling it cancels the notification and scheduled refresh.
- Restore the notification after device reboot when enabled and permission is granted.
- Refresh after local date/time or time-zone changes, and schedule the next refresh around the next local midnight.
- Keep this feature independent from event reminder scheduling and event data.

## Scheduling and platform constraints

- Do not request `SCHEDULE_EXACT_ALARM` or `USE_EXACT_ALARM` for this feature.
- Use an inexact, idle-compatible alarm or an equivalent platform-appropriate mechanism to refresh around local midnight; a small delay is acceptable for a date display.
- Recalculate the next local midnight after time-zone, wall-clock, and date changes.
- Handle Android 13+ `POST_NOTIFICATIONS` denial gracefully: the setting remains understandable, but no notification is shown until permission is granted.
- A notification cannot be guaranteed to remain visible if the user blocks the channel/app, force-stops the app, or the device vendor applies background restrictions.

## Acceptance criteria

1. Feature is off by default until the user enables it.
2. Enabling requests notification permission only when required and explains the purpose.
3. When enabled and permitted, the notification shows the correct Jalali date and weekday.
4. Tapping it opens the calendar activity.
5. The displayed date updates after the next local day begins, allowing for inexact scheduling delay.
6. Time-zone and manual date/time changes recalculate the next update.
7. Reboot restores the notification if the feature remains enabled and permission is available.
8. Disabling cancels the notification and scheduled work.
9. No exact-alarm permission is requested; no sound or vibration is produced.
10. Automated tests cover date formatting, next-midnight calculation, preference state, and receiver scheduling decisions; device tests cover permission, reboot, time changes, and OEM-visible behavior.

## Consequences and limitations

- The notification is a supported approximation of always-visible Jalali date access, not a modification of the system status bar.
- Users must opt in and may need to grant notification permission.
- The system or OEM can suppress or alter notification presentation; Ruzhan must not promise guaranteed visibility.
- This is a separate capability from reminders, which require their own product and scheduling decision.
