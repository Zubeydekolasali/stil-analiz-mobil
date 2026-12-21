package com.example.stilanaliz

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stilanaliz.ui.theme.*
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.journeyapps.barcodescanner.BarcodeEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val VUCUT_TIPLERI = listOf("Kum Saati", "Armut (Üçgen)", "Ters Üçgen", "Dikdörtgen", "Elma (Oval)")
val MEVSIMLER = listOf("İlkbahar", "Yaz", "Sonbahar", "Kış")

private val tarihBicimi = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.forLanguageTag("tr"))

// Kış ve Yaz soğuk, İlkbahar ve Sonbahar sıcak alt tonlu mevsimlerdir
fun altTon(mevsim: String?): String? = when (mevsim) {
    "Kış", "Yaz" -> "Soğuk Alt Ton"
    "İlkbahar", "Sonbahar" -> "Sıcak Alt Ton"
    else -> null
}

private fun qrOnizleme(metin: String): Bitmap? = try {
    val matris = QRCodeWriter().encode(metin, BarcodeFormat.QR_CODE, 300, 300,
        mapOf(EncodeHintType.CHARACTER_SET to "UTF-8", EncodeHintType.MARGIN to 1))
    BarcodeEncoder().createBitmap(matris)
} catch (e: Exception) {
    null
}

