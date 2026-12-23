package com.example.stilanaliz

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import retrofit2.HttpException
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.SocketTimeoutException

enum class SonucTuru { VUCUT_FOTO, OLCU, RENK, TAM }

fun UygulamaDurumu.acik(anahtar: String): Boolean = premium || anahtar in acilanlar

data class UygulamaDurumu(
    val premium: Boolean = false,
    val denemeKredisi: Int = 0,
    val acilanlar: Set<String> = emptySet(),
    val etekIstemiyor: Boolean = false,
    val kacinilanRenkler: Set<String> = emptySet(),
    val cinsiyet: String? = null,
    val boy: Int? = null,
    val kesfet: KesfetCevabi? = null,
    val haberler: HaberCevabi? = null,
    val moduller: ModulCevabi? = null,
    val uyarlamalar: Map<String, UyarlamaCevabi> = emptyMap(),
    val vucutTipi: String? = null,
    val mevsim: String? = null,
    val analizFoto: Bitmap? = null,
    val analizSonuc: AnalizCevabi? = null,
    val analizGorsel: Bitmap? = null,
    val yuzFoto: Bitmap? = null,
    val renkFoto: Bitmap? = null,
    val renkSonuc: RenkCevabi? = null,
    val renkGorsel: Bitmap? = null,
    val yuzKesiti: Bitmap? = null,
    val olcuSonuc: OlcuCevabi? = null,
    val rapor: StilRaporu? = null,
    val rehber: RehberCevabi? = null,
    val yukleniyor: Boolean = false,
    val yuklemeMetni: String = "Analiz ediliyor…",
    val hata: String? = null,
    val bilgi: String? = null,
    val baglanti: Boolean? = null,
    val sonucEkrani: SonucTuru? = null
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val tercihler = app.getSharedPreferences("stil_analiz", Context.MODE_PRIVATE)

    private val _durum = MutableStateFlow(
        UygulamaDurumu(
            premium = tercihler.getBoolean("premium", false),
            denemeKredisi = tercihler.getInt("deneme_kredisi", 0),
            acilanlar = tercihler.getStringSet("acilanlar", emptySet()).orEmpty().toSet(),
            etekIstemiyor = tercihler.getBoolean("etek_istemiyor", false),
            kacinilanRenkler = tercihler.getStringSet("kacinilan_renkler", emptySet()).orEmpty().toSet(),
            cinsiyet = tercihler.getString("cinsiyet", null),
            boy = tercihler.getInt("boy", 0).takeIf { it > 0 }
        )
    )
    val durum: StateFlow<UygulamaDurumu> = _durum.asStateFlow()

    private val dao = StilVeritabani.getir(app).analizDao()

    val gecmis: StateFlow<List<AnalizKaydi>> =
        dao.tumu().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private suspend fun gecmiseKaydet(tur: String, ozet: String) {
        val d = _durum.value
        try {
            dao.ekle(AnalizKaydi(tarih = System.currentTimeMillis(), tur = tur,
                vucutTipi = d.vucutTipi, mevsim = d.mevsim, ozet = ozet))
        } catch (e: Exception) {
        }
    }

    fun kayitSil(kayit: AnalizKaydi) = viewModelScope.launch { dao.sil(kayit) }

    fun gecmisiTemizle() = viewModelScope.launch { dao.hepsiniSil() }

    fun kayittanYukle(kayit: AnalizKaydi) {
        viewModelScope.launch {
            guncelle { it.copy(vucutTipi = kayit.vucutTipi ?: it.vucutTipi, mevsim = kayit.mevsim ?: it.mevsim,
                bilgi = "Kayıt profiline yüklendi.") }
            raporuGetir()
        }
    }

    fun gorunumuKaydet(s: GorunumSekmesi) {
        viewModelScope.launch {
            gecmiseKaydet("Kaydedilen görünüm", "${s.ad}: ${s.kombin} · ${s.makyaj} · Uyum %${s.uyum}")
            guncelle { it.copy(bilgi = "Görünüm kaydedildi. Profil ekranındaki geçmişte bulabilirsin.") }
        }
    }

    fun profiliElleDuzelt(tip: String?, mevsim: String?) {
        viewModelScope.launch {
            guncelle { it.copy(vucutTipi = tip, mevsim = mevsim, bilgi = "Profilin güncellendi. Öneriler yenilendi.") }
            gecmiseKaydet("Elle düzeltme", "${tip ?: "-"} · ${mevsim ?: "-"}")
            raporuGetir()
        }
    }

    private fun guncelle(degisiklik: (UygulamaDurumu) -> UygulamaDurumu) {
        _durum.value = degisiklik(_durum.value)
    }

    private fun eskiAnaliziSifirla(d: UygulamaDurumu) = d.copy(
        vucutTipi = null, mevsim = null,
        analizSonuc = null, analizGorsel = null,
        renkSonuc = null, renkGorsel = null, yuzKesiti = null,
        olcuSonuc = null, rapor = null, uyarlamalar = emptyMap()
    )

    private fun hataMesaji(e: Throwable): String = when (e) {
        is SocketTimeoutException ->
            "Sunucu zamanında yanıt vermedi. Biraz bekleyip tekrar dene."
        is HttpException -> sunucuHatasi(e)
        is IOException ->
            "Sunucuya ulaşılamadı. Bilgisayarda sunucunun açık olduğundan ve adb reverse komutunun çalıştığından emin ol."
        else -> "Beklenmeyen bir hata oluştu. Lütfen tekrar dene."
    }

    private fun sunucuHatasi(e: HttpException): String {
        val detay = try {
            e.response()?.errorBody()?.string()?.let { JSONObject(it).optString("detail") }
        } catch (x: Exception) {
            null
        }
        return when {
            !detay.isNullOrBlank() && !detay.startsWith("[") -> detay
            e.code() >= 500 -> "Sunucuda bir hata oluştu (${e.code()}). Sunucu penceresindeki hata mesajını kontrol et."
            else -> "İstek sunucu tarafından reddedildi (${e.code()})."
        }
    }

    private fun basarisiz(e: Throwable) {
        val baglantiYok = e is IOException
        guncelle {
            it.copy(
                yukleniyor = false,
                hata = hataMesaji(e),
                baglanti = if (baglantiYok) false else it.baglanti
            )
        }
    }

    private fun yuklemeBasla(metin: String) =
        guncelle { it.copy(yukleniyor = true, yuklemeMetni = metin, hata = null, bilgi = null) }

    private suspend fun fotoOku(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        GoruntuYardimcisi.uridenBitmap(getApplication<Application>(), uri)
            ?.let { GoruntuYardimcisi.kucult(it, 1024) }
    }

    private suspend fun dosyaParcasi(foto: Bitmap, ad: String = "file"): MultipartBody.Part = withContext(Dispatchers.Default) {
        val akis = ByteArrayOutputStream()
        foto.compress(Bitmap.CompressFormat.JPEG, 85, akis)
        val baytlar = akis.toByteArray()
        MultipartBody.Part.createFormData(ad, "$ad.jpg", baytlar.toRequestBody("image/jpeg".toMediaType()))
    }

    private suspend fun base64Gorsel(metin: String?): Bitmap? =
        metin?.let { withContext(Dispatchers.Default) { GoruntuYardimcisi.base64tenBitmap(it) } }

    fun mesajKapat() = guncelle { it.copy(hata = null, bilgi = null) }

    fun bilgiKapat() = guncelle { it.copy(bilgi = null) }

    fun sonucuAc(tur: SonucTuru) = guncelle { it.copy(sonucEkrani = tur) }

    fun sonucuKapat() = guncelle { it.copy(sonucEkrani = null) }

    fun baglantiyiKontrolEt() {
        viewModelScope.launch {
            guncelle { it.copy(baglanti = null) }
            val bagli = try {
                ApiClient.api.saglikKontrol()
                true
            } catch (e: Exception) {
                false
            }
            guncelle { it.copy(baglanti = bagli) }
        }
    }

    fun analizFotoSecildi(uri: Uri) {
        viewModelScope.launch {
            val foto = try { fotoOku(uri) } catch (e: Exception) { null }
            if (foto == null) {
                guncelle { it.copy(hata = "Fotoğraf okunamadı. Başka bir fotoğraf dene.") }
            } else {
                guncelle { it.copy(analizFoto = foto, analizSonuc = null, analizGorsel = null, hata = null) }
            }
        }
    }

    fun yuzFotoSecildi(uri: Uri) {
        viewModelScope.launch {
            val foto = try { fotoOku(uri) } catch (e: Exception) { null }
            if (foto == null) {
                guncelle { it.copy(hata = "Fotoğraf okunamadı. Başka bir fotoğraf dene.") }
            } else {
                guncelle { it.copy(yuzFoto = foto, hata = null) }
            }
        }
    }

    fun yuzFotoKaldir() = guncelle { it.copy(yuzFoto = null) }

    fun analizEt(mod: String) {
        val foto = _durum.value.analizFoto ?: return
        if (_durum.value.yukleniyor) return
        viewModelScope.launch {
            yuklemeBasla("Fotoğrafın analiz ediliyor…")
            try {
                val yuzParcasi = if (mod != "vucut") _durum.value.yuzFoto?.let { dosyaParcasi(it, "yuz") } else null
                val cevap = ApiClient.api.analizEt(dosyaParcasi(foto), yuzParcasi, mod)
                val gorsel = base64Gorsel(cevap.islenmisGoruntu)
                val vucutTamam = cevap.vucut?.basarili == true
                val ciltTamam = cevap.cilt?.basarili == true

                if (!vucutTamam && !ciltTamam) {
                    val mesaj = cevap.vucut?.hata ?: cevap.cilt?.hata ?: "Fotoğrafta analiz yapılamadı."
                    guncelle {
                        it.copy(yukleniyor = false, analizSonuc = cevap, analizGorsel = gorsel, hata = mesaj, baglanti = true)
                    }
                    return@launch
                }

                guncelle {
                    eskiAnaliziSifirla(it).copy(
                        renkFoto = null,
                        analizSonuc = cevap,
                        analizGorsel = gorsel,
                        vucutTipi = if (vucutTamam) cevap.vucut?.tip else null,
                        mevsim = if (ciltTamam) cevap.cilt?.mevsim else null,
                        baglanti = true,
                        bilgi = when {
                            mod == "hepsi" && vucutTamam && !ciltTamam ->
                                "Vücut analizi tamam. Ten için 'Yüz fotoğrafı ekle' ile yakın bir yüz fotoğrafı da seç."
                            mod == "hepsi" && !vucutTamam && ciltTamam ->
                                "Ten analizi tamam. Vücut analizi için boydan, tam boy bir fotoğraf gerekli."
                            else -> null
                        }
                    )
                }
                raporuGetir()
                gecmiseKaydet("Fotoğraf", listOfNotNull(
                    cevap.vucut?.takeIf { it.basarili }?.tip,
                    cevap.cilt?.takeIf { it.basarili }?.let { "${it.tenTonu} ten, ${it.mevsim}" }
                ).joinToString(" · "))
                guncelle { it.copy(yukleniyor = false, sonucEkrani = SonucTuru.VUCUT_FOTO) }
            } catch (e: Exception) {
                basarisiz(e)
            }
        }
    }

    fun olcuHesapla(gogus: Double, bel: Double, kalca: Double) {
        if (_durum.value.yukleniyor) return
        viewModelScope.launch {
            yuklemeBasla("Vücut tipin hesaplanıyor…")
            try {
                val d = _durum.value
                val cevap = ApiClient.api.olcu(OlcuIstegi(gogus, bel, kalca, d.cinsiyet, d.boy?.toDouble()))
                guncelle {
                    eskiAnaliziSifirla(it).copy(analizFoto = null, yuzFoto = null, renkFoto = null,
                        olcuSonuc = cevap, vucutTipi = cevap.tip, baglanti = true)
                }
                raporuGetir()
                val boyMetni = d.boy?.let { " · Boy $it" } ?: ""
                gecmiseKaydet("Ölçü", "Göğüs ${gogus.toInt()} · Bel ${bel.toInt()} · Kalça ${kalca.toInt()}$boyMetni cm → ${cevap.gorunenAd ?: cevap.tip}")
                guncelle { it.copy(yukleniyor = false, sonucEkrani = SonucTuru.OLCU) }
            } catch (e: Exception) {
                basarisiz(e)
            }
        }
    }

    fun renkFotoSecildi(uri: Uri) {
        viewModelScope.launch {
            val foto = try { fotoOku(uri) } catch (e: Exception) { null }
            if (foto == null) {
                guncelle { it.copy(hata = "Fotoğraf okunamadı. Başka bir fotoğraf dene.") }
            } else {
                guncelle {
                    it.copy(renkFoto = foto, renkSonuc = null, renkGorsel = null, yuzKesiti = null, hata = null)
                }
            }
        }
    }

    fun renkAnalizEt() {
        val foto = _durum.value.renkFoto ?: return
        if (_durum.value.yukleniyor) return
        viewModelScope.launch {
            yuklemeBasla("Renklerin analiz ediliyor…")
            try {
                val cevap = ApiClient.api.renkAnalizi(dosyaParcasi(foto))
                if (!cevap.basarili) {
                    guncelle {
                        it.copy(yukleniyor = false, renkSonuc = cevap, hata = cevap.hata ?: "Renk analizi yapılamadı.", baglanti = true)
                    }
                    return@launch
                }
                val kesit = base64Gorsel(cevap.yuzKesiti)
                val gorsel = base64Gorsel(cevap.islenmisGoruntu)
                guncelle {
                    eskiAnaliziSifirla(it).copy(
                        analizFoto = null, yuzFoto = null,
                        renkSonuc = cevap,
                        renkGorsel = gorsel,
                        yuzKesiti = kesit,
                        mevsim = cevap.mevsim,
                        baglanti = true
                    )
                }
                raporuGetir()
                gecmiseKaydet("Renk", "${cevap.mevsim} · ${cevap.cilt?.altTon ?: "-"} alt ton · ${cevap.kontrast ?: "-"} kontrast")
                guncelle { it.copy(yukleniyor = false, sonucEkrani = SonucTuru.RENK) }
            } catch (e: Exception) {
                basarisiz(e)
            }
        }
    }

    fun tamAnalizEt() {
        val beden = _durum.value.analizFoto ?: return
        val yuz = _durum.value.renkFoto ?: return
        if (_durum.value.yukleniyor) return
        viewModelScope.launch {
            yuklemeBasla("Vücudun ve renklerin analiz ediliyor…")
            try {
                val vucutCevap = ApiClient.api.analizEt(dosyaParcasi(beden), null, "vucut")
                val renkCevap = ApiClient.api.renkAnalizi(dosyaParcasi(yuz))
                val vucutTamam = vucutCevap.vucut?.basarili == true
                if (!vucutTamam || !renkCevap.basarili) {
                    val mesaj = if (!vucutTamam)
                        "Vücut analizi yapılamadı: " + (vucutCevap.vucut?.hata ?: "tam boy bir fotoğraf seç.")
                    else
                        "Renk analizi yapılamadı: " + (renkCevap.hata ?: "yakın bir yüz fotoğrafı seç.")
                    guncelle { it.copy(yukleniyor = false, hata = mesaj, baglanti = true) }
                    return@launch
                }
                val vucutGorsel = base64Gorsel(vucutCevap.islenmisGoruntu)
                val renkGorsel = base64Gorsel(renkCevap.islenmisGoruntu)
                val kesit = base64Gorsel(renkCevap.yuzKesiti)
                guncelle {
                    eskiAnaliziSifirla(it).copy(
                        yuzFoto = null,
                        analizSonuc = vucutCevap,
                        analizGorsel = vucutGorsel,
                        renkSonuc = renkCevap,
                        renkGorsel = renkGorsel,
                        yuzKesiti = kesit,
                        vucutTipi = vucutCevap.vucut?.tip,
                        mevsim = renkCevap.mevsim,
                        baglanti = true
                    )
                }
                raporuGetir()
                gecmiseKaydet("Tam analiz", "${vucutCevap.vucut?.tip ?: "-"} · ${renkCevap.mevsim ?: "-"} · ${renkCevap.cilt?.altTon ?: "-"} alt ton")
                guncelle { it.copy(yukleniyor = false, sonucEkrani = SonucTuru.TAM) }
            } catch (e: Exception) {
                basarisiz(e)
            }
        }
    }

    private suspend fun raporuGetir() {
        val d = _durum.value
        if (d.vucutTipi == null && d.mevsim == null) return
        try {
            val rapor = ApiClient.api.rapor(
                RaporIstegi(d.vucutTipi, d.mevsim, d.premium, d.etekIstemiyor, d.kacinilanRenkler.sorted(),
                    d.cinsiyet, d.boy?.toDouble(), d.renkSonuc?.kontrast)
            )
            guncelle { it.copy(rapor = rapor) }
            ilkAnalizHediyesi()
        } catch (e: Exception) {
            guncelle { it.copy(hata = hataMesaji(e)) }
        }
    }

    private fun ilkAnalizHediyesi() {
        if (tercihler.getBoolean("kredi_verildi", false) || _durum.value.premium) return
        tercihler.edit().putBoolean("kredi_verildi", true).putInt("deneme_kredisi", 1).apply()
        guncelle { it.copy(denemeKredisi = 1, bilgi = "İlk analiz hediyesi: 1 Pro deneme hakkın var.") }
    }

    fun denemeKullan(anahtar: String) {
        val d = _durum.value
        if (d.denemeKredisi <= 0 || anahtar in d.acilanlar) return
        val acilanlar = d.acilanlar + anahtar
        tercihler.edit().putInt("deneme_kredisi", d.denemeKredisi - 1)
            .putStringSet("acilanlar", HashSet(acilanlar)).apply()
        guncelle { it.copy(denemeKredisi = d.denemeKredisi - 1, acilanlar = acilanlar,
            bilgi = "Deneme hakkın kullanıldı. Devamı için Pro'yu keşfet.") }
    }

    fun rehberYukle(zorla: Boolean = false) {
        if (_durum.value.rehber != null && !zorla) return
        viewModelScope.launch {
            yuklemeBasla("Rehber yükleniyor…")
            try {
                val rehber = ApiClient.api.rehber()
                guncelle { it.copy(yukleniyor = false, rehber = rehber, baglanti = true) }
            } catch (e: Exception) {
                basarisiz(e)
            }
        }
    }

    fun etekTercihiniDegistir(istemiyor: Boolean) {
        tercihler.edit().putBoolean("etek_istemiyor", istemiyor).apply()
        guncelle { it.copy(etekIstemiyor = istemiyor) }
        viewModelScope.launch { raporuGetir() }
    }

    fun renkTercihiniDegistir(renk: String) {
        val yeni = _durum.value.kacinilanRenkler.let { if (renk in it) it - renk else it + renk }
        tercihler.edit().putStringSet("kacinilan_renkler", HashSet(yeni)).apply()
        guncelle { it.copy(kacinilanRenkler = yeni) }
        viewModelScope.launch { raporuGetir() }
    }

    fun profilAyarla(cinsiyet: String?, boy: Int?) {
        tercihler.edit().putString("cinsiyet", cinsiyet).putInt("boy", boy ?: 0).apply()
        guncelle { it.copy(cinsiyet = cinsiyet, boy = boy) }
        viewModelScope.launch { raporuGetir() }
    }

    fun kesfetYukle(zorla: Boolean = false) {
        val d = _durum.value
        if (d.kesfet != null && d.moduller != null && !zorla) return
        viewModelScope.launch {
            yuklemeBasla("Trendler yükleniyor…")
            try {
                val kesfet = ApiClient.api.kesfet()
                val moduller = ApiClient.api.rehberModulleri(null)
                guncelle { it.copy(kesfet = kesfet, moduller = moduller, baglanti = true, yukleniyor = false) }
            } catch (e: Exception) {
                basarisiz(e)
                return@launch
            }
            val haberler = try {
                ApiClient.api.haberler()
            } catch (e: Exception) {
                HaberCevabi(emptyList(), "Haber başlıkları alınamadı.")
            }
            guncelle { it.copy(haberler = haberler) }
        }
    }

    fun trendUyarla(kimlik: String) {
        val d = _durum.value
        if (d.uyarlamalar.containsKey(kimlik)) {
            guncelle { it.copy(uyarlamalar = it.uyarlamalar - kimlik) }
            return
        }
        val mevsim = d.mevsim ?: run {
            guncelle { it.copy(hata = "Önce renk analizi yap; trendi senin renk mevsimine göre uyarlayayım.") }
            return
        }
        viewModelScope.launch {
            try {
                val u = ApiClient.api.uyarla(kimlik, mevsim)
                guncelle { it.copy(uyarlamalar = it.uyarlamalar + (kimlik to u)) }
            } catch (e: Exception) {
                guncelle { it.copy(hata = hataMesaji(e)) }
            }
        }
    }

    fun premiumAc() = premiumAyarla(true)

    fun premiumKapat() = premiumAyarla(false)

    private fun premiumAyarla(acik: Boolean) {
        tercihler.edit().putBoolean("premium", acik).apply()
        guncelle {
            it.copy(premium = acik, bilgi = if (acik) "Premium üyeliğin aktif. Tüm özellikler açıldı." else null)
        }
        viewModelScope.launch { raporuGetir() }
    }
}
