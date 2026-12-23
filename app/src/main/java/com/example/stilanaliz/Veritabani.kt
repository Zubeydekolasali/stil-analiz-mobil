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

@Entity(tableName = "analiz_kayitlari")
data class AnalizKaydi(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tarih: Long,
    val tur: String,
    val vucutTipi: String?,
    val mevsim: String?,
    val ozet: String
)

@Dao
interface AnalizDao {
    @Insert
    suspend fun ekle(kayit: AnalizKaydi)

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
