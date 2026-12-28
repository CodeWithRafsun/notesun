# NoteSun — Your Private Digital Vault

**Developer:** Mahedi Hasan Rafsun  
**Brand:** CodeSun (`@codewithrafsun`)  
**Website:** https://codesunorg.vercel.app  
**GitHub:** https://github.com/CodeWithRafsun  
**Email:** codewithrafsun@gmail.com  
**Core Principle:** *Your data. Your device. Your control.*

NoteSun is a fully offline, privacy-first native Android application built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, and Android Keystore-backed AES-256-GCM encryption. It requires **no account**, **no internet permission**, **no cloud synchronization**, and **no external advertising or analytics SDKs**.

---

## Architecture

NoteSun follows clean modular MVVM architecture with manual dependency injection (`AppContainer`):

```text
app/src/main/java/com/example/
├── NoteSunApplication.kt        # Initializes AppContainer
├── MainActivity.kt              # FragmentActivity: splash, onboarding, biometric/PIN lock, FLAG_SECURE, auto-lock
├── di/AppContainer.kt           # Singleton manual DI container
├── data/
│   ├── model/                   # Domain models, enums, JSON & .env serializers
│   ├── local/                   # Room database (NoteSunDatabase, VaultDao, VaultItemEntity) & DataStore PreferencesManager
│   ├── security/                # CryptoEngine (AES-256-GCM + PBKDF2), PinManager, SecureClipboard, BiometricHelper
│   ├── storage/                 # LocalMediaStorage (private sandbox) & ExportImportManager (SAF exports/backups)
│   └── repository/              # VaultRepository bridging Room, encryption, and media storage
└── ui/
    ├── theme/                   # CodeSun editorial Dark/Light themes, Poppins / Kalam / Caveat / Plus Jakarta Sans / JetBrains Mono
    ├── components/              # MascotWelcomeHero, NoteSunSplashAnimation, LargeWelcomeMascot, PinPadOverlay, CodeSun promo cards
    ├── viewmodel/               # VaultViewModel (reactive flows, security-aware search, auto-lock, exports)
    ├── navigation/              # NoteSunNavHost (Home/Library/Create/Settings/About + dedicated editors + PIN gates)
    └── screens/
        ├── onboarding/          # 7-screen interactive introduction (animated mascot hero) & initial PIN setup
        ├── home/                # Personal dashboard, stats, pinned/secure/favorites, chronological feed
        ├── library/             # 12 categories, sorting, search, multi-select batch ops
        ├── create/              # Expandable sheet opening dedicated editors for all 9 content types
        ├── editor/              # RichNoteEditorScreen, CodeEditorScreen, SecureItemEditorScreen, MediaItemScreen
        ├── export/              # Format selector + sensitive export warning + encrypted backup password prompt
        ├── settings/            # Themes, security, auto-lock, storage breakdown, encrypted backup/restore, wipe
        └── about/               # CodeSun horizontal banner slider, developer info, links, guide, privacy, licenses
```

---

## Security Design

- **Zero Network Access:** `AndroidManifest.xml` intentionally omits `INTERNET` permission and sets `android:allowBackup="false"` with cloud/device-transfer exclusions in `backup_rules.xml` and `data_extraction_rules.xml`.
- **Encryption at Rest (AES-256-GCM):** Sensitive items (Passwords, API Keys, Credentials, PINs, `.env` configs, and any note manually locked by the user) are encrypted via Android Keystore master keys (`notesun_vault_master_aes256_v1`) using randomized 12-byte IVs and 128-bit GCM authentication tags before being persisted in Room. Plaintext secrets are redacted from list flows and search indexes.
- **PIN Protection:** The Vault PIN is hashed using salted **PBKDF2-HMAC-SHA256** (100,000 iterations) and checked with constant-time comparison (`MessageDigest.isEqual`). Five consecutive wrong attempts trigger a 30-second cooldown lockout.
- **Biometric Unlock:** Optional native `BiometricPrompt` integration on supported devices.
- **Screenshot & Background Protection:** `FLAG_SECURE` is dynamically applied on lock screens and sensitive editors when enabled. App backgrounding enforces the configured auto-lock timeout (`onStop`/`onStart`).
- **Secure Clipboard:** Sensitive copies set `ClipDescription.EXTRA_IS_SENSITIVE` (Android 13+) and schedule automatic clearing after the user's configured delay.
- **Zero Sensitive Logging:** Cryptographic keys, PINs, IVs, and decrypted records are never logged.

---

## Supported Export & Backup Formats

All exports use Android's **Storage Access Framework (SAF)** so users choose the destination explicitly without silently overwriting existing files:

| Format | Notes |
| --- | --- |
| **PDF** | Formatted printable pages rendered natively via `PdfDocument` |
| **HTML** | Self-contained dark editorial HTML document |
| **TXT** | Readable plain-text export |
| **PNG** | Rendered high-contrast visual card snapshot |
| **CSV** | Spreadsheet-compatible table export |
| **JSON** | Structured schema export preserving metadata and tags |
| **.env** | Formatted environment variable file with comments |
| **Source File** | Exports code snippets with original file extensions (`.kt`, `.py`, `.ts`, etc.) |
| **ZIP** | Standard archive bundling exported source/text files + manifest |
| **Encrypted Backup ZIP** | PBKDF2-HMAC-SHA256 (120,000 iterations) + AES-256-GCM archive containing `manifest.json`, `vault.enc`, and `RECOVERY_README.txt` |

Exporting sensitive items in non-encrypted formats always requires **PIN verification** and displays an explicit security warning.

---

## Storage Behavior & Limitations

- All data is stored strictly inside the app's private internal storage (`notesun_vault.db`, `files/vault_media/`, and DataStore preferences).
- **Uninstall Warning:** Uninstalling NoteSun or clearing app data permanently erases all stored notes, secrets, and imported media. Always maintain password-protected Encrypted Backup ZIP archives.
- **No PIN Recovery:** Because there is no cloud account or server, losing your Vault PIN may permanently block access to encrypted content.
- **Photo Picker & SAF:** Media imports copy files into NoteSun's private sandbox with zero broad storage permissions (`READ_MEDIA_*` / `READ_EXTERNAL_STORAGE` are not requested).

---

## CodeSun Updates

CodeSun Updates is a locally bundled promotional system showcasing CodeSun projects (Website, YouTube channel, GitHub, and Facebook). It contains **no ad networks**, **no analytics**, and **no tracking**. Popups obey a 24-hour cooldown and can be disabled anytime in **Settings → CodeSun & About**.

---

## Build & Test Instructions

```bash
# Build Debug APK
./gradlew assembleDebug

# Run local JVM & Robolectric unit tests (encryption, PIN hashing, serializers, Room persistence)
./gradlew :app:testDebugUnitTest
```
