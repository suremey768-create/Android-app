# Ruzhan installation and update verification

## Stable APK identity

- Application ID: `com.ruzhan.app`
- Current version: `0.1.1`
- Current version code: `2`
- Distribution artifact: GitHub Actions debug APK, signed with the dedicated stable Ruzhan key.
- Approved signing certificate SHA-256: `108EB31AD428207C0D0F94C6090EE9A9DD246523A59C176A10A84B41DEE2DD84`

The four signing values are stored as GitHub Actions repository secrets. The keystore is decoded only into the runner's temporary directory. Neither the keystore nor passwords belong in Git, build artifacts, logs, or chat messages.

## First transition to the stable key

The APK previously installed from CI may have been signed with a runner-specific Android debug key. Android does not permit an in-place update when the signing certificate changes, even when the application ID is identical.

If Android reports a signature conflict when installing the first stable-key APK, the existing app must be uninstalled before the stable-key APK can be installed. Uninstalling clears app-private data, including the saved appearance preference. Record the current appearance choice before uninstalling and select it again after installation.

Do not uninstall pre-emptively. First attempt to install the stable APK over the existing app; uninstall only if Android rejects the update because of a signing-certificate mismatch.

## Acceptance criteria

INSTALL-01 is not accepted merely because CI produced an APK. It requires all of the following:

1. CI tests, lint, APK assembly, and certificate fingerprint verification pass.
2. The APK installs on the target Android device.
3. The next APK, signed with the same certificate and a higher version code, installs over it without uninstalling.
4. The application launches and previously stored app data remains available.

The current commit prepares the stable signing path. Device installation and update/data-preservation checks remain pending.

## Scope boundaries

- This is a stable-signed debug distribution channel, not a Play Store release.
- No release build, Play publication, app-store signing, or in-app updater is included here.
- UPDATE-01 begins only after INSTALL-01 is physically verified.
