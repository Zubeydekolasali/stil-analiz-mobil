# kamera_testi.py - Kamera düğmesine basıp çökme olursa kaydını alır
import subprocess, time, sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).parent))
import arayuz_testi as A

A.adb("logcat", "-c")
A.adb("shell", "am", "force-stop", "com.example.stilanaliz")
A.adb("shell", "am", "start", "-n", "com.example.stilanaliz/.MainActivity")
time.sleep(5)
sonuc = []
if A.bekle_bul("Hadi Başlayalım", sure=90):
    A.dokun("Hadi Başlayalım", bekle=4)
    A.menu("Analiz", bekle=3)
    A.ekran("k1_vucut")
    ok = A.dokun("Kamera", bekle=8, zorunlu=False)
    sonuc.append(f"Kamera düğmesi bulundu: {ok}")
    A.ekran("k2_kamera_sonrasi")
    odak = subprocess.run([A.ADB, "shell", "dumpsys", "activity", "activities"], capture_output=True, text=True, errors="ignore").stdout
    acik = [l for l in odak.splitlines() if "topResumedActivity" in l]
    sonuc.append("GEÇTİ  Kamera uygulaması açıldı" if acik and "camera" in acik[0].lower() else "KALDI  Kamera uygulaması açılmadı")
    A.adb("shell", "input", "keyevent", "KEYCODE_BACK")
    time.sleep(4)
    pid = subprocess.run([A.ADB, "shell", "pidof", "com.example.stilanaliz"], capture_output=True, text=True).stdout.strip()
    sonuc.append("GEÇTİ  Kameradan geri dönünce uygulama çalışıyor" if pid else "KALDI  Uygulama kapandı")
    A.ekran("k3_geri_donus")
    # Kamerayı çevir: ön kamera seçip çek
    on = A.dokun("Ön kamera (selfie)", bekle=2, zorunlu=False)
    sonuc.append("GEÇTİ  'Ön kamera' seçeneği var" if on else "KALDI  'Ön kamera' seçeneği yok")
    if on:
        A.ekran("k3b_on_secili")
        A.dokun("Ön kamera ile çek", bekle=8, zorunlu=False)
        A.ekran("k3c_on_kamera")
        odak = subprocess.run([A.ADB, "shell", "dumpsys", "activity", "activities"], capture_output=True, text=True, errors="ignore").stdout
        acik = [l for l in odak.splitlines() if "topResumedActivity" in l]
        sonuc.append("GEÇTİ  Ön kamera ile kamera uygulaması açıldı" if acik and "camera" in acik[0].lower() else "KALDI  Ön kamerayla açılmadı")
        A.adb("shell", "input", "keyevent", "KEYCODE_BACK")
        time.sleep(4)
        pid = subprocess.run([A.ADB, "shell", "pidof", "com.example.stilanaliz"], capture_output=True, text=True).stdout.strip()
        sonuc.append("GEÇTİ  Ön kameradan dönünce uygulama çalışıyor" if pid else "KALDI  Uygulama kapandı")
    # Tercihlerim kartı (Profil ekranı: Ana Sayfa'daki profil simgesi)
    A.menu("Ana Sayfa", bekle=2)
    if A.dokun("Profil", bekle=3, zorunlu=False):
        bulundu = A.kaydir_bul("TERCİHLERİM")
        A.ekran("k4_profil_tercihler")
        sonuc.append("GEÇTİ  Tercihlerim kartı görünüyor" if bulundu else "KALDI  Tercihlerim kartı yok")
else:
    sonuc.append("Uygulama açılmadı")
odak = subprocess.run([A.ADB, "shell", "dumpsys", "activity", "activities"], capture_output=True, text=True, errors="ignore").stdout
sonuc += [l.strip() for l in odak.splitlines() if "ResumedActivity" in l][:2]
cokme = subprocess.run([A.ADB, "logcat", "-d", "-b", "crash"], capture_output=True, text=True, errors="ignore").stdout
hata = subprocess.run([A.ADB, "logcat", "-d", "*:E"], capture_output=True, text=True, errors="ignore").stdout
satirlar = [l for l in (cokme + hata).splitlines() if "stilanaliz" in l or "AndroidRuntime" in l or "Exception" in l or "at " in l.strip()[:3]]
open(Path(__file__).parent / "kamera_testi_sonuc.txt", "w", encoding="utf-8").write("\n".join(sonuc + ["---- HATALAR ----"] + satirlar[:80]))
print("\n".join(sonuc))
