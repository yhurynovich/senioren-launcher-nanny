# Security policy

Senioren Launcher Nanny runs on the phones of older people and their families. If you find a way to misuse it, please tell us
privately first, so that it can be fixed before others learn about it.

## Reporting a problem

**[Report a vulnerability](https://github.com/yhurynovich/senioren-launcher-nanny/security/advisories/new)** (GitHub sign-in needed). Only
the maintainers can read it. Please don't open a public issue or pull request for it.

It helps to include:
- the version of the app, the phone and the Android version;
- what an attacker needs (a phone number, an SOS contact, the phone in their hands...) and what they can do with it;
- the steps to repeat it. Leave out real names, phone numbers, PINs and locations.

This is a small open-source project without a security team. You will get an answer as soon as possible, and credit in
the release notes if you want it.

## Which versions

Only the [newest release](https://github.com/yhurynovich/senioren-launcher-nanny/releases/latest) gets security fixes. Install the app
only from there.

## What matters most

- **Commands:** making the app send a command that the caregiver didn't choose, or send it to someone else.
- **The helper PIN and the Telegram session** kept in the app: another app or person reading them.
- **The senior's data** shown in the app (location, battery, calls): reading it from outside, or replacing it with false
  replies.

Known limit, no need to report: the sender of an SMS can be faked. Commands over Telegram don't have that weakness.

## Testing safely

Use your own phones and accounts. Don't send messages or commands to people who didn't agree to it. A real SOS alarms real
people: warn the SOS contacts first. Never call an emergency number for a test.

A problem in [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru/security/advisories/new) can be reported there. If it
concerns both apps, one report is enough.
