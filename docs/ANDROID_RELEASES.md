# Android release and updates

## Signing key: create it once, keep it forever

Android only accepts an in-place update when the new APK is signed with the same signing certificate as the installed APK. Do not regenerate or replace this keystore after distributing the first release. Keep a secure offline backup.

Create the upload keystore on a trusted computer (requires JDK/keytool):

```bash
keytool -genkeypair -v -keystore helicase-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
```

Choose and securely save the keystore password and key password. The alias must remain `upload`. Do not commit the JKS file to Git.

Convert the keystore to Base64:

Linux:
```bash
base64 -w 0 helicase-upload-key.jks
```

macOS:
```bash
base64 < helicase-upload-key.jks | tr -d '\n'
```

In GitHub, open **Settings → Secrets and variables → Actions → New repository secret** and add:

- `KEYSTORE_BASE64`: the complete Base64 output (keep it private)
- `STORE_PASSWORD`: the keystore password
- `KEY_PASSWORD`: the key password

## Build a new version

Open **Actions → Build signed Android release APK → Run workflow**.

- `version_name`: user-facing version, for example `1.2.1`
- `version_code`: integer strictly greater than the previous released APK's versionCode (for example `4` after `3`)

Download the `helicase-release-...` artifact and distribute the APK. Installing it over the previous version should preserve app data, provided the applicationId stays unchanged and the same keystore is used.

Never reset or reuse a lower versionCode. Never change the applicationId if you want Android to treat the APK as an update.
