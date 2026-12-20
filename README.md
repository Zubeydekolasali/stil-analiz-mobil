# Stil Analiz – Mobil Uygulama

Kullanıcının fotoğrafından ya da ölçülerinden vücut tipini, yüz fotoğrafından renk mevsimini bulan ve uygun kesim, renk ve kombin öneren Android uygulaması. Mobil Programlama dersi için hazırlanmıştır.

Görüntü işleme sunucusu (Görüntü İşleme dersi) ayrı bir depodadır: [stil-analiz-goruntu-isleme](https://github.com/Zubeydekolasali/stil-analiz-goruntu-isleme).

## Teknolojiler

Kotlin, Jetpack Compose, Material 3, MVVM (ViewModel + StateFlow), Retrofit + Gson + OkHttp, Room, ZXing, SharedPreferences

## İki proje nasıl birleşiyor

1. Uygulama fotoğrafı çeker, 1024 piksele küçültür ve JPEG olarak sıkıştırır.
2. Retrofit fotoğrafı `multipart/form-data` ile sunucunun `/analyze` adresine gönderir.
3. Python sunucusu (FastAPI + OpenCV + MediaPipe) fotoğrafı işler ve sonucu JSON olarak döndürür.
4. Gson JSON'u Kotlin veri sınıflarına çevirir; sonuç ekranda gösterilir ve Room veri tabanına kaydedilir.

Emülatör, bilgisayardaki sunucuya `adb reverse tcp:8000 tcp:8000` komutuyla bağlanır.

## Proje yapısı

```
app/src/main/java/com/example/stilanaliz/
├── MainActivity.kt          Uygulamanın giriş noktası
├── Uygulama.kt              Alt menü ve ekranlar arası geçiş
├── MainViewModel.kt         Durum yönetimi (StateFlow) ve sunucu çağrıları
├── ApiService.kt            Retrofit arayüzü ve veri sınıfları
├── Tanitim.kt               Tanıtım ekranı
├── Ekranlar.kt              Ana sayfa, vücut (profil kartı), renk ve rehber ekranları
├── Kesfet.kt                Keşfet: trendler, mevsimime uyarla, haberler, rehber modülleri
├── Sonuc.kt, Rapor.kt       Analiz sonucu ve stil raporu
├── Gecmis.kt                Geçmiş, tercihler ve profili elle düzeltme
├── Veritabani.kt            Room veri tabanı (Entity, DAO)
├── QrStilKartiActivity.kt   QR stil kartı (XML ekran, Intent ile açılır)
├── Bilesenler.kt            Ortak bileşenler (fotoğraf seçici, butonlar)
├── GoruntuYardimcisi.kt     Fotoğraf okuma, küçültme, sıkıştırma
├── KiyafetCizimi.kt         Kıyafet çizimleri
└── ui/theme/                Renkler, yazı tipleri, tema
testler/                     Emülatörde arayüz ve kamera testleri
```

## Özellikler

- Vücut analizi: fotoğrafla ya da ölçülerle (göğüs, bel, kalça)
- Profil: cinsiyet (kadın / erkek / belirtme) ve boy; erkeklerde vücut tipi adları ve kombinler, boya göre oran önerileri
- Renk analizi: yakın yüz fotoğrafından renk mevsimi, palet ve kaçınılacak renkler
- Kamera ve galeri; ön (selfie) ve arka kamera seçimi
- Gerçek fotoğraflı kombin önerileri (kadın ve erkek) ve kişisel stil raporu
- Keşfet: sezon sezon defile trendleri, her trend fotoğrafının görüntü işleme analizi (baskın renkler, kontrast, kesim, kumaş), "Mevsimime uyarla", güncel moda haber başlıkları ve seçilebilir rehber modülleri
- Tercihler: etekli kombin istememe, istenmeyen renkler
- Geçmiş: analizler Room veri tabanında saklanır, profil elle düzeltilebilir
- QR stil kartı: profil ZXing ile QR koda çevrilir ve PNG olarak kaydedilir
- Yükleniyor, başarılı ve hata durumları

## Çalıştırma

1. Görüntü işleme deposundaki `baslat.bat` ile sunucuyu başlatın.
2. Projeyi Android Studio'da açın ve Pixel 8 emülatöründe çalıştırın.
3. Emülatör için: `adb reverse tcp:8000 tcp:8000`

## Testler

- Birim testleri: Android Studio'da `app/src/test` klasörü ya da `gradlew testDebugUnitTest`
- Emülatörde uçtan uca testler: `testler\emulator_test.bat` (arayüz), `testler\kamera_testi.bat` (kamera)
- Hepsi bir arada (iki proje): `testler\tam_test.bat`
