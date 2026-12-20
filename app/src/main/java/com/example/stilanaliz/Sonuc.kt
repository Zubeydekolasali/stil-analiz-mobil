package com.example.stilanaliz

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stilanaliz.ui.theme.*

// ===================================================================
// SONUÇ EKRANI: analiz bitince otomatik açılır
// ===================================================================
@Composable
fun SonucEkrani(
    tur: SonucTuru,
    durum: UygulamaDurumu,
    onKapat: () -> Unit,
    onPremium: () -> Unit,
    onVucut: () -> Unit,
    onRenk: () -> Unit,
    onKesfet: () -> Unit = {}
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Bej)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Üst bar
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "←",
                    fontSize = 24.sp,
                    color = Kahve,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onKapat() }
                        .padding(8.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("SONUCUN", style = MaterialTheme.typography.labelLarge, color = Karamel, letterSpacing = 3.sp)
            }

            when (tur) {
                SonucTuru.VUCUT_FOTO -> VucutFotoSonucu(durum)
                SonucTuru.OLCU -> OlcuSonucu(durum)
                SonucTuru.RENK -> RenkSonucu(durum, onPremium)
            }

            Etiket("✓  Sonucun profiline kaydedildi", zemin = Color(0xFFE3EDE4), yazi = Color(0xFF2E5A36))

            durum.rapor?.let {
                StilRaporuBolumu(
                    it, durum.premium, onPremium,
                    onVucutAnalizi = onVucut,
                    onRenkAnalizi = onRenk
                )
            }

            durum.rapor?.boy?.let { BoyOnerileriKarti(it.boyGrubu, it.boy.toInt(), it.boyOnerileri) }

            StilKarti(zemin = KaramelAcik) {
                Text("BU SEZONUN TRENDLERİ", style = MaterialTheme.typography.labelSmall, color = Kahve, letterSpacing = 2.sp)
                Text(
                    "Defile trendlerini gör ve 'Mevsimime uyarla' ile renklerini kendi paletine çevir.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KoyuMetin
                )
                IkincilButon("Keşfet'e git", onClick = onKesfet, modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(8.dp))
            AnaButon("Ana sayfaya dön", onClick = onKapat)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun BuyukSonucKarti(ust: String, baslik: String, aciklama: String?) {
    Surface(Modifier.fillMaxWidth(), shape = KartSekli, color = Kahve) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(ust, style = MaterialTheme.typography.labelSmall, color = KaramelAcik, letterSpacing = 2.sp)
            Text(baslik, style = MaterialTheme.typography.displaySmall, color = Krem)
            if (!aciklama.isNullOrBlank()) {
                Text(aciklama, style = MaterialTheme.typography.bodyMedium, color = Krem.copy(alpha = 0.85f))
            }
        }
    }
}

// ---------------- Fotoğrafla vücut analizi ----------------
@Composable
private fun VucutFotoSonucu(durum: UygulamaDurumu) {
    val sonuc = durum.analizSonuc ?: return
    val vucut = sonuc.vucut
    if (vucut != null && vucut.basarili) {
        BuyukSonucKarti("VÜCUT TİPİN", durum.rapor?.vucut?.gorunenAd ?: vucut.tip ?: "-", vucut.aciklama)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiket("Omuz / kalça: ${vucut.omuzKalca}")
            Etiket("Bel / kalça: ${vucut.belKalca}")
        }
    } else if (vucut != null) {
        VucutSonucKarti(vucut)
    }
    sonuc.cilt?.let { CiltSonucKarti(it) }
    durum.analizGorsel?.let {
        Text("Analiz görseli", style = MaterialTheme.typography.titleMedium, color = KoyuMetin)
        FotoOnizleme(it, 440.dp)
    }
}

// ---------------- Ölçüyle vücut analizi ----------------
@Composable
private fun OlcuSonucu(durum: UygulamaDurumu) {
    val o = durum.olcuSonuc ?: return
    BuyukSonucKarti("VÜCUT TİPİN", o.gorunenAd ?: o.tip, durum.rapor?.vucut?.tanim)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Etiket("Bel / kalça: ${o.belKalca}")
        Etiket("Göğüs − kalça: ${o.gogusKalcaFarki} cm")
    }
    o.uyari?.let { Etiket(it, zemin = Color(0xFFF6E1DA), yazi = Color(0xFF7A2E1A)) }
}

