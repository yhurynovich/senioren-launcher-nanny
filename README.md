# Senioren Launcher Nanny 🛡️

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/yhurynovich/senioren-launcher-nanny)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Android 6.0+](https://img.shields.io/badge/Android-6.0%2B-green.svg)](https://developer.android.com)

**🌐** **English** · [Nederlands](README_NL.md) · [Français](README_FR.md) · [Deutsch](README_DE.md) · [Italiano](README_IT.md) · [Español](README_ES.md) · [Türkçe](README_TR.md) · [العربية](README_AR.md) · [Русский](README_RU.md)

A powerful, modern Android application designed for caregivers to remotely manage the safety and device usage of seniors through a robust command system over SMS or Telegram.

**100% Free & Open Source – No trackers, no subscriptions, just pure peace of mind for the family.**

---

## ⚠️ Important: The Ecosystem

This app is the **Senioren Launcher Nanny app** (for the caregiver) and is part of an ecosystem. It works **only** together with the **Senioren Launcher** app, which must be installed on the senior's phone.

*   **Senioren Launcher Nanny** (this repo): For the caregiver, to send commands and view the status.
*   **Senioren Launcher**: The simplified interface for the senior, which receives and executes the commands.
    *   👉 **Download/view the Senioren Launcher here:** [https://github.com/yhurynovich/senioren-launcher-ru](https://github.com/yhurynovich/senioren-launcher-ru)

---

## 🌟 Working Features (100%)

- **Dashboard**: Real-time status overview of the senior's phone.
- **Several seniors**: one app for more phones, each with their own name, photo, PIN, encryption and channel. The bar at the top shows whose phone you are commanding; the list shows everyone's battery and last answer.
- **Contacts tab**: see and change the contacts, alarms and blocked numbers on the senior's phone, choose who gets the SOS, and send a contact's photo (photos only over Telegram). Who gets the SOS can only be changed encrypted or over Telegram. Needs a launcher newer than 1.7.0.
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
| `#ZOEK` | Plays a loud sound signal on the device |
| `#LAMP ON/OFF` | Turns the flashlight on or off remotely |
| `#BERICHT [text]` | Shows a pop-up message on the senior's screen |
| `#UPGRADE` | Installs the newest Senioren Launcher version on the senior's phone; the reply says when it is done |

**PIN:** recent Senioren Launcher versions only accept commands that change something with the helper PIN in front. Enter the PIN set on the senior's phone once under *Settings → Helper PIN*; the app adds it to every command that changes something, not to commands that only read information (and keeps it when you change it with "Change PIN", which takes exactly 4 digits). Only replies from the senior's number update the dashboard.

**Command rules (same as the launcher):** every command starts with `#`; a `#` typed inside a message or app name is sent as `＃` so it can't start another command; the launcher handles at most 20 command messages an hour and blocks PIN commands for an hour after 3 wrong PINs, so the app stops at 20 and says so. The ringtone volume is set on a 0–10 scale, like the launcher's `#VOLUME`.

## 🔒 Encrypted commands

An SMS can be read on its way, and its sender can be faked. Under *Settings → Encrypt commands* the app connects with the launcher on the senior's phone (it needs the senior's number and the helper PIN); from then on commands and answers are encrypted, by SMS and Telegram, and unencrypted SMS that claim to come from the senior's phone are ignored. Compare the code shown in both apps to be sure nobody is in between. Without it, a location by SMS is only shown shortly after you asked for it, marked as not confirmed.

It uses P-256 ECDH, HKDF-SHA256 and AES-256-GCM from Android itself (`secure/PairCrypto.kt`, the same file as in the launcher). The senior's phone needs a Senioren Launcher that supports it; commands typed by hand keep working there.

## 📨 SMS or Telegram

Commands can go to the senior's phone **by SMS or over Telegram**; choose under *Settings → Command channel*. Replies come back on the same channel and update the dashboard the same way.

- **Telegram:** sign in once with your own Telegram account (phone number, the code Telegram sends, and your password if you use two-step verification). The app finds the senior's Telegram account by their phone number and sends the commands as private messages; the launcher answers in the same chat. Commands that carry the PIN are removed from your side of the chat after sending (the launcher removes them on the senior's side), and the launcher's replies are marked as read.
- **Who may send commands:** the Senioren Launcher only runs commands from its **SOS contacts**. Sign in to Telegram with the account of the phone number that is an SOS contact on the senior's phone, and make sure Telegram is signed in in the launcher as well.
- **Fallback:** if Telegram can't be used (not signed in, or the senior's number isn't found on Telegram), the command goes by SMS and the app says so. A Telegram command that is merely slow is not sent again by SMS, so it can't run twice.
- **No SIM needed** for the Telegram channel, so the Nanny also works on a tablet.

