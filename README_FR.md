# Senioren Launcher Nanny 🛡️

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/yhurynovich/senioren-launcher-nanny)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Android 6.0+](https://img.shields.io/badge/Android-6.0%2B-green.svg)](https://developer.android.com)

**🌐** [English](README.md) · [Nederlands](README_NL.md) · **Français** · [Deutsch](README_DE.md) · [Italiano](README_IT.md) · [Español](README_ES.md) · [Türkçe](README_TR.md) · [العربية](README_AR.md) · [Русский](README_RU.md)

Une application Android moderne et complète qui permet aux aidants de gérer à distance la sécurité et l'utilisation du téléphone d'une personne âgée, grâce à un système de commandes fiable par SMS ou par Telegram.

**100 % gratuite et open source – sans traceurs, sans abonnement, simplement la tranquillité d'esprit pour la famille.**

---

## ⚠️ Important : l'écosystème

Cette application est **Senioren Launcher Nanny** (pour l'aidant) et fait partie d'un écosystème. Elle fonctionne **uniquement** avec l'application **Senioren Launcher**, qui doit être installée sur le téléphone de la personne âgée.

*   **Senioren Launcher Nanny** (ce dépôt) : pour l'aidant, afin d'envoyer des commandes et de consulter l'état du téléphone.
*   **Senioren Launcher** : l'interface simplifiée pour la personne âgée, qui reçoit et exécute les commandes.
    *   👉 **Télécharger / voir Senioren Launcher ici :** [https://github.com/yhurynovich/senioren-launcher-ru](https://github.com/yhurynovich/senioren-launcher-ru)

---

## 🌟 Fonctionnalités opérationnelles (100 %)

- **Tableau de bord** : état du téléphone de la personne âgée en temps réel.
- **Plusieurs seniors** : une seule application pour plusieurs téléphones, chacun avec son nom, sa photo, son PIN, son chiffrement et son canal. La barre du haut indique le téléphone que vous commandez ; la liste montre la batterie et la dernière réponse de chacun.
- **Onglet Contacts** : consultez et modifiez les contacts, les réveils et les numéros bloqués du téléphone du senior, choisissez qui reçoit le SOS et envoyez la photo d'un contact (photos par Telegram seulement). Qui reçoit le SOS ne peut être modifié que par message chiffré ou par Telegram. Nécessite un launcher plus récent que la version 1.7.0.
- **Assistant de configuration** : réglage rapide des autorisations et du numéro de téléphone.
- **Localisation** : affichage immédiat de la position GPS sur la carte (`#WAAR`).
- **Interaction rapide** : boutons directs « Rappelez-moi » et « Trouver le téléphone (sonnerie) ».
- **Contrôle à distance** :
    - Lampe torche (allumer / éteindre / clignoter).
    - Affichage de messages directement sur l'écran de la personne âgée.
    - Synchronisation complète de l'état en un seul geste.

## 📜 Commandes testées

| Commande | Action |
| :--- | :--- |
| `#WAAR` | Affiche la position GPS actuelle sur la carte |
| `#STATUS` | Met à jour la batterie, le volume et le réseau |
| `#BEL_TERUG` | Le téléphone de la personne âgée vous rappelle automatiquement |
| `#ZOEK` | Émet un signal sonore puissant sur l'appareil |
| `#LAMP ON/OFF` | Allume ou éteint la lampe torche à distance |
| `#BERICHT [texte]` | Affiche un message sur l'écran de la personne âgée |
| `#UPGRADE` | Installe la dernière version de Senioren Launcher sur le téléphone de la personne âgée ; la réponse indique quand c'est terminé |

Les noms des commandes restent en néerlandais : c'est ainsi que Senioren Launcher les reconnaît, quelle que soit la langue du téléphone.

**PIN :** les versions récentes de Senioren Launcher n'acceptent les commandes qui modifient quelque chose qu'avec le PIN de l'aidant devant. Saisissez une seule fois le PIN défini sur le téléphone de la personne âgée dans *Paramètres → PIN de l'aidant* ; l'application l'ajoute à chaque commande qui modifie quelque chose, mais pas aux commandes qui ne font que lire des informations (et le mémorise quand vous le changez avec « Modifier le code PIN », exactement 4 chiffres). Seules les réponses venant du numéro de la personne âgée mettent à jour le tableau de bord.

**Règles des commandes (les mêmes que dans le launcher) :** chaque commande commence par `#` ; un `#` saisi dans un message ou un nom d'application est envoyé sous la forme `＃`, pour qu'il ne puisse pas lancer une autre commande ; le launcher traite au plus 20 messages de commande par heure et bloque les commandes avec PIN pendant une heure après 3 PIN erronés, l'application s'arrête donc à 20 et le signale. Le volume de la sonnerie se règle sur une échelle de 0 à 10, comme `#VOLUME` dans le launcher.

## 📨 SMS ou Telegram

Les commandes peuvent être envoyées au téléphone de la personne âgée **par SMS ou par Telegram** ; choisissez dans *Paramètres → Canal des commandes*. Les réponses reviennent par le même canal et mettent à jour le tableau de bord de la même façon.

- **Telegram :** connectez-vous une fois avec votre propre compte Telegram (numéro de téléphone, code envoyé par Telegram, et mot de passe si vous utilisez la validation en deux étapes). L'application trouve le compte Telegram de la personne âgée grâce à son numéro de téléphone et envoie les commandes en messages privés ; le launcher répond dans la même conversation. Les commandes contenant le PIN sont supprimées de votre côté de la conversation après l'envoi (le launcher les supprime du côté de la personne âgée), et les réponses du launcher sont marquées comme lues.
- **Qui peut envoyer des commandes :** Senioren Launcher n'exécute que les commandes de ses **contacts SOS**. Connectez-vous à Telegram avec le compte du numéro enregistré comme contact SOS sur le téléphone de la personne âgée, et vérifiez que Telegram est aussi connecté dans le launcher.
- **Solution de repli :** si Telegram ne peut pas être utilisé (pas connecté, ou numéro de la personne âgée introuvable sur Telegram), la commande part par SMS et l'application l'indique. Une commande Telegram simplement lente n'est pas renvoyée par SMS, pour qu'elle ne s'exécute pas deux fois.
- **Pas besoin de carte SIM** pour le canal Telegram : Nanny fonctionne aussi sur une tablette.

**Compiler avec Telegram :** placez vos identifiants de l'API Telegram (obtenus sur [my.telegram.org](https://my.telegram.org)) dans `telegram.properties` à la racine du dépôt, au même format que pour le launcher (le fichier est ignoré par git) :

```
apiId=123456
apiHash=votre_api_hash
```

Sans ce fichier, l'application se compile normalement et fonctionne uniquement par SMS. La compilation télécharge TDLib (`libtdjson.so`, version fixée, SHA-256 vérifié), la même bibliothèque Telegram que celle du launcher.

## 🛠️ Technologies utilisées

- **Jetpack Compose** : pour une interface rapide et fluide.
- **Material 3** : selon les dernières règles de design de Google.
- **SharedPreferences** : pour un stockage local sûr.
- **Osmdroid** : des cartes respectueuses de la vie privée, sans suivi par Google.
- **TDLib** : la bibliothèque officielle de Telegram, pour le canal Telegram.

## 🚀 Pour commencer

1.  **Installation chez la personne âgée** : installez [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru) sur son téléphone.
2.  **Installation de Senioren Launcher Nanny** : installez cette application sur votre propre téléphone.
3.  **Autorisations** : accordez l'accès aux SMS et à l'état du téléphone au premier lancement.
4.  **Configuration** : saisissez le numéro de la personne âgée dans l'assistant.
5.  **Facultatif – Telegram** : dans *Paramètres → Canal des commandes*, choisissez Telegram et connectez-vous (voir [SMS ou Telegram](#-sms-ou-telegram)).

---

## ℹ️ À propos

**Senioren Launcher Nanny** est l'application compagnon de [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru) pour les aidants. Ensemble, elles permettent à la famille et aux aidants de veiller à distance sur un proche âgé : consulter l'état du téléphone, le localiser, le faire sonner ou envoyer un message, par simple SMS sans connexion Internet, compte ni service cloud, ou par Telegram quand c'est plus pratique.

- **Objectif :** offrir la tranquillité d'esprit aux aidants tout en laissant aux personnes âgées un téléphone simple et familier.
- **Vie privée :** les commandes passent directement entre les deux téléphones par SMS ou, si vous choisissez Telegram, par votre propre compte Telegram (et donc par les serveurs de Telegram). Aucun serveur à nous, aucune statistique, aucun traceur.
- **Licence :** [GNU GPL-3.0](LICENSE). Vous êtes libre de l'utiliser, de l'étudier, de la modifier et de la partager.
- **Code source :** [github.com/yhurynovich/senioren-launcher-nanny](https://github.com/yhurynovich/senioren-launcher-nanny)
- **Bogues et idées :** ouvrez une [issue](https://github.com/yhurynovich/senioren-launcher-nanny/issues) sur GitHub.
- **Auteurs :** les contributeurs de Senioren Launcher.

## 🌐 Autres langues
- [English](README.md)
- [Nederlands](README_NL.md)
- [Deutsch](README_DE.md)
- [Italiano](README_IT.md)
- [Español](README_ES.md)
- [Türkçe](README_TR.md)
- [العربية](README_AR.md)
- [Русский](README_RU.md)

---

## 🙏 Remerciements
Senioren Launcher Nanny est basé sur **Senioren Beheerder**, créé par **Amine ([cma58](https://github.com/cma58))** : [cma58/SeniorenBeheerder](https://github.com/cma58/SeniorenBeheerder). Le tableau de bord, la carte et les premières commandes à distance viennent de ce travail. Ce fork, maintenu par [Yury](https://github.com/yhurynovich), ajoute le canal Telegram, la prise en charge du NIP, les avis de mise à jour et neuf langues. Merci, Amine !

---

## ❤️ Soutenir ce projet

Senioren Launcher Nanny est et restera **100 % gratuite et open source**. Nous pensons que la sécurité des personnes âgées est un droit, pas un luxe.

L'application vous est utile ? Pensez à faire un petit don pour soutenir son développement. Chaque contribution est très appréciée !

[![Faire un don via PayPal](https://img.shields.io/badge/Donate-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/ncp/payment/U42MC9YY623QA)

---
*Développée avec soin, pour la tranquillité et la sécurité de la personne âgée comme de l'aidant.*
