# Senioren Launcher Nanny 🛡️

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/yhurynovich/senioren-launcher-nanny)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Android 6.0+](https://img.shields.io/badge/Android-6.0%2B-green.svg)](https://developer.android.com)

**🌐** [English](README.md) · [Nederlands](README_NL.md) · [Français](README_FR.md) · [Deutsch](README_DE.md) · **Italiano** · [Español](README_ES.md) · [Türkçe](README_TR.md) · [العربية](README_AR.md) · [Русский](README_RU.md)

Un'app Android moderna per familiari e assistenti: gestisce a distanza la sicurezza e l'uso del telefono di una persona anziana, con comandi inviati per SMS o Telegram.

**100% gratuita e open source: nessun tracciamento, nessun abbonamento, solo tranquillità per la famiglia.**

---

## ⚠️ Importante: due app che lavorano insieme

Questa è l'app **Senioren Launcher Nanny** (per chi assiste). Funziona **solo** insieme all'app **Senioren Launcher**, che va installata sul telefono dell'anziano.

*   **Senioren Launcher Nanny** (questo progetto): per chi assiste, per inviare i comandi e vedere lo stato.
*   **Senioren Launcher**: l'interfaccia semplificata per l'anziano, che riceve ed esegue i comandi.
    *   👉 **Scarica Senioren Launcher qui:** [https://github.com/yhurynovich/senioren-launcher-ru](https://github.com/yhurynovich/senioren-launcher-ru)

---

## 🌟 Funzioni disponibili (100%)

- **Schermata principale**: lo stato del telefono dell'anziano a colpo d'occhio.
- **Più anziani**: una sola app per più telefoni, ognuno con il proprio nome, foto, PIN, cifratura e canale. La barra in alto mostra quale telefono sta comandando; l'elenco mostra la batteria e l'ultima risposta di ciascuno.
- **Scheda Contatti**: veda e modifichi i contatti, le sveglie e i numeri bloccati sul telefono dell'anziano, scelga chi riceve l'SOS e invii la foto di un contatto (foto solo tramite Telegram). Chi riceve l'SOS si può cambiare solo con messaggi cifrati o tramite Telegram. Richiede un launcher più recente della versione 1.7.0.
- **Configurazione guidata**: autorizzazioni e numero di telefono in pochi passaggi.
- **Posizione**: mostra subito la posizione GPS sulla mappa (`#WAAR`).
- **Contatto rapido**: pulsanti diretti «Chiamami» e «Fai squillare» per trovare il telefono.
- **Controllo a distanza**:
    - Torcia (accesa / spenta / lampeggiante).
    - Messaggi mostrati direttamente sullo schermo dell'anziano.
    - Aggiornamento completo dello stato con un solo tocco.

## 📜 Comandi testati

| Comando | Azione |
| :--- | :--- |
| `#WAAR` | Mostra la posizione GPS attuale sulla mappa |
| `#STATUS` | Aggiorna batteria, volume e rete |
| `#BEL_TERUG` | Il telefono dell'anziano ti richiama automaticamente |
| `#ZOEK` | Fa suonare forte il telefono |
| `#LAMP ON/OFF` | Accende o spegne la torcia a distanza |
| `#BERICHT [testo]` | Mostra un messaggio sullo schermo dell'anziano |
| `#UPGRADE` | Installa l'ultima versione di Senioren Launcher sul telefono dell'anziano; la risposta dice quando è finito |

L'app invia i comandi con i loro nomi olandesi: Senioren Launcher li riconosce qualunque sia la lingua del telefono.

**PIN:** le versioni recenti di Senioren Launcher accettano i comandi che cambiano qualcosa solo con il PIN assistente davanti. Inserisci una sola volta il PIN impostato sul telefono dell'anziano in *Impostazioni → PIN assistente*; l'app lo aggiunge a ogni comando che cambia qualcosa, ma non a quelli che leggono soltanto informazioni (e lo ricorda quando lo cambi con «Cambia il PIN», esattamente 4 cifre). Solo le risposte dal numero dell'anziano aggiornano la schermata principale.

**Regole dei comandi (le stesse del launcher):** ogni comando inizia con `#`; un `#` scritto in un messaggio o nel nome di un'app viene inviato come `＃`, così non può avviare un altro comando; il launcher esegue al massimo 20 messaggi di comando all'ora e blocca per un'ora i comandi con PIN dopo 3 PIN sbagliati, quindi l'app si ferma a 20 e lo dice. Il volume della suoneria va da 0 a 10, come `#VOLUME` nel launcher.

## 📨 SMS o Telegram

I comandi possono arrivare al telefono dell'anziano **per SMS o tramite Telegram**; scegli in *Impostazioni → Canale per i comandi*. Le risposte tornano dallo stesso canale e aggiornano la schermata principale allo stesso modo.

- **Telegram:** accedi una volta con il tuo account Telegram (numero di telefono, codice inviato da Telegram e password se usi la verifica in due passaggi). L'app trova l'account Telegram dell'anziano dal suo numero di telefono e invia i comandi come messaggi privati; il launcher risponde nella stessa chat. Dopo l'invio, i comandi che contengono il PIN vengono eliminati dal tuo lato della chat (il launcher li elimina dal lato dell'anziano) e le risposte del launcher vengono segnate come lette.
- **Chi può inviare comandi:** Senioren Launcher esegue solo i comandi dei suoi **contatti SOS**. Accedi a Telegram con l'account del numero che è un contatto SOS sul telefono dell'anziano, e controlla che anche nel launcher l'accesso a Telegram sia attivo.
- **Alternativa automatica:** se Telegram non si può usare (accesso non effettuato, o numero dell'anziano non trovato su Telegram), il comando parte per SMS e l'app lo dice. Un comando Telegram che è solo lento non viene inviato di nuovo per SMS, così non può essere eseguito due volte.
- **Nessuna SIM necessaria** per il canale Telegram: Nanny funziona anche su un tablet.

**Compilare con Telegram:** metti le tue credenziali API di Telegram (da [my.telegram.org](https://my.telegram.org)) in `telegram.properties` nella cartella principale del progetto, nello stesso formato usato dal launcher (il file è ignorato da git):

```
apiId=123456
apiHash=your_api_hash
```

Senza quel file l'app si compila normalmente e funziona solo per SMS. La compilazione scarica TDLib (`libtdjson.so`, versione fissa, SHA-256 verificato), la stessa libreria di Telegram usata dal launcher.

## 🛠️ Tecnologie usate

- **Jetpack Compose**: per un'interfaccia veloce e fluida.
- **Material 3**: secondo gli standard di design più recenti di Google.
- **SharedPreferences**: per salvare i dati in modo sicuro sul dispositivo.
- **Osmdroid**: mappe rispettose della privacy, senza tracciamento di Google.
- **TDLib**: la libreria ufficiale di Telegram, per il canale Telegram.

## 🚀 Per iniziare

1.  **Sul telefono dell'anziano**: installa [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru).
2.  **Sul tuo telefono**: installa Senioren Launcher Nanny.
3.  **Autorizzazioni**: al primo avvio consenti l'accesso agli SMS e allo stato del telefono.
4.  **Configurazione**: inserisci il numero di telefono dell'anziano.
5.  **Facoltativo – Telegram**: in *Impostazioni → Canale per i comandi* scegli Telegram e accedi (vedi [SMS o Telegram](#-sms-o-telegram)).

---

## ℹ️ Informazioni

**Senioren Launcher Nanny** è l'app per chi assiste che accompagna [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru). Insieme permettono a familiari e assistenti di prendersi cura a distanza di una persona anziana: controllare lo stato del telefono, localizzarlo, farlo squillare o inviare un messaggio, con semplici SMS senza connessione a Internet, account o servizi cloud, oppure tramite Telegram quando è più comodo.

- **Scopo:** dare tranquillità a chi assiste e lasciare all'anziano un telefono semplice e familiare.
- **Privacy:** i comandi passano direttamente tra i due telefoni per SMS oppure, se scegli Telegram, dal tuo account Telegram (e quindi dai server di Telegram). Nessun nostro server, nessuna statistica, nessun tracciamento.
- **Licenza:** [GNU GPL-3.0](LICENSE). Puoi usarla, studiarla, modificarla e condividerla liberamente.
- **Codice sorgente:** [github.com/yhurynovich/senioren-launcher-nanny](https://github.com/yhurynovich/senioren-launcher-nanny)
- **Problemi e idee:** apri una [issue](https://github.com/yhurynovich/senioren-launcher-nanny/issues) su GitHub.
- **Autori:** i collaboratori di Senioren Launcher.

## 🌐 Altre lingue
- [English](README.md)
- [Nederlands](README_NL.md)
- [Français](README_FR.md)
- [Deutsch](README_DE.md)
- [Español](README_ES.md)
- [Türkçe](README_TR.md)
- [العربية](README_AR.md)
- [Русский](README_RU.md)

---

## 🙏 Ringraziamenti
Senioren Launcher Nanny si basa su **Senioren Beheerder**, creato da **Amine ([cma58](https://github.com/cma58))**: [cma58/SeniorenBeheerder](https://github.com/cma58/SeniorenBeheerder). La schermata principale, la mappa e i primi comandi a distanza vengono da quel lavoro. Questo fork, curato da [Yury](https://github.com/yhurynovich), aggiunge il canale Telegram, il supporto del PIN, gli avvisi di aggiornamento e nove lingue. Grazie, Amine!

---

## ❤️ Sostieni il progetto

Senioren Launcher Nanny è e resterà **100% gratuita e open source**. Crediamo che la sicurezza degli anziani sia un diritto, non un lusso.

L'app ti è utile? Valuta una piccola donazione per sostenerne lo sviluppo. Ogni contributo è molto apprezzato!

[![Dona con PayPal](https://img.shields.io/badge/Dona-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/ncp/payment/U42MC9YY623QA)

---
*Fatta con cura, per la tranquillità e la sicurezza dell'anziano e di chi lo assiste.*