// ===================================================================
// PROFİL & STİL KARTI: QR kart, Pro tanıtımı, tercihler, elle düzenleme, analiz geçmişi (Room)
// ===================================================================
@Composable
fun ProfilEkrani(vm: MainViewModel, durum: UygulamaDurumu, onGeri: () -> Unit, onPremium: () -> Unit) {
    val kayitlar by vm.gecmis.collectAsState()
    val context = LocalContext.current
    val palet = durum.rapor?.renk?.palet.orEmpty()
    val renkler = palet.take(4).joinToString(", ") { it.ad }
    val qrMetni = stilKartiMetni(durum.vucutTipi, durum.mevsim, renkler)
    val qr = remember(qrMetni) { if (durum.vucutTipi != null || durum.mevsim != null) qrOnizleme(qrMetni) else null }

    Column(Modifier.fillMaxSize()) {
        UstCubuk("Profil & Stil Kartı", onGeri = onGeri)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- Stil kartı + QR önizleme ---
            StilKarti {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("STİL KARTIM", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
                        Text(
                            durum.mevsim?.let { m -> "$m Mevsimi" + (altTon(m)?.let { " · $it" } ?: "") } ?: "Renk analizi yapılmadı",
                            style = MaterialTheme.typography.titleMedium,
                            color = KoyuMetin
                        )
                        Text("Vücut tipi: ${durum.rapor?.vucut?.let { it.gorunenAd ?: it.ad } ?: durum.vucutTipi ?: "-"}",
                            style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
                    }
                    Box(
                        Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        if (qr != null) {
                            Image(qr.asImageBitmap(), contentDescription = "QR önizleme", modifier = Modifier.size(84.dp))
                        } else {
                            Text("QR", color = Vizon, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                if (palet.isNotEmpty()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .clip(RoundedCornerShape(50))
                    ) {
                        palet.take(8).forEach { r -> Box(Modifier.weight(1f).fillMaxHeight().background(hexRenk(r.hex))) }
                    }
                }
                AnaButon(
                    "QR Stil Kartı Oluştur",
                    onClick = {
                        val intent = Intent(context, QrStilKartiActivity::class.java).apply {
                            putExtra(QrStilKartiActivity.EK_VUCUT, durum.vucutTipi)
                            putExtra(QrStilKartiActivity.EK_MEVSIM, durum.mevsim)
                            putExtra(QrStilKartiActivity.EK_RENKLER, renkler)
                        }
                        context.startActivity(intent)
                    },
                    enabled = durum.vucutTipi != null || durum.mevsim != null
                )
                if (durum.vucutTipi == null && durum.mevsim == null) {
                    Text("Önce bir analiz yap.", style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
                }
            }

            // --- Pro tanıtımı ---
            Surface(Modifier.fillMaxWidth(), shape = KartSekli, color = Kahve) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (durum.premium) "PRO ÜYESİN" else "PRO", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
                    Text("PDF Stil Kitabı & Sanal Deneme", style = MaterialTheme.typography.titleMedium, color = Krem)
                    Text(
                        "Detaylı analiz raporu, kişisel renk kitabı ve kıyafetleri kendi üzerinde sanal deneme (VTO) ayrıcalığı.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Krem.copy(alpha = 0.8f)
                    )
                    if (!durum.premium && durum.denemeKredisi > 0) {
                        Text("İlk analiz hediyesi: ${durum.denemeKredisi} Pro deneme hakkın var.",
                            style = MaterialTheme.typography.labelLarge, color = Karamel)
                    }
                    Button(
                        onClick = onPremium,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Karamel, contentColor = Kahve)
                    ) { Text("Premium'u Keşfet") }
                }
            }

            ProfilKarti(durum) { c, b -> vm.profilAyarla(c, b) }

            TercihlerKarti(
                durum = durum,
                onEtek = { vm.etekTercihiniDegistir(it) },
                onRenk = { vm.renkTercihiniDegistir(it) }
            )

            ElleDuzeltmeKarti(durum) { tip, mevsim -> vm.profiliElleDuzelt(tip, mevsim) }

            // --- Room'dan gelen analiz geçmişi ---
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "ANALİZ GEÇMİŞİ (${kayitlar.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = Karamel,
                    letterSpacing = 2.sp,
                    modifier = Modifier.weight(1f)
                )
                if (kayitlar.isNotEmpty()) {
                    TextButton(onClick = { vm.gecmisiTemizle() }) { Text("Tümünü sil", color = Kahve) }
                }
            }
            if (kayitlar.isEmpty()) {
                Text("Henüz kayıt yok. Yaptığın her analiz burada saklanır.",
                    style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
            }
            // Ücretsiz: son kayıt görünür. Tüm geçmiş Pro'da
            (if (durum.premium) kayitlar else kayitlar.take(1)).forEach { k ->
                StilKarti {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(k.tur.uppercase(Locale.forLanguageTag("tr")), style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 1.sp)
                            Text(tarihBicimi.format(Date(k.tarih)), style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
                        }
                        TextButton(onClick = { vm.kayittanYukle(k) }) { Text("Profile yükle", color = Kahve) }
                        TextButton(onClick = { vm.kayitSil(k) }) { Text("Sil", color = Arduvaz) }
                    }
                    Text(k.ozet, style = MaterialTheme.typography.bodyMedium, color = KoyuMetin)
                }
            }
            if (!durum.premium && kayitlar.size > 1) {
                StilKarti(zemin = KaramelAcik) {
                    Text("${kayitlar.size - 1} kayıt daha", style = MaterialTheme.typography.titleMedium, color = Kahve)
                    Text("Tüm analiz geçmişi, ışık kalibrasyonu ve analizleri karşılaştırma Pro'da.",
                        style = MaterialTheme.typography.bodySmall, color = KoyuMetin)
                    IkincilButon("Pro ile aç", onClick = onPremium, modifier = Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ElleDuzeltmeKarti(durum: UygulamaDurumu, onKaydet: (String?, String?) -> Unit) {
    var tip by rememberSaveable(durum.vucutTipi) { mutableStateOf(durum.vucutTipi) }
    var mevsim by rememberSaveable(durum.mevsim) { mutableStateOf(durum.mevsim) }

    StilKarti {
        Text("PROFİLİ ELLE DÜZENLE", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
        Text(
            "Analiz sonucu sana uymuyorsa doğrusunu seç. Öneriler buna göre yenilenir.",
            style = MaterialTheme.typography.bodySmall,
            color = YumusakMetin
        )
        SecimSatiri("Vücut Tipi", VUCUT_TIPLERI, tip) { tip = it }
        SecimSatiri("Renk Mevsimi", MEVSIMLER, mevsim) { mevsim = it }
        AnaButon(
            "Düzeltmeleri Kaydet",
            onClick = { onKaydet(tip, mevsim) },
            enabled = tip != durum.vucutTipi || mevsim != durum.mevsim
        )
    }
}

@Composable
private fun SecimSatiri(etiket: String, secenekler: List<String>, secili: String?, onSec: (String) -> Unit) {
    var acik by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(etiket, style = MaterialTheme.typography.bodyMedium, color = YumusakMetin, modifier = Modifier.weight(1f))
        Box {
            OutlinedButton(onClick = { acik = true }, border = BorderStroke(1.dp, CizgiRengi)) { Text(secili ?: "Seç", color = Kahve) }
            DropdownMenu(expanded = acik, onDismissRequest = { acik = false }) {
                secenekler.forEach { s ->
                    DropdownMenuItem(text = { Text(s) }, onClick = {
                        onSec(s)
                        acik = false
                    })
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TercihlerKarti(durum: UygulamaDurumu, onEtek: (Boolean) -> Unit, onRenk: (String) -> Unit) {
    StilKarti {
        Text("TERCİHLERİM", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Etekli kombin önerme", style = MaterialTheme.typography.bodyMedium, color = KoyuMetin, modifier = Modifier.weight(1f))
            Switch(
                checked = durum.etekIstemiyor,
                onCheckedChange = onEtek,
                colors = SwitchDefaults.colors(checkedTrackColor = Kahve)
            )
        }
        val palet = durum.rapor?.renk?.palet.orEmpty()
        if (palet.isNotEmpty()) {
            Text("Kombinlerde istemediğim renkler", style = MaterialTheme.typography.bodyMedium, color = KoyuMetin)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                palet.forEach { r ->
                    FilterChip(
                        selected = r.ad in durum.kacinilanRenkler,
                        onClick = { onRenk(r.ad) },
                        label = { Text(r.ad) },
                        leadingIcon = { RenkNoktasi(r.hex, 14.dp) }
                    )
                }
            }
        }
    }
}
