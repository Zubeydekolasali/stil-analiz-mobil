package com.example.stilanaliz

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stilanaliz.ui.theme.*

// ===================================================================
// ORTAK PARÇALAR: üst çubuk, sunucudan gelen fotoğraf, simge düğmesi
// ===================================================================
@Composable
fun UstCubuk(baslik: String, onGeri: (() -> Unit)? = null, sag: @Composable RowScope.() -> Unit = {}) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.width(96.dp)) {
                if (onGeri != null) SimgeDugme(Simge.GERI, "Geri", onGeri)
            }
            Text(
                baslik,
                style = MaterialTheme.typography.titleLarge,
                color = KoyuMetin,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Row(Modifier.width(96.dp), horizontalArrangement = Arrangement.End, content = sag)
        }
        HorizontalDivider(color = CizgiRengi)
    }
}

@Composable
fun SimgeDugme(simge: Simge, aciklama: String, onClick: () -> Unit, renk: Color = Kahve) {
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = aciklama },
        contentAlignment = Alignment.Center
    ) { SimgeCiz(simge, renk, 22.dp) }
}

@Composable
fun SunucuFotosu(yol: String?, aciklama: String, modifier: Modifier, yuvarlak: Dp = 18.dp) {
    val foto = kombinFotosu(yol)
    if (foto != null) {
        Image(
            bitmap = foto.asImageBitmap(),
            contentDescription = aciklama,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = modifier.clip(RoundedCornerShape(yuvarlak))
        )
    } else {
        Box(modifier.clip(RoundedCornerShape(yuvarlak)).background(Color(0xFFE6DDD2)))
    }
}


