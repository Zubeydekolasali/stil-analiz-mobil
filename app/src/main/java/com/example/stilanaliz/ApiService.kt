package com.example.stilanaliz

import com.google.gson.annotations.SerializedName
import okhttp3.MultipartBody
import retrofit2.http.Url
import okhttp3.ResponseBody
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// ================= Fotoğraf analizi =================
data class SaglikCevabi(val durum: String?)

data class VucutSonucu(
    val basarili: Boolean,
    val hata: String?,
    val tip: String?,
    val aciklama: String?,
    @SerializedName("omuz_kalca") val omuzKalca: Double?,
    @SerializedName("bel_kalca") val belKalca: Double?
)

data class CiltSonucu(
    val basarili: Boolean,
    val hata: String?,
    @SerializedName("ten_tonu") val tenTonu: String?,
    @SerializedName("alt_ton") val altTon: String?,
    val mevsim: String?,
    val ita: Double?,
    @SerializedName("renk_hex") val renkHex: String?,
    // Ten rengi nereden ölçüldü (yakın yüz / kırpılmış yüz) açıklaması
    @SerializedName("not") val aciklamaNotu: String? = null
)

data class AnalizCevabi(
    val mesaj: String?,
    val genislik: Int,
    val yukseklik: Int,
    val vucut: VucutSonucu?,
    val cilt: CiltSonucu?,
    @SerializedName("islenmis_goruntu") val islenmisGoruntu: String?,
    @SerializedName("yuz_goruntu") val yuzGoruntu: String? = null
)

// ================= Renk analizi (yakın yüz) =================
data class Kalite(
    val keskinlik: Double,
    val parlaklik: Double,
    val uyarilar: List<String>?
)

data class RenkCilt(
    @SerializedName("ten_tonu") val tenTonu: String?,
    @SerializedName("alt_ton") val altTon: String?,
    val ita: Double?,
    @SerializedName("renk_hex") val renkHex: String?
)

data class RenkParca(
    val bulundu: Boolean,
    @SerializedName("renk_adi") val renkAdi: String?,
    @SerializedName("renk_hex") val renkHex: String?,
    val aciklama: String?
)

data class RenkCevabi(
    val basarili: Boolean,
    val hata: String?,
    val kalite: Kalite?,
    val cilt: RenkCilt?,
    val sac: RenkParca?,
    val goz: RenkParca?,
    val kontrast: String?,
    val mevsim: String?,
    val aciklama: String?,
    @SerializedName("yuz_kesiti") val yuzKesiti: String?,
    @SerializedName("islenmis_goruntu") val islenmisGoruntu: String?
)

// ================= Stil raporu ve rehber =================
data class RenkOrnegi(val ad: String, val hex: String, val rol: String?)

data class VucutBilgisi(
    val ad: String,
    @SerializedName("gorunen_ad") val gorunenAd: String? = null,   // erkeklerde: "Ters Üçgen (V)", "Oval"...
    val simge: String?,
    val tanim: String?,
    val hedef: String?,
    val yakisanlar: Map<String, List<String>>?,
    val kacin: List<String>?,
    val foto: String? = null     // vücut tipine uygun örnek kombin fotoğrafı
)

data class MevsimBilgisi(
    val ad: String,
    val simge: String?,
    val tanim: String?,
    val metal: String?,
    val palet: List<RenkOrnegi>?,
    val kacin: List<RenkOrnegi>?
)

data class KombinParcasi(
    val tur: String,
    val metin: String,
    @SerializedName("renk_adi") val renkAdi: String?,
    val hex: String,
    val sekil: String?
)

data class Kombin(
    val baslik: String,
    val parcalar: List<KombinParcasi>?,
    val foto: String? = null   // gerçek kombin fotoğrafının sunucudaki yolu (kombin-foto/...)
)

data class StilRaporu(
    val vucut: VucutBilgisi?,
    val renk: MevsimBilgisi?,
    val kombinler: List<Kombin>?,
    @SerializedName("kilitli_kombin_sayisi") val kilitliKombinSayisi: Int,
    @SerializedName("tercih_notu") val tercihNotu: String? = null,
    val boy: BoyBilgisi? = null,
    @SerializedName("makyaj_taki") val makyajTaki: MakyajTaki? = null,
    val gorunum: GorunumBilgisi? = null,
    @SerializedName("toplam_kombin") val toplamKombin: Int = 0
)

