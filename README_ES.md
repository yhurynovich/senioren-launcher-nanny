# Senioren Launcher Nanny 🛡️

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/yhurynovich/senioren-launcher-nanny)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Android 6.0+](https://img.shields.io/badge/Android-6.0%2B-green.svg)](https://developer.android.com)

**🌐** [English](README.md) · [Nederlands](README_NL.md) · [Français](README_FR.md) · [Deutsch](README_DE.md) · [Italiano](README_IT.md) · **Español** · [Türkçe](README_TR.md) · [العربية](README_AR.md) · [Русский](README_RU.md)

Una app de Android moderna para familiares y cuidadores: gestiona a distancia la seguridad y el uso del teléfono de una persona mayor, con comandos enviados por SMS o Telegram.

**100 % gratuita y de código abierto: sin rastreo, sin suscripciones, solo tranquilidad para la familia.**

---

## ⚠️ Importante: dos apps que trabajan juntas

Esta es la app **Senioren Launcher Nanny** (para quien cuida). Funciona **solo** junto con la app **Senioren Launcher**, que debe estar instalada en el teléfono de la persona mayor.

*   **Senioren Launcher Nanny** (este proyecto): para quien cuida, para enviar comandos y ver el estado.
*   **Senioren Launcher**: la interfaz simplificada para la persona mayor, que recibe y ejecuta los comandos.
    *   👉 **Descarga Senioren Launcher aquí:** [https://github.com/yhurynovich/senioren-launcher-ru](https://github.com/yhurynovich/senioren-launcher-ru)

---

## 🌟 Funciones disponibles (100 %)

- **Pantalla principal**: el estado del teléfono de la persona mayor de un vistazo.
- **Varias personas mayores**: una sola app para varios teléfonos, cada uno con su nombre, foto, PIN, cifrado y canal. La barra de arriba muestra qué teléfono está controlando; la lista muestra la batería y la última respuesta de cada uno.
- **Pestaña Contactos**: vea y cambie los contactos, alarmas y números bloqueados del teléfono de la persona mayor, elija quién recibe el SOS y envíe la foto de un contacto (fotos solo por Telegram). Quién recibe el SOS solo se puede cambiar con mensajes cifrados o por Telegram. Necesita un launcher posterior a la versión 1.7.0.
- **Asistente de configuración**: permisos y número de teléfono en pocos pasos.
- **Ubicación**: muestra al momento la posición GPS en el mapa (`#WAAR`).
- **Contacto rápido**: botones directos «Llámame» y «Hacer sonar» para encontrar el teléfono.
- **Control a distancia**:
    - Linterna (encendida / apagada / intermitente).
    - Mensajes que aparecen directamente en la pantalla de la persona mayor.
    - Actualización completa del estado con un solo toque.

## 📜 Comandos probados

| Comando | Acción |
| :--- | :--- |
| `#WAAR` | Muestra la posición GPS actual en el mapa |
| `#STATUS` | Actualiza la batería, el volumen y la red |
| `#BEL_TERUG` | El teléfono de la persona mayor te llama automáticamente |
| `#ZOEK` | Hace sonar fuerte el teléfono |
| `#LAMP ON/OFF` | Enciende o apaga la linterna a distancia |
| `#BERICHT [texto]` | Muestra un mensaje en la pantalla de la persona mayor |
| `#UPGRADE` | Instala la última versión de Senioren Launcher en el teléfono de la persona mayor; la respuesta avisa cuando ha terminado |

La app envía los comandos con sus nombres en neerlandés: Senioren Launcher los reconoce sea cual sea el idioma del teléfono.

**PIN:** las versiones recientes de Senioren Launcher solo aceptan los comandos que cambian algo si llevan delante el PIN del ayudante. Escribe una sola vez el PIN configurado en el teléfono de la persona mayor en *Ajustes → PIN del ayudante*; la app lo añade a cada comando que cambia algo, pero no a los que solo leen información (y lo recuerda cuando lo cambias con «Cambiar el PIN», exactamente 4 cifras). Solo las respuestas del número de la persona mayor actualizan la pantalla principal.

**Reglas de los comandos (las mismas que en el launcher):** cada comando empieza por `#`; un `#` escrito en un mensaje o en el nombre de una app se envía como `＃`, para que no pueda iniciar otro comando; el launcher ejecuta como máximo 20 mensajes de comando por hora y bloquea durante una hora los comandos con PIN tras 3 PIN incorrectos, así que la app se detiene en 20 y lo indica. El volumen del timbre va de 0 a 10, como `#VOLUME` en el launcher.

## 📨 SMS o Telegram

Los comandos pueden llegar al teléfono de la persona mayor **por SMS o por Telegram**; elige en *Ajustes → Canal de los comandos*. Las respuestas vuelven por el mismo canal y actualizan la pantalla principal de la misma forma.

- **Telegram:** inicia sesión una vez con tu propia cuenta de Telegram (número de teléfono, código enviado por Telegram y contraseña si usas la verificación en dos pasos). La app encuentra la cuenta de Telegram de la persona mayor por su número de teléfono y envía los comandos como mensajes privados; el launcher responde en el mismo chat. Tras el envío, los comandos que contienen el PIN se borran de tu lado del chat (el launcher los borra del lado de la persona mayor) y las respuestas del launcher se marcan como leídas.
- **Quién puede enviar comandos:** Senioren Launcher solo ejecuta comandos de sus **contactos SOS**. Inicia sesión en Telegram con la cuenta del número que es contacto SOS en el teléfono de la persona mayor, y comprueba que en el launcher también se haya iniciado sesión en Telegram.
- **Alternativa automática:** si no se puede usar Telegram (sesión no iniciada, o número de la persona mayor no encontrado en Telegram), el comando se envía por SMS y la app lo indica. Un comando de Telegram que solo va lento no se vuelve a enviar por SMS, para que no se ejecute dos veces.
- **No hace falta tarjeta SIM** para el canal de Telegram: Nanny también funciona en una tableta.

**Compilar con Telegram:** pon tus credenciales de la API de Telegram (de [my.telegram.org](https://my.telegram.org)) en `telegram.properties`, en la carpeta raíz del proyecto, con el mismo formato que usa el launcher (git ignora ese archivo):

```
apiId=123456
apiHash=your_api_hash
```

Sin ese archivo, la app se compila normalmente y funciona solo por SMS. La compilación descarga TDLib (`libtdjson.so`, versión fija, SHA-256 comprobado), la misma biblioteca de Telegram que usa el launcher.

## 🛠️ Tecnologías usadas

- **Jetpack Compose**: para una interfaz rápida y fluida.
- **Material 3**: según los estándares de diseño más recientes de Google.
- **SharedPreferences**: para guardar los datos de forma segura en el dispositivo.
- **Osmdroid**: mapas respetuosos con la privacidad, sin rastreo de Google.
- **TDLib**: la biblioteca oficial de Telegram, para el canal de Telegram.

## 🚀 Primeros pasos

1.  **En el teléfono de la persona mayor**: instala [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru).
2.  **En tu teléfono**: instala Senioren Launcher Nanny.
3.  **Permisos**: en el primer inicio, permite el acceso a los SMS y al estado del teléfono.
4.  **Configuración**: escribe el número de teléfono de la persona mayor.
5.  **Opcional – Telegram**: en *Ajustes → Canal de los comandos*, elige Telegram e inicia sesión (consulta [SMS o Telegram](#-sms-o-telegram)).

---

## ℹ️ Acerca de

**Senioren Launcher Nanny** es la app para cuidadores que acompaña a [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru). Juntas permiten a familiares y cuidadores cuidar a distancia de una persona mayor: consultar el estado del teléfono, localizarlo, hacerlo sonar o enviar un mensaje, con simples SMS, sin conexión a Internet, cuentas ni servicios en la nube, o por Telegram cuando resulte más cómodo.

- **Objetivo:** dar tranquilidad a quien cuida y dejar a la persona mayor un teléfono sencillo y familiar.
- **Privacidad:** los comandos van directamente de un teléfono al otro por SMS o, si eliges Telegram, a través de tu propia cuenta de Telegram (y por tanto de los servidores de Telegram). Sin servidores nuestros, sin estadísticas, sin rastreadores.
- **Licencia:** [GNU GPL-3.0](LICENSE). Puedes usarla, estudiarla, modificarla y compartirla libremente.
- **Código fuente:** [github.com/yhurynovich/senioren-launcher-nanny](https://github.com/yhurynovich/senioren-launcher-nanny)
- **Errores e ideas:** abre una [issue](https://github.com/yhurynovich/senioren-launcher-nanny/issues) en GitHub.
- **Autores:** los colaboradores de Senioren Launcher.

## 🌐 Otros idiomas
- [English](README.md)
- [Nederlands](README_NL.md)
- [Français](README_FR.md)
- [Deutsch](README_DE.md)
- [Italiano](README_IT.md)
- [Türkçe](README_TR.md)
- [العربية](README_AR.md)
- [Русский](README_RU.md)

---

## 🙏 Agradecimientos
Senioren Launcher Nanny se basa en **Senioren Beheerder**, creada por **Amine ([cma58](https://github.com/cma58))**: [cma58/SeniorenBeheerder](https://github.com/cma58/SeniorenBeheerder). La pantalla principal, el mapa y los primeros comandos a distancia vienen de ese trabajo. Este fork, mantenido por [Yury](https://github.com/yhurynovich), añade el canal de Telegram, la compatibilidad con el PIN, los avisos de actualización y nueve idiomas. ¡Gracias, Amine!

---

## ❤️ Apoya este proyecto

Senioren Launcher Nanny es y seguirá siendo **100 % gratuita y de código abierto**. Creemos que la seguridad de las personas mayores es un derecho, no un lujo.

¿Te resulta útil la app? Piensa en hacer una pequeña donación para apoyar su desarrollo. ¡Agradecemos mucho cada contribución!

[![Donar con PayPal](https://img.shields.io/badge/Donar-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/ncp/payment/U42MC9YY623QA)

---
*Hecha con cuidado, para la tranquilidad y la seguridad de la persona mayor y de quien la cuida.*
