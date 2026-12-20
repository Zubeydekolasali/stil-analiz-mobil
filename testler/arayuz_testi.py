# arayuz_testi.py - Emülatörde uçtan uca arayüz testi (adb + uiautomator)
"""
Uygulamayı açar, Geçmiş sekmesine gider, profili elle düzeltir (Room'a kayıt düşer),
QR stil kartını açar ve her adımda ekran görüntüsü alır.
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


def main():
    adb("shell", "am", "force-stop", "com.example.stilanaliz")
    adb("shell", "am", "start", "-n", "com.example.stilanaliz/.MainActivity")
    time.sleep(5)
    ekran("1_tanitim")
    # Yazılımsal grafikte ilk açılış yavaş olabilir: düğmeyi 90 sn bekle
    if bekle_bul("Hadi Başlayalım", sure=90) is None:
        raise RuntimeError("Hadi Başlayalım")
    dokun("Hadi Başlayalım", bekle=4)
    ekran("2_ana_sayfa")
    kontrol("Alt menüde Geçmiş sekmesi var", bekle_bul("Geçmiş") is not None)
    dokun("Geçmiş", bekle=2)
    ekran("3_gecmis")
    kontrol("Geçmiş ekranı açıldı", bul("PROFİLİ ELLE DÜZELT") is not None)

    # Profili elle düzelt: Vücut tipi ve renk mevsimi seç
    dokun("Seç", bekle=1.2)
    dokun("Kum Saati", bekle=1.2)
    dokun("Seç", bekle=1.2)
    dokun("Kış", bekle=1.2)
    dokun("Düzeltmeyi kaydet", bekle=3)
    ekran("4_duzeltme_kaydedildi")
    kaydir()
    ekran("5_kayitlar")
    kontrol("Room'a 'Elle düzeltme' kaydı düştü", bul("ELLE DÜZELTME", tam=False) is not None)
    kontrol("Kayıt metni doğru", bul("Kum Saati · Kış", tam=False) is not None)

    # Uygulamayı kapatıp aç: kayıt kalıcı mı? (veri tabanı testi)
    adb("shell", "am", "force-stop", "com.example.stilanaliz")
    adb("shell", "am", "start", "-n", "com.example.stilanaliz/.MainActivity")
    time.sleep(5)
    dokun("Hadi Başlayalım", bekle=2.5)
    dokun("Geçmiş", bekle=2)
    kaydir()
    ekran("6_yeniden_acilinca")
    kontrol("Uygulama kapanıp açılınca kayıt duruyor", bul("ELLE DÜZELTME", tam=False) is not None)

    # QR stil kartı (profil yeniden açılışta boş olduğu için önce kaydı profile yükle)
    # Emülatör saati gerçek saatten farklı olabildiği için listedeki ilk kayıt her zaman bizim
    # kaydımız olmayabilir: "Kum Saati · Kış" yazan kartın kendi "Profile yükle" düğmesine basılır.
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
    for _ in range(4):   # sayfanın başına dön (QR kartı en üstte)
        adb("shell", "input", "swipe", "540", "700", "540", "1900", "300")
        time.sleep(0.8)
    dokun("QR stil kartı oluştur", bekle=4)
    ekran("7_qr_karti")
    kontrol("QR ekranı açıldı", bul("QR STİL KARTI") is not None)
    kontrol("QR metninde vücut tipi var", bul("Vücut tipi: Kum Saati", tam=False) is not None)
    dokun("Geri dön", bekle=2)
    kontrol("Geri dön ile uygulamaya dönüldü", bul("PROFİLİ ELLE DÜZELT") is not None)
    ekran("8_geri")

    # Ölçü formu: cinsiyet ve boy seçimi (profil kartı)
    dokun("Vücut", bekle=2)
    dokun("Ölçülerimle", bekle=2)
    dokun("Erkek", bekle=2)
    ekran("9_profil_karti")
    kontrol("Profil kartında cinsiyet seçimi var", bul("PROFİLİN") is not None and bul("Belirtme") is not None)
    for etiket, deger in (("Göğüs", "110"), ("Bel", "85"), ("Kalça", "98")):
        dokun(etiket, bekle=1.2)
        adb("shell", "input", "text", deger)
        time.sleep(0.8)
        adb("shell", "input", "keyevent", "KEYCODE_BACK")  # klavyeyi kapat, sonraki alan görünsün
        time.sleep(1.2)
    kaydir(1)
    dokun("Vücut Tipimi Hesapla", bekle=6)
    ekran("10_erkek_olcu_sonucu")
    kontrol("Erkek ölçüsünde erkek vücut tipi adı", bekle_bul("Üçgen (V)", tam=False, sure=20) is not None)
    adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(2)

    # Keşfet: trendler, görüntü işleme analizi ve mevsimime uyarla
    dokun("Keşfet", bekle=6)
    ekran("11_kesfet")
    kontrol("Keşfet trendleri yüklendi", bekle_bul("Trendler ve rehber", sure=30) is not None)
    kaydir(2)
    kontrol("Trend kartında görüntü işleme analizi var", bekle_bul("GÖRÜNTÜ İŞLEME ANALİZİ", sure=10) is not None)
    if dokun("Mevsimime uyarla", bekle=4, zorunlu=False):
        ekran("12_uyarla")
        kontrol("Mevsimime uyarla sonucu geldi", bekle_bul("uyum %", tam=False, sure=10) is not None)
    else:
        kontrol("Mevsimime uyarla düğmesi bulundu", False)
    # Profili eski haline getir (sonraki testler ve demo için)
    dokun("Vücut", bekle=2, zorunlu=False)
    dokun("Belirtme", bekle=1, zorunlu=False)


if __name__ == "__main__":
    try:
        main()
    except Exception as hata:
        SONUC.append(f"TEST DURDU: {hata}")
        ekran("hata_aninda")
    (KLASOR.parent / "arayuz_testi_sonuc.txt").write_text("\n".join(SONUC) + "\n", encoding="utf-8")
    print("\n".join(SONUC))
