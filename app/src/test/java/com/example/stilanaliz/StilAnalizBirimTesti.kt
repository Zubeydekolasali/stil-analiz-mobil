package com.example.stilanaliz

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Android'e bağlı olmayan fonksiyonların birim testleri (Android Studio: sağ tık → Run)
class StilAnalizBirimTesti {

    // ---- Ölçü doğrulama: doğru, hatalı ve sınır değerler ----
    @Test fun gecerliOlcuHataVermez() = assertNull(olcuHatasi("90"))
    @Test fun virgulluOlcuKabulEdilir() = assertNull(olcuHatasi("72,5"))
    @Test fun bosOlcuReddedilir() = assertEquals("Bu alan boş bırakılamaz.", olcuHatasi(""))
    @Test fun harfReddedilir() = assertEquals("Geçerli bir sayı gir.", olcuHatasi("abc"))
    @Test fun negatifReddedilir() = assertEquals("Ölçü sıfırdan büyük olmalı.", olcuHatasi("-5"))
    @Test fun sifirReddedilir() = assertEquals("Ölçü sıfırdan büyük olmalı.", olcuHatasi("0"))
    @Test fun altSinir40Kabul() = assertNull(olcuHatasi("40"))
    @Test fun altSinirAltiReddedilir() = assertEquals("40 ile 200 cm arasında bir değer gir.", olcuHatasi("39"))
    @Test fun ustSinir200Kabul() = assertNull(olcuHatasi("200"))
    @Test fun ustSinirUstuReddedilir() = assertEquals("40 ile 200 cm arasında bir değer gir.", olcuHatasi("201"))

    // ---- QR stil kartı metni ----
    @Test fun stilKartiTumBilgilerleOlusur() {
        val metin = stilKartiMetni("Kum Saati", "Kış", "Saf beyaz, Lacivert")
        assertTrue(metin.contains("Vücut tipi: Kum Saati"))
        assertTrue(metin.contains("Renk mevsimi: Kış"))
        assertTrue(metin.contains("Renklerim: Saf beyaz, Lacivert"))
    }

    @Test fun eksikBilgideTireYazar() {
        val metin = stilKartiMetni(null, "Yaz", null)
        assertTrue(metin.contains("Vücut tipi: -"))
        assertTrue(!metin.contains("Renklerim"))
    }

    // ---- Kullanıcı tercihleri sunucuya doğru adlarla gider (Python tarafındaki alan adları) ----
    @Test fun tercihlerJsonAlanAdlariDogru() {
        val json = com.google.gson.Gson().toJson(RaporIstegi("Kum Saati", "Kış", false, true, listOf("Siyah")))
        assertTrue(json.contains("\"etek_istemiyor\":true"))
        assertTrue(json.contains("\"kacinilan_renkler\":[\"Siyah\"]"))
    }
}
