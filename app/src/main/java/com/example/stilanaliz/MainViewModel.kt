
package com.example.stilanaliz

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

// Ekranda gösterilen her şey burada tutulur
data class EkranDurumu(
    val secilenFoto: Bitmap? = null,
    val islenmisFoto: Bitmap? = null,
    val yukleniyor: Boolean = false,
    val mesaj: String = "Bir fotoğraf çek veya galeriden seç"
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val _durum = MutableStateFlow(EkranDurumu())
    val durum: StateFlow<EkranDurumu> = _durum.asStateFlow()

    // Sunucu çalışıyor mu?
    fun baglantiyiKontrolEt() {
        viewModelScope.launch {
            _durum.value = _durum.value.copy(yukleniyor = true, mesaj = "Sunucu kontrol ediliyor...")
            try {
                val cevap = ApiClient.api.saglikKontrol()
                _durum.value = _durum.value.copy(
                    yukleniyor = false,
                    mesaj = "✅ Sunucuya bağlandı: ${cevap.durum}"
                )
            } catch (e: Exception) {
                _durum.value = _durum.value.copy(
                    yukleniyor = false,
                    mesaj = "❌ Sunucuya bağlanılamadı: ${e.message}"
                )
            }
        }
    }

    // Kamera veya galeriden fotoğraf geldiğinde
    fun fotoSecildi(uri: Uri) {
        viewModelScope.launch {
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    GoruntuYardimcisi.uridenBitmap(getApplication<Application>(), uri)
                        ?.let { GoruntuYardimcisi.kucult(it) }
                }
                if (bitmap == null) {
                    _durum.value = _durum.value.copy(mesaj = "❌ Fotoğraf okunamadı")
                    return@launch
                }
                _durum.value = _durum.value.copy(
                    secilenFoto = bitmap,
                    islenmisFoto = null,
                    mesaj = "Fotoğraf hazır. 'Analiz Et' butonuna bas."
                )
            } catch (e: Exception) {
                _durum.value = _durum.value.copy(mesaj = "❌ Fotoğraf okunamadı: ${e.message}")
            }
        }
    }

    // Fotoğrafı sunucuya gönder
    fun analizEt() {
        val foto = _durum.value.secilenFoto ?: return
        viewModelScope.launch {
            _durum.value = _durum.value.copy(yukleniyor = true, mesaj = "Fotoğraf gönderiliyor...")
            try {
                val baytlar = withContext(Dispatchers.Default) { GoruntuYardimcisi.jpegBaytlari(foto) }
                val govde = baytlar.toRequestBody("image/jpeg".toMediaType())
                // "file" adı Python'daki file: UploadFile ile aynı olmalı!
                val parca = MultipartBody.Part.createFormData("file", "foto.jpg", govde)

                val cevap = ApiClient.api.analizEt(parca)

                val islenmis = cevap.islenmisGoruntu?.let {
                    withContext(Dispatchers.Default) { GoruntuYardimcisi.base64tenBitmap(it) }
                }
                _durum.value = _durum.value.copy(
                    yukleniyor = false,
                    islenmisFoto = islenmis,
                    mesaj = "✅ ${cevap.mesaj} (${cevap.genislik} x ${cevap.yukseklik})"
                )
            } catch (e: Exception) {
                _durum.value = _durum.value.copy(
                    yukleniyor = false,
                    mesaj = "❌ Analiz başarısız: ${e.message}"
                )
            }
        }
    }
}