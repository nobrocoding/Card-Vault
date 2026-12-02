<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" alt="CardVault app icon" width="112">

# CardVault

### Free, open-source, offline-first card wallet for Android.

Store your credit and debit cards in a tactile, neo-brutalist deck backed by hardware AES-256 encryption and biometric protection. No ads, no accounts, no cloud: everything stays on your phone.

<p>
  <a href="https://github.com/nobrocoding/Card-Vault/releases/latest"><img src="https://img.shields.io/badge/Download-CardVault-FF5A2B?style=for-the-badge&logo=android&logoColor=white" alt="Download the latest CardVault"></a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/nobrocoding/Card-Vault"><img src="https://img.shields.io/badge/Add%20to-Obtainium-1B5E20?style=for-the-badge&logo=f-droid&logoColor=white" alt="Add to Obtainium"></a>
  <a href="https://github.com/nobrocoding/Card-Vault/issues/new/choose"><img src="https://img.shields.io/badge/Report-an%20issue-111111?style=for-the-badge&logo=github&logoColor=white" alt="Report a problem or request a feature"></a>
</p>

<p>
  <a href="https://github.com/nobrocoding/Card-Vault/releases">All releases</a>
  · <a href="https://github.com/nobrocoding/Card-Vault/issues">Issues</a>
  · <a href="#build-and-run-from-source">Build from source</a>
</p>

<p>
  <a href="https://github.com/nobrocoding/Card-Vault/stargazers"><img src="https://img.shields.io/github/stars/nobrocoding/Card-Vault?style=flat-square&color=FF9F0A" alt="GitHub stars"></a>
  <a href="https://github.com/nobrocoding/Card-Vault/network/members"><img src="https://img.shields.io/github/forks/nobrocoding/Card-Vault?style=flat-square&color=64D2FF" alt="GitHub forks"></a>
  <a href="https://github.com/nobrocoding/Card-Vault/releases/latest"><img src="https://img.shields.io/github/v/release/nobrocoding/Card-Vault?include_prereleases&style=flat-square&color=0A84FF&label=latest%20release" alt="Latest release"></a>
  <a href="https://github.com/nobrocoding/Card-Vault/releases"><img src="https://img.shields.io/github/downloads/nobrocoding/Card-Vault/total?style=flat-square&color=BF5AF2&label=installs" alt="Total installs from GitHub releases"></a>
  <img src="https://img.shields.io/badge/status-alpha-FF9F0A?style=flat-square" alt="Alpha">
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 7.0 or newer">
  <img src="https://img.shields.io/badge/built%20with-Kotlin%20%26%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin and Jetpack Compose">
</p>

<h3>Watch the demo</h3>

<p>
  <!-- Drag and drop your demo video file here in the GitHub editor to replace this line -->
**  

https://github.com/user-attachments/assets/588ce05b-a852-4076-9b75-e12096e04b92

**
</p>

<h3>Star history</h3>

<a href="https://star-history.com/#nobrocoding/Card-Vault&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=nobrocoding/Card-Vault&type=Date&theme=dark">
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=nobrocoding/Card-Vault&type=Date">
    <img alt="Star history of CardVault" src="https://api.star-history.com/svg?repos=nobrocoding/Card-Vault&type=Date" width="480">
  </picture>
</a>

</div>

**CardVault** keeps all of your payment cards organized in a fast, tactile deck on your phone. Everything is stored locally in Room and encrypted with keys managed by the Android Keystore—with no cloud sync, no analytics, and no account required.

## What you can do

### Tactile Card Stack & Sorting

- Browse your credit and debit cards in a clean, physical-style stacked deck.
- Toggle **Bank A–Z** sorting from the top toolbar to group cards alphabetically by issuing bank.
- Customize each card with distinct color themes, chip styling, and network badges.

### One-Tap Copy & Biometric CVV Shield

- Open any card to copy the **Card Number**, **Cardholder**, or **Expiry Date** in one tap.
- **CVV stays masked (`•••`)** until you verify with fingerprint, face unlock, or device PIN (`androidx.biometric`).
- Built-in **auto-clearing clipboard countdown** wipes copied card details automatically.

### Live Card Builder

- Add or edit cards with a **real-time card preview** that updates as you type.
- Quick bank chips (`Chase`, `HDFC Bank`, `Barclays`, `Citi`, `State Bank`, etc.), card type toggle (Credit / Debit), and network selector.

### Portable Backups, Themes & Auto-Lock

- Export and import your entire vault as a **JSON backup** via Android's Storage Access Framework when switching phones.
- Switch between **System**, **Light**, and **Dark** themes.
- Configure background auto-lock timers (**Instant**, **30s**, **1 min**, or **2 min**) or lock manually anytime.

