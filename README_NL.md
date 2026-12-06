# Senioren Launcher Nanny 🛡️

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/yhurynovich/senioren-launcher-nanny)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Android 15+](https://img.shields.io/badge/Android-15%2B-green.svg)](https://developer.android.com)

**🌐 Taal / Язык / Language:** [English](README.md) · [Русский](README_RU.md) · **Nederlands**

Een krachtige, moderne Android-applicatie ontworpen voor mantelzorgers om de veiligheid en het toestelgebruik van senioren op afstand te beheren via een robuust SMS-commandosysteem.

**100% Gratis & Open Source – Geen trackers, geen abonnementen, gewoon pure rust voor de familie.**

---

## ⚠️ Belangrijke Informatie: Het Ecosysteem

Deze app is de **Senioren Launcher Nanny-app** (voor de mantelzorger) en maakt deel uit van een ecosysteem. Deze app werkt **uitsluitend** in combinatie met de **Senioren Launcher** app die op het toestel van de senior geïnstalleerd moet zijn.

*   **Senioren Launcher Nanny** (deze repo): Voor de mantelzorger om commando's te sturen en de status te bekijken.
*   **Senioren Launcher**: De vereenvoudigde interface voor de senior die de commando's ontvangt en uitvoert.
    *   👉 **Download/Bekijk de Senioren Launcher hier:** [https://github.com/yhurynovich/senioren-launcher-ru](https://github.com/yhurynovich/senioren-launcher-ru)

---

## ✨ Nieuw in Versie 1.1

*   **Modern Material 3 Design**: Een volledige visuele update met een professionele interface, geoptimaliseerd voor de nieuwste Android toestellen.
*   **Intelligente Setup Flow**: Gebruikers worden direct bij de eerste start begeleid bij machtigingen en configuratie.
*   **Data Persistentie**: Instellingen worden veilig lokaal opgeslagen.
*   **Live Dashboard**: Direct overzicht van batterij, netwerk en volume.
*   **Locatie Integratie**: Interactieve OpenStreetMap (OSM) weergave met directe focus.

## 🌟 Werkende Functionaliteiten (100%)

- **Dashboard**: Real-time statusoverzicht van het toestel van de senior.
- **Setup-Wizard**: Snelle configuratie van machtigingen en telefoonnummer.
- **Locatie Opvragen**: Directe weergave van de GPS-positie op de kaart (`#WAAR`).
- **Snelle Interactie**: Directe knoppen voor "Bel mij terug" en "Zoek toestel (Roepen)".
- **Afstandsbediening**:
    - Zaklamp bediening (Aan/Uit/Knipperen).
    - Tekstberichten direct op het scherm van de senior tonen.
    - Volledige status synchronisatie met één druk op de knop.

## 📜 Geteste Commando's

| Commando | Actie |
| :--- | :--- |
| `#WAAR` | Toont de actuele GPS-positie op de kaart |
| `#STATUS` | Update batterij, volume en netwerkgegevens |
| `#BEL_TERUG` | Laat de senior automatisch naar u bellen |
| `LAUN_ZOEK` | Activeert een luid geluidssignaal op het toestel |
| `#LAMP ON/OFF` | Schakelt de zaklamp op afstand aan of uit |
| `#BERICHT [tekst]` | Toont een pop-up bericht op het scherm van de senior |

## 🛠️ Gebruikte Technieken

- **Jetpack Compose**: Voor een snelle en vloeiende gebruikerservaring.
- **Material 3**: Volgens de modernste Google design-standaarden.
- **SharedPreferences**: Voor veilige lokale opslag.
- **Osmdroid**: Privacy-vriendelijke kaarten zonder Google-tracking.

## 🚀 Aan de slag

1.  **Installatie Senior**: Installeer de [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru) op het toestel van de senior.
2.  **Installatie Senioren Launcher Nanny**: Installeer deze app op uw eigen toestel.
3.  **Machtigingen**: Geef toegang tot SMS en Telefoon-status bij de eerste start.
4.  **Configuratie**: Voer het nummer van de senior in via de wizard.

---

## ℹ️ Over

**Senioren Launcher Nanny** is de mantelzorg-app die hoort bij de [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru). Samen stellen ze familieleden en mantelzorgers in staat om op afstand een oogje in het zeil te houden: de status van het toestel bekijken, het toestel lokaliseren, laten rinkelen of een bericht sturen, allemaal via gewone SMS, zonder internetverbinding, account of clouddienst.

- **Doel:** Rust voor de mantelzorger, terwijl de senior een eenvoudige, vertrouwde telefoon houdt.
- **Privacy:** Alle communicatie verloopt rechtstreeks tussen de twee telefoons via SMS. Geen servers, geen analytics, geen trackers.
- **Licentie:** [GNU GPL-3.0](LICENSE). U mag de app vrij gebruiken, bestuderen, aanpassen en delen.
- **Broncode:** [github.com/yhurynovich/senioren-launcher-nanny](https://github.com/yhurynovich/senioren-launcher-nanny)
- **Bugs & ideeën:** Open een [issue](https://github.com/yhurynovich/senioren-launcher-nanny/issues) op GitHub.
- **Auteurs:** De bijdragers van Senioren Launcher.

## 🌐 Andere talen
- 🇬🇧 **[README.md](README.md)**: English version
- 🇷🇺 **[README_RU.md](README_RU.md)**: Русская версия

---

## ❤️ Ondersteun dit project

Senioren Launcher Nanny is en blijft **100% gratis en open source**. Wij geloven dat veiligheid voor ouderen een recht is, geen luxe.

Vindt u de app nuttig? Overweeg dan een kleine donatie om de verdere ontwikkeling te steunen. Elke bijdrage wordt enorm gewaardeerd!

[![Donate via PayPal](https://img.shields.io/badge/Donate-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/ncp/payment/U42MC9YY623QA)

---
*Ontwikkeld met zorg voor maximale rust en veiligheid voor zowel de senior als de verzorger.*
