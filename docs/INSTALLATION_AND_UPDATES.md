# Ruzhan installation and update verification

## Stable APK identity

- Application ID: `com.ruzhan.app`
- Installed stable baseline: `0.1.1` (version code `2`)
- Update-test candidate: `0.1.2` (version code `3`)
- Distribution artifact: GitHub Actions debug APK, signed with the dedicated stable Ruzhan key.
- Approved signing certificate SHA-256: `108EB31AD428207C0D0F94C6090EE9A9DD246523A59C176A10A84B41DEE2DD84`

The four signing values are stored as GitHub Actions repository secrets. The keystore is decoded only into the runner's temporary directory. Neither the keystore nor passwords belong in Git, build artifacts, logs, or chat messages.

## First transition to the stable key

The APK previously installed from CI may have been signed with a runner-specific Android debug key. Android does not permit an in-place update when the signing certificate changes, even when the application ID is identical.

If Android reports a signature conflict when installing the first stable-key APK, the existing app must be uninstalled before the stable-key APK can be installed. Uninstalling clears app-private data, including the saved appearance preference. Record the current appearance choice before uninstalling and select it again after installation.

Do not uninstall pre-emptively. First attempt to install the stable APK over the existing app; uninstall only if Android rejects the update because of a signing-certificate mismatch.

## Acceptance criteria

INSTALL-01 requires all of the following:

1. CI tests, lint, APK assembly, and certificate fingerprint verification pass. **Accepted** — workflow run [49931631538](https://github.com/suremey768-create/Android-app/actions/runs/49931631538) completed successfully.
2. The stable APK installs on the target Android device. **Accepted** — user confirmed successful installation of version 0.1.1 (version code 2), after removing the previous differently-signed installation.
3. Version 0.1.2 (version code 3), signed with the same certificate, installs over 0.1.1 without uninstalling. **Pending device verification.**
4. The application launches and previously stored app data remains available after the in-place update. **Pending device verification.**

INSTALL-01 is **partially verified** until criteria 3 and 4 pass.

## Update-test procedure

1. On version 0.1.1, choose a distinctive appearance preference (LIGHT or DARK) in Settings and confirm it is active.
2. Leave the app installed. Do not clear storage or uninstall it.
3. Download the `ruzhan-debug-apk-stable-signed` artifact from the successful CI run for the version 0.1.2 / code 3 commit.
4. Open the APK and install it as an update. Android should offer an update, not a signature-conflict error.
5. Launch Ruzhan and verify the chosen appearance preference is still present.
6. Report whether installation succeeded and whether the preference survived. Do not proceed to UPDATE-01 until both are confirmed.

## Build and verification policy

- Small related code changes should be grouped into a coherent commit rather than producing a separate APK for every minor edit.
- CI is an automated quality gate for code changes; a successful CI run is not a public release.
- Generate and install a new APK on the device when a change needs physical verification or when preparing a deliberate test candidate.
- Increase `versionCode` only when preparing an install/update candidate that must be installed over an existing build. Do not increment it for every source change.
- Documentation-only commits do not need an Android build unless the workflow or build documentation itself is under test.

## Scope boundaries

- This is a stable-signed debug distribution channel, not a Play Store release.
- No release build, Play publication, app-store signing, or in-app updater is included here.
- UPDATE-01 begins only after the in-place update and data-preservation checks in INSTALL-01 are physically verified.
