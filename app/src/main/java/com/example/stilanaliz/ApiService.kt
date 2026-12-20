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
    val simge: String?,
    val tanim: String?,
    val hedef: String?,
    val yakisanlar: Map<String, List<String>>?,
    val kacin: List<String>?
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
    @SerializedName("tercih_notu") val tercihNotu: String? = null
)

data class RaporIstegi(
    val tip: String?,
    val mevsim: String?,
    val premium: Boolean,
    // Kullanıcı tercihleri: etekli kombin istemiyor, istemediği renkler
    @SerializedName("etek_istemiyor") val etekIstemiyor: Boolean = false,
    @SerializedName("kacinilan_renkler") val kacinilanRenkler: List<String> = emptyList()
)

data class OlcuIstegi(val gogus: Double, val bel: Double, val kalca: Double)

data class OlcuCevabi(
    val tip: String,
    @SerializedName("bel_kalca") val belKalca: Double,
    @SerializedName("gogus_kalca_farki") val gogusKalcaFarki: Double
)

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
