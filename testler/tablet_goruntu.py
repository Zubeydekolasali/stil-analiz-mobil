# tablet_goruntu.py - Takılı tablette uygulamayı açar, ana sayfa ve Öneriler ekranının görüntüsünü alır
import os, re, time, sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).parent))
import arayuz_testi as A


def rayda(metin):
    """Sol raydaki öğe: aynı yazılar arasından en soldaki."""
    adaylar = []
    for n in A.dugumler():
        if (n.get("text", "") or n.get("content-desc", "")) == metin:
            x1, y1, x2, y2 = map(int, re.findall(r"\d+", n.get("bounds")))
            adaylar.append(((x1 + x2) // 2, (y1 + y2) // 2))
    return min(adaylar) if adaylar else None


A.adb("shell", "input", "keyevent", "KEYCODE_WAKEUP")   # ekran kapalıysa uyandır
time.sleep(1)
A.ekran("tablet_0_durum")
A.ac()
time.sleep(3)
A.ekran("tablet_1_ana_sayfa")
yer = rayda("Öneriler")
if yer:
    A.adb("shell", "input", "tap", str(yer[0]), str(yer[1]))
    time.sleep(5)
    A.ekran("tablet_2_oneriler")
    A.kaydir(2)
    A.ekran("tablet_3_oneri_kartlari")
print("rayda Öneriler:", yer)