// Look-first sonuç: mevsim + cinsiyet + durum (Günlük / Ofis / Gece) için küratörlü görünümler
data class GorunumSekmesi(
    val anahtar: String,
    val ad: String,
    val makyaj: String,
    val kombin: String,
    val aksesuar: String,
    val gorunum: String,
    val renkler: List<String>,
    val uyum: Int,
    val foto: String
)

data class DetayNoktasi(val ad: String, val metin: String)

data class GorunumSecenegi(val ad: String, val metin: String, val foto: String)

data class GorunumDetayi(
    val baslik: String,
    val foto: String,
    val noktalar: List<DetayNoktasi>,
    val rozet: String,
    val neden: String,
    val uygun: List<String>,
    val kacin: List<String>,
    val secenekler: List<GorunumSecenegi>
)

data class GorunumBilgisi(
    val mevsim: String,
    val baslik: String,
    val sekmeler: List<GorunumSekmesi>,
    val palet: List<RenkOrnegi>,
    val metal: String,
    val kacin: List<String>,
    val neden: String,
    val detay: GorunumDetayi
)

// Renk mevsimine göre makyaj ve takı (erkekte aksesuar) önerileri
data class MakyajBolumu(val bolum: String, val renkler: List<RenkOrnegi>, val foto: String? = null)

// Alt ton / kontrast kartı: ad, açıklama ve örnek fotoğraf
data class OrnekNot(val ad: String, val metin: String, val foto: String? = null)

data class MakyajTaki(
    val mevsim: String,
    val makyaj: List<MakyajBolumu>?,      // erkekte null
    val fondoten: String? = null,
    val metal: String,
    val taslar: List<RenkOrnegi>,
    val inci: String? = null,
    val aksesuar: List<String>? = null,   // yalnızca erkekte
    val notlar: List<String> = emptyList(),
    // Her önerinin yanında gösterilen örnek fotoğraflar
    @SerializedName("taki_foto") val takiFoto: String? = null,
    @SerializedName("alt_ton") val altTon: OrnekNot? = null,
    @SerializedName("kontrast_notu") val kontrastNotu: OrnekNot? = null,
    @SerializedName("aksesuar_foto") val aksesuarFoto: String? = null,
    @SerializedName("bakim_foto") val bakimFoto: String? = null
)

data class BoyBilgisi(
    val boy: Double,
    @SerializedName("boy_grubu") val boyGrubu: String,
    @SerializedName("boy_onerileri") val boyOnerileri: List<String>
)

data class RaporIstegi(
    val tip: String?,
    val mevsim: String?,
    val premium: Boolean,
    // Kullanıcı tercihleri: etekli kombin istemiyor, istemediği renkler
    @SerializedName("etek_istemiyor") val etekIstemiyor: Boolean = false,
    @SerializedName("kacinilan_renkler") val kacinilanRenkler: List<String> = emptyList(),
    // Profil: "kadin", "erkek" ya da null; boy santimetre
    val cinsiyet: String? = null,
    val boy: Double? = null,
    val kontrast: String? = null    // renk analizindeki kontrast: makyaj önerisini kişiselleştirir
)

data class OlcuIstegi(
    val gogus: Double,
    val bel: Double,
    val kalca: Double,
    val cinsiyet: String? = null,
    val boy: Double? = null
)

data class OlcuCevabi(
    val tip: String,
    @SerializedName("bel_kalca") val belKalca: Double,
    @SerializedName("gogus_kalca_farki") val gogusKalcaFarki: Double,
    @SerializedName("gorunen_ad") val gorunenAd: String? = null,
    @SerializedName("boy_grubu") val boyGrubu: String? = null,
    @SerializedName("boy_onerileri") val boyOnerileri: List<String>? = null,
    val uyari: String? = null
)

// ================= Keşfet: trendler, uyarlama, haberler, rehber modülleri =================
data class TrendRengi(val hex: String, val ad: String, val oran: Double)

