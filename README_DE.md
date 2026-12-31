# Senioren Launcher Nanny 🛡️

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/yhurynovich/senioren-launcher-nanny)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Android 6.0+](https://img.shields.io/badge/Android-6.0%2B-green.svg)](https://developer.android.com)

**🌐** [English](README.md) · [Nederlands](README_NL.md) · [Français](README_FR.md) · **Deutsch** · [Italiano](README_IT.md) · [Español](README_ES.md) · [Türkçe](README_TR.md) · [العربية](README_AR.md) · [Русский](README_RU.md)

Eine leistungsstarke, moderne Android-App, mit der pflegende Angehörige die Sicherheit und die Telefonnutzung älterer Menschen aus der Ferne verwalten können – über ein zuverlässiges Befehlssystem per SMS oder Telegram.

**100 % kostenlos und Open Source – keine Tracker, kein Abo, einfach Beruhigung für die Familie.**

---

## ⚠️ Wichtig: das Ökosystem

Diese App ist **Senioren Launcher Nanny** (für die betreuende Person) und Teil eines Ökosystems. Sie funktioniert **nur** zusammen mit der App **Senioren Launcher**, die auf dem Telefon des Seniors installiert sein muss.

*   **Senioren Launcher Nanny** (dieses Repository): für die betreuende Person, um Befehle zu senden und den Status zu sehen.
*   **Senioren Launcher**: die vereinfachte Oberfläche für den Senior, die die Befehle empfängt und ausführt.
    *   👉 **Senioren Launcher hier herunterladen / ansehen:** [https://github.com/yhurynovich/senioren-launcher-ru](https://github.com/yhurynovich/senioren-launcher-ru)

---

## 🌟 Funktionierende Funktionen (100 %)

- **Dashboard**: Status des Telefons des Seniors in Echtzeit.
- **Mehrere Senioren**: eine App für mehrere Telefone, jedes mit eigenem Namen, Foto, PIN, eigener Verschlüsselung und eigenem Kanal. Die Leiste oben zeigt, wessen Telefon Sie steuern; die Liste zeigt Akku und letzte Antwort aller Telefone.
- **Tab „Kontakte“**: Kontakte, Wecker und gesperrte Nummern auf dem Telefon des Seniors ansehen und ändern, festlegen, wer den SOS bekommt, und das Foto eines Kontakts senden (Fotos nur über Telegram). Wer den SOS bekommt, lässt sich nur verschlüsselt oder über Telegram ändern. Braucht einen Launcher neuer als 1.7.0.
- **Einrichtungsassistent**: schnelle Einrichtung von Berechtigungen und Telefonnummer.
- **Standortabfrage**: sofortige Anzeige der GPS-Position auf der Karte (`#WAAR`).
- **Schnelle Interaktion**: direkte Tasten für „Ruf mich zurück“ und „Telefon finden (klingeln)“.
- **Fernsteuerung**:
    - Taschenlampe (an / aus / blinken).
    - Textnachrichten direkt auf dem Bildschirm des Seniors anzeigen.
    - Vollständige Statussynchronisierung mit einem Tipp.

## 📜 Getestete Befehle

| Befehl | Aktion |
| :--- | :--- |
| `#WAAR` | Zeigt die aktuelle GPS-Position auf der Karte |
| `#STATUS` | Aktualisiert Akku, Lautstärke und Netzwerk |
| `#BEL_TERUG` | Das Telefon des Seniors ruft Sie automatisch zurück |
| `#ZOEK` | Spielt ein lautes Tonsignal auf dem Gerät ab |
| `#LAMP ON/OFF` | Schaltet die Taschenlampe aus der Ferne ein oder aus |
| `#BERICHT [Text]` | Zeigt eine Nachricht auf dem Bildschirm des Seniors |
| `#UPGRADE` | Installiert die neueste Version von Senioren Launcher auf dem Telefon des Seniors; die Antwort meldet, wann es fertig ist |

Die Befehlsnamen bleiben niederländisch: So erkennt Senioren Launcher sie, egal in welcher Sprache das Telefon eingestellt ist.

**PIN:** Neuere Versionen von Senioren Launcher nehmen Befehle, die etwas ändern, nur mit der Helfer-PIN davor an. Geben Sie die auf dem Telefon des Seniors festgelegte PIN einmal unter *Einstellungen → Helfer-PIN* ein; die App setzt sie vor jeden Befehl, der etwas ändert, aber nicht vor Befehle, die nur Informationen abfragen (und merkt sich die neue, wenn Sie sie mit „PIN-Code ändern“ ändern – genau 4 Ziffern). Nur Antworten von der Nummer des Seniors aktualisieren das Dashboard.

**Regeln für Befehle (dieselben wie im Launcher):** Jeder Befehl beginnt mit `#`; ein `#` in einer Nachricht oder einem App-Namen wird als `＃` gesendet, damit es keinen weiteren Befehl starten kann; der Launcher verarbeitet höchstens 20 Befehlsnachrichten pro Stunde und sperrt PIN-Befehle nach 3 falschen PINs für eine Stunde, deshalb hört die App bei 20 auf und meldet das. Die Klingellautstärke wird auf einer Skala von 0–10 eingestellt, wie bei `#VOLUME` im Launcher.

## 📨 SMS oder Telegram

Befehle können **per SMS oder über Telegram** an das Telefon des Seniors gehen; wählen Sie das unter *Einstellungen → Kanal für Befehle*. Antworten kommen über denselben Kanal zurück und aktualisieren das Dashboard auf dieselbe Weise.

- **Telegram:** Melden Sie sich einmal mit Ihrem eigenen Telegram-Konto an (Telefonnummer, der Code von Telegram und Ihr Passwort, falls Sie die zweistufige Bestätigung nutzen). Die App findet das Telegram-Konto des Seniors über dessen Telefonnummer und sendet die Befehle als private Nachrichten; der Launcher antwortet im selben Chat. Befehle mit der PIN werden nach dem Senden auf Ihrer Seite des Chats gelöscht (der Launcher löscht sie auf der Seite des Seniors), und die Antworten des Launchers werden als gelesen markiert.
- **Wer darf Befehle senden:** Senioren Launcher führt nur Befehle seiner **SOS-Kontakte** aus. Melden Sie sich bei Telegram mit dem Konto der Telefonnummer an, die auf dem Telefon des Seniors als SOS-Kontakt eingetragen ist, und achten Sie darauf, dass Telegram auch im Launcher angemeldet ist.
- **Ausweichweg:** Wenn Telegram nicht nutzbar ist (nicht angemeldet, oder die Nummer des Seniors ist auf Telegram nicht zu finden), geht der Befehl per SMS und die App sagt das. Ein Telegram-Befehl, der nur langsam ist, wird nicht noch einmal per SMS gesendet, damit er nicht doppelt ausgeführt wird.
- **Keine SIM-Karte nötig** für den Telegram-Kanal, die Nanny funktioniert also auch auf einem Tablet.

**Mit Telegram bauen:** Legen Sie Ihre Telegram-API-Zugangsdaten (von [my.telegram.org](https://my.telegram.org)) in `telegram.properties` im Hauptverzeichnis des Repositorys ab, im selben Format wie beim Launcher (die Datei wird von git ignoriert):

```
apiId=123456
apiHash=ihr_api_hash
```

Ohne diese Datei lässt sich die App ganz normal bauen und funktioniert nur per SMS. Der Build lädt TDLib herunter (`libtdjson.so`, feste Version, SHA-256 geprüft), dieselbe Telegram-Bibliothek wie im Launcher.

## 🛠️ Verwendete Technologien

- **Jetpack Compose**: für eine schnelle und flüssige Bedienung.
- **Material 3**: nach den aktuellen Design-Richtlinien von Google.
- **SharedPreferences**: für sichere lokale Speicherung.
- **Osmdroid**: datenschutzfreundliche Karten ohne Google-Tracking.
- **TDLib**: die offizielle Telegram-Bibliothek, für den Telegram-Kanal.

## 🚀 Erste Schritte

1.  **Installation beim Senior**: Installieren Sie [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru) auf dem Telefon des Seniors.
2.  **Installation von Senioren Launcher Nanny**: Installieren Sie diese App auf Ihrem eigenen Telefon.
3.  **Berechtigungen**: Erlauben Sie beim ersten Start den Zugriff auf SMS und den Telefonstatus.
4.  **Einrichtung**: Geben Sie im Assistenten die Telefonnummer des Seniors ein.
5.  **Optional – Telegram**: Wählen Sie unter *Einstellungen → Kanal für Befehle* Telegram und melden Sie sich an (siehe [SMS oder Telegram](#-sms-oder-telegram)).

---

## ℹ️ Über das Projekt

**Senioren Launcher Nanny** ist die Begleit-App für Betreuende zu [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru). Zusammen ermöglichen sie Familie und Betreuenden, sich aus der Ferne um einen älteren Angehörigen zu kümmern: den Status des Telefons prüfen, es orten, klingeln lassen oder eine Nachricht senden – per einfacher SMS ohne Internetverbindung, Konto oder Cloud-Dienst, oder über Telegram, wenn das besser passt.

- **Ziel:** Betreuenden Sicherheit geben und Senioren ein einfaches, vertrautes Telefon lassen.
- **Datenschutz:** Befehle gehen direkt per SMS zwischen den beiden Telefonen oder, wenn Sie Telegram wählen, über Ihr eigenes Telegram-Konto (und damit über die Server von Telegram). Keine eigenen Server, keine Analyse, keine Tracker.
- **Lizenz:** [GNU GPL-3.0](LICENSE). Sie dürfen die App frei nutzen, untersuchen, ändern und weitergeben.
- **Quellcode:** [github.com/yhurynovich/senioren-launcher-nanny](https://github.com/yhurynovich/senioren-launcher-nanny)
- **Fehler und Ideen:** Bitte eröffnen Sie ein [Issue](https://github.com/yhurynovich/senioren-launcher-nanny/issues) auf GitHub.
- **Autoren:** Die Mitwirkenden von Senioren Launcher.

## 🌐 Andere Sprachen
- [English](README.md)
- [Nederlands](README_NL.md)
- [Français](README_FR.md)
- [Italiano](README_IT.md)
- [Español](README_ES.md)
- [Türkçe](README_TR.md)
- [العربية](README_AR.md)
- [Русский](README_RU.md)

---

## 🙏 Danksagung
Senioren Launcher Nanny basiert auf **Senioren Beheerder** von **Amine ([cma58](https://github.com/cma58))**: [cma58/SeniorenBeheerder](https://github.com/cma58/SeniorenBeheerder). Das Dashboard, die Karte und die ersten Fernbefehle stammen aus dieser Arbeit. Dieser Fork, betreut von [Yury](https://github.com/yhurynovich), ergänzt den Telegram-Kanal, PIN-Unterstützung, Update-Hinweise und neun Sprachen. Danke, Amine!

---

## ❤️ Dieses Projekt unterstützen

Senioren Launcher Nanny ist und bleibt **100 % kostenlos und Open Source**. Wir finden, dass Sicherheit für ältere Menschen ein Recht ist und kein Luxus.

Finden Sie die App nützlich? Mit einer kleinen Spende unterstützen Sie die Weiterentwicklung. Jeder Beitrag wird sehr geschätzt!

[![Spenden über PayPal](https://img.shields.io/badge/Donate-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/ncp/payment/U42MC9YY623QA)

---
*Mit Sorgfalt entwickelt – für Ruhe und Sicherheit beim Senior wie bei der betreuenden Person.*
