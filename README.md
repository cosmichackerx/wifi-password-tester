<div align="center">

<img src="docs/images/logo.png" alt="WiFi Password Tester Logo" width="84" />

# WiFi Password Tester

**A modern Windows GUI tool for ethical Wi-Fi security auditing, password testing, live signal radar, connection diagnostics, and saved profile recovery — built in pure Java Swing with zero external dependencies.**

[![Release](https://img.shields.io/github/v/release/cosmichackerx/wifi-password-tester?style=flat-square&color=4F8CFF)](https://github.com/cosmichackerx/wifi-password-tester/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/cosmichackerx/wifi-password-tester/total?style=flat-square&color=3FC78A)](https://github.com/cosmichackerx/wifi-password-tester/releases)
[![Stars](https://img.shields.io/github/stars/cosmichackerx/wifi-password-tester?style=flat-square&color=F4B14E)](https://github.com/cosmichackerx/wifi-password-tester/stargazers)
[![License: MIT](https://img.shields.io/github/license/cosmichackerx/wifi-password-tester?style=flat-square)](LICENSE)
![Platform: Windows 10/11](https://img.shields.io/badge/Platform-Windows%2010%20%2F%2011-0078D6?style=flat-square)
![Java: 8+](https://img.shields.io/badge/Java-8%2B-ED8B00?style=flat-square)
![Dependencies: Zero](https://img.shields.io/badge/Dependencies-Zero-3FC78A?style=flat-square)

[Download Latest Release](https://github.com/cosmichackerx/wifi-password-tester/releases/latest) · [Screenshots](#-screenshots) · [Features](#-features) · [Attack Modes](#-attack-modes--algorithms) · [Build from Source](#-build-from-source) · [Keyboard Shortcuts](#-keyboard-shortcuts)

<br />

<img src="docs/images/tab-tester.png" alt="WiFi Password Tester — Main Interface (Dark Theme)" width="880" />

</div>

> [!IMPORTANT]
> **Authorized use only.** Use this tool solely on Wi-Fi networks you own or have explicit written permission to audit. Unauthorized access to wireless networks is illegal in most jurisdictions.

---

## Why WiFi Password Tester?

Most Windows Wi-Fi security tools are either CLI-only scripts or require heavy Linux drivers and external dependencies. **WiFi Password Tester** packages a multi-tab desktop interface over native Windows `netsh wlan` into a single lightweight Java Swing app with:

- **No external runtime libraries** — compiles to a tiny standalone JAR (~120 KB) or a portable Windows `.exe` bundle.
- **Built-in native Excel (`.xlsx`) writer** — logs every recovered key into a styled spreadsheet without Apache POI.
- **Full multi-language & theme support** — Dark, Light, and System themes across 8 languages (including RTL support for Urdu and Arabic).

---

## 📸 Screenshots

<table>
  <tr>
    <td align="center" width="50%">
      <strong>Live Wi-Fi Radar</strong><br />
      <img src="docs/images/tab-radar.png" alt="Live Wi-Fi Radar Tab" />
    </td>
    <td align="center" width="50%">
      <strong>Connection Dashboard &amp; Signal History</strong><br />
      <img src="docs/images/tab-connection.png" alt="Connection Dashboard Tab" />
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <strong>Saved Profiles &amp; Password Recovery</strong><br />
      <img src="docs/images/tab-profiles.png" alt="Saved Profiles Tab" />
    </td>
    <td align="center" width="50%">
      <strong>Light Theme</strong><br />
      <img src="docs/images/theme-light.png" alt="Light Theme Preview" />
    </td>
  </tr>
</table>

---

## Quick Start (Windows)

### Option 1 — Windows Installer (`.exe`, No Java Required)
1. Download `WiFiTester-1.0.0.exe` from the [**Latest Release**](https://github.com/cosmichackerx/wifi-password-tester/releases/latest).
2. Run the installer to add Start Menu / Desktop shortcuts and launch **WiFi Password Tester**.

### Option 2 — Portable Windows App (`.zip`, No Java Required)
1. Download `WiFiTester-1.0.0-win.zip` from the [**Latest Release**](https://github.com/cosmichackerx/wifi-password-tester/releases/latest).
2. Extract the archive and run `WiFiTester.exe`.

### Option 3 — Standalone JAR (Requires Java 8+)
1. Download `WiFiTester.jar` from the [**Latest Release**](https://github.com/cosmichackerx/wifi-password-tester/releases/latest).
2. Double-click `WiFiTester.jar` or run:
   ```powershell
   java -jar WiFiTester.jar
   ```

---

## ✨ Features

| Module | Capabilities |
| :--- | :--- |
| **Tester** | Scan nearby Wi-Fi networks, filter SSIDs, run Dictionary / Rules / Brute Force / Mask attacks with live progress, ETA, speed (keys/sec), pause/resume, and real-time activity log |
| **Radar** | Animated nearby-network radar showing estimated distance (log-distance path-loss model), 2.4 GHz / 5 GHz / 6 GHz band, channel, Wi-Fi generation (Legacy / Wi-Fi 4–7), and signal % |
| **Connection** | Live link telemetry dashboard: active SSID, band, channel, Rx/Tx rates, IP/routing info, gateway ping, and live signal-strength sparkline |
| **Profiles** | Browse saved Windows Wi-Fi profiles, reveal/copy stored passwords, connect or forget profiles, and clean up leftover test profiles |
| **Results Export** | Automatically logs verified passwords (one row per network) to `found_passwords.xlsx` using a built-in dependency-free `.xlsx` engine (with legacy `.csv` import support) |
| **Wordlist Tools** | Generate common-password or numeric wordlists directly from the Tools menu and edit wordlists with auto-sync |
| **Themes & i18n** | Switchable System / Light / Dark themes (persisted) and 8 languages: **English, Español, Français, Deutsch, اردو, العربية, हिन्दी, 中文** |
| **Diagnostics** | Clear guidance dialog when no Wi-Fi adapter is detected or `WLAN AutoConfig` is inactive |

---

## 🎯 Attack Modes & Algorithms

### Attack Modes
- **Dictionary** — Tests candidates line-by-line from a custom or built-in wordlist (`wordlist.txt`).
- **Dictionary + Rules** — Expands each dictionary word with mutations including capitalization, leetspeak substitutions, and common numeric/symbol suffixes.
- **Brute Force** — Configurable character sets and minimum/maximum length ranges.
- **Mask / Pattern** — Targeted pattern generation using standard mask tokens:
  - `?d` — digits (`0–9`)
  - `?l` — lowercase letters (`a–z`)
  - `?u` — uppercase letters (`A–Z`)
  - `?s` — symbols
  - `?a` — alphanumeric (`a–z`, `A–Z`, `0–9`)

### Algorithms
| Algorithm | Behavior |
| :--- | :--- |
| **Sequential** | Tests every candidate strictly in order |
| **Smart (WPA-aware)** | Automatically skips WPA-invalid password lengths and duplicate candidates |
| **Common-first** | Tests high-probability default passwords first before continuing with the wordlist |

---

## ⌨️ Keyboard Shortcuts

| Shortcut | Action |
| :--- | :--- |
| `Ctrl + O` | Open wordlist file |
| `Ctrl + S` | Save activity log |
| `Ctrl + R` | Rescan nearby Wi-Fi networks |
| `Ctrl + L` | Clear activity log |

---

## 🛠 Requirements

- **OS:** Windows 10 / Windows 11 (uses native `netsh wlan` commands)
- **Hardware:** Active wireless network adapter with `WLAN AutoConfig` running
- **Runtime:** Installer `.exe` and portable `.zip` require nothing pre-installed; `.jar` requires **Java 8+**
- **To build from source:** JDK 8+ (targets Java 8 bytecode)

---

## 📦 Build from Source

### With Maven
```powershell
mvn clean package
```
Produces `target/WiFiTester.jar`.

### With `javac` (No Maven Required)
```powershell
javac --release 8 -encoding UTF-8 -d out (Get-ChildItem -Recurse src/main/java/*.java).FullName
jar cfm WiFiTester.jar manifest.txt -C out .
```

### Self-Contained Windows App Image (`jpackage`)
```powershell
mkdir dist-input -Force
copy WiFiTester.jar dist-input\
jpackage --type app-image --name WiFiTester --input dist-input --main-jar WiFiTester.jar `
         --main-class com.wifitester.Main --icon WiFiTester.ico --dest dist
```

---

## 📁 Project Structure

```text
src/main/java/com/wifitester/
├── Main.java                  # Application entry point & LookAndFeel setup
├── WiFiPasswordTesterGUI.java # Swing UI, tabs, radar, netsh runner, and .xlsx engine
├── WiFiNetwork.java           # Scanned network model, dBm/distance/generation helpers
├── Lang.java                  # Supported UI language definitions
└── Strings.java               # Multi-language localization lookup table
```

---

## 🤝 Contributing

Contributions, bug reports, and feature ideas are welcome! Feel free to open an [issue](https://github.com/cosmichackerx/wifi-password-tester/issues) or submit a pull request.

## 📄 License

Released under the [MIT License](LICENSE).

---

<div align="center">
  If you find <b>WiFi Password Tester</b> useful for auditing your own wireless networks, consider giving it a ⭐ on GitHub!
</div>
