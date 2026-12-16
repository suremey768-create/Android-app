# Third-party notices

## PersianCalendar Kotlin implementation

- Project: https://github.com/Goudarz/PersianCalendar
- Source: `implementations/kotlin/PersianCalendar.kt`
- Upstream revision inspected: `ee6173408c8169ba5a86ee61da57571b3380e915`
- Version documented upstream: 1.0.0
- License: MIT
- The source in `app/src/main/java/com/ruzhan/app/calendar/core/JalaliCalendarCandidate.kt` is adapted only to place it in the Ruzhan package and remove the `java.time.LocalDate` convenience adapter from this evaluation-only core. The upstream copyright and SPDX notice are retained.

The reference datasets under `app/src/test/resources/calendar/` are from the same upstream project and are dedicated to the public domain under CC0 1.0. The official leap-year table is a transcription of the University of Tehran Calendar Center table; source PDF URL is included in the data file header.

The full MIT license text is preserved in `third_party/licenses/PersianCalendar-MIT.txt`.
