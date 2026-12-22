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
private val KATEGORI_ADI = mapOf("Trend" to "Trendler", "Aksesuar" to "Takı & Aksesuar")

// ===================================================================
// KEŞFET: 2 sütunlu kartlar ve filtre çipleri; ayrıntılar ayrı ekranda
// ===================================================================
@OptIn(ExperimentalLayoutApi::class)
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
    val tumKartlar = buildList {
        durum.moduller?.moduller?.forEach { m ->
            add(KesfetKarti("m:${m.kimlik}", m.kategori, m.cinsiyet, m.baslik, m.kisa ?: m.ozet, m.foto))
        }
        durum.kesfet?.trendler?.forEach { t ->
            add(KesfetKarti("t:${t.kimlik}", "Trend", t.cinsiyet, t.baslik, t.ozet, t.fotoUrl))
        }
    }
    // 1) Kitle filtresi: Kadın seçilince kadın + herkese uygun rehberler; trendlerde yalnızca seçilen cinsiyet
    val kitleKartlari = tumKartlar.filter { k ->
        kitle == "hepsi" || k.kitle == kitle || (k.kitle == "hepsi" && k.kategori != "Trend")
    }
    // 2) Yalnızca bu kitlede içeriği olan kategori çipleri gösterilir: boş sekme olmaz
    val kategoriSayilari = KATEGORILER.associateWith { k -> kitleKartlari.count { it.kategori == k } }.filterValues { it > 0 }
    LaunchedEffect(kitle, kategoriSayilari.keys) {
        if (kategori != null && kategori !in kategoriSayilari.keys) kategori = null
    }
    // 3) Kategori ve arama filtresi
    val kartlar = kitleKartlari.filter { k ->
        (kategori == null || k.kategori == kategori) &&
            (arama.isBlank() || k.baslik.contains(arama, true) || k.kisa.contains(arama, true))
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

        // Filtre çipleri: cinsiyet (tek seçim) + kategori (dokununca açılır / kapanır).
        // Alt satıra geçer: hiçbir sekme ekran dışında gizli kalmaz
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("hepsi" to "Hepsi", "kadin" to "Kadın", "erkek" to "Erkek").forEach { (d, ad) ->
                FiltreCipi(ad, kitle == d) { kitle = d }
            }
            Spacer(Modifier.width(4.dp))
            kategoriSayilari.forEach { (k, n) ->
                FiltreCipi("${KATEGORI_ADI[k] ?: k} ($n)", kategori == k) { kategori = if (kategori == k) null else k }
            }
        }

        // Öne çıkan kısayol: vücut tipleri ve renk mevsimleri rehberi (filtrelerin hemen altında)
        RehberKisayolu(onClick = { eskiRehber = true })

        // Sana özel öneriler: Makyaj sekmesinde makyaj kartları, Takı & Aksesuar sekmesinde yalnızca takı / aksesuar
        if (kategori == "Makyaj" || kategori == "Aksesuar") {
            val mt = durum.rapor?.makyajTaki?.takeIf { kitle != "kadin" || it.makyaj != null }
            if (mt != null && kategori == "Makyaj" && mt.makyaj != null) {
                MakyajTakiKarti(mt)
            } else if (mt != null && kategori == "Aksesuar") {
                BolumAltBasligi("Sana özel takı ve aksesuar")
                Izgara(listOfNotNull(
                    Triple(if (mt.makyaj != null) "Takı" else "Metal", mt.metal + (mt.inci?.let { " · İnci: $it" } ?: ""), mt.takiFoto),
                    mt.aksesuar?.let { Triple("Aksesuar", it.joinToString(" · "), mt.aksesuarFoto) }
                )) { (b, t, f), mod -> OneriKarti(b, t, f, mod, if (b == "Takı" || b == "Metal") mt.taslar else emptyList()) }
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
        } else if (kartlar.isEmpty() && arama.isNotBlank()) {
            Text("\"$arama\" için sonuç yok.", style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
        }

        // 2 sütunlu kartlar
        // Telefonda 2, tablette 3 sütun
        val sutun = if (LocalTablet.current) 3 else 2
        kartlar.chunked(sutun).forEach { satir ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                satir.forEach { k -> KesfetKartGorunumu(k, Modifier.weight(1f)) { secili = k.kimlik } }
                repeat(sutun - satir.size) { Spacer(Modifier.weight(1f)) }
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

// Keşfet'in üstündeki öne çıkan rehber kısayolu
@Composable
private fun RehberKisayolu(onClick: () -> Unit) {
    Surface(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = KaramelAcik
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            SunucuFotosu("kombin-foto/kum_saati_1.jpg", "Vücut tipleri rehberi", Modifier.size(64.dp), 14.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("REHBER", style = MaterialTheme.typography.labelSmall, color = Kahve, letterSpacing = 2.sp)
                Text("Vücut Tipleri ve Renk Mevsimleri", style = MaterialTheme.typography.titleMedium, color = KoyuMetin)
                Text("5 vücut tipi, 4 renk mevsimi: neler yakışır, nelerden kaçınmalı", style = MaterialTheme.typography.bodySmall,
                    color = YumusakMetin)
            }
            SimgeCiz(Simge.ILERI, Kahve, 22.dp)
        }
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
                // Üst banner: kırpılmaz, tamamı görünür
                TamFoto(modul.foto, modul.baslik, Modifier.fillMaxWidth().height(260.dp), 22.dp)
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
                TamFoto(trend.fotoUrl, trend.baslik, Modifier.fillMaxWidth().height(420.dp), 22.dp)
                Text("TREND · ${KITLE_ADI[trend.cinsiyet]} · ${trend.sezon.uppercase()}", style = MaterialTheme.typography.labelSmall,
                    color = Karamel, letterSpacing = 1.sp)
                Text(trend.baslik, style = MaterialTheme.typography.headlineSmall, color = KoyuMetin)
                Text(trend.ozet, style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
                trend.analiz?.let { a ->
                    StilKarti {
                        Text("GÖRÜNTÜ İŞLEME ANALİZİ", style = MaterialTheme.typography.labelSmall, color = Kahve, letterSpacing = 1.sp)
                        val tr = a.renkler.orEmpty().take(4)
                        RenkSeridi(
                            tr.map { RenkOrnegi("${it.ad} %${(it.oran * 100).toInt()}", it.hex, null) },
                            agirliklar = tr.map { it.oran.toFloat() }
                        )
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
                                RenkNoktasi(e.trendRenk.hex, 20.dp)
                                Text(e.trendRenk.ad, style = MaterialTheme.typography.bodySmall, color = KoyuMetin, modifier = Modifier.width(72.dp))
                                SimgeCiz(Simge.ILERI, Karamel, 16.dp)
                                RenkNoktasi(e.seninRengin.hex, 20.dp)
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

// Rehber bölümü: her madde kendi başlığı, açıklaması ve örnek görseliyle (görsele dokununca o maddenin fotoğrafı büyür)
@Composable
private fun RehberBolumKarti(b: RehberBolumu) {
    StilKarti {
        Text(b.baslik, style = MaterialTheme.typography.titleMedium, color = KoyuMetin)
        val ogeler = b.ogeler.ifEmpty { b.maddeler.map { RehberOgesi(b.baslik, it, b.foto) } }
        Izgara(ogeler) { o, mod ->
            Row(mod, verticalAlignment = Alignment.Top) {
                OrnekFoto(o.foto, o.baslik, o.aciklama, 76.dp)
                if (o.foto != null) Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(o.baslik, style = MaterialTheme.typography.titleSmall, color = KoyuMetin, fontWeight = FontWeight.SemiBold)
                    Text(o.aciklama, style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
                }
            }
        }
    }
}