## Supported card networks

| Network | Card Types | Badge |
|---|---|---|
| **Visa** | Credit & Debit | Built-in vector logo |
| **Mastercard** | Credit & Debit | Built-in vector logo |
| **American Express** | Credit & Debit | Built-in vector logo |
| **RuPay** | Credit & Debit | Built-in vector logo |

## Supported Android versions

- **Android 7.0 (API 24) or newer** is required for CardVault (target SDK 36).
- Package ID: `com.aistudio.cardvault.vltx`

## Download

<p>
  <a href="https://github.com/nobrocoding/Card-Vault/releases/latest"><img src="https://img.shields.io/badge/Go%20to-Latest%20Release-FF5A2B?style=for-the-badge&logo=github&logoColor=white" alt="Go to the latest release page"></a>
</p>

Open the release page and download the signed `.apk` from **Assets**, then install it on your Android device.

> **Upgrading across keystores?** If you are moving from an earlier debug/alpha build to a newly signed release APK, export your cards first via **Settings → Export All Cards to JSON**, uninstall the old build, install the new signed APK, and import your JSON backup.

### Install via Obtainium

[Obtainium](https://github.com/ImranR98/Obtainium) tracks this repository's releases and installs updates automatically.

<p>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/nobrocoding/Card-Vault"><img src="https://img.shields.io/badge/Add%20to-Obtainium-1B5E20?style=for-the-badge&logo=f-droid&logoColor=white" alt="Add to Obtainium"></a>
</p>

### Install the latest APK via ADB

On Windows (PowerShell):

```powershell
# 1 — download the latest APK
$url = (Invoke-RestMethod "https://api.github.com/repos/nobrocoding/Card-Vault/releases/latest").assets |
       Where-Object { $_.name -like "*.apk" } |
       Select-Object -First 1 -ExpandProperty browser_download_url
Invoke-WebRequest $url -OutFile cardvault.apk

# 2 — install
adb install -r cardvault.apk
```

## Privacy and network use

CardVault is designed as an **offline-first vault**. Your card numbers, expiry dates, cardholder names, and CVVs are encrypted locally using **Android Keystore (AES-256)** and stored in a local Room database—nothing is synced to any cloud server.

## Technology

- **Language:** Kotlin (`2.2.10`)
- **UI:** Jetpack Compose & Material 3
- **Database:** Room (`2.7.0`) + KSP
- **Security:** Android Keystore (AES-256) & `androidx.biometric`

## Build and run from source

### Requirements

- Android Studio with JDK 11+ (JBR)
- Android SDK Platform 36

### Build a debug APK

```bash
git clone https://github.com/nobrocoding/Card-Vault.git
cd Card-Vault
gradle assembleDebug
```

> **Note:** `app/build.gradle.kts` expects a `debug.keystore` in the project root for debug builds.

The generated APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

### Project layout

| Path | What it is |
|---|---|
| `app/src/main/java/com/example/data/` | Room database, DAO, entities, repository & backup helper |
| `app/src/main/java/com/example/model/` | `CreditCard`, `CardNetwork`, `CardType`, `CardColorTheme` |
| `app/src/main/java/com/example/security/` | `BiometricHelper`, `CryptoManager`, `SecureClipboardManager` |
| `app/src/main/java/com/example/ui/` | Compose screens (`HomeScreen`, `BrowseScreen`, `ExpandedCardModal`, `AddEditCardScreen`, `SettingsScreen`) & `CardVaultViewModel` |
| `app/src/main/java/com/example/util/` | `ExportManager` |

## Contributing and support

Issues, ideas, and pull requests are welcome.

- [Report a bug](https://github.com/nobrocoding/Card-Vault/issues/new?template=bug_report.yml)
- [Request a feature](https://github.com/nobrocoding/Card-Vault/issues/new?template=feature_request.yml)
- [Browse all issues](https://github.com/nobrocoding/Card-Vault/issues)

If CardVault is useful to you, starring the repository helps others discover it.

## FAQ

<details>
<summary><strong>Does CardVault upload my cards to the cloud?</strong></summary>

No. CardVault is offline-first—all cards are encrypted on your device using Android Keystore (AES-256) and stored locally in Room.
</details>

<details>
<summary><strong>How do I move my cards to a new phone?</strong></summary>

Open **Settings → Export All Cards to JSON** to save a portable backup file, transfer it to your new device, and restore it with **Import Cards from JSON**.
</details>

<details>
<summary><strong>What Android version do I need?</strong></summary>

Android 7.0 (API 24) or newer.
</details>

---

Built with ❤️ in India.