**Building with Telegram:** put your Telegram API credentials (from [my.telegram.org](https://my.telegram.org)) in `telegram.properties` in the repo root, the same file format as the launcher uses (it is git-ignored):

```
apiId=123456
apiHash=your_api_hash
```

Without that file the app builds normally and works over SMS only. The build downloads TDLib (`libtdjson.so`, pinned version, SHA-256 checked), the same Telegram library the launcher uses.

## 🛠️ Technologies Used

- **Jetpack Compose**: For a fast and smooth user experience.
- **Material 3**: Following Google's latest design standards.
- **SharedPreferences**: For secure local storage.
- **Osmdroid**: Privacy-friendly maps without Google tracking.
- **TDLib**: Telegram's official library, for the Telegram channel.

## 🚀 Getting Started

1.  **Senior's installation**: Install the [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru) on the senior's phone.
2.  **Senioren Launcher Nanny installation**: Install this app on your own phone.
3.  **Permissions**: Grant access to SMS and phone state at first launch.
4.  **Configuration**: Enter the senior's phone number in the wizard.
5.  **Optional – Telegram**: under *Settings → Command channel*, choose Telegram and sign in (see [SMS or Telegram](#-sms-or-telegram)).

---

## ℹ️ About

**Senioren Launcher Nanny** is the caregiver companion to the [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru). Together they let family members and caregivers look after an elderly relative from a distance: checking the phone's status, locating it, ringing it or sending a message, over plain SMS with no internet connection, account or cloud service required, or over Telegram when that suits better.

- **Purpose:** Give caregivers peace of mind while letting seniors keep a simple, familiar phone.
- **Privacy:** Commands go directly between the two phones by SMS, or, if you choose Telegram, through your own Telegram account (and so through Telegram's servers). No servers of our own, no analytics, no trackers.
- **License:** [GNU GPL-3.0](LICENSE). You are free to use, study, modify and share it.
- **Source code:** [github.com/yhurynovich/senioren-launcher-nanny](https://github.com/yhurynovich/senioren-launcher-nanny)
- **Bugs & ideas:** Please open an [issue](https://github.com/yhurynovich/senioren-launcher-nanny/issues) on GitHub.
- **Authors:** The Senioren Launcher contributors.

## 🌐 Other languages
- [Nederlands](README_NL.md)
- [Français](README_FR.md)
- [Deutsch](README_DE.md)
- [Italiano](README_IT.md)
- [Español](README_ES.md)
- [Türkçe](README_TR.md)
- [العربية](README_AR.md)
- [Русский](README_RU.md)

---

## 🙏 Credits
Senioren Launcher Nanny is based on **Senioren Beheerder** by **Amine ([cma58](https://github.com/cma58))**: [cma58/SeniorenBeheerder](https://github.com/cma58/SeniorenBeheerder). The dashboard, the map and the first remote commands come from that work. This fork, maintained by [Yury](https://github.com/yhurynovich), adds the Telegram channel, PIN support, update notifications and nine languages. Thank you, Amine!

---

## ❤️ Support this project

Senioren Launcher Nanny is and will always remain **100% free and open source**. We believe safety for the elderly is a right, not a luxury.

Do you find the app useful? Please consider a small donation to support further development. Every contribution is greatly appreciated!

[![Donate via PayPal](https://img.shields.io/badge/Donate-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/ncp/payment/U42MC9YY623QA)

---
*Developed with care for maximum peace of mind and safety for both the senior and the caregiver.*
