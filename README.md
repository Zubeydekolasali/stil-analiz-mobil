# 📱 Stil Analiz – Mobil Uygulama

Kullanıcının fotoğrafından ya da ölçülerinden **vücut tipini**, yüz fotoğrafından **renk mevsimini** bulan ve uygun kesimde, renkte kıyafet öneren Android uygulaması.
Bu depo **Mobil Programlama** dersi projesidir.

🔬 Görüntü işleme sunucusu deposu: https://github.com/Zubeydekolasali/stil-analiz-goruntu-isleme

## 🛠️ Teknolojiler
Kotlin, Jetpack Compose, Material 3, Retrofit + Gson + OkHttp, MVVM (ViewModel + StateFlow), Room, ZXing, SharedPreferences

## 🚀 Aşamalar
- [x] **Aşama 1:** Kamera ve galeri, Retrofit ile sunucu bağlantısı, işlenmiş fotoğrafın gösterimi
- [x] **Aşama 2:** Analiz modları ve vücut/cilt sonuç kartları
- [x] **Aşama 3:** Premium tasarım, renk analizi bölümü, kombin önerileri, rehber ve premium üyelik

## ✨ Özellikler
- Tanıtım ekranı ve marka renk paleti (#b1bdc0, #b29f91, #cb8a58, #562b1a, #627281)
- Vücut analizi: **Fotoğrafla** veya **Ölçülerimle** (göğüs, bel, kalça; anlık hata kontrolü)
- Yakın çekim yüzden renk mevsimi analizi, renk paleti ve kaçınılacak renkler
- Tam analizde isteğe bağlı ikinci, yakın yüz fotoğrafı (vücut uzaktan, ten yakından)
- Sonuç ekranı, gerçek kombin fotoğrafları ve kişisel stil raporu
- Kategorili stil rehberi
- Geçmiş sekmesi: analizler Room veri tabanında saklanır, profil elle düzeltilebilir (Hafta 10)
- QR stil kartı: profil ZXing ile QR koda çevrilir ve PNG kaydedilir; klasik XML ekran + Intent (Hafta 6, 12)
- Testler: 12 birim testi (ölçü doğrulama, QR metni) ve emülatörde uçtan uca arayüz testi (arayuz_testi.py)
- Premium (demo): tüm kombinler ve sanal renk denemesi
- Yükleniyor / başarılı / hata durumları, fotoğrafı göndermeden önce sıkıştırma (1024 px, JPEG %85), gizlilik notları

## ▶️ Çalıştırma
1. Görüntü işleme sunucusunu başlatın (`baslat.bat`).
2. Projeyi Android Studio ile açın ve emülatörde çalıştırın.
3. Emülatör için şu komutu çalıştırın: `adb reverse tcp:8000 tcp:8000` (`baslat.bat` bunu kendisi yapar).
