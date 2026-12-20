package com.example.stilanaliz

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stilanaliz.ui.theme.*

// ===================================================================
// KEŞFET: defile trendleri (sunucuda görüntü işlemeyle analiz edilir), "mevsimime uyarla",
// güncel moda haber başlıkları ve seçilebilir rehber modülleri
// ===================================================================
@Composable
fun KesfetEkrani(
    vm: MainViewModel,
    durum: UygulamaDurumu,
    onAnalizYap: () -> Unit,
    onRenkAnalizi: () -> Unit
) {
    LaunchedEffect(Unit) { vm.kesfetYukle() }
    var eskiRehber by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = eskiRehber) { eskiRehber = false }

    if (eskiRehber) {
        Column(Modifier.fillMaxSize()) {
            TextButton(onClick = { eskiRehber = false }, modifier = Modifier.padding(start = 8.dp, top = 4.dp)) {
                Text("← Keşfet'e dön", color = Kahve)
            }
            Box(Modifier.weight(1f)) { RehberEkrani(vm = vm, durum = durum) }
        }
        return
    }

    var filtre by rememberSaveable { mutableStateOf(durum.cinsiyet ?: "hepsi") }
    var acikTrendler by remember { mutableStateOf(setOf<String>()) }
    var acikModuller by remember { mutableStateOf(setOf<String>()) }
    val context = LocalContext.current

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BolumBasligi("Keşfet", "Trendler ve rehber")

        // Kadın / erkek bir duvar değil, filtre: istenen her zaman "Hepsi"ni görebilir
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("hepsi" to "Hepsi", "kadin" to "Kadın", "erkek" to "Erkek").forEach { (deger, ad) ->
                FilterChip(selected = filtre == deger, onClick = { filtre = deger }, label = { Text(ad) })
            }
            durum.kesfet?.let {
                Text("Güncelleme ${it.guncelleme}", style = MaterialTheme.typography.labelSmall, color = YumusakMetin,
                    modifier = Modifier.padding(start = 8.dp))
            }
        }

        // Kişisel uyarlama bilgisi
        StilKarti(zemin = KaramelAcik) {
            if (durum.mevsim != null) {
                Text("Renk mevsimin: ${durum.mevsim}", style = MaterialTheme.typography.titleMedium, color = Kahve)
                Text("Bir trendde 'Mevsimime uyarla'ya dokun; trendin renklerini senin paletindeki en yakın renklere çeviririm.",
                    style = MaterialTheme.typography.bodySmall, color = KoyuMetin)
            } else {
                Text("Trendleri sana uyarlayalım", style = MaterialTheme.typography.titleMedium, color = Kahve)
                Text("Renk analizi yaparsan her trendin renklerini kendi paletine çevirebilirsin.",
                    style = MaterialTheme.typography.bodySmall, color = KoyuMetin)
                IkincilButon("Renk analizi yap", onClick = onRenkAnalizi, modifier = Modifier.fillMaxWidth())
            }
        }

        // Güncel moda haber başlıkları
        Text("GÜNCEL MODA HABERLERİ", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
        val haberler = durum.haberler
        when {
            haberler == null -> Text("Başlıklar yükleniyor…", style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
            haberler.haberler.isEmpty() -> Text(haberler.hata ?: "Şu an başlık yok.", style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
            else -> haberler.haberler.take(5).forEach { h ->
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
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("${h.kaynak} · ${h.tarih.orEmpty()}", style = MaterialTheme.typography.labelSmall, color = Karamel)
                        Text(h.baslik, style = MaterialTheme.typography.titleSmall, color = KoyuMetin, maxLines = 2,
                            overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Trend arşivi: sezon sezon
        val kesfet = durum.kesfet
        if (kesfet != null) {
            val trendler = kesfet.trendler
                .filter { filtre == "hepsi" || it.cinsiyet == "hepsi" || it.cinsiyet == filtre }
                .associateBy { it.kimlik }
            kesfet.arsiv.forEach { sezon ->
                val liste = sezon.trendler.mapNotNull { trendler[it] }
                if (liste.isNotEmpty()) {
                    Column {
                        Text(sezon.baslik, style = MaterialTheme.typography.titleLarge, color = KoyuMetin)
                        Text("${sezon.ozet} · ${sezon.tarih}", style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
                    }
                    liste.forEach { t ->
                        TrendKarti(
                            t = t,
                            mevsimVar = durum.mevsim != null,
                            acik = t.kimlik in acikTrendler,
                            uyarlama = durum.uyarlamalar[t.kimlik],
                            onAyrinti = { acikTrendler = if (t.kimlik in acikTrendler) acikTrendler - t.kimlik else acikTrendler + t.kimlik },
                            onUyarla = { vm.trendUyarla(t.kimlik) }
                        )
                    }
                }
            }
        }

        // Rehber modülleri
        Column {
            Text("Rehber", style = MaterialTheme.typography.titleLarge, color = KoyuMetin)
            Text("Profiline uygun modüller önde; diğerlerini de açabilirsin.", style = MaterialTheme.typography.bodySmall,
                color = YumusakMetin)
        }
        durum.moduller?.let { m ->
            m.moduller.forEach { modul ->
                ModulKarti(modul, modul.kimlik in acikModuller) {
                    acikModuller = if (modul.kimlik in acikModuller) acikModuller - modul.kimlik else acikModuller + modul.kimlik
                }
            }
            m.bilgiNotu?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = YumusakMetin) }
        }
        IkincilButon("Vücut tipleri ve renk mevsimleri rehberi", onClick = { eskiRehber = true },
            modifier = Modifier.fillMaxWidth())
        AnaButon("Kendi analizini yap", onClick = onAnalizYap)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun TrendKarti(
    t: Trend,
    mevsimVar: Boolean,
    acik: Boolean,
    uyarlama: UyarlamaCevabi?,
    onAyrinti: () -> Unit,
    onUyarla: () -> Unit
) {
    StilKarti {
        val foto = kombinFotosu(t.fotoUrl)
        if (foto != null) {
            Image(
                bitmap = foto.asImageBitmap(),
                contentDescription = t.baslik,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
        } else {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Bej)
            )
        }
        val cins = mapOf("kadin" to "KADIN", "erkek" to "ERKEK", "hepsi" to "KADIN · ERKEK")[t.cinsiyet] ?: ""
        Text("$cins · ${t.sezon.uppercase()}", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 1.sp)
        Text(t.baslik, style = MaterialTheme.typography.titleLarge, color = KoyuMetin)
        Text(t.ozet, style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)

        // Görüntü işleme analizi (sunucuda: segmentasyon + K-means + Lab + top-hat)
        t.analiz?.let { a ->
            Text("GÖRÜNTÜ İŞLEME ANALİZİ", style = MaterialTheme.typography.labelSmall, color = Kahve, letterSpacing = 1.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                a.renkler.orEmpty().take(4).forEach { r ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        RenkNoktasi(r.hex, 28.dp)
                        Text("%${(r.oran * 100).toInt()}", style = MaterialTheme.typography.labelSmall, color = YumusakMetin)
                    }
                }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                a.kontrast?.let { Etiket("Kontrast: ${it.lowercase()}") }
                a.kesim?.let { Etiket(it.substringBefore(" (")) }
                a.kumasDokusu?.let { Etiket(it.substringBefore(" (")) }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onUyarla,
                enabled = mevsimVar,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(50)
            ) { Text(if (uyarlama != null) "Gizle" else "Mevsimime uyarla", fontSize = 13.sp) }
            IkincilButon(if (acik) "Kapat" else "Nasıl giyilir", onClick = onAyrinti, modifier = Modifier.weight(1f))
        }

        uyarlama?.let { u ->
            HorizontalDivider(color = CizgiRengi)
            Text("Senin paletine göre (${u.mevsim}) · uyum %${u.uyum}", style = MaterialTheme.typography.titleSmall, color = KoyuMetin)
            Text(u.yorum, style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
            u.eslesmeler.forEach { e ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RenkNoktasi(e.trendRenk.hex, 26.dp)
                    Text(e.trendRenk.ad, style = MaterialTheme.typography.bodySmall, color = KoyuMetin, modifier = Modifier.width(72.dp))
                    Text("→", color = Karamel)
                    RenkNoktasi(e.seninRengin.hex, 26.dp)
                    Text(e.seninRengin.ad, style = MaterialTheme.typography.bodySmall, color = KoyuMetin, modifier = Modifier.weight(1f))
                    Text(
                        if (e.zatenUyumlu) "uyumlu" else "ΔE ${e.deltaE.toInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (e.zatenUyumlu) Color(0xFF2E5A36) else YumusakMetin
                    )
                }
            }
        }

        if (acik) {
            HorizontalDivider(color = CizgiRengi)
            Text("Nasıl giyilir?", style = MaterialTheme.typography.titleSmall, color = KoyuMetin)
            t.nasilGiyilir.orEmpty().forEach { m ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier
                            .padding(top = 7.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Karamel)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(m, style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
                }
            }
            Text("Kumaş: ${t.kumas.orEmpty()} · Kaynak: ${t.kaynak.orEmpty()}", style = MaterialTheme.typography.labelSmall,
                color = YumusakMetin)
        }
    }
}

@Composable
private fun ModulKarti(m: RehberModulu, acik: Boolean, onTikla: () -> Unit) {
    Surface(
        Modifier
            .fillMaxWidth()
            .clip(KartSekli)
            .clickable { onTikla() },
        color = Krem,
        shape = KartSekli
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val etiket = mapOf("kadin" to "KADIN", "erkek" to "ERKEK", "hepsi" to "HERKES")[m.cinsiyet] ?: ""
                Text(etiket, style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 1.sp)
                Spacer(Modifier.width(10.dp))
                Text(m.baslik, style = MaterialTheme.typography.titleSmall, color = KoyuMetin, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f))
                Text(if (acik) "−" else "+", style = MaterialTheme.typography.titleMedium, color = Kahve)
            }
            Text(m.ozet, style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
            if (acik) {
                m.bolumler.forEach { b ->
                    Text(b.baslik.uppercase(), style = MaterialTheme.typography.labelSmall, color = Kahve,
                        modifier = Modifier.padding(top = 6.dp))
                    b.maddeler.forEach { madde ->
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                Modifier
                                    .padding(top = 7.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(Karamel)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(madde, style = MaterialTheme.typography.bodySmall, color = KoyuMetin)
                        }
                    }
                }
            }
        }
    }
}