data class TrendAnalizi(
    val renkler: List<TrendRengi>?,
    val kontrast: String?,
    val kesim: String?,
    @SerializedName("kumas_dokusu") val kumasDokusu: String?
)

data class Trend(
    val kimlik: String,
    val baslik: String,
    val sezon: String,
    val cinsiyet: String,
    val ozet: String,
    @SerializedName("nasil_giyilir") val nasilGiyilir: List<String>?,
    val kumas: String?,
    val kaynak: String?,
    @SerializedName("foto_url") val fotoUrl: String?,
    val analiz: TrendAnalizi?
)

data class TrendSezonu(val kimlik: String, val baslik: String, val tarih: String, val ozet: String, val trendler: List<String>)

data class KesfetCevabi(val guncelleme: String, val arsiv: List<TrendSezonu>, val trendler: List<Trend>)

data class RenkEslesmesi(
    @SerializedName("trend_renk") val trendRenk: TrendRengi,
    @SerializedName("senin_rengin") val seninRengin: RenkOrnegi,
    @SerializedName("delta_e") val deltaE: Double,
    @SerializedName("zaten_uyumlu") val zatenUyumlu: Boolean
)

data class UyarlamaCevabi(val trend: String, val mevsim: String, val uyum: Int, val yorum: String, val eslesmeler: List<RenkEslesmesi>)

data class Haber(val kaynak: String, val baslik: String, val link: String, val tarih: String?)

data class HaberCevabi(val haberler: List<Haber>, val hata: String?)

// Rehber maddesi: her maddenin kendi başlığı, açıklaması ve örnek görseli
data class RehberOgesi(val baslik: String, val aciklama: String, val foto: String? = null)

data class RehberBolumu(
    val baslik: String,
    val maddeler: List<String>,              // eski düz metin (geri uyumluluk)
    val foto: String? = null,
    val ogeler: List<RehberOgesi> = emptyList()
)

data class RehberModulu(
    val kimlik: String,
    val baslik: String,
    val cinsiyet: String,
    val ozet: String,
    val bolumler: List<RehberBolumu>,
    val kategori: String = "Stil",
    val kisa: String? = null,
    val foto: String? = null
)

data class ModulCevabi(val moduller: List<RehberModulu>, @SerializedName("not") val bilgiNotu: String?)

data class RehberCevabi(
    @SerializedName("vucut_tipleri") val vucutTipleri: List<VucutBilgisi>?,
    val mevsimler: List<MevsimBilgisi>?
)

// ================= Sunucu uç noktaları =================
interface ApiService {
    @GET("health")
    suspend fun saglikKontrol(): SaglikCevabi

    @Multipart
    @POST("analyze")
    suspend fun analizEt(
        @Part file: MultipartBody.Part,
        @Part yuz: MultipartBody.Part?,   // isteğe bağlı yakın yüz fotoğrafı (null ise gönderilmez)
        @Query("mod") mod: String
    ): AnalizCevabi

    @Multipart
    @POST("renk-analizi")
    suspend fun renkAnalizi(@Part file: MultipartBody.Part): RenkCevabi

    @POST("rapor")
    suspend fun rapor(@Body istek: RaporIstegi): StilRaporu

    @POST("olcu")
    suspend fun olcu(@Body istek: OlcuIstegi): OlcuCevabi

    @GET("rehber")
    suspend fun rehber(): RehberCevabi

    @GET("kesfet")
    suspend fun kesfet(): KesfetCevabi

    @GET("kesfet/uyarla/{kimlik}")
    suspend fun uyarla(@Path("kimlik") kimlik: String, @Query("mevsim") mevsim: String): UyarlamaCevabi

    @GET("kesfet/haberler")
    suspend fun haberler(): HaberCevabi

    @GET("kesfet/rehber")
    suspend fun rehberModulleri(@Query("cinsiyet") cinsiyet: String?): ModulCevabi

    // Kombin fotoğrafı gibi dosyaları indirir
    @GET
    suspend fun dosyaIndir(@Url yol: String): ResponseBody
}

object ApiClient {
    // Emülatörde "adb reverse tcp:8000 tcp:8000" komutuyla bilgisayara bağlanır
    private const val BASE_URL = "http://127.0.0.1:8000/"

    private val loglayici = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(loglayici)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
