# Senioren Launcher Nanny 🛡️

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/yhurynovich/senioren-launcher-nanny)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Android 6.0+](https://img.shields.io/badge/Android-6.0%2B-green.svg)](https://developer.android.com)

**🌐** [English](README.md) · **Nederlands** · [Français](README_FR.md) · [Deutsch](README_DE.md) · [Italiano](README_IT.md) · [Español](README_ES.md) · [Türkçe](README_TR.md) · [العربية](README_AR.md) · [Русский](README_RU.md)

Een krachtige, moderne Android-applicatie ontworpen voor mantelzorgers om de veiligheid en het toestelgebruik van senioren op afstand te beheren via een robuust commandosysteem per SMS of Telegram.

**100% Gratis & Open Source – Geen trackers, geen abonnementen, gewoon pure rust voor de familie.**

---

## ⚠️ Belangrijke Informatie: Het Ecosysteem

Deze app is de **Senioren Launcher Nanny-app** (voor de mantelzorger) en maakt deel uit van een ecosysteem. Deze app werkt **uitsluitend** in combinatie met de **Senioren Launcher** app die op het toestel van de senior geïnstalleerd moet zijn.

*   **Senioren Launcher Nanny** (deze repo): Voor de mantelzorger om commando's te sturen en de status te bekijken.
*   **Senioren Launcher**: De vereenvoudigde interface voor de senior die de commando's ontvangt en uitvoert.
    *   👉 **Download/Bekijk de Senioren Launcher hier:** [https://github.com/yhurynovich/senioren-launcher-ru](https://github.com/yhurynovich/senioren-launcher-ru)

---

## 🌟 Werkende Functionaliteiten (100%)

- **Dashboard**: Real-time statusoverzicht van het toestel van de senior.
- **Meerdere senioren**: één app voor meer telefoons, elk met een eigen naam, foto, PIN, versleuteling en kanaal. De balk bovenaan toont wiens telefoon u bedient; de lijst toont van iedereen de batterij en het laatste antwoord.
- **Tabblad Contacten**: bekijk en wijzig de contacten, wekkers en geblokkeerde nummers op de telefoon van de senior, kies wie de SOS krijgt en stuur een foto van een contact (foto's alleen via Telegram). Wie de SOS krijgt, is alleen versleuteld of via Telegram te wijzigen. Vraagt een launcher nieuwer dan 1.7.0.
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
| `#ZOEK` | Activeert een luid geluidssignaal op het toestel |
| `#LAMP ON/OFF` | Schakelt de zaklamp op afstand aan of uit |
| `#BERICHT [tekst]` | Toont een pop-up bericht op het scherm van de senior |
| `#UPGRADE` | Installeert de nieuwste Senioren Launcher op de telefoon van de senior; het antwoord meldt wanneer het klaar is |

**PIN:** recente versies van Senioren Launcher accepteren commando's die iets wijzigen alleen met de beheerders-PIN ervoor. Vul de PIN van de telefoon van de senior één keer in bij *Instellingen → Beheerders-PIN*; de app zet hem voor elk commando dat iets wijzigt, niet voor commando's die alleen informatie opvragen (en onthoudt de nieuwe als u hem wijzigt met "PIN Code wijzigen", precies 4 cijfers). Alleen antwoorden van het nummer van de senior werken het dashboard bij.

**Regels voor commando's (dezelfde als in de launcher):** elk commando begint met `#`; een `#` in een bericht of appnaam wordt verstuurd als `＃`, zodat het geen nieuw commando kan starten; de launcher verwerkt hoogstens 20 commandoberichten per uur en blokkeert PIN-commando's een uur na 3 verkeerde PIN's, dus de app stopt bij 20 en meldt dat. Het belvolume gaat op een schaal van 0–10, net als `#VOLUME` in de launcher.

## 📨 SMS of Telegram

Commando's kunnen **per SMS of via Telegram** naar de telefoon van de senior gaan; kies dit bij *Instellingen → Kanaal voor commando's*. Antwoorden komen terug via hetzelfde kanaal en werken het dashboard op dezelfde manier bij.

- **Telegram:** meld u één keer aan met uw eigen Telegram-account (telefoonnummer, de code die Telegram stuurt en uw wachtwoord als u tweestapsverificatie gebruikt). De app zoekt het Telegram-account van de senior op via diens telefoonnummer en stuurt de commando's als privéberichten; de launcher antwoordt in hetzelfde gesprek. Commando's met de PIN worden na het versturen aan uw kant van het gesprek verwijderd (de launcher verwijdert ze aan de kant van de senior), en de antwoorden van de launcher worden als gelezen gemarkeerd.
- **Wie mag commando's sturen:** de Senioren Launcher voert alleen commando's uit van zijn **SOS-contacten**. Meld u bij Telegram aan met het account van het telefoonnummer dat op de telefoon van de senior een SOS-contact is, en zorg dat ook in de launcher Telegram is aangemeld.
- **Terugval:** als Telegram niet bruikbaar is (niet aangemeld, of het nummer van de senior niet gevonden op Telegram), gaat het commando per SMS en meldt de app dat. Een Telegram-commando dat alleen traag is, wordt niet nog eens per SMS gestuurd, zodat het niet twee keer wordt uitgevoerd.
- **Geen simkaart nodig** voor het Telegram-kanaal, dus de Nanny werkt ook op een tablet.

**Bouwen met Telegram:** zet uw Telegram API-gegevens (van [my.telegram.org](https://my.telegram.org)) in `telegram.properties` in de hoofdmap van de repo, in hetzelfde formaat als bij de launcher (het bestand staat in .gitignore):

```
apiId=123456
apiHash=uw_api_hash
```

Zonder dat bestand bouwt de app gewoon en werkt hij alleen per SMS. De build downloadt TDLib (`libtdjson.so`, vaste versie, SHA-256 gecontroleerd), dezelfde Telegram-bibliotheek als in de launcher.

## 🛠️ Gebruikte Technieken

- **Jetpack Compose**: Voor een snelle en vloeiende gebruikerservaring.
- **Material 3**: Volgens de modernste Google design-standaarden.
- **SharedPreferences**: Voor veilige lokale opslag.
- **Osmdroid**: Privacy-vriendelijke kaarten zonder Google-tracking.
- **TDLib**: De officiële bibliotheek van Telegram, voor het Telegram-kanaal.

## 🚀 Aan de slag

1.  **Installatie Senior**: Installeer de [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru) op het toestel van de senior.
2.  **Installatie Senioren Launcher Nanny**: Installeer deze app op uw eigen toestel.
3.  **Machtigingen**: Geef toegang tot SMS en Telefoon-status bij de eerste start.
4.  **Configuratie**: Voer het nummer van de senior in via de wizard.
5.  **Optioneel – Telegram**: kies bij *Instellingen → Kanaal voor commando's* voor Telegram en meld u aan (zie [SMS of Telegram](#-sms-of-telegram)).

---

## ℹ️ Over

**Senioren Launcher Nanny** is de mantelzorg-app die hoort bij de [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru). Samen stellen ze familieleden en mantelzorgers in staat om op afstand een oogje in het zeil te houden: de status van het toestel bekijken, het toestel lokaliseren, laten rinkelen of een bericht sturen, via gewone SMS zonder internetverbinding, account of clouddienst, of via Telegram als dat beter uitkomt.

- **Doel:** Rust voor de mantelzorger, terwijl de senior een eenvoudige, vertrouwde telefoon houdt.
- **Privacy:** Commando's gaan rechtstreeks tussen de twee telefoons per SMS, of, als u Telegram kiest, via uw eigen Telegram-account (en dus via de servers van Telegram). Geen eigen servers, geen analytics, geen trackers.
- **Licentie:** [GNU GPL-3.0](LICENSE). U mag de app vrij gebruiken, bestuderen, aanpassen en delen.
- **Broncode:** [github.com/yhurynovich/senioren-launcher-nanny](https://github.com/yhurynovich/senioren-launcher-nanny)
- **Bugs & ideeën:** Open een [issue](https://github.com/yhurynovich/senioren-launcher-nanny/issues) op GitHub.
- **Auteurs:** De bijdragers van Senioren Launcher.

## 🌐 Andere talen
- [English](README.md)
- [Français](README_FR.md)
- [Deutsch](README_DE.md)
- [Italiano](README_IT.md)
- [Español](README_ES.md)
- [Türkçe](README_TR.md)
- [العربية](README_AR.md)
- [Русский](README_RU.md)

---

## 🙏 Met dank aan
Senioren Launcher Nanny is gebaseerd op **Senioren Beheerder** van **Amine ([cma58](https://github.com/cma58))**: [cma58/SeniorenBeheerder](https://github.com/cma58/SeniorenBeheerder). Het dashboard, de kaart en de eerste commando's op afstand komen uit dat werk. Deze fork, onderhouden door [Yury](https://github.com/yhurynovich), voegt het Telegram-kanaal, PIN-ondersteuning, update-meldingen en negen talen toe. Bedankt, Amine!

---

## ❤️ Ondersteun dit project

Senioren Launcher Nanny is en blijft **100% gratis en open source**. Wij geloven dat veiligheid voor ouderen een recht is, geen luxe.

Vindt u de app nuttig? Overweeg dan een kleine donatie om de verdere ontwikkeling te steunen. Elke bijdrage wordt enorm gewaardeerd!

[![Donate via PayPal](https://img.shields.io/badge/Donate-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/ncp/payment/U42MC9YY623QA)

---
*Ontwikkeld met zorg voor maximale rust en veiligheid voor zowel de senior als de verzorger.*
