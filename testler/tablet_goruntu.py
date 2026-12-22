# tablet_goruntu.py - Takılı tablette uygulamayı açar; profili elle doldurur ve tablet düzeninin görüntülerini alır
import re, time, sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).parent))
import arayuz_testi as A


def kaydir(kez=3):          # tablet yatay ekran: ortadan yukarı kaydır
    for _ in range(kez):
        A.adb("shell", "input", "swipe", "1300", "1150", "1300", "450", "400")
        time.sleep(1)


def basa_don(kez=5):
    for _ in range(kez):
        A.adb("shell", "input", "swipe", "1300", "450", "1300", "1300", "300")
        time.sleep(0.6)


A.kaydir, A.basa_don = kaydir, basa_don


def rayda(metin):
    """Sol raydaki öğe: aynı yazılar arasından en soldaki."""
    adaylar = []
    for n in A.dugumler():
        if (n.get("text", "") or n.get("content-desc", "")) == metin:
            x1, y1, x2, y2 = map(int, re.findall(r"\d+", n.get("bounds")))
            adaylar.append(((x1 + x2) // 2, (y1 + y2) // 2))
    return min(adaylar) if adaylar else None


def dokun_rayda(metin, bekle=4):
    yer = rayda(metin)
    if yer:
        A.adb("shell", "input", "tap", str(yer[0]), str(yer[1]))
        time.sleep(bekle)
    return yer


A.adb("shell", "input", "keyevent", "KEYCODE_WAKEUP")
A.ac()
time.sleep(3)
A.ekran("tablet_1_ana_sayfa")
# Profil: Elma (Oval) · Kış (uygulama yeniden açılınca profil boş başlar)
dokun_rayda("Profil", 3)
A.ekran("tablet_4_profil")
A.kaydir_dokun("Seç", bekle=1.5)
A.dokun("Elma (Oval)", bekle=1.5)
A.kaydir_dokun("Seç", bekle=1.5)
A.dokun("Kış", bekle=1.5)
A.kaydir_dokun("Düzeltmeleri Kaydet", bekle=4)
A.adb("shell", "input", "keyevent", "KEYCODE_BACK")
time.sleep(2)
dokun_rayda("Öneriler", 5)
A.ekran("tablet_2_oneriler")
kaydir(2)
A.ekran("tablet_3_oneri_kartlari")
kaydir(2)
A.ekran("tablet_3b_oneri_kartlari")
dokun_rayda("Keşfet", 6)
A.ekran("tablet_5_kesfet")
print("\n".join(A.SONUC))
