# Karan Gallery

A Kotlin + Jetpack Compose Android gallery starter focused on local-first privacy.

## Included in this starter
- Android Studio / Gradle Kotlin project structure
- Dark/light theme switch
- Local image listing using Android MediaStore
- AES-256-GCM file encryption utility backed by Android Keystore
- Android BiometricPrompt helper
- No Firebase, server, or cloud upload

## Open and build
1. Install Android Studio with Android SDK 35 and JDK 17.
2. Open this folder in Android Studio.
3. Let Gradle sync.
4. Run the `app` configuration on an Android device/emulator.

## Important security status
This is **Milestone 1 / starter project**, not a finished secure vault. The gallery reads images but does not yet move them into a vault. Pattern/PIN/password enrollment, secure credential verification, encrypted vault UI, video gallery, album management, auto-lock, recovery flow, and security tests still need implementation.

The encryption utility stores an AES-GCM IV followed by ciphertext. It uses an Android Keystore key. If app data is cleared or the app is uninstalled, the key may be lost and encrypted files may become unrecoverable. Do not use it for irreplaceable files until a tested recovery/backup design is implemented. Never delete source media until encryption and decryption have both been verified.

## Permissions
The app requests image access only when the Photos tab needs it. Video permission and Android 14 selected-photo access support are not implemented yet.

## Suggested next milestones
1. Implement secure credential setup (pattern/PIN/password) with salted password hashing and Keystore-protected key wrapping.
2. Build encrypted photo/video import, verification, restore, and delete flows.
3. Add biometric unlock with a secure fallback credential.
4. Add video gallery, albums, search, favorites, recycle bin, and auto-lock.
5. Add instrumentation/unit tests and a security review before release.
