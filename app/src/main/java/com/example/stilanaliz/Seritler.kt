package com.example.stilanaliz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.stilanaliz.ui.theme.*

// Geniş ekran (tablet) mı? Uygulama.kt ekran genişliğine göre doldurur; kartlar buna göre 1 ya da 2 sütun olur.
val LocalTablet = staticCompositionLocalOf { false }

// ===================================================================
// RENK ŞERİDİ: büyük daireler yerine yatay, tek parça renk şeridi
// ===================================================================
@Composable
fun RenkSeridi(
    renkler: List<RenkOrnegi>,
    modifier: Modifier = Modifier,
    adlar: Boolean = true,
    yukseklik: Dp = 26.dp,
    agirliklar: List<Float>? = null      // ör. trend renklerinin oranları; boşsa eşit genişlik
) {
    if (renkler.isEmpty()) return
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(yukseklik)
                .clip(RoundedCornerShape(50))
                .border(1.dp, CizgiRengi, RoundedCornerShape(50))
        ) {
            renkler.forEachIndexed { i, r ->
                Box(
                    Modifier
                        .weight(agirliklar?.getOrNull(i)?.coerceAtLeast(0.05f) ?: 1f)
                        .fillMaxHeight()
                        .background(hexRenk(r.hex))
                )
            }
        }
        if (adlar) {
            Row(Modifier.fillMaxWidth()) {
                renkler.forEachIndexed { i, r ->
                    Text(
                        r.ad,
                        style = MaterialTheme.typography.labelSmall,
                        color = YumusakMetin,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(agirliklar?.getOrNull(i)?.coerceAtLeast(0.05f) ?: 1f)
                    )
                }
            }
        }
    }
}

// Küçük uyarı üçgeni (emoji yerine çizim)
@Composable
private fun UyariSimgesi(renk: Color) {
    Canvas(Modifier.size(14.dp)) {
        val p = Path().apply {
            moveTo(size.width / 2, 1f)
            lineTo(size.width - 1f, size.height - 1f)
            lineTo(1f, size.height - 1f)
            close()
        }
        drawPath(p, renk, style = Stroke(width = 1.6.dp.toPx()))
        drawLine(renk, Offset(size.width / 2, size.height * 0.38f), Offset(size.width / 2, size.height * 0.66f), 1.6.dp.toPx())
        drawCircle(renk, 1.1.dp.toPx(), Offset(size.width / 2, size.height * 0.8f))
    }
}

@Composable
fun KacinRozeti(renkler: List<String>) {
    if (renkler.isEmpty()) return
    val koyu = Color(0xFF7A2E1A)
    Row(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF6E1DA))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        UyariSimgesi(koyu)
        Spacer(Modifier.width(6.dp))
        Text("Kaçın: ", style = MaterialTheme.typography.labelLarge, color = koyu, fontWeight = FontWeight.SemiBold)
        Text(renkler.joinToString(", "), style = MaterialTheme.typography.labelLarge, color = koyu)
    }
}

@Composable
fun MetalRozeti(metal: String?) {
    if (metal.isNullOrBlank()) return
    Row(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFEDE7E0))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Metal: ", style = MaterialTheme.typography.labelLarge, color = KoyuMetin, fontWeight = FontWeight.SemiBold)
        Text(metal, style = MaterialTheme.typography.labelLarge, color = KoyuMetin)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KacinMetalRozetleri(kacin: List<String>, metal: String?) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        KacinRozeti(kacin)
        MetalRozeti(metal)
    }
}

// ===================================================================
// TAM FOTOĞRAF: kırpmadan, doğal en-boy oranıyla gösterir. Kutuda kalan boşluk aynı
// fotoğrafın yumuşatılmış (bulanık) ve soluk bir kopyasıyla doldurulur.
// ===================================================================
@Composable
fun TamFoto(yol: String?, aciklama: String, modifier: Modifier, yuvarlak: Dp = 18.dp) {
    val foto = kombinFotosu(yol)
    Box(modifier.clip(RoundedCornerShape(yuvarlak)).background(Color(0xFFEDE6DD)), contentAlignment = Alignment.Center) {
        if (foto != null) {
            val bmp = foto.asImageBitmap()
            Image(bmp, null, contentScale = ContentScale.Crop, alpha = 0.45f,
                modifier = Modifier.matchParentSize().blur(24.dp))
            Image(bmp, aciklama, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
        }
    }
}

// Büyük gösterim (modal): fotoğraf ekrana tam sığar, en-boy oranı korunur, hiçbir yeri kesilmez
@Composable
fun BuyukFotoPenceresi(yol: String, baslik: String, aciklama: String?, onKapat: () -> Unit) {
    val foto = kombinFotosu(yol)
    val oran = foto?.let { it.width.toFloat() / it.height.coerceAtLeast(1) } ?: 0.8f
    Dialog(onDismissRequest = onKapat) {
        Surface(shape = RoundedCornerShape(22.dp), color = Krem) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 520.dp)
                        .aspectRatio(oran, matchHeightConstraintsFirst = true)
                        .align(Alignment.CenterHorizontally)
                ) {
                    TamFoto(yol, "$baslik örneği (büyük)", Modifier.fillMaxSize(), 16.dp)
                }
                Text(baslik, style = MaterialTheme.typography.titleMedium, color = KoyuMetin)
                aciklama?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = YumusakMetin) }
                TextButton(onClick = onKapat, modifier = Modifier.align(Alignment.End)) { Text("Kapat", color = Kahve) }
            }
        }
    }
}

