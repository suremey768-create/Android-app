# Ruzhan installation and update verification

## Stable APK identity

- Application ID: `com.ruzhan.app`
- Verified installed version: `0.1.2` (version code `3`)
- Previous stable version: `0.1.1` (version code `2`)
- Distribution artifact: GitHub Actions debug APK, signed with the dedicated stable Ruzhan key.
- Approved signing certificate SHA-256: `108EB31AD428207C0D0F94C6090EE9A9DD246523A59C176A10A84B41DEE2DD84`

The four signing values are stored as GitHub Actions repository secrets. The keystore is decoded only into the runner's temporary directory. Neither the keystore nor passwords belong in Git, build artifacts, logs, or chat messages.

## First transition to the stable key

The APK previously installed from CI may have been signed with a runner-specific Android debug key. Android does not permit an in-place update when the signing certificate changes, even when the application ID is identical.

The first stable-key APK could not update the older installation because its signing certificate differed. The old app was removed and the stable APK was installed successfully. This one-time transition cleared app-private data; the subsequent same-key update test is the relevant data-preservation verification.

## INSTALL-01 acceptance

**Status: ACCEPTED.** All criteria have been verified:

1. CI tests, Android lint, APK assembly, and stable certificate fingerprint verification pass. **Accepted** — workflow run [49931631538](https://github.com/suremey768-create/Android-app/actions/runs/49931631538).
2. The stable APK installs on the target Android device. **Accepted** — user confirmed successful installation of version 0.1.1 (version code 2).
3. Version 0.1.2 (version code 3), signed with the same certificate, installs over 0.1.1 without uninstalling. **Accepted** — user confirmed the update test succeeded.
4. The app launches and the previously stored appearance preference remains available after the in-place update. **Accepted** — user confirmed the physical update tests succeeded, including preservation of app settings/data.

The update candidate's CI run [49933833799](https://github.com/suremey768-create/Android-app/actions/runs/49933833799) completed successfully, including JVM tests, Android lint, stable-signed APK assembly, certificate verification, and artifact upload.

## Build and verification policy

- Small related code changes should be grouped into a coherent commit rather than producing a separate APK for every minor edit.
- CI is an automated quality gate for code changes; a successful CI run is not a public release.
- Generate and install a new APK on the device when a change needs physical verification or when preparing a deliberate test candidate.
- Increase `versionCode` only when preparing an install/update candidate that must be installed over an existing build. Do not increment it for every source change.
- Documentation-only commits do not need an Android build unless the workflow or build documentation itself is under test.

## Scope boundaries

- This is a stable-signed debug distribution channel, not a Play Store release.
- No release build, Play publication, app-store signing, or in-app updater is included here.
- INSTALL-01 is complete. UPDATE-01 (the in-app updater) remains a separate, not-yet-started feature and requires its own scope approval.
