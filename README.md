# Karan Gallery

Kotlin + Jetpack Compose Android gallery project (local-first). This repository is a development source package, not a signed production APK.

## Included
- Compose gallery shell with Photos / Albums / Vault / Settings navigation.
- Local image listing through Android MediaStore.
- Dark/light appearance toggle in the running UI.
- AES-256-GCM encryption utility using a non-exportable Android Keystore key.
- BiometricPrompt helper.
- PBKDF2-HMAC-SHA256 credential verifier (`CredentialStore`): stores a salted verifier, not a raw PIN/password/pattern.
- `VaultFileManager`: imports a user-selected content URI into app-private storage and encrypts it. The original file is intentionally not deleted.

## Open in Android Studio
1. Extract the ZIP.
2. Open the `KaranGallery` folder in Android Studio.
3. Let Android Studio install/download the Gradle distribution and sync dependencies.
4. Run on an Android 8.0+ device. Grant photo access when asked.

## Important security and completeness notes
- This source package is a foundation. The visible Vault screen, credential enrollment/unlock flows, pattern drawing UI, biometric fallback orchestration, video indexing/player, albums, editor, and complete restore UX still need integration and device testing before calling the app complete.
- Encrypted vault files are tied to the Android Keystore key on that device. Clearing app data/uninstalling or losing the key can make vault contents unrecoverable. Do not put irreplaceable originals into the vault until an independently tested recovery/export design exists.
- The import API does not delete originals. Any future move workflow must verify decryption and user confirmation before deleting a source item.
- Android screenshot prevention is best-effort (`FLAG_SECURE`); it cannot prevent external cameras or every OS-level capture path.
- No cloud service, analytics, or account backend is configured.
- Do not commit signing keys, passwords, local.properties, or private media to GitHub.

## Build status
Not built or instrumented-tested in this environment. Resolve any Android Gradle Plugin / SDK setup issues in Android Studio, then test on physical devices before release.
