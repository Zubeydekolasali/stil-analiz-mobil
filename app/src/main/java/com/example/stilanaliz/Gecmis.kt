package com.example.stilanaliz

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stilanaliz.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val VUCUT_TIPLERI = listOf("Kum Saati", "Armut (Üçgen)", "Ters Üçgen", "Dikdörtgen", "Elma (Oval)")
val MEVSIMLER = listOf("İlkbahar", "Yaz", "Sonbahar", "Kış")

private val tarihBicimi = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.forLanguageTag("tr"))

// ===================================================================
// GEÇMİŞ EKRANI: Room'daki kayıtlar, profili elle düzeltme, QR stil kartı
// ===================================================================
@Composable
fun GecmisEkrani(vm: MainViewModel, durum: UygulamaDurumu) {
    val kayitlar by vm.gecmis.collectAsState()
    val context = LocalContext.current

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BolumBasligi("Geçmiş", "Analizlerin ve stil kartın")

        // --- QR stil kartı (Hafta 12): Intent ile ayrı Activity açılır ---
        StilKarti {
            Text("QR STİL KARTI", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
            Text(
                "Vücut tipini ve renk mevsimini QR koda çevir, kaydet ya da paylaş.",
                style = MaterialTheme.typography.bodySmall,
                color = YumusakMetin
            )
            AnaButon(
                "QR stil kartı oluştur",
                onClick = {
                    val renkler = durum.rapor?.renk?.palet?.take(4)?.joinToString(", ") { it.ad }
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

        // --- Kullanıcı tercihleri: kombin önerilerini kişiselleştirir ---
        TercihlerKarti(
            durum = durum,
            onEtek = { vm.etekTercihiniDegistir(it) },
            onRenk = { vm.renkTercihiniDegistir(it) }
        )

        // --- Elle düzeltme: analiz yanlışsa kullanıcı kendisi seçer ---
        ElleDuzeltmeKarti(durum) { tip, mevsim -> vm.profiliElleDuzelt(tip, mevsim) }

        // --- Room'dan gelen kayıtlar ---
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "KAYITLAR (${kayitlar.size})",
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
            Text(
                "Henüz kayıt yok. Yaptığın her analiz burada saklanır.",
                style = MaterialTheme.typography.bodyMedium,
                color = YumusakMetin
            )
        }
        kayitlar.forEach { k ->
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
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ElleDuzeltmeKarti(durum: UygulamaDurumu, onKaydet: (String?, String?) -> Unit) {
    var tip by rememberSaveable(durum.vucutTipi) { mutableStateOf(durum.vucutTipi) }
    var mevsim by rememberSaveable(durum.mevsim) { mutableStateOf(durum.mevsim) }

    StilKarti {
        Text("PROFİLİ ELLE DÜZELT", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
        Text(
            "Analiz sonucu sana uymuyorsa doğrusunu seç. Öneriler buna göre yenilenir.",
            style = MaterialTheme.typography.bodySmall,
            color = YumusakMetin
        )
        SecimSatiri("Vücut tipi", VUCUT_TIPLERI, tip) { tip = it }
        SecimSatiri("Renk mevsimi", MEVSIMLER, mevsim) { mevsim = it }
        AnaButon(
            "Düzeltmeyi kaydet",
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
            OutlinedButton(onClick = { acik = true }) { Text(secili ?: "Seç", color = Kahve) }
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
        Text(
            "Kombin önerileri bu seçimlere göre hazırlanır. Seçimlerin telefonda saklanır.",
            style = MaterialTheme.typography.bodySmall,
            color = YumusakMetin
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Etekli kombin önerme", style = MaterialTheme.typography.bodyMedium, color = KoyuMetin, modifier = Modifier.weight(1f))
            Switch(
                checked = durum.etekIstemiyor,
                onCheckedChange = onEtek,
                colors = SwitchDefaults.colors(checkedTrackColor = Kahve)
            )
        }
        val palet = durum.rapor?.renk?.palet.orEmpty()
        if (palet.isEmpty()) {
            Text(
                "Renk analizi yapınca paletindeki istemediğin renkleri buradan çıkarabilirsin.",
                style = MaterialTheme.typography.bodySmall,
                color = YumusakMetin
            )
        } else {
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
