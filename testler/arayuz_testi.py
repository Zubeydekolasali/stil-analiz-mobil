# arayuz_testi.py - Emülatörde uçtan uca arayüz testi (adb + uiautomator)
"""
Uygulamayı açar; Profil ekranında profili elle düzenler (Room'a kayıt düşer), QR stil kartını açar,
Öneriler (Günlük/Ofis/Gece, detay, kombinler), Analiz (ölçü) ve Keşfet (filtre, trend ayrıntısı)
akışlarını dener ve her adımda ekran görüntüsü alır.
Çalıştırma (Anaconda Prompt): python arayuz_testi.py
Çıktı: testler/ekran_goruntuleri/ klasöründe PNG'ler ve testler/arayuz_testi_sonuc.txt
"""
import os
import re
import subprocess
import time
import xml.etree.ElementTree as ET
from pathlib import Path

ADB = str(Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk" / "platform-tools" / "adb.exe")
KLASOR = Path(__file__).parent / "ekran_goruntuleri"
KLASOR.mkdir(exist_ok=True)
SONUC = []


def adb(*arg, cikti=False):
    r = subprocess.run([ADB, *arg], capture_output=True)
    return r.stdout if cikti else r.returncode


def ekran(ad):
    (KLASOR / f"{ad}.png").write_bytes(adb("exec-out", "screencap", "-p", cikti=True))


def dugumler():
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    xml = adb("exec-out", "cat", "/sdcard/ui.xml", cikti=True).decode("utf-8", "ignore")
    return list(ET.fromstring(xml[xml.find("<"):]).iter("node"))


def bul(metin, tam=True):
    for n in dugumler():
        t = n.get("text", "") or n.get("content-desc", "")
        t, m = t.casefold(), metin.casefold()
        if (t == m) if tam else (m in t):
            x1, y1, x2, y2 = map(int, re.findall(r"\d+", n.get("bounds")))
            return (x1 + x2) // 2, (y1 + y2) // 2
    return None


def bekle_bul(metin, tam=True, sure=30):
    """Yavaş açılışlarda (ilk kurulum, yazılımsal grafik) öğe görünene kadar bekler."""
    bitis = time.time() + sure
    while time.time() < bitis:
        # Emülatör yeni açıldığında Android'in kendi "yanıt vermiyor" uyarısı çıkabilir: "Wait" ile kapat
        uyari = bul("Wait") or bul("Bekle")
        if uyari is not None and bul(metin, tam) is None:
            adb("shell", "input", "tap", str(uyari[0]), str(uyari[1]))
            time.sleep(1.5)
        yer = bul(metin, tam)
        if yer is not None:
            return yer
        time.sleep(1.5)
    return None


def dokun(metin, tam=True, bekle=1.5, zorunlu=True):
    yer = bekle_bul(metin, tam)
    if yer is None:
        SONUC.append(f"BULUNAMADI: '{metin}'")
        if zorunlu:
            raise RuntimeError(metin)
        return False
    adb("shell", "input", "tap", str(yer[0]), str(yer[1]))
    time.sleep(bekle)
    return True


def kaydir(kez=3):
    """Sayfayı aşağı kaydırır (Tercihlerim kartı eklendiği için kayıtlar daha aşağıda)."""
    for _ in range(kez):
        adb("shell", "input", "swipe", "540", "1700", "540", "700", "400")
        time.sleep(1)


def kontrol(ad, kosul):
    SONUC.append(f"{'GEÇTİ' if kosul else 'KALDI'}  {ad}")


def menu(metin, bekle=3):
    """Alt menüdeki öğeye dokunur (aynı yazı sayfada da olabilir: en alttaki seçilir)."""
    bitis = time.time() + 30
    while time.time() < bitis:
        adaylar = []
        for n in dugumler():
            if (n.get("text", "") or n.get("content-desc", "")) == metin:
                x1, y1, x2, y2 = map(int, re.findall(r"\d+", n.get("bounds")))
                adaylar.append(((x1 + x2) // 2, (y1 + y2) // 2))
        if adaylar:
            x, y = max(adaylar, key=lambda a: a[1])
            adb("shell", "input", "tap", str(x), str(y))
            time.sleep(bekle)
            return True
        time.sleep(1.5)
    SONUC.append(f"BULUNAMADI (menü): '{metin}'")
    raise RuntimeError(metin)


def kaydir_bul(metin, tam=True, en_fazla=8):
    """Öğe görünene kadar sayfayı aşağı kaydırır."""
    for _ in range(en_fazla):
        yer = bul(metin, tam)
        if yer is not None:
            return yer
        kaydir(1)
    return bul(metin, tam)


def basa_don(kez=5):
    for _ in range(kez):
        adb("shell", "input", "swipe", "540", "700", "540", "1900", "300")
        time.sleep(0.6)


def kaydir_dokun(metin, tam=True, bekle=1.5):
    yer = kaydir_bul(metin, tam)
    if yer is None:
        SONUC.append(f"BULUNAMADI: '{metin}'")
        raise RuntimeError(metin)
    adb("shell", "input", "tap", str(yer[0]), str(yer[1]))
    time.sleep(bekle)


def ac():
    adb("shell", "am", "force-stop", "com.example.stilanaliz")
    adb("shell", "am", "start", "-n", "com.example.stilanaliz/.MainActivity")
    time.sleep(5)
    if bekle_bul("Hadi Başlayalım", sure=90) is None:
        raise RuntimeError("Hadi Başlayalım")
    dokun("Hadi Başlayalım", bekle=4)


def main():
    adb("shell", "am", "force-stop", "com.example.stilanaliz")
    adb("shell", "am", "start", "-n", "com.example.stilanaliz/.MainActivity")
    kontrol("Açılışta uygulama adı 'Vibe'", bekle_bul("Vibe", sure=90) is not None)
    ekran("0_acilis_vibe")
    ac()
    ekran("1_ana_sayfa")
    kontrol("Ana sayfada 'Analize Başla' var", bul("Analize Başla") is not None)
    kontrol("Alt menü: Ana Sayfa / Analiz / Öneriler / Keşfet",
            all(bul(m) is not None for m in ("Ana Sayfa", "Analiz", "Öneriler", "Keşfet")))
    kontrol("Alt menüde eski Geçmiş sekmesi yok", bul("Geçmiş") is None)

    # Profil: sağ üstteki profil simgesi
    dokun("Profil", bekle=2)
    ekran("2_profil")
    kontrol("Profil & Stil Kartı açıldı", bul("Profil & Stil Kartı") is not None)
    kontrol("Pro kartı var", bul("Premium'u Keşfet") is not None)

    # Ücretsiz kullanıcıyı denemek için demo Premium'u kapat ve Premium ekranını kontrol et
    dokun("Premium'u Keşfet", bekle=2)
    if bul("Demo: Premium'u kapat") is None:
        kaydir(2)
    if bul("Demo: Premium'u kapat") is not None:      # Premium açıksa kapat (zaten kapalıysa geç)
        dokun("Demo: Premium'u kapat", bekle=2)
    basa_don()
    ekran("2b_premium")
    kontrol("Premium ekranında Ücretsiz ve Pro katmanları", bul("ÜCRETSİZ") is not None and bul("PRO") is not None)
    kontrol("Henüz yapılmayan Pro özellikleri 'Yakında'", kaydir_bul("Yakında") is not None)
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(2)
    # Geçmişi temizle (test her seferinde aynı başlasın)
    if kaydir_bul("Tümünü sil") is not None:
        dokun("Tümünü sil", bekle=2)
    basa_don()

    # Profili elle düzenle: vücut tipi ve renk mevsimi seç
    kaydir_dokun("Seç", bekle=1.2)
    dokun("Kum Saati", bekle=1.2)
    kaydir_dokun("Seç", bekle=1.2)
    dokun("Kış", bekle=1.2)
    kaydir_dokun("Düzeltmeleri Kaydet", bekle=3)
    ekran("3_duzeltme_kaydedildi")
    kontrol("Room'a 'Elle düzeltme' kaydı düştü", kaydir_bul("ELLE DÜZELTME", tam=False) is not None)
    kontrol("Kayıt metni doğru", bul("Kum Saati · Kış", tam=False) is not None)
    basa_don()
    kontrol("Stil kartında 'Kış Mevsimi · Soğuk Alt Ton'", bul("Kış Mevsimi · Soğuk Alt Ton") is not None)
    ekran("4_stil_karti")

    # Uygulamayı kapatıp aç: kayıt kalıcı mı? (veri tabanı testi)
    ac()
    dokun("Profil", bekle=2)
    kontrol("Uygulama kapanıp açılınca kayıt duruyor", kaydir_bul("ELLE DÜZELTME", tam=False) is not None)
    ekran("5_yeniden_acilinca")

    # Kaydı profile yükle ("Kum Saati · Kış" yazan kartın kendi düğmesi)
    kart = bul("Kum Saati · Kış", tam=False)
    dugmeler = []
    for n in dugumler():
        if (n.get("text", "") or n.get("content-desc", "")) == "Profile yükle":
            x1, y1, x2, y2 = map(int, re.findall(r"\d+", n.get("bounds")))
            dugmeler.append(((x1 + x2) // 2, (y1 + y2) // 2))
    ustteki = [d for d in dugmeler if kart and d[1] < kart[1]]
    if ustteki:
        hedef = max(ustteki, key=lambda d: d[1])
        adb("shell", "input", "tap", str(hedef[0]), str(hedef[1]))
        time.sleep(3)
    else:
        dokun("Profile yükle", bekle=3)
    basa_don()
    dokun("QR Stil Kartı Oluştur", bekle=4)
    ekran("6_qr_karti")
    kontrol("QR ekranı açıldı", bul("QR STİL KARTI") is not None)
    kontrol("QR metninde vücut tipi var", bul("Vücut tipi: Kum Saati", tam=False) is not None)
    dokun("Geri dön", bekle=3)
    kontrol("Geri dön ile profile dönüldü", bekle_bul("Profil & Stil Kartı", sure=15) is not None)
    adb("shell", "input", "keyevent", "KEYCODE_BACK")   # profilden ana sayfaya
    time.sleep(2.5)
    kontrol("Geri tuşuyla ana sayfaya dönüldü", bekle_bul("Analize Başla", sure=15) is not None)

    # Öneriler: look-first ekran (Günlük / Ofis / Gece)
    menu("Öneriler", bekle=4)
    ekran("7_oneriler")
    kontrol("Öneriler: 'Günün Kombin & Makyaj Uyumu'", bekle_bul("Günün Kombin & Makyaj Uyumu", sure=15) is not None)
    kontrol("Uyum puanı rozeti var", bul("Uyum Puanı", tam=False) is not None)
    kontrol("Palet yatay şerit + Kaçın rozeti", kaydir_bul("Renk Paletin", tam=False) is not None
            and kaydir_bul("Kaçın:", tam=False) is not None)
    ornek = kaydir_bul("Ruj örneği") or kaydir_bul("Aksesuar örneği")
    kontrol("Makyaj/aksesuar önerisinin yanında örnek fotoğraf", ornek is not None)
    if ornek is not None:
        adb("shell", "input", "tap", str(ornek[0]), str(ornek[1]))
        time.sleep(2)
        ekran("7b_oneri_foto_buyuk")
        kontrol("Öneri fotoğrafı dokununca büyüyor", bul("örneği (büyük)", tam=False) is not None)
        dokun("Kapat", bekle=1.5, zorunlu=False)
    kontrol("Alt ton ve kontrast kartları", kaydir_bul("Alt Ton ·", tam=False) is not None
            and kaydir_bul("Kontrast ·", tam=False) is not None)
    ekran("7c_oneri_kartlari")
    basa_don()
    dokun("Gece", bekle=2)
    ekran("8_oneriler_gece")
    if bekle_bul("Deneme hakkını kullan", tam=False, sure=5) is not None:
        kontrol("Gece Pro'da kilitli, ilk analiz deneme hakkı var", True)
        dokun("Deneme hakkını kullan", tam=False, bekle=3)
        kontrol("Deneme hakkıyla Gece görünümü açıldı", bekle_bul("Günün Kombin & Makyaj Uyumu", sure=10) is not None)
    elif bul("Pro ile aç") is not None:
        kontrol("Gece Pro kilidi gösteriliyor", True)
    else:
        kontrol("Gece daha önce deneme hakkıyla açılmış", bul("Günün Kombin & Makyaj Uyumu") is not None)
    ekran("8b_gece_sonra")
    kaydir_dokun("Detayı", tam=False, bekle=3)
    ekran("9_detay")
    kontrol("Detay ekranı açıldı", bekle_bul("DETAYLI ANALİZ", tam=False, sure=10) is not None)
    kontrol("Detayda 'Uygulamada Dene (Kamera)'", kaydir_bul("Uygulamada Dene (Kamera)") is not None)
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(2)
    kaydir_dokun("Kombinleri Gör", bekle=3)
    ekran("10_kombinler")
    kontrol("Kombinler ekranı açıldı", bul("Kombin Önerileri") is not None)
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(2)

    # Analiz sekmesi: ölçüyle erkek vücut tipi
    menu("Analiz", bekle=2)
    ekran("11_analiz_tam")
    kontrol("Analiz sekmesinde Tam Analiz / Vücut / Renk seçimi var",
            bul("Tam Analiz") is not None and bul("Vücut") is not None and bul("Renk") is not None)
    kontrol("Tam analizde tam boy ve yakın yüz fotoğrafı adımları var",
            bul("1. TAM BOY FOTOĞRAF") is not None and kaydir_bul("2. YAKIN YÜZ FOTOĞRAFI") is not None)
    kontrol("Kamerada ön/arka seçeneği yok, tek 'Kamera' düğmesi var",
            bul("Kamera") is not None and bul("Ön kamera (selfie)") is None and bul("Arka kamera") is None)
    basa_don()
    dokun("Rehber", bekle=3)
    ekran("11b_analiz_rehber")
    kontrol("Analiz > Rehber: vücut tipleri ve renk mevsimleri", bekle_bul("Vücut tipleri ve renk mevsimleri", sure=10) is not None)
    dokun("Vücut", bekle=2)
    dokun("Ölçülerimle", bekle=2)
    dokun("Erkek", bekle=2)
    ekran("11_analiz_olcu")
    for etiket, deger in (("Göğüs", "110"), ("Bel", "85"), ("Kalça", "98")):
        kaydir_dokun(etiket, bekle=1.2)
        adb("shell", "input", "text", deger)
        time.sleep(0.8)
        adb("shell", "input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.2)
    kaydir_dokun("Vücut Tipimi Hesapla", bekle=6)
    ekran("12_erkek_olcu_sonucu")
    kontrol("Erkek ölçüsünde erkek vücut tipi adı", bekle_bul("Üçgen (V)", tam=False, sure=20) is not None)
    # Ölçü yeni bir analiz: eski renk mevsimi silindi, görünümler renk mevsimi istediği için düğme çıkmaz
    kontrol("Yalnız ölçüden sonra eski görünüm önerisi kalmıyor", bul("Önerilerimi gör") is None)
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(2)

    # Keşfet: kartlar, filtre çipleri, trend ayrıntısı
    menu("Keşfet", bekle=6)
    ekran("13_kesfet")
    kontrol("Keşfet açıldı", bekle_bul("Sana özel stil, bakım ve gardırop rehberleri", sure=30) is not None)
    kontrol("Erkek filtresinde kadın modülü yok", bul("Alt ton ve kontrasta göre makyaj ailesi") is None
            and bul("Derin kırmızı") is None)
    kontrol("Erkek filtresinde boş Makyaj sekmesi yok", bul("Makyaj (", tam=False) is None)
    kontrol("Vücut tipleri rehberi Keşfet'te yok (yalnızca Analiz'de)", bul("Vücut Tipleri ve Renk Mevsimleri") is None
            and bul("Vücut tipleri ve renk mevsimleri rehberi") is None)
    kontrol("Gardırop sekmesinde kapsül dışında rehberler var", bul("Gardırop (", tam=False) is not None
            and bul("Gardırop (1)") is None)
    dokun("Trendler", tam=False, bekle=2)
    ekran("14_kesfet_trendler")
    kontrol("Trendler sekmesinde rehber kartı yok (gerçek filtre)", bul("Sakal ve yüz dengesi") is None)
    kaydir_dokun("Kobalt mavisi", bekle=4)
    ekran("15_trend_detay")
    kontrol("Trend ayrıntısında görüntü işleme analizi", bekle_bul("GÖRÜNTÜ İŞLEME ANALİZİ", sure=15) is not None)
    # Yeni analiz eski sonuçları siler: ölçü analizinden sonra eski renk mevsimi (Kış) kalmamalı,
    # bu yüzden trendde "Mevsimime uyarla" yerine "Uyarlamak için renk analizi yap" görünmeli
    ekran("16_uyarla_sifir")
    kontrol("Yeni analizde eski renk mevsimi sıfırlandı (uyarlama için renk analizi isteniyor)",
            kaydir_bul("Uyarlamak için renk analizi yap") is not None and bul("Mevsimime uyarla") is None)
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(2)
    dokun("Trendler", tam=False, bekle=1.5, zorunlu=False)   # kategori filtresini kaldır
    dokun("Kadın", bekle=2)
    ekran("17_kesfet_kadin")
    kontrol("Kadın filtresinde erkek trendi yok", bul("Kobalt mavisi") is None and bul("Sakal ve yüz dengesi") is None)
    dokun("Makyaj (", tam=False, bekle=2)
    ekran("17b_kesfet_makyaj")
    kontrol("Makyaj sekmesi yalnızca makyaj rehberlerini gösteriyor",
            kaydir_bul("Alt ton ve kontrasta göre makyaj ailesi") is not None and bul("Kapsül gardırop mantığı") is None)
    basa_don()
    dokun("Makyaj (", tam=False, bekle=1.5)       # filtreyi kaldır

    # Rehber: her kuralın yanında örnek fotoğraf, dokununca büyür; tamamı Pro
    kaydir_dokun("Alt ton ve kontrasta göre makyaj ailesi", bekle=4)
    ekran("18_rehber_detay")
    kontrol("Kadın rehberinde erkek aksesuar kartı yok", bul("AKSESUAR ÖNERİLERİN", tam=False) is None)
    kontrol("Her maddenin kendi görseli (Sıcak / Soğuk / Nötr ayrı)", kaydir_bul("Sıcak örneği") is not None
            and kaydir_bul("Soğuk örneği") is not None and kaydir_bul("Nötr örneği") is not None)
    dokun("Soğuk örneği", bekle=2)
    ekran("19_ornek_buyuk")
    kontrol("Madde görseli dokununca o maddenin fotoğrafı büyüyor", bul("Soğuk örneği (büyük)") is not None)
    dokun("Kapat", bekle=2)
    kontrol("Rehberin tamamı Pro'da (vitrin açık)", kaydir_bul("Rehberin tamamı Pro'da") is not None)
    ekran("20_rehber_kilit")
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(2)

    # Profili eski haline getir (sonraki testler ve demo için)
    menu("Analiz", bekle=2)
    basa_don()
    dokun("Belirtme", bekle=1, zorunlu=False)


if __name__ == "__main__":
    try:
        main()
    except Exception as hata:
        SONUC.append(f"TEST DURDU: {hata}")
        ekran("hata_aninda")
    (KLASOR.parent / "arayuz_testi_sonuc.txt").write_text("\n".join(SONUC) + "\n", encoding="utf-8")
    print("\n".join(SONUC))