// ---------------- Renk analizi ----------------
@Composable
private fun OzellikSutunu(baslik: String, hex: String?, ad: String, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (hex != null) {
            RenkNoktasi(hex, 52.dp)
        } else {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE6DDD2))
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(baslik.buyukHarf(), style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 1.sp)
        Text(ad, style = MaterialTheme.typography.bodySmall, color = KoyuMetin, textAlign = TextAlign.Center)
    }
}

@Composable
private fun DrapajHucresi(yuz: Bitmap, ad: String, hex: String, yakisiyor: Boolean, modifier: Modifier) {
    Column(modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(hexRenk(hex)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Image(
                bitmap = yuz.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxHeight(0.9f),
                contentScale = ContentScale.Fit
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(ad, style = MaterialTheme.typography.labelSmall, color = KoyuMetin, textAlign = TextAlign.Center)
        Text(
            if (yakisiyor) "Işıltı verir" else "Soldurur",
            style = MaterialTheme.typography.labelSmall,
            color = if (yakisiyor) Color(0xFF3B6D11) else Color(0xFFA32D2D)
        )
    }
}

@Composable
private fun DrapajIzgarasi(yuz: Bitmap, mevsim: MevsimBilgisi) {
    val ogeler = mevsim.palet.orEmpty().take(6).map { it to true } +
            mevsim.kacin.orEmpty().take(3).map { it to false }
    ogeler.chunked(3).forEach { satir ->
        Row(Modifier.fillMaxWidth()) {
            satir.forEach { (renk, iyi) -> DrapajHucresi(yuz, renk.ad, renk.hex, iyi, Modifier.weight(1f)) }
            repeat(3 - satir.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun RenkSonucu(durum: UygulamaDurumu, onPremium: () -> Unit) {
    val sonuc = durum.renkSonuc ?: return
    BuyukSonucKarti("RENK MEVSİMİN", sonuc.mevsim ?: "-", sonuc.aciklama)

    val uyarilar = sonuc.kalite?.uyarilar.orEmpty()
    if (uyarilar.isNotEmpty()) {
        StilKarti(zemin = Color(0xFFF6EBDD)) {
            Text("Fotoğraf ipuçları", style = MaterialTheme.typography.titleMedium, color = Kahve)
            uyarilar.forEach { Text("•  $it", style = MaterialTheme.typography.bodySmall, color = YumusakMetin) }
        }
    }

    StilKarti {
        Text("ÖZELLİKLERİN", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
        val sac = sonuc.sac
        val goz = sonuc.goz
        Row(Modifier.fillMaxWidth()) {
            OzellikSutunu("Ten", sonuc.cilt?.renkHex, sonuc.cilt?.tenTonu ?: "-", Modifier.weight(1f))
            OzellikSutunu(
                "Saç",
                if (sac != null && sac.bulundu) sac.renkHex else null,
                if (sac != null && sac.bulundu) sac.renkAdi ?: "-" else "Görünmüyor",
                Modifier.weight(1f)
            )
            OzellikSutunu(
                "Göz",
                if (goz != null && goz.bulundu) goz.renkHex else null,
                if (goz != null && goz.bulundu) goz.renkAdi ?: "-" else "Görünmüyor",
                Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiket("Alt ton: ${sonuc.cilt?.altTon ?: "-"}")
            Etiket("Kontrast: ${sonuc.kontrast ?: "-"}")
        }
    }

    val yuz = durum.yuzKesiti
    val mevsimBilgisi = durum.rapor?.renk
    if (yuz != null && mevsimBilgisi != null) {
        BolumBasligi("Sanal drapaj", "Yüzün bu renklerle")
        if (durum.premium) {
            DrapajIzgarasi(yuz, mevsimBilgisi)
        } else {
            KilitliKart("Sanal drapaj", "Yüzünü paletindeki renklerle yan yana gör.", onPremium)
        }
    }

    durum.renkGorsel?.let {
        Text("Analiz adımları", style = MaterialTheme.typography.titleMedium, color = KoyuMetin)
        FotoOnizleme(it, 440.dp)
    }
}


// ---------------- Boya göre öneriler ----------------
@Composable
private fun BoyOnerileriKarti(grup: String, boy: Int, oneriler: List<String>) {
    StilKarti {
        Text("BOYUNA GÖRE", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
        Text("$boy cm · $grup boy", style = MaterialTheme.typography.titleMedium, color = KoyuMetin)
        oneriler.forEach { o ->
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    Modifier
                        .padding(top = 7.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Karamel)
                )
                Spacer(Modifier.width(10.dp))
                Text(o, style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
            }
        }
    }
}
