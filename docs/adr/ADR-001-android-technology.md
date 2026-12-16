# ADR-001: Android Technology Direction

- **Status:** Proposed — pending feasibility spike
- **Date:** 2026-12-16

## Context
Ruzhan is Android-first. The owner selected browser-based and cloud-assisted development, with no assumption that Android Studio is installed locally. The product needs dependable notifications, offline storage, RTL support, and a small installable Android package.

## Options considered
1. **Native Kotlin + Jetpack Compose**
   - Best access to Android platform APIs and lifecycle behavior.
   - Strong fit for local notifications, Room, accessibility, and Android UX.
   - Requires a working Gradle/JDK/Android SDK build environment in the cloud.

2. **Flutter**
   - Good cross-platform path and fast UI iteration.
   - Adds Dart and plugin dependencies; cross-platform value is not yet demonstrated.
   - Still requires Android build/signing and careful plugin validation.

3. **Web/PWA packaged as Android**
   - May simplify browser-based prototyping.
   - Less suitable as the default for dependable native reminders, widgets, and platform integration.
   - Risks creating a web app rather than a high-quality Android calendar.

## Proposed direction
Use **Kotlin + Jetpack Compose** as the leading candidate, with AndroidX libraries and Gradle. Use GitHub for source control and cloud CI for builds and tests. Do not assume a local IDE is required for routine coding.

This is not final until a feasibility spike demonstrates:
- A clean cloud build from the repository.
- A reproducible installable debug artifact.
- Automated unit tests running in CI.
- A viable path to signing and distributing a release build.

## Consequences
- Android-native implementation and platform APIs are first-class.
- The project will not target iOS in the MVP.
- Cloud build configuration becomes an early deliverable.
- If the cloud environment cannot reliably build Kotlin Android projects, reconsider Flutter or another supported workflow based on evidence—not preference.
