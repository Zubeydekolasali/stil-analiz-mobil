package com.example.stilanaliz

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.stilanaliz.ui.theme.*

// Keşfet kartı: rehber modülü ya da defile trendi
private data class KesfetKarti(
    val kimlik: String,          // "m:<modül>" ya da "t:<trend>"
    val kategori: String,        // Trend, Makyaj, Bakım, Stil, Aksesuar, Gardırop
    val kitle: String,           // kadin, erkek, hepsi
    val baslik: String,
    val kisa: String,
    val foto: String?
)

private val KITLE_ADI = mapOf("kadin" to "KADIN", "erkek" to "ERKEK", "hepsi" to "HERKES")
private val KATEGORILER = listOf("Trend", "Makyaj", "Bakım", "Stil", "Aksesuar", "Gardırop")

// ===================================================================
// KEŞFET: 2 sütunlu kartlar ve filtre çipleri; ayrıntılar ayrı ekranda
// ===================================================================
@Composable
fun KesfetEkrani(vm: MainViewModel, durum: UygulamaDurumu, onRenkAnalizi: () -> Unit, onGeriAna: () -> Unit = {},
                 onPremium: () -> Unit = {}) {
    LaunchedEffect(Unit) { vm.kesfetYukle() }
    var secili by rememberSaveable { mutableStateOf<String?>(null) }
    var eskiRehber by rememberSaveable { mutableStateOf(false) }
    var kitle by rememberSaveable { mutableStateOf(durum.cinsiyet ?: "hepsi") }
    var kategori by rememberSaveable { mutableStateOf<String?>(null) }
    var aramaAcik by rememberSaveable { mutableStateOf(false) }
    var arama by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current

    BackHandler {
        when {
            secili != null -> secili = null
            eskiRehber -> eskiRehber = false
            else -> onGeriAna()
        }
    }
    if (eskiRehber) {
        Column(Modifier.fillMaxSize()) {
            UstCubuk("Vücut tipleri ve mevsimler", onGeri = { eskiRehber = false })
            Box(Modifier.weight(1f)) { RehberEkrani(vm = vm, durum = durum) }
        }
        return
    }
    secili?.let { kimlik ->
        KesfetDetayi(vm, durum, kimlik, onGeri = { secili = null }, onRenkAnalizi = onRenkAnalizi, onPremium = onPremium)
        return
    }

    // Kartlar: rehber modülleri + trendler
    val kartlar = buildList {
        durum.moduller?.moduller?.forEach { m ->
            add(KesfetKarti("m:${m.kimlik}", m.kategori, m.cinsiyet, m.baslik, m.kisa ?: m.ozet, m.foto))
        }
        durum.kesfet?.trendler?.forEach { t ->
            add(KesfetKarti("t:${t.kimlik}", "Trend", t.cinsiyet, t.baslik, t.ozet, t.fotoUrl))
        }
    }.filter { k ->
        // Kadın seçilince kadın + herkese uygun rehberler; trendlerde yalnızca seçilen cinsiyet
        val kitleUygun = kitle == "hepsi" || k.kitle == kitle || (k.kitle == "hepsi" && k.kategori != "Trend")
        val kategoriUygun = kategori == null || k.kategori == kategori
        val aramaUygun = arama.isBlank() || k.baslik.contains(arama, true) || k.kisa.contains(arama, true)
        kitleUygun && kategoriUygun && aramaUygun
    }.sortedBy { if (kitle != "hepsi" && it.kitle == kitle) 0 else 1 }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Keşfet", style = MaterialTheme.typography.displaySmall, color = KoyuMetin)
                Text("Sana özel stil, bakım ve gardırop rehberleri", style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
            }
            SimgeDugme(Simge.ARA, "Ara", {
                aramaAcik = !aramaAcik
                if (!aramaAcik) arama = ""
            })
        }
        if (aramaAcik) {
            OutlinedTextField(
                value = arama,
                onValueChange = { arama = it },
                placeholder = { Text("Rehber ya da trend ara") },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Filtre çipleri: cinsiyet (tek seçim) + kategori (dokununca açılır / kapanır)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("hepsi" to "Hepsi", "kadin" to "Kadın", "erkek" to "Erkek").forEach { (d, ad) ->
                FiltreCipi(ad, kitle == d) { kitle = d }
            }
            Spacer(Modifier.width(4.dp))
            KATEGORILER.forEach { k ->
                FiltreCipi(if (k == "Trend") "Trendler" else k, kategori == k) { kategori = if (kategori == k) null else k }
            }
        }

        // Sana özel makyaj ve takı (Makyaj / Aksesuar seçiliyken)
        if (kategori == "Makyaj" || kategori == "Aksesuar") {
            val mt = durum.rapor?.makyajTaki?.takeIf { kitle != "kadin" || it.makyaj != null }
            if (mt != null) {
                MakyajTakiKarti(mt)
            } else {
                StilKarti(zemin = KaramelAcik) {
                    Text("Makyaj ve takı önerilerin", style = MaterialTheme.typography.titleMedium, color = Kahve)
                    Text("Renk analizi yaparsan ruj, allık, far ve takı renklerin burada çıkar.",
                        style = MaterialTheme.typography.bodySmall, color = KoyuMetin)
                    IkincilButon("Renk analizi yap", onClick = onRenkAnalizi, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        if (durum.moduller == null && durum.kesfet == null) {
            Text("Rehberler yükleniyor…", style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
        } else if (kartlar.isEmpty()) {
            Text("Bu filtrede içerik yok.", style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
        }

        // 2 sütunlu kartlar
        kartlar.chunked(2).forEach { satir ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                satir.forEach { k -> KesfetKartGorunumu(k, Modifier.weight(1f)) { secili = k.kimlik } }
                if (satir.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // Güncel moda haberleri (yalnızca başlık ve bağlantı)
        val haberler = durum.haberler?.haberler.orEmpty()
        if (haberler.isNotEmpty() && (kategori == null || kategori == "Trend")) {
            Text("GÜNCEL MODA HABERLERİ", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
            haberler.take(4).forEach { h ->
                Surface(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(h.link)))
                            } catch (e: Exception) {
                                // tarayıcı yoksa sessizce geç
                            }
                        },
                    color = Krem,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CizgiRengi)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("${h.kaynak} · ${h.tarih.orEmpty()}", style = MaterialTheme.typography.labelSmall, color = Karamel)
                        Text(h.baslik, style = MaterialTheme.typography.titleSmall, color = KoyuMetin, maxLines = 2,
                            overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        TextButton(onClick = { eskiRehber = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Vücut tipleri ve renk mevsimleri rehberi", color = Kahve)
        }
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = Color(0xFFE9E2D9)) {
            Text(
                "Yeni rehberler her hafta güncellenir" + (durum.kesfet?.let { " · Son güncelleme ${it.guncelleme}" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = YumusakMetin,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(14.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun FiltreCipi(ad: String, secili: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (secili) Kahve else Krem,
        border = if (secili) null else BorderStroke(1.dp, CizgiRengi),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Text(
            ad,
            color = if (secili) Krem else KoyuMetin,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun KesfetKartGorunumu(k: KesfetKarti, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CizgiRengi)
    ) {
        Column {
            SunucuFotosu(k.foto, k.baslik, Modifier.fillMaxWidth().height(150.dp), 0.dp)
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${k.kategori.uppercase()} · ${KITLE_ADI[k.kitle] ?: ""}", style = MaterialTheme.typography.labelSmall,
                    color = Karamel, letterSpacing = 1.sp)
                Text(k.baslik, style = MaterialTheme.typography.titleSmall, color = KoyuMetin, fontWeight = FontWeight.SemiBold,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(k.kisa, style = MaterialTheme.typography.bodySmall, color = YumusakMetin, maxLines = 2,
                    overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

// ===================================================================
// KEŞFET AYRINTISI: rehber modülü ya da trend (görüntü işleme analizi + mevsimime uyarla)
// ===================================================================
@Composable
private fun KesfetDetayi(
    vm: MainViewModel,
    durum: UygulamaDurumu,
    kimlik: String,
    onGeri: () -> Unit,
    onRenkAnalizi: () -> Unit,
    onPremium: () -> Unit
) {
    val modul = durum.moduller?.moduller?.firstOrNull { "m:${it.kimlik}" == kimlik }
    val trend = durum.kesfet?.trendler?.firstOrNull { "t:${it.kimlik}" == kimlik }
    Column(Modifier.fillMaxSize()) {
        UstCubuk(if (trend != null) "Trend" else "Rehber", onGeri = onGeri)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (modul != null) {
                SunucuFotosu(modul.foto, modul.baslik, Modifier.fillMaxWidth().height(240.dp), 22.dp)
                Text("${modul.kategori.uppercase()} · ${KITLE_ADI[modul.cinsiyet]}", style = MaterialTheme.typography.labelSmall,
                    color = Karamel, letterSpacing = 1.sp)
                Text(modul.baslik, style = MaterialTheme.typography.headlineSmall, color = KoyuMetin)
                Text(modul.ozet, style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
                // Kişisel kart rehberin kitlesine uymalı: kadın rehberinde erkek aksesuar kartı gösterilmez
                durum.rapor?.makyajTaki?.takeIf { modul.kategori == "Makyaj" || modul.kimlik == "yaka-aksesuar" }
                    ?.takeIf { modul.cinsiyet != "kadin" || it.makyaj != null }
                    ?.let { MakyajTakiKarti(it) }
                // Ücretsiz: rehberin özeti ve ilk bölümü (vitrin). Tamamı Pro ya da deneme hakkıyla açılır
                val anahtar = "rehber_${modul.kimlik}"
                val tamami = durum.acik(anahtar)
                modul.bolumler.forEachIndexed { i, b ->
                    if (i == 0 || tamami) RehberBolumKarti(b)
                }
                if (!tamami && modul.bolumler.size > 1) {
                    Text(
                        "Bu rehberde ${modul.bolumler.size - 1} bölüm daha var: " +
                            modul.bolumler.drop(1).joinToString(", ") { it.baslik },
                        style = MaterialTheme.typography.bodySmall,
                        color = YumusakMetin
                    )
                    ProKilidi(
                        baslik = "Rehberin tamamı Pro'da",
                        aciklama = "Her kuralın örnek fotoğrafıyla birlikte bütün bölümler, PDF stil kitabı ve kişisel öneriler.",
                        kredi = durum.denemeKredisi,
                        onDene = { vm.denemeKullan(anahtar) },
                        onPremium = onPremium
                    )
                }
                if (modul.kategori == "Bakım") {
                    durum.moduller?.bilgiNotu?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = YumusakMetin) }
                }
            }
            if (trend != null) {
                SunucuFotosu(trend.fotoUrl, trend.baslik, Modifier.fillMaxWidth().height(380.dp), 22.dp)
                Text("TREND · ${KITLE_ADI[trend.cinsiyet]} · ${trend.sezon.uppercase()}", style = MaterialTheme.typography.labelSmall,
                    color = Karamel, letterSpacing = 1.sp)
                Text(trend.baslik, style = MaterialTheme.typography.headlineSmall, color = KoyuMetin)
                Text(trend.ozet, style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
                trend.analiz?.let { a ->
                    StilKarti {
                        Text("GÖRÜNTÜ İŞLEME ANALİZİ", style = MaterialTheme.typography.labelSmall, color = Kahve, letterSpacing = 1.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            a.renkler.orEmpty().take(4).forEach { r ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    RenkNoktasi(r.hex, 32.dp)
                                    Text("${r.ad} %${(r.oran * 100).toInt()}", style = MaterialTheme.typography.labelSmall, color = YumusakMetin)
                                }
                            }
                        }
                        a.kontrast?.let { Text("Kontrast: ${it.lowercase()}", style = MaterialTheme.typography.bodySmall, color = KoyuMetin) }
                        a.kesim?.let { Text("Kesim: $it", style = MaterialTheme.typography.bodySmall, color = KoyuMetin) }
                        a.kumasDokusu?.let { Text("Kumaş: $it", style = MaterialTheme.typography.bodySmall, color = KoyuMetin) }
                    }
                }
                val uyarlama = durum.uyarlamalar[trend.kimlik]
                if (durum.mevsim != null) {
                    AnaButon(if (uyarlama != null) "Gizle" else "Mevsimime uyarla", onClick = { vm.trendUyarla(trend.kimlik) })
                } else {
                    IkincilButon("Uyarlamak için renk analizi yap", onClick = onRenkAnalizi, modifier = Modifier.fillMaxWidth())
                }
                uyarlama?.let { u ->
                    StilKarti {
                        Text("Senin paletine göre (${u.mevsim}) · uyum %${u.uyum}", style = MaterialTheme.typography.titleSmall, color = KoyuMetin)
                        Text(u.yorum, style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
                        u.eslesmeler.forEach { e ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                RenkNoktasi(e.trendRenk.hex, 26.dp)
                                Text(e.trendRenk.ad, style = MaterialTheme.typography.bodySmall, color = KoyuMetin, modifier = Modifier.width(72.dp))
                                SimgeCiz(Simge.ILERI, Karamel, 16.dp)
                                RenkNoktasi(e.seninRengin.hex, 26.dp)
                                Text(e.seninRengin.ad, style = MaterialTheme.typography.bodySmall, color = KoyuMetin, modifier = Modifier.weight(1f))
                                Text(if (e.zatenUyumlu) "uyumlu" else "ΔE ${e.deltaE.toInt()}", style = MaterialTheme.typography.labelSmall,
                                    color = if (e.zatenUyumlu) Color(0xFF2E5A36) else YumusakMetin)
                            }
                        }
                    }
                }
                StilKarti {
                    Text("Nasıl giyilir?", style = MaterialTheme.typography.titleMedium, color = KoyuMetin)
                    trend.nasilGiyilir.orEmpty().forEach { NoktaliMadde(it) }
                    Text("Kumaş: ${trend.kumas.orEmpty()} · Kaynak: ${trend.kaynak.orEmpty()}", style = MaterialTheme.typography.labelSmall,
                        color = YumusakMetin)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun NoktaliMadde(metin: String, renk: Color = YumusakMetin) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .padding(top = 7.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(Karamel)
        )
        Spacer(Modifier.width(10.dp))
        Text(metin, style = MaterialTheme.typography.bodyMedium, color = renk)
    }
}

// Renk mevsimine göre makyaj ve takı (erkekte aksesuar) önerileri
@Composable
fun MakyajTakiKarti(m: MakyajTaki) {
    StilKarti {
        val makyaj = m.makyaj
        if (makyaj != null) {
            Text("MAKYAJ ÖNERİLERİN · ${m.mevsim.uppercase()}", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
            makyaj.forEach { b ->
                Text(b.bolum, style = MaterialTheme.typography.titleSmall, color = KoyuMetin)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    b.renkler.forEach { r ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RenkNoktasi(r.hex, 26.dp)
                            Spacer(Modifier.width(6.dp))
                            Text(r.ad, style = MaterialTheme.typography.bodySmall, color = KoyuMetin)
                        }
                    }
                }
            }
            m.fondoten?.let { Text("Fondöten: $it", style = MaterialTheme.typography.bodySmall, color = YumusakMetin) }
            HorizontalDivider(color = CizgiRengi)
            Text("TAKI ÖNERİLERİN", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
            Text("Metal: ${m.metal}", style = MaterialTheme.typography.bodyMedium, color = KoyuMetin)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                m.taslar.forEach { r ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RenkNoktasi(r.hex, 26.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(r.ad, style = MaterialTheme.typography.bodySmall, color = KoyuMetin)
                    }
                }
            }
            m.inci?.let { Text("İnci: $it", style = MaterialTheme.typography.bodySmall, color = YumusakMetin) }
        } else {
            Text("AKSESUAR ÖNERİLERİN · ${m.mevsim.uppercase()}", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
            Text("Metal: ${m.metal}", style = MaterialTheme.typography.bodyMedium, color = KoyuMetin)
            m.aksesuar.orEmpty().forEach { NoktaliMadde(it, KoyuMetin) }
        }
        m.notlar.forEach { NoktaliMadde(it) }
    }
}


// Rehber bölümü: kuralların yanında örnek fotoğraf; küçük kareye dokununca büyür
@Composable
private fun RehberBolumKarti(b: RehberBolumu) {
    var buyuk by remember { mutableStateOf(false) }
    StilKarti {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(b.baslik, style = MaterialTheme.typography.titleMedium, color = KoyuMetin)
                b.maddeler.forEach { NoktaliMadde(it) }
            }
            if (b.foto != null) {
                Spacer(Modifier.width(12.dp))
                Box(
                    Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { buyuk = true }
                        .semantics { contentDescription = "${b.baslik} örneği" }
                ) {
                    SunucuFotosu(b.foto, "${b.baslik} örneği", Modifier.fillMaxSize(), 14.dp)
                    Text(
                        "Örnek",
                        style = MaterialTheme.typography.labelSmall,
                        color = Kahve,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Krem.copy(alpha = 0.9f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
    if (buyuk && b.foto != null) {
        Dialog(onDismissRequest = { buyuk = false }) {
            Surface(shape = RoundedCornerShape(22.dp), color = Krem) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SunucuFotosu(b.foto, "${b.baslik} örneği (büyük)", Modifier.fillMaxWidth().height(420.dp), 16.dp)
                    Text(b.baslik, style = MaterialTheme.typography.titleMedium, color = KoyuMetin)
                    b.maddeler.firstOrNull()?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = YumusakMetin) }
                    TextButton(onClick = { buyuk = false }, modifier = Modifier.align(Alignment.End)) { Text("Kapat", color = Kahve) }
                }
            }
        }
    }
}
