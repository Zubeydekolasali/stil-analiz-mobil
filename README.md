# 📱 Stil Analiz – Mobil Uygulama

Kullanıcının fotoğrafından **vücut tipini** ve **ten rengini** analiz ederek uygun kesimde ve renkte kıyafet öneren Android uygulaması.
Bu depo **Mobil Programlama** dersi projesidir.

🔬 Görüntü işleme sunucusu deposu: https://github.com/Zubeydekolasali/stil-analiz-goruntu-isleme

## 🛠️ Teknolojiler
Kotlin, Jetpack Compose, Material 3, Retrofit, MVVM (ViewModel + StateFlow)

## 🚀 Aşamalar
- [x] **Aşama 1:** Kamera ve galeri, Retrofit ile sunucu bağlantısı, işlenmiş fotoğrafın gösterimi
- [ ] **Aşama 2:** Analiz modları ve vücut/cilt sonuç kartları
- [ ] **Aşama 3:** Premium tasarım, renk analizi bölümü, kombin önerileri, rehber ve premium üyelik

## ▶️ Çalıştırma
1. Görüntü işleme sunucusunu başlatın.
2. Projeyi Android Studio ile açın ve emülatörde çalıştırın.
3. Emülatör için şu komutu çalıştırın: `adb reverse tcp:8000 tcp:8000`
