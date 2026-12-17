package com.example.stilanaliz

import com.google.gson.annotations.SerializedName
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import java.util.concurrent.TimeUnit

// Sunucudan gelen cevapların kalıpları
data class SaglikCevabi(val durum: String)

data class AnalizCevabi(
    val mesaj: String,
    val genislik: Int,
    val yukseklik: Int,
    @SerializedName("islenmis_goruntu") val islenmisGoruntu: String?
)

// Sunucudaki uç noktalar
interface ApiService {
    @GET("health")
    suspend fun saglikKontrol(): SaglikCevabi

    @Multipart
    @POST("analyze")
    suspend fun analizEt(@Part file: MultipartBody.Part): AnalizCevabi
}

object ApiClient {
    // Emülatörde bilgisayarın adresi her zaman 10.0.2.2'dir
    private const val BASE_URL = "http://127.0.0.1:8000/"

    private val loglayici = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(loglayici)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
