# Senioren Launcher Nanny 🛡️

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/yhurynovich/senioren-launcher-nanny)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Android 6.0+](https://img.shields.io/badge/Android-6.0%2B-green.svg)](https://developer.android.com)

**🌐** [English](README.md) · [Nederlands](README_NL.md) · [Français](README_FR.md) · [Deutsch](README_DE.md) · [Italiano](README_IT.md) · [Español](README_ES.md) · **Türkçe** · [العربية](README_AR.md) · [Русский](README_RU.md)

Bakım verenlerin yaşlı bir yakınlarının güvenliğini ve telefon kullanımını uzaktan yönetmesi için tasarlanmış güçlü ve modern bir Android uygulaması; SMS veya Telegram üzerinden güvenilir bir komut sistemiyle çalışır.

**%100 ücretsiz ve açık kaynak – izleyici yok, abonelik yok, sadece aile için gönül rahatlığı.**

---

## ⚠️ Önemli: Ekosistem

Bu uygulama **Senioren Launcher Nanny**'dir (bakım veren için) ve bir ekosistemin parçasıdır. **Yalnızca** yaşlı kişinin telefonunda yüklü olması gereken **Senioren Launcher** uygulamasıyla birlikte çalışır.

*   **Senioren Launcher Nanny** (bu depo): Bakım veren için; komut göndermek ve durumu görmek için.
*   **Senioren Launcher**: Yaşlı kişi için sadeleştirilmiş arayüz; komutları alır ve çalıştırır.
    *   👉 **Senioren Launcher'ı buradan indirin / inceleyin:** [https://github.com/yhurynovich/senioren-launcher-ru](https://github.com/yhurynovich/senioren-launcher-ru)

---

## 🌟 Çalışan Özellikler (%100)

- **Pano**: Yaşlı kişinin telefonunun anlık durumu.
- **Birden fazla yakın**: birkaç telefon için tek uygulama; her birinin kendi adı, fotoğrafı, PIN'i, şifrelemesi ve kanalı vardır. Üstteki çubuk kimin telefonunu yönettiğinizi gösterir; listede herkesin pili ve son yanıtı görünür.
- **Kişiler sekmesi**: yakınınızın telefonundaki kişileri, alarmları ve engellenen numaraları görün ve değiştirin, SOS'u kimin alacağını seçin ve bir kişinin fotoğrafını gönderin (fotoğraflar yalnızca Telegram ile). SOS'u kimin alacağı yalnızca şifreli olarak veya Telegram ile değiştirilebilir. Launcher 1.8.0 veya daha yenisi gerekir.
- **Kurulum Sihirbazı**: İzinlerin ve telefon numarasının hızlı ayarlanması.
- **Konum İsteği**: GPS konumunun harita üzerinde anında gösterilmesi (`#WAAR`).
- **Hızlı Etkileşim**: "Beni geri ara" ve "Telefonu bul (çaldır)" için doğrudan düğmeler.
- **Uzaktan Kontrol**:
    - El feneri (aç / kapat / yanıp sön).
    - Mesajları doğrudan yaşlı kişinin ekranında gösterme.
    - Tek dokunuşla tam durum eşitlemesi.

## 📜 Test Edilmiş Komutlar

| Komut | İşlem |
| :--- | :--- |
| `#WAAR` | Güncel GPS konumunu haritada gösterir |
| `#STATUS` | Pil, ses düzeyi ve ağ bilgilerini günceller |
| `#BEL_TERUG` | Yaşlı kişinin telefonu sizi otomatik olarak geri arar |
| `#ZOEK` | Cihazda yüksek sesli bir uyarı çalar |
| `#LAMP ON/OFF` | El fenerini uzaktan açar veya kapatır |
| `#BERICHT [metin]` | Yaşlı kişinin ekranında bir mesaj gösterir |
| `#UPGRADE` | Yaşlı kişinin telefonuna Senioren Launcher'ın en yeni sürümünü yükler; yanıt ne zaman bittiğini bildirir |

Komut adları Felemenkçe kalır: Senioren Launcher onları telefonun dili ne olursa olsun bu şekilde tanır.

**PIN:** Senioren Launcher'ın yeni sürümleri, bir şeyi değiştiren komutları yalnızca önünde yardımcı PIN'i varsa kabul eder. Yaşlı kişinin telefonunda belirlenen PIN'i bir kez *Ayarlar → Yardımcı PIN'i* bölümüne girin; uygulama onu bir şeyi değiştiren her komutun önüne ekler, yalnızca bilgi okuyan komutlara eklemez (ve "PIN kodunu değiştir" ile değiştirdiğinizde yenisini hatırlar – tam olarak 4 rakam). Panoyu yalnızca yaşlı kişinin numarasından gelen yanıtlar günceller.

**Komut kuralları (launcher ile aynı):** her komut `#` ile başlar; bir mesajın veya uygulama adının içine yazılan `#`, başka bir komut başlatamaması için `＃` olarak gönderilir; launcher saatte en fazla 20 komut mesajı işler ve 3 yanlış PIN'den sonra PIN'li komutları bir saat engeller, bu yüzden uygulama 20'de durur ve bunu bildirir. Zil sesi düzeyi, launcher'daki `#VOLUME` gibi 0–10 ölçeğinde ayarlanır.

## 📨 SMS veya Telegram

Komutlar yaşlı kişinin telefonuna **SMS ile veya Telegram üzerinden** gidebilir; bunu *Ayarlar → Komut kanalı* bölümünden seçin. Yanıtlar aynı kanaldan geri gelir ve panoyu aynı şekilde günceller.

- **Telegram:** Kendi Telegram hesabınızla bir kez oturum açın (telefon numarası, Telegram'ın gönderdiği kod ve iki adımlı doğrulama kullanıyorsanız şifreniz). Uygulama, yaşlı kişinin Telegram hesabını telefon numarasıyla bulur ve komutları özel mesaj olarak gönderir; launcher aynı sohbette yanıt verir. PIN içeren komutlar gönderildikten sonra sohbetin sizin tarafınızdan silinir (launcher onları yaşlı kişinin tarafından siler) ve launcher'ın yanıtları okundu olarak işaretlenir.
- **Kimler komut gönderebilir:** Senioren Launcher yalnızca **SOS kişilerinden** gelen komutları çalıştırır. Telegram'da, yaşlı kişinin telefonunda SOS kişisi olarak kayıtlı numaranın hesabıyla oturum açın ve launcher'da da Telegram oturumunun açık olduğundan emin olun.
- **Yedek yol:** Telegram kullanılamıyorsa (oturum açılmamışsa veya yaşlı kişinin numarası Telegram'da bulunamıyorsa) komut SMS ile gider ve uygulama bunu bildirir. Yalnızca yavaş olan bir Telegram komutu SMS ile yeniden gönderilmez; böylece iki kez çalışmaz.
- Telegram kanalı için **SIM kart gerekmez**, bu yüzden Nanny tablette de çalışır.

**Telegram ile derleme:** Telegram API bilgilerinizi ([my.telegram.org](https://my.telegram.org) adresinden) deponun kök klasöründeki `telegram.properties` dosyasına, launcher ile aynı biçimde koyun (dosya git tarafından yok sayılır):

```
apiId=123456
apiHash=api_hash_degeriniz
```

Bu dosya olmadan uygulama normal şekilde derlenir ve yalnızca SMS ile çalışır. Derleme, TDLib'i (`libtdjson.so`, sabit sürüm, SHA-256 kontrollü) indirir; bu, launcher'daki Telegram kütüphanesinin aynısıdır.

## 🛠️ Kullanılan Teknolojiler

- **Jetpack Compose**: Hızlı ve akıcı bir kullanıcı deneyimi için.
- **Material 3**: Google'ın güncel tasarım standartlarına uygun.
- **SharedPreferences**: Güvenli yerel depolama için.
- **Osmdroid**: Google takibi olmadan gizliliğe saygılı haritalar.
- **TDLib**: Telegram kanalı için resmî Telegram kütüphanesi.

## 🚀 Başlarken

1.  **Yaşlı kişinin telefonuna kurulum**: [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru) uygulamasını yaşlı kişinin telefonuna yükleyin.
2.  **Senioren Launcher Nanny kurulumu**: Bu uygulamayı kendi telefonunuza yükleyin.
3.  **İzinler**: İlk açılışta SMS'e ve telefon durumuna erişim izni verin.
4.  **Yapılandırma**: Sihirbazda yaşlı kişinin telefon numarasını girin.
5.  **İsteğe bağlı – Telegram**: *Ayarlar → Komut kanalı* bölümünde Telegram'ı seçin ve oturum açın (bkz. [SMS veya Telegram](#-sms-veya-telegram)).

---

## ℹ️ Hakkında

**Senioren Launcher Nanny**, [Senioren Launcher](https://github.com/yhurynovich/senioren-launcher-ru) için bakım verenlere yönelik yardımcı uygulamadır. İkisi birlikte, aile üyelerinin ve bakım verenlerin yaşlı bir yakınla uzaktan ilgilenmesini sağlar: telefonun durumunu kontrol etmek, yerini bulmak, çaldırmak veya mesaj göndermek – internet bağlantısı, hesap ya da bulut hizmeti gerektirmeyen düz SMS ile veya daha uygunsa Telegram ile.

- **Amaç:** Bakım verenlere gönül rahatlığı sağlarken yaşlıların basit ve alışık oldukları bir telefonu kullanmaya devam etmesi.
- **Gizlilik:** Komutlar iki telefon arasında doğrudan SMS ile ya da Telegram'ı seçerseniz kendi Telegram hesabınız üzerinden (dolayısıyla Telegram sunucuları aracılığıyla) gider. Kendi sunucumuz yok, analiz yok, izleyici yok.
- **Lisans:** [GNU GPL-3.0](LICENSE). Uygulamayı özgürce kullanabilir, inceleyebilir, değiştirebilir ve paylaşabilirsiniz.
- **Kaynak kodu:** [github.com/yhurynovich/senioren-launcher-nanny](https://github.com/yhurynovich/senioren-launcher-nanny)
- **Hatalar ve fikirler:** Lütfen GitHub'da bir [issue](https://github.com/yhurynovich/senioren-launcher-nanny/issues) açın.
- **Yazarlar:** Senioren Launcher katkıda bulunanları.

## 🌐 Diğer diller
- [English](README.md)
- [Nederlands](README_NL.md)
- [Français](README_FR.md)
- [Deutsch](README_DE.md)
- [Italiano](README_IT.md)
- [Español](README_ES.md)
- [العربية](README_AR.md)
- [Русский](README_RU.md)

---

## 🙏 Teşekkürler
Senioren Launcher Nanny, **Amine ([cma58](https://github.com/cma58))** tarafından geliştirilen **Senioren Beheerder** uygulamasına dayanır: [cma58/SeniorenBeheerder](https://github.com/cma58/SeniorenBeheerder). Gösterge paneli, harita ve ilk uzaktan komutlar bu çalışmadan gelir. [Yury](https://github.com/yhurynovich) tarafından sürdürülen bu fork; Telegram kanalı, PIN desteği, güncelleme bildirimleri ve dokuz dil ekler. Teşekkürler, Amine!

---

## ❤️ Bu projeyi destekleyin

Senioren Launcher Nanny **%100 ücretsiz ve açık kaynaktır** ve öyle kalacaktır. Yaşlıların güvenliğinin bir lüks değil, bir hak olduğuna inanıyoruz.

Uygulamayı faydalı buldunuz mu? Geliştirmeyi desteklemek için küçük bir bağış yapmayı düşünün. Her katkı için çok teşekkür ederiz!

[![PayPal ile bağış yapın](https://img.shields.io/badge/Donate-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/ncp/payment/U42MC9YY623QA)

---
*Hem yaşlı kişinin hem de bakım verenin huzuru ve güvenliği için özenle geliştirildi.*
