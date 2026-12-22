package com.example.stilanaliz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stilanaliz.ui.theme.*

// ===================================================================
// ANA SAYFA: karşılama, hero kart, 3 adımlı akış, tek ana aksiyon
// ===================================================================
@Composable
fun AnaSayfa(
    durum: UygulamaDurumu,
    onAnalizeBasla: () -> Unit,
    onProfil: () -> Unit,
    onOneriler: () -> Unit,
    onBaglanti: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Tablette profil ve karşılama sol raydadır
        if (!LocalTablet.current) Row(verticalAlignment = Alignment.CenterVertically) {
            Text("HOŞ GELDİNİZ", style = MaterialTheme.typography.labelLarge, color = Karamel, letterSpacing = 3.sp,
                modifier = Modifier.weight(1f))
            Box(
                Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Krem),
                contentAlignment = Alignment.Center
            ) { SimgeDugme(Simge.PROFIL, "Profil", onProfil) }
        }

        // Hero kart
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = KaramelAcik) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Vibe", style = MaterialTheme.typography.displaySmall, color = Kahve)
                    Text("STİL ANALİZ", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 3.sp)
                    Text(
                        "Fotoğrafını çek; vücut tipini, renk mevsimini ve sana yakışan kombinleri gör.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KoyuMetin
                    )
                }
                Spacer(Modifier.width(12.dp))
                SunucuFotosu("gorunum-foto/kadin_sonbahar_gunluk.jpg", "Örnek görünüm", Modifier.width(110.dp).height(150.dp), 20.dp)
            }
        }

        // 3 adımlı akış
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                Triple("1", "Analiz Türü", "Analiz türünü seç"),
                Triple("2", "Fotoğraf Çek", "Fotoğrafını çek"),
                Triple("3", "Öneriler", "Önerilerini gör")
            ).forEach { (no, baslik, alt) ->
                Surface(Modifier.weight(1f), shape = RoundedCornerShape(18.dp), color = Krem, border = BorderStroke(1.dp, CizgiRengi)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Kahve),
                            contentAlignment = Alignment.Center
                        ) { Text(no, color = Krem, style = MaterialTheme.typography.labelLarge) }
                        Text(baslik, style = MaterialTheme.typography.titleSmall, color = KoyuMetin)
                        Text(alt, style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
                    }
                }
            }
        }

        AnaButon("Analize Başla", onClick = onAnalizeBasla)

        // Bağlantı rozeti
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            val bagli = durum.baglanti == true
            Box(Modifier.size(8.dp).clip(CircleShape).background(if (bagli) Color(0xFF3A7A4E) else Karamel))
            Spacer(Modifier.width(8.dp))
            Text(
                when (durum.baglanti) {
                    true -> "Sunucu bağlantısı hazır"
                    false -> "Sunucuya bağlanılamadı · tekrar dene"
                    null -> "Bağlantı kontrol ediliyor"
                },
                style = MaterialTheme.typography.labelLarge,
                color = YumusakMetin,
                modifier = Modifier.clickable { onBaglanti() }
            )
        }
        Text(
            "Yapay zeka destekli vücut tipi ve renk analizi.",
            style = MaterialTheme.typography.bodySmall,
            color = YumusakMetin,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // Daha önce analiz yapıldıysa: tek kart, tek aksiyon
        if (durum.mevsim != null || durum.vucutTipi != null) {
            Surface(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onOneriler() },
                shape = RoundedCornerShape(22.dp),
                color = Krem,
                border = BorderStroke(1.dp, CizgiRengi)
            ) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("SON ANALİZİN", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
                        Text(
                            listOfNotNull(durum.rapor?.vucut?.let { it.gorunenAd ?: it.ad } ?: durum.vucutTipi, durum.mevsim)
                                .joinToString(" · "),
                            style = MaterialTheme.typography.titleMedium,
                            color = KoyuMetin
                        )
                        Text("Önerilerini gör", style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
                    }
                    SimgeCiz(Simge.ILERI, Kahve, 22.dp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
