# Security Policy

## Security Architecture

- **100% Offline:** CardVault is completely offline-first — it does not access the internet, connect to any backend servers, or transmit data over the network.
- **Hardware-Backed Encryption:** Sensitive card details are encrypted locally using **Android Keystore (AES-256)** and stored in a local Room database.
- **Biometric & Clipboard Protection:** Supports on-device biometric/device-lock authentication and configurable clipboard auto-clear.

## Reporting a Vulnerability

If you discover a security vulnerability, **please do not open a public GitHub issue** with exploit details. Instead:

1. Use **GitHub Security Advisories** (**Security → Advisories → Report a vulnerability** on `nobrocoding/Card-Vault`), or
2. Contact the maintainer directly via GitHub (`@nobrocoding`).

Please include:
- A clear description of the issue and steps to reproduce it
- The affected CardVault version and Android version/device

We aim to acknowledge reports within **72 hours** and release a fix as soon as possible.
