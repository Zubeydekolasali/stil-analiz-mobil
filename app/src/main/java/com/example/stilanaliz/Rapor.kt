package com.example.stilanaliz

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// ================= Kişisel stil raporu =================
@Composable
fun StilRaporuBolumu(
    rapor: StilRaporu,
    premium: Boolean,
    onPremium: () -> Unit,
    onVucutAnalizi: (() -> Unit)? = null,
    onRenkAnalizi: (() -> Unit)? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Spacer(Modifier.height(8.dp))
        BolumBasligi("Stil raporun", "Sana özel öneriler")

        rapor.renk?.let { PaletKarti(it) }
        rapor.vucut?.let { VucutRehberKarti(it, acikBaslar = true) }

        val kombinler = rapor.kombinler.orEmpty()
        if (kombinler.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            BolumBasligi("Kombinler", "Senin için seçtiklerimiz")
            rapor.tercihNotu?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
            }
            kombinler.forEach { KombinKarti(it) }
        }
        if (!premium && rapor.kilitliKombinSayisi > 0) {
            KilitliKart(
                "+${rapor.kilitliKombinSayisi} kombin daha",
                "Tüm kişisel kombinlerini Premium ile aç.",
                onPremium
            )
        }

        if (rapor.vucut == null && onVucutAnalizi != null) {
            YonlendirmeKarti("Kombin önerileri için vücut tipini de öğren.", "Vücut analizi yap", onVucutAnalizi)
        }
        if (rapor.renk == null && onRenkAnalizi != null) {
            YonlendirmeKarti("Kombinlerini sana yakışan renklerle eşleştirelim.", "Renk analizi yap", onRenkAnalizi)
        }
    }
}

// ================= Renk paleti kartı =================
@Composable
fun RenkHucresi(renk: RenkOrnegi, modifier: Modifier = Modifier, kacin: Boolean = false) {
    Column(modifier.padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(hexRenk(renk.hex)),
            contentAlignment = Alignment.Center
        ) {
            if (kacin) Text("✕", color = Color.White, fontSize = 18.sp)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            renk.ad,
            style = MaterialTheme.typography.labelSmall,
            color = YumusakMetin,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun RenkSatirlari(renkler: List<RenkOrnegi>, kacin: Boolean = false) {
    renkler.chunked(4).forEach { satir ->
        Row(Modifier.fillMaxWidth()) {
            satir.forEach { RenkHucresi(it, Modifier.weight(1f), kacin) }
            repeat(4 - satir.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
fun PaletKarti(m: MevsimBilgisi) {
    StilKarti {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(m.simge ?: "", fontSize = 28.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("RENK MEVSİMİ", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
                Text(m.ad, style = MaterialTheme.typography.headlineSmall, color = Kahve)
            }
        }
        m.tanim?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = YumusakMetin) }

        Text("Paletin", style = MaterialTheme.typography.titleMedium, color = KoyuMetin)
        RenkSatirlari(m.palet.orEmpty())

        val kacin = m.kacin.orEmpty()
        if (kacin.isNotEmpty()) {
            Text("Kaçınman gerekenler", style = MaterialTheme.typography.titleMedium, color = KoyuMetin)
            RenkSatirlari(kacin, kacin = true)
        }
        m.metal?.let { Etiket("Takılar: $it") }
    }
}

// ================= Vücut tipi rehber kartı =================
@Composable
fun VucutRehberKarti(v: VucutBilgisi, acikBaslar: Boolean) {
    var acik by remember(v.ad) { mutableStateOf(acikBaslar) }
    StilKarti {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { acik = !acik },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(v.simge ?: "", fontSize = 26.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("VÜCUT TİPİ", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
                Text(v.gorunenAd ?: v.ad, style = MaterialTheme.typography.headlineSmall, color = Kahve)
            }
            Text(if (acik) "−" else "+", style = MaterialTheme.typography.headlineSmall, color = Vizon)
        }
        v.tanim?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = YumusakMetin) }

        if (acik) {
            v.hedef?.let {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(KaramelAcik)
                        .padding(14.dp)
                ) {
                    Text("HEDEF", style = MaterialTheme.typography.labelSmall, color = Kahve, letterSpacing = 2.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = Kahve)
                }
            }
            v.yakisanlar.orEmpty().forEach { (kategori, liste) ->
                Text(kategori, style = MaterialTheme.typography.titleMedium, color = Kahve)
                liste.forEach {
                    Text("•  $it", style = MaterialTheme.typography.bodyMedium, color = KoyuMetin)
                }
            }
            val kacin = v.kacin.orEmpty()
            if (kacin.isNotEmpty()) {
                Text("Kaçın", style = MaterialTheme.typography.titleMedium, color = Color(0xFF8A3A26))
                kacin.forEach {
                    Text("×  $it", style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
                }
            }
        }
    }
}

// ================= Kombin kartı =================
@Composable
fun KombinKarti(kombin: Kombin) {
    val parcalar = kombin.parcalar.orEmpty()
    StilKarti {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            val foto = kombinFotosu(kombin.foto)
            if (foto != null) {
                // Gerçek bir insanın giydiği örnek kombin
                Image(
                    bitmap = foto.asImageBitmap(),
                    contentDescription = kombin.baslik,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 120.dp, height = 176.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
            } else {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Bej)
                        .padding(10.dp)
                ) {
                    KiyafetCizimi(parcalar)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(kombin.baslik, style = MaterialTheme.typography.titleLarge, color = Kahve)
                parcalar.forEach { p ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RenkNoktasi(p.hex, 14.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(p.metin, style = MaterialTheme.typography.bodyMedium, color = KoyuMetin)
                    }
                }
            }
        }
    }
}

// İndirilen kombin fotoğrafları tekrar indirilmesin diye bellekte tutulur
private val kombinFotoOnbellegi = mutableMapOf<String, Bitmap>()

@Composable
fun kombinFotosu(yol: String?): Bitmap? {
    val sonuc by produceState(initialValue = yol?.let { kombinFotoOnbellegi[it] }, yol) {
        // Yol değişince (ör. Günlük -> Gece, filtre değişimi) eski fotoğraf ekranda kalmasın
        value = yol?.let { kombinFotoOnbellegi[it] }
        if (yol == null || value != null) return@produceState
        value = try {
            withContext(Dispatchers.IO) {
                ApiClient.api.dosyaIndir(yol).byteStream().use { BitmapFactory.decodeStream(it) }
            }?.also { kombinFotoOnbellegi[yol] = it }
        } catch (e: Exception) {
            null   // fotoğraf alınamazsa çizim gösterilir
        }
    }
    return sonuc
}
