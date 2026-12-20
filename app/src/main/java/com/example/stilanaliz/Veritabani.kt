package com.example.stilanaliz

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

// ===================================================================
// ROOM VERİ TABANI (Hafta 10): analiz geçmişi telefonda saklanır
// Entity = tablo, Dao = sorgular, Database = veri tabanının kendisi
// ===================================================================

// Tablo: her satır bir analiz sonucu
@Entity(tableName = "analiz_kayitlari")
data class AnalizKaydi(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tarih: Long,             // System.currentTimeMillis()
    val tur: String,             // "Fotoğraf", "Ölçü", "Renk", "Elle düzeltme"
    val vucutTipi: String?,
    val mevsim: String?,
    val ozet: String             // ekranda gösterilecek kısa açıklama
)

// Sorgular: ekleme, listeleme, silme
@Dao
interface AnalizDao {
    @Insert
    suspend fun ekle(kayit: AnalizKaydi)

    // Flow: tablo değişince liste kendiliğinden güncellenir
    @Query("SELECT * FROM analiz_kayitlari ORDER BY tarih DESC")
    fun tumu(): Flow<List<AnalizKaydi>>

    @Delete
    suspend fun sil(kayit: AnalizKaydi)

    @Query("DELETE FROM analiz_kayitlari")
    suspend fun hepsiniSil()
}

@Database(entities = [AnalizKaydi::class], version = 1, exportSchema = false)
abstract class StilVeritabani : RoomDatabase() {
    abstract fun analizDao(): AnalizDao

    companion object {
        // Uygulama boyunca tek bir veri tabanı nesnesi (Singleton)
        @Volatile
        private var ornek: StilVeritabani? = null

        fun getir(context: Context): StilVeritabani =
            ornek ?: synchronized(this) {
                ornek ?: Room.databaseBuilder(
                    context.applicationContext,
                    StilVeritabani::class.java,
                    "stil_analiz.db"
                ).build().also { ornek = it }
            }
    }
}
