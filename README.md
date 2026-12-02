# CardVault

[![Stars](https://img.shields.io/github/stars/nobrocoding/Card-Vault?style=flat-square&color=blue)](https://github.com/nobrocoding/Card-Vault/stargazers)
[![Forks](https://img.shields.io/github/forks/nobrocoding/Card-Vault?style=flat-square)](https://github.com/nobrocoding/Card-Vault/network/members)
[![Latest Release](https://img.shields.io/github/v/release/nobrocoding/Card-Vault?include_prereleases&label=latest%20release&style=flat-square)](https://github.com/nobrocoding/Card-Vault/releases)
[![Installs](https://img.shields.io/github/downloads/nobrocoding/Card-Vault/total?label=installs&color=blueviolet&style=flat-square)](https://github.com/nobrocoding/Card-Vault/releases)
[![Status](https://img.shields.io/badge/status-alpha-orange?style=flat-square)](https://github.com/nobrocoding/Card-Vault/releases)
[![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](https://github.com/nobrocoding/Card-Vault/releases)
[![Built With](https://img.shields.io/badge/built%20with-Kotlin%20%26%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](#tech-stack)

**All your cards, secure and ready.**  
CardVault is a tactile, offline-first Android card wallet built with **Kotlin** and **Jetpack Compose**—keeping your payment cards encrypted in hardware-backed local storage with **zero cloud servers, zero tracking, and zero internet permissions**.

> **Download:** Grab the latest signed APK from [GitHub Releases](https://github.com/nobrocoding/Card-Vault/releases).

---

## 🎬 App Demo

<!-- Drag and drop cardvault_demo.mp4 or cardvault_demo_portrait.mp4 here on GitHub -->
> **

https://github.com/user-attachments/assets/f48cb6b9-0725-4f64-be8a-98017db7131a

**

---

## ✨ Features

- **Hardware-Backed AES-256 Encryption:** Card details are stored locally in Room and encrypted with keys managed by the Android Keystore.
- **Biometric & Device PIN Gate:** Protects vault unlock, card editing, and CVV reveals behind `androidx.biometric`.
- **Tactile Card Stack:** Browse credit and debit cards in an interactive deck with custom color themes, Visa / Mastercard / Amex / RuPay badges, and one-tap **Bank A–Z** sorting.
- **One-Tap Copy & Auto-Clearing Clipboard:** Copy card numbers, cardholder names, expiry dates, or CVVs with a live countdown that clears your clipboard automatically.
- **Live Card Builder:** Add or edit cards with a real-time card preview, quick bank chips, and automatic network detection.
- **Portable JSON Backup & Restore:** Export and import your vault as JSON via Android's Storage Access Framework when switching phones.
- **Themes & Auto-Lock:** Switch between System, Light, and Dark modes, and configure background auto-lock timers (Instant, 30s, 1 min, or 2 min).

---

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin (`2.2.10`) |
| UI | Jetpack Compose & Material 3 |
| Local Storage | Room (`2.7.0`) + KSP |
| Security | Android Keystore (AES-256) & `androidx.biometric` |
| Min / Target SDK | API `24` (Android 7.0) / API `36` |
| Application ID | `com.aistudio.cardvault.vltx` |

---

## 🔨 Building from Source

```bash
git clone https://github.com/nobrocoding/Card-Vault.git
cd Card-Vault
gradle assembleDebug
```

> **Note:** `app/build.gradle.kts` expects a `debug.keystore` in the project root for debug builds.

---

Built with ❤️ in India.