// ===================================================================
// ÖRNEK FOTOĞRAF: küçük kare; dokununca büyür
// ===================================================================
@Composable
fun OrnekFoto(yol: String?, baslik: String, aciklama: String? = null, boyut: Dp = 64.dp) {
    if (yol == null) return
    var buyuk by remember { mutableStateOf(false) }
    Box(
        Modifier
            .size(boyut)
            .clip(RoundedCornerShape(12.dp))
            .clickable { buyuk = true }
            .semantics { contentDescription = "$baslik örneği" }
    ) {
        SunucuFotosu(yol, "$baslik örneği", Modifier.fillMaxSize(), 12.dp)
    }
    if (buyuk) BuyukFotoPenceresi(yol, baslik, aciklama) { buyuk = false }
}

// Öneri kartı: solda örnek fotoğraf, sağda başlık, metin ve isteğe bağlı ince renk şeridi
@Composable
fun OneriKarti(
    baslik: String,
    metin: String,
    foto: String?,
    modifier: Modifier = Modifier,
    renkler: List<RenkOrnegi> = emptyList()
) {
    Surface(modifier, shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, CizgiRengi)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OrnekFoto(foto, baslik, metin)
            if (foto != null) Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(baslik, style = MaterialTheme.typography.titleSmall, color = KoyuMetin, fontWeight = FontWeight.SemiBold)
                Text(metin, style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
                if (renkler.isNotEmpty()) RenkSeridi(renkler, adlar = false, yukseklik = 10.dp, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

// Izgara: telefonda 1, tablette 2 sütun (ya da verilen sütun sayısı)
@Composable
fun <T> Izgara(
    ogeler: List<T>,
    sutun: Int = if (LocalTablet.current) 2 else 1,
    aralik: Dp = 12.dp,
    icerik: @Composable (T, Modifier) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(aralik)) {
        ogeler.chunked(sutun).forEach { satir ->
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(aralik)) {
                satir.forEach { icerik(it, Modifier.weight(1f).fillMaxHeight()) }
                repeat(sutun - satir.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun BolumAltBasligi(metin: String) {
    Text(metin, style = MaterialTheme.typography.titleLarge, color = KoyuMetin)
}

// ===================================================================
// MAKYAJ / TAKI / ALT TON / KONTRAST (erkekte aksesuar ve bakım) önerileri
// Her önerinin yanında örnek fotoğraf; renkler ince şerit olarak
// ===================================================================
@Composable
fun MakyajTakiKarti(m: MakyajTaki) {
    val makyaj = m.makyaj
    val kontrastNotu = m.kontrastNotu
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (makyaj != null) {
            BolumAltBasligi("Makyaj Önerilerin · ${m.mevsim}")
            Izgara(makyaj) { b, mod ->
                OneriKarti(b.bolum, b.renkler.joinToString(", ") { it.ad }, b.foto, mod, b.renkler)
            }
            m.fondoten?.let { Text("Fondöten: $it", style = MaterialTheme.typography.bodySmall, color = YumusakMetin) }
        } else {
            BolumAltBasligi("Aksesuar & Bakım · ${m.mevsim}")
            val kartlar = listOfNotNull(
                Triple("Aksesuar", m.aksesuar.orEmpty().joinToString(" · "), m.aksesuarFoto),
                m.notlar.firstOrNull()?.let { Triple("Bakım", it, m.bakimFoto) }
            )
            Izgara(kartlar) { (b, t, f), mod -> OneriKarti(b, t, f, mod) }
        }

        BolumAltBasligi(if (makyaj != null) "Takı, Alt Ton & Kontrast" else "Metal, Alt Ton & Kontrast")
        val takiMetni = buildString {
            append(m.metal)
            m.inci?.let { append(" · İnci: $it") }
        }
        val kartlar = listOfNotNull(
            Triple(if (makyaj != null) "Takı" else "Metal", takiMetni, m.takiFoto) to m.taslar,
            m.altTon?.let { Triple("Alt Ton · ${it.ad}", it.metin, it.foto) to emptyList() },
            kontrastNotu?.let { Triple("Kontrast · ${it.ad}", it.metin, it.foto) to emptyList() }
        )
        Izgara(kartlar) { (k, renkler), mod -> OneriKarti(k.first, k.second, k.third, mod, renkler) }

        // Diğer notlar (kontrast notu kartta gösterildiği için tekrar edilmez)
        val digerNotlar = m.notlar.filter { kontrastNotu == null || it != kontrastNotu.metin }
            .let { if (makyaj == null) it.drop(1) else it }
        digerNotlar.forEach { n ->
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    Modifier
                        .padding(top = 7.dp)
                        .size(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Karamel)
                )
                Spacer(Modifier.width(10.dp))
                Text(n, style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
            }
        }
    }
}
