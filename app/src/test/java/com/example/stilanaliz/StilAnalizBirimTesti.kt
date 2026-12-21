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

    @Test fun olcuIstegindeCinsiyetVeBoyGider() {
        val json = com.google.gson.Gson().toJson(OlcuIstegi(110.0, 85.0, 98.0, "erkek", 182.0))
        assertTrue(json.contains("\"cinsiyet\":\"erkek\"") && json.contains("\"boy\":182.0"))
    }

    @Test fun kesfetCevabiOkunur() {
        val json = """{"guncelleme":"21.12.2026","arsiv":[{"kimlik":"s","baslik":"S","tarih":"t","ozet":"o","trendler":["a"]}],
            "trendler":[{"kimlik":"a","baslik":"Likit saten","sezon":"İY 2027","cinsiyet":"kadin","ozet":"x",
            "nasil_giyilir":["y"],"kumas":"Saten","kaynak":"k","foto_url":"kesfet-foto/a.jpg",
            "analiz":{"renkler":[{"hex":"#AABBCC","ad":"bej","oran":0.6}],"kontrast":"Yüksek","kesim":"Düz hat","kumas_dokusu":"Parlak"}}]}"""
        val c = com.google.gson.Gson().fromJson(json, KesfetCevabi::class.java)
        assertEquals("kesfet-foto/a.jpg", c.trendler[0].fotoUrl)
        assertEquals("Parlak", c.trendler[0].analiz?.kumasDokusu)
        assertEquals(listOf("a"), c.arsiv[0].trendler)
    }

    @Test fun makyajTakiOkunur() {
        val json = """{"vucut":null,"renk":null,"kombinler":[],"kilitli_kombin_sayisi":0,
            "makyaj_taki":{"mevsim":"Kış","makyaj":[{"bolum":"Ruj","renkler":[{"ad":"Fuşya","hex":"#C21E62","rol":null}]}],
            "fondoten":"Pembe alt ton","metal":"Gümüş","taslar":[{"ad":"Safir","hex":"#1F4AA8","rol":null}],"inci":"Beyaz",
            "aksesuar":null,"notlar":["Kontrastın yüksek"]}}"""
        val r = com.google.gson.Gson().fromJson(json, StilRaporu::class.java)
        assertEquals("Fuşya", r.makyajTaki?.makyaj?.get(0)?.renkler?.get(0)?.ad)
        assertEquals("Gümüş", r.makyajTaki?.metal)
    }
}