// ===================================================================
// ÖNERİLER: look-first sonuç ekranı (Günlük / Ofis / Gece)
// ===================================================================
@Composable
fun OnerilerEkrani(
    vm: MainViewModel,
    durum: UygulamaDurumu,
    onDetay: () -> Unit,
    onKombinler: () -> Unit,
    onAnalizeBasla: () -> Unit,
    onPremium: () -> Unit = {}
) {
    val context = LocalContext.current
    val g = durum.rapor?.gorunum
    var sekme by rememberSaveable { mutableStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        UstCubuk("Analiz Sonucu") {
            if (g != null) {
                SimgeDugme(Simge.PAYLAS, "Paylaş", { paylas(context, durum, g.sekmeler[sekme]) })
                SimgeDugme(Simge.KAYDET, "Kaydet", { vm.gorunumuKaydet(g.sekmeler[sekme]) })
            }
        }
        if (g == null) {
            BosOneriler(durum, onAnalizeBasla)
            return@Column
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(g.baslik, style = MaterialTheme.typography.labelLarge, color = Karamel, letterSpacing = 1.sp)
            IkiliSecim(g.sekmeler.map { it.ad }, sekme) { sekme = it }

            val s = g.sekmeler[sekme]
            // Ücretsiz: Günlük açık. Ofis / Gece Pro (ya da deneme hakkıyla açılır)
            val anahtar = "senaryo_${s.anahtar}"
            if (sekme > 0 && !durum.acik(anahtar)) {
                Box {
                    SunucuFotosu(s.foto, "${s.ad} görünümü", Modifier.fillMaxWidth().height(260.dp), 22.dp)
                    Box(
                        Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Kahve.copy(alpha = 0.55f))
                    )
                    Text("${s.ad} görünümü", style = MaterialTheme.typography.headlineSmall, color = Krem,
                        modifier = Modifier.align(Alignment.Center))
                }
                ProKilidi(
                    baslik = "${s.ad} kombin ve makyaj detayları Pro'da",
                    aciklama = "Ofis ve Gece senaryoları, etkinlik ve seyahat kombinleri ve sınırsız kombin Pro ile açılır.",
                    kredi = durum.denemeKredisi,
                    onDene = { vm.denemeKullan(anahtar) },
                    onPremium = onPremium
                )
            } else GorunumKarti(durum, g, s)

            // Renk paleti: yatay şerit + Kaçın / Metal rozetleri
            StilKarti {
                Text("Renk Paletin · ${g.mevsim}", style = MaterialTheme.typography.titleLarge, color = KoyuMetin)
                Text(g.neden, style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
                RenkSeridi(g.palet)
                KacinMetalRozetleri(g.kacin, g.metal)
            }

            // Makyaj (erkekte aksesuar ve bakım), takı, alt ton ve kontrast: her önerinin yanında örnek fotoğraf
            durum.rapor?.makyajTaki?.let { MakyajTakiKarti(it) }

            OutlinedButton(
                onClick = onDetay,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Kahve)
            ) { Text(g.detay.baslik, color = Kahve) }
            Button(
                onClick = onKombinler,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(50)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Kombinleri Gör", fontWeight = FontWeight.SemiBold)
                    val n = durum.rapor?.toplamKombin ?: 0
                    if (n > 0) Text("$n özel kombin önerisi hazır", fontSize = 12.sp, color = Krem.copy(alpha = 0.8f))
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// Günün Kombin & Makyaj Uyumu kartı: telefonda fotoğraf üstte, tablette solda
@Composable
private fun GorunumKarti(durum: UygulamaDurumu, g: GorunumBilgisi, s: GorunumSekmesi) {
    val tablet = LocalTablet.current
    val vucut = durum.rapor?.vucut?.let { it.gorunenAd ?: it.ad }
    val foto: @Composable (Modifier) -> Unit = { mod ->
        Box(mod) {
            SunucuFotosu(s.foto, "${s.ad} görünümü", Modifier.fillMaxSize())
            Text(
                "Uyum Puanı: %${s.uyum}",
                style = MaterialTheme.typography.labelLarge,
                color = Kahve,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Krem.copy(alpha = 0.92f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
    val satirlar: @Composable ColumnScope.() -> Unit = {
        Text("Günün Kombin & Makyaj Uyumu", style = MaterialTheme.typography.titleLarge, color = KoyuMetin)
        listOf("Makyaj" to s.makyaj, "Kombin" to s.kombin, "Aksesuar" to s.aksesuar, "Görünüm" to s.gorunum)
            .forEach { (ad, metin) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        ad,
                        style = MaterialTheme.typography.labelLarge,
                        color = Kahve,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .width(96.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(KaramelAcik)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(metin, style = MaterialTheme.typography.bodyMedium, color = KoyuMetin)
                }
            }
        RenkSeridi(s.renkler.map { RenkOrnegi("", it, null) }, adlar = false, yukseklik = 10.dp)
        Etiket(listOfNotNull("${g.mevsim} Mevsimi", vucut).joinToString(" · "))
    }
    StilKarti {
        if (tablet) {
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                foto(Modifier.width(240.dp).height(300.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp), content = satirlar)
            }
        } else {
            foto(Modifier.fillMaxWidth().height(360.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), content = satirlar)
        }
    }
}

@Composable
private fun BosOneriler(durum: UygulamaDurumu, onAnalizeBasla: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SimgeCiz(Simge.ASKI, Vizon, 56.dp)
        Text("Önerilerin burada görünecek", style = MaterialTheme.typography.titleLarge, color = KoyuMetin)
        Text(
            if (durum.vucutTipi != null && durum.mevsim == null)
                "Vücut tipin hazır. Günlük, ofis ve gece görünümleri için renk analizi de yap."
            else "Fotoğrafını çek; renk mevsimine göre makyaj, kombin ve aksesuar uyumunu tek bakışta gör.",
            style = MaterialTheme.typography.bodyMedium,
            color = YumusakMetin,
            textAlign = TextAlign.Center
        )
        AnaButon("Analize Başla", onClick = onAnalizeBasla)
    }
}

private fun paylas(context: android.content.Context, durum: UygulamaDurumu, s: GorunumSekmesi) {
    val metin = buildString {
        append("Vibe stil analizi sonucum\n")
        durum.rapor?.vucut?.let { append("Vücut tipi: ${it.gorunenAd ?: it.ad}\n") }
        durum.mevsim?.let { append("Renk mevsimi: $it\n") }
        append("${s.ad} görünümü: ${s.kombin}\nMakyaj: ${s.makyaj}\nAksesuar: ${s.aksesuar}\nUyum puanı: %${s.uyum}")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, metin)
    }
    try {
        context.startActivity(Intent.createChooser(intent, "Sonucu paylaş"))
    } catch (e: Exception) {
        // paylaşacak uygulama yoksa sessizce geç
    }
}

// ===================================================================
// MAKYAJ & STİL DETAYI
// ===================================================================
@Composable
fun MakyajDetayEkrani(
    vm: MainViewModel,
    durum: UygulamaDurumu,
    onGeri: () -> Unit,
    onDene: () -> Unit,
    onPremium: () -> Unit = {}
) {
    val context = LocalContext.current
    val g = durum.rapor?.gorunum ?: return
    val d = g.detay
    Column(Modifier.fillMaxSize()) {
        UstCubuk(d.baslik, onGeri = onGeri) {
            SimgeDugme(Simge.PAYLAS, "Paylaş", { paylas(context, durum, g.sekmeler[0]) })
            SimgeDugme(Simge.KAYDET, "Kaydet", { vm.gorunumuKaydet(g.sekmeler[0]) })
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("${g.mevsim.uppercase()} MEVSİMİ · DETAYLI ANALİZ", style = MaterialTheme.typography.labelLarge,
                color = Karamel, letterSpacing = 1.sp)
            Box {
                SunucuFotosu(d.foto, "Model üzerinde makyaj ve takı", Modifier.fillMaxWidth().height(380.dp), 22.dp)
                Text(
                    d.rozet,
                    style = MaterialTheme.typography.labelLarge,
                    color = Kahve,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(14.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Krem.copy(alpha = 0.92f))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
            // Dudak, Gözler, Takı, Ten: 2 x 2 kart
            d.noktalar.chunked(2).forEach { satir ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    satir.forEach { n ->
                        Surface(
                            Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            color = Krem,
                            border = BorderStroke(1.dp, CizgiRengi)
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                val f = noktaFotosu(n.ad, durum.rapor?.makyajTaki)
                                OrnekFoto(f, n.ad, n.metin, 52.dp)
                                if (f != null) Spacer(Modifier.width(10.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(n.ad, style = MaterialTheme.typography.titleSmall, color = KoyuMetin)
                                    Text(n.metin, style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
                                }
                            }
                        }
                    }
                }
            }
            StilKarti {
                Text("Neden bu tonlar?", style = MaterialTheme.typography.titleLarge, color = KoyuMetin)
                Text(d.neden, style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
                Etiket("Uygun: ${d.uygun.joinToString(", ")}", zemin = Color(0xFFE3EDE4), yazi = Color(0xFF2E5A36))
                Etiket("Kaçın: ${d.kacin.joinToString(", ")}", zemin = Color(0xFFF6E1DA), yazi = Color(0xFF7A2E1A))
            }
            Text("Görünüm seçenekleri", style = MaterialTheme.typography.titleLarge, color = KoyuMetin)
            d.secenekler.forEachIndexed { i, s ->
                // İlk seçenek (Günlük) ücretsiz; diğerleri Pro
                val kilitli = i > 0 && !durum.acik("senaryo_gece")
                Surface(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .then(if (kilitli) Modifier.clickable(onClick = onPremium) else Modifier),
                    shape = RoundedCornerShape(18.dp), color = Krem, border = BorderStroke(1.dp, CizgiRengi)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        SunucuFotosu(s.foto, s.ad, Modifier.size(72.dp), 14.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.ad, style = MaterialTheme.typography.titleSmall, color = KoyuMetin)
                            Text(if (kilitli) "Gece makyajı ve kontrast detayları Pro'da" else s.metin,
                                style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
                        }
                        if (kilitli) Etiket("Pro", zemin = Kahve, yazi = Krem)
                    }
                }
            }
            Button(
                onClick = onDene,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(50)
            ) {
                SimgeCiz(Simge.KAMERA, Krem, 20.dp)
                Spacer(Modifier.width(10.dp))
                Text("Uygulamada Dene (Kamera)")
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ===================================================================
// KOMBİN ÖNERİLERİ (gerçek fotoğraflı kombinler ve stil raporu)
// ===================================================================
@Composable
fun KombinlerEkrani(
    durum: UygulamaDurumu,
    onGeri: () -> Unit,
    onPremium: () -> Unit,
    onVucut: () -> Unit,
    onRenk: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        UstCubuk("Kombin Önerileri", onGeri = onGeri)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            durum.rapor?.let {
                StilRaporuBolumu(it, durum.premium, onPremium, onVucutAnalizi = onVucut, onRenkAnalizi = onRenk)
            }
            durum.rapor?.boy?.let { BoyOnerileriKarti(it.boyGrubu, it.boy.toInt(), it.boyOnerileri) }
            durum.rapor?.makyajTaki?.let { MakyajTakiKarti(it) }
            Spacer(Modifier.height(8.dp))
        }
    }
}


// Detay notlarının örnek fotoğrafı (Dudak -> ruj, Gözler -> far, Takı -> metal tonuna göre takı...)
private fun noktaFotosu(ad: String, m: MakyajTaki?): String? {
    if (m == null) return null
    val bolum = { b: String -> m.makyaj?.firstOrNull { it.bolum == b }?.foto }
    return when {
        ad.startsWith("Dudak") -> bolum("Ruj")
        ad.startsWith("Göz") && !ad.startsWith("Gözlük") -> bolum("Far")
        ad.startsWith("Takı") -> m.takiFoto
        ad.startsWith("Ten") -> m.altTon?.foto
        ad.startsWith("Yüz") || ad.contains("Sakal") -> m.bakimFoto
        ad.startsWith("Saat") || ad.contains("Metal") -> m.aksesuarFoto
        ad.startsWith("Gözlük") -> "rehber-foto/ornek/cerceve-oranlari_2.jpg"
        else -> null
    }
}
