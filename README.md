# Vibe – Stil Analiz Mobil Uygulaması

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
├── Uygulama.kt              Alt menü (Ana Sayfa, Analiz, Öneriler, Keşfet) ve ekranlar arası geçiş
├── AnaSayfa.kt              Karşılama, 3 adımlı akış, Analize Başla
├── Oneriler.kt              Öneriler (Günlük / Ofis / Gece), makyaj & stil detayı, kombinler
├── Simgeler.kt              Canvas ile çizilen menü ve üst çubuk simgeleri
├── Seritler.kt              Renk şeridi, Kaçın/Metal rozetleri, dokununca büyüyen örnek fotoğraf, tablet ızgarası
├── MainViewModel.kt         Durum yönetimi (StateFlow) ve sunucu çağrıları
├── ApiService.kt            Retrofit arayüzü ve veri sınıfları
├── Tanitim.kt               Tanıtım ekranı
├── Ekranlar.kt              Vücut (profil kartı), renk, rehber ve Premium ekranları
├── Kesfet.kt                Keşfet: filtre çipleri, 2 sütunlu kartlar, rehber ve trend ayrıntısı
├── Sonuc.kt, Rapor.kt       Analiz sonucu ve stil raporu
├── Gecmis.kt                Profil & Stil Kartı: QR önizleme, tercihler, elle düzenleme, analiz geçmişi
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
- Öneriler: Günlük / Ofis / Gece sekmeli görünüm kartı (gerçek fotoğraf, makyaj, kombin, aksesuar, uyum puanı), palet, "Neden sana uyuyor?", makyaj & stil detayı ve kombinler; üstte paylaş ve kaydet simgeleri
- Rehber maddeleri: her maddenin kendi başlığı, açıklaması ve örnek görseli; dokununca o maddenin fotoğrafı kırpılmadan büyür
- Banner ve büyük gösterimlerde görsel kırpılmaz (doğal en-boy oranı, boşluk bulanık arka planla dolar); kartlarda üstten hizalama
- Keşfet filtreleri: yalnızca içeriği olan sekmeler sayılarıyla gösterilir; Vücut Tipleri ve Renk Mevsimleri kısayolu filtrelerin hemen altında
- Renkler büyük daireler yerine yatay tek renk şeridi; altında Kaçın ve Metal rozetleri
- Her önerinin yanında örnek fotoğraf: ruj, allık, far, göz kalemi, takı, alt ton, kontrast, vücut tipi (erkekte aksesuar ve bakım)
- Tablet düzeni (600 dp ve üstü): sol navigasyon rayı (Ana Sayfa, Analiz, Öneriler, Keşfet), kartlar 2 sütun, Keşfet 3 sütun
- Keşfet: Hepsi / Kadın / Erkek ve kategori çipleri (Trendler, Makyaj, Bakım, Stil, Aksesuar, Gardırop), fotoğraflı kartlar; trend ayrıntısında görüntü işleme analizi ve "Mevsimime uyarla"; güncel moda haber başlıkları
- Her yeni analiz (fotoğraf, renk ya da ölçü) başarıyla bitince eski analizin sonuçları silinir; öneriler yalnızca son analize göre hazırlanır. Analiz geçmişi (Room) ise silinmez, istenirse "Profile yükle" ile eski kayıt geri yüklenebilir.
- Profil & Stil Kartı (ana sayfadaki profil simgesi): QR önizleme, tercihler, profili elle düzenleme, analiz geçmişi (Room)
- Premium (demo): Ücretsiz ve Pro katmanları; henüz yapılmayan Pro özellikleri "Yakında" olarak işaretli
- QR stil kartı: profil ZXing ile QR koda çevrilir ve PNG olarak kaydedilir
- Yükleniyor, başarılı ve hata durumları

## Ücretsiz ve Pro

| Ücretsiz | Pro |
|---|---|
| Temel renk ve vücut analizi (mevsim, alt ton, kontrast özeti) | Ofis ve Gece senaryoları, sınırsız kombin |
| Özet renk paleti ve kaçınılacak 2-3 ana ton | Rehberlerin tamamı (her kuralın örnek fotoğrafıyla) |
| 1 örnek kombin ve makyaj kartı (Günlük sekmesi) | Tüm analiz geçmişi |
| Temel tercihler ve profili elle düzeltme | Sanal deneme (VTO) ve makyaj önizleme (yakında) |
| Temel QR stil kartı | Etkinlik, seyahat ve kapsül gardırop planlayıcı (yakında) |
| Keşfet rehberlerinin özeti ve ilk bölümü | Alışveriş ve muadil eşleştirme (yakında) |
| | PDF Stil Kitabı ve kuaför/makyöz kartı (yakında) |
| | Işık kalibrasyonu ve karşılaştırma (yakında) |

İlk analizden sonra kullanıcıya 1 Pro deneme hakkı verilir: düz kilitli ekran yerine bir Pro içeriği (ör. Gece görünümü ya da bir rehberin tamamı) bir kez açıp dener, sonra Pro'ya yönlendirilir. Ödeme demo olarak simüle edilir.

## Çalıştırma

1. Görüntü işleme deposundaki `baslat.bat` ile sunucuyu başlatın.
2. Projeyi Android Studio'da açın ve Pixel 8 emülatöründe çalıştırın.
3. Emülatör için: `adb reverse tcp:8000 tcp:8000` (`baslat.bat` bunu `baglanti_izle.bat` ile kendisi yapar)

## Testler

- Birim testleri: Android Studio'da `app/src/test` klasörü ya da `gradlew testDebugUnitTest`
- Emülatörde uçtan uca testler: `testler\emulator_test.bat` (arayüz), `testler\kamera_testi.bat` (kamera)
- Hepsi bir arada (iki proje): `testler\tam_test.bat`
- Son sonuç (22.12.2026): birim testleri geçti, emülatör arayüz testi 44/44 (Analiz > Rehber, Keşfet'te rehber kısayolunun olmaması, Gardırop rehberleri dahil)
- Tablet takılıyken testler yalnızca emülatörde çalışır; `testler\tablet_goruntu.bat` uygulamayı tablete kurup ekran görüntüsü alır
