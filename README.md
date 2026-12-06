# Senioren Launcher Nanny 🛡️

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/yhurynovich/senioren-launcher-nanny)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Android 15+](https://img.shields.io/badge/Android-15%2B-green.svg)](https://developer.android.com)

**🌐 Language / Язык / Taal:** **English** · [Русский](README_RU.md) · [Nederlands](README_NL.md)

A powerful, modern Android application designed for caregivers to remotely manage the safety and device usage of seniors through a robust SMS command system.

**100% Free & Open Source – No trackers, no subscriptions, just pure peace of mind for the family.**

---

## ⚠️ Important: The Ecosystem

This app is the **Senioren Launcher Nanny app** (for the caregiver) and is part of an ecosystem. It works **only** together with the **Senioren Launcher** app, which must be installed on the senior's phone.

*   **Senioren Launcher Nanny** (this repo): For the caregiver, to send commands and view the status.
*   **Senioren Launcher**: The simplified interface for the senior, which receives and executes the commands.
    *   👉 **Download/view the Senioren Launcher here:** [https://github.com/yhurynovich/senioren-launcher-ru](https://github.com/yhurynovich/senioren-launcher-ru)

---

## ✨ New in Version 1.1

*   **Modern Material 3 Design**: A complete visual update with a professional interface, optimized for the latest Android devices.
*   **Smart Setup Flow**: Users are guided through permissions and configuration right at first launch.
*   **Data Persistence**: Settings are stored securely on the device.
*   **Live Dashboard**: Instant overview of battery, network and volume.
*   **Location Integration**: Interactive OpenStreetMap (OSM) view with direct focus.

## 🌟 Working Features (100%)

- **Dashboard**: Real-time status overview of the senior's phone.
- **Setup Wizard**: Quick configuration of permissions and phone number.
- **Location Request**: Instant display of the GPS position on the map (`#WAAR`).
- **Quick Interaction**: Direct buttons for "Call me back" and "Find device (Ring)".
- **Remote Control**:
    - Flashlight control (On/Off/Blink).
    - Show text messages directly on the senior's screen.
    - Full status synchronization with a single tap.

## 📜 Tested Commands

| Command | Action |
| :--- | :--- |
| `#WAAR` | Shows the current GPS position on the map |
| `#STATUS` | Updates battery, volume and network information |
| `#BEL_TERUG` | Makes the senior's phone call you back automatically |
| `LAUN_ZOEK` | Plays a loud sound signal on the device |
| `#LAMP ON/OFF` | Turns the flashlight on or off remotely |
| `#BERICHT [text]` | Shows a pop-up message on the senior's screen |

## 🛠️ Technologies Used

- **Jetpack Compose**: For a fast and smooth user experience.
- **Material 3**: Following Google's latest design standards.
- **SharedPreferences**: For secure local storage.
- **Osmdroid**: Privacy-friendly maps without Google tracking.

## 🚀 Getting Started

1.  **Senior's installation**: Install the [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru) on the senior's phone.
2.  **Senioren Launcher Nanny installation**: Install this app on your own phone.
3.  **Permissions**: Grant access to SMS and phone state at first launch.
4.  **Configuration**: Enter the senior's phone number in the wizard.

---

## ℹ️ About

**Senioren Launcher Nanny** is the caregiver companion to the [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru). Together they let family members and caregivers look after an elderly relative from a distance: checking the phone's status, locating it, ringing it or sending a message, all over plain SMS, with no internet connection, account or cloud service required.

- **Purpose:** Give caregivers peace of mind while letting seniors keep a simple, familiar phone.
- **Privacy:** All communication goes directly between the two phones by SMS. No servers, no analytics, no trackers.
- **License:** [GNU GPL-3.0](LICENSE). You are free to use, study, modify and share it.
- **Source code:** [github.com/yhurynovich/senioren-launcher-nanny](https://github.com/yhurynovich/senioren-launcher-nanny)
- **Bugs & ideas:** Please open an [issue](https://github.com/yhurynovich/senioren-launcher-nanny/issues) on GitHub.
- **Authors:** The Senioren Launcher contributors.

## 🌐 Other languages
- 🇷🇺 **[README_RU.md](README_RU.md)**: Русская версия
- 🇳🇱 **[README_NL.md](README_NL.md)**: Nederlandse versie

---

## ❤️ Support this project

Senioren Launcher Nanny is and will always remain **100% free and open source**. We believe safety for the elderly is a right, not a luxury.

Do you find the app useful? Please consider a small donation to support further development. Every contribution is greatly appreciated!

[![Donate via PayPal](https://img.shields.io/badge/Donate-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/ncp/payment/U42MC9YY623QA)

---
*Developed with care for maximum peace of mind and safety for both the senior and the caregiver.*
