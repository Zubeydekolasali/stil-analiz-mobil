package com.example.stilanaliz

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.stilanaliz.ui.theme.*
import java.io.File
import java.util.Locale

// ================= Ortak yardımcılar =================
val KartSekli = RoundedCornerShape(22.dp)
val CizgiRengi = Color(0xFFE3D8CC)
val MarkaRenkleri = listOf(Sis, Vizon, Karamel, Kahve, Arduvaz)
private val Turkce = Locale.forLanguageTag("tr")

fun String.buyukHarf(): String = uppercase(Turkce)

fun hexRenk(hex: String?): Color =
    try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        Color.Gray
    }

// ================= Başlıklar ve kartlar =================
@Composable
fun BolumBasligi(ust: String, baslik: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            ust.buyukHarf(),
            style = MaterialTheme.typography.labelSmall,
            color = Karamel,
            letterSpacing = 2.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(baslik, style = MaterialTheme.typography.headlineMedium, color = KoyuMetin)
    }
}

@Composable
fun StilKarti(
    modifier: Modifier = Modifier,
    zemin: Color = Krem,
    icerik: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = KartSekli,
        color = zemin,
        border = BorderStroke(1.dp, CizgiRengi)
    ) {
        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = icerik
        )
    }
}

@Composable
fun Etiket(metin: String, zemin: Color = KaramelAcik, yazi: Color = Kahve) {
    Text(
        metin,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(zemin)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelSmall,
        color = yazi
    )
}

@Composable
fun RenkNoktasi(hex: String?, boyut: Dp = 40.dp) {
    Box(
        Modifier
            .size(boyut)
            .clip(CircleShape)
            .background(hexRenk(hex))
            .border(1.dp, Color(0x22000000), CircleShape)
    )
}

@Composable
fun MarkaSeridi(yukseklik: Dp = 10.dp) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        MarkaRenkleri.forEach { renk ->
            Box(
                Modifier
                    .weight(1f)
                    .height(yukseklik)
                    .clip(RoundedCornerShape(50))
                    .background(renk)
            )
        }
    }
}

// ================= Seçim kontrolleri =================
@Composable
fun IkiliSecim(secenekler: List<String>, secili: Int, onSec: (Int) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(Color(0xFFE6DDD2))
            .padding(4.dp)
    ) {
        secenekler.forEachIndexed { i, secenek ->
            val aktif = i == secili
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (aktif) Kahve else Color.Transparent)
                    .clickable { onSec(i) }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    secenek,
                    color = if (aktif) Krem else YumusakMetin,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun AnaButon(metin: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(50)
    ) { Text(metin) }
}

@Composable
fun IkincilButon(metin: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Kahve)
    ) { Text(metin, color = Kahve) }
}

// ================= Fotoğraf seçme (kamera + galeri) =================

/** Sistem kamerasını açar. onKamera = true ise kameranın ön (selfie) kamerayla,
 *  false ise arka kamerayla açılmasını ister. Bu ekstralar resmi bir standart değildir;
 *  çoğu kamera uygulaması (Google Kamera, Samsung, emülatör) dikkate alır,
 *  dikkate almayan telefonda kamera uygulamasının kendi çevirme düğmesi kullanılır. */
class KameraCekSozlesmesi : ActivityResultContracts.TakePicture() {
    var onKamera = false

    override fun createIntent(context: Context, input: Uri): Intent =
        super.createIntent(context, input).apply {
            putExtra("android.intent.extras.CAMERA_FACING", if (onKamera) 1 else 0)
            putExtra("android.intent.extras.LENS_FACING_FRONT", if (onKamera) 1 else 0)
            putExtra("android.intent.extras.LENS_FACING_BACK", if (onKamera) 0 else 1)
            putExtra("android.intent.extra.USE_FRONT_CAMERA", onKamera)
        }
}

@Composable
fun FotoSecici(onFoto: (Uri) -> Unit) {
    val context = LocalContext.current
    var kameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var onKamera by rememberSaveable { mutableStateOf(false) }
    val sozlesme = remember { KameraCekSozlesmesi() }

    val galeri = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onFoto(uri)
    }
    val kamera = rememberLauncherForActivityResult(sozlesme) { basarili ->
        val uri = kameraUri
        if (basarili && uri != null) onFoto(uri)
    }

    // Kamerayı çevir: ön (selfie) / arka kamera
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
    ) {
        FilterChip(
            selected = !onKamera,
            onClick = { onKamera = false },
            label = { Text("Arka kamera") }
        )
        FilterChip(
            selected = onKamera,
            onClick = { onKamera = true },
            label = { Text("Ön kamera (selfie)") }
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        IkincilButon(
            if (onKamera) "Ön kamera ile çek" else "Kamera",
            onClick = {
                sozlesme.onKamera = onKamera
                val dosya = File(context.cacheDir, "kamera_${System.currentTimeMillis()}.jpg")
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", dosya)
                kameraUri = uri
                try {
                    kamera.launch(uri)
                } catch (e: Exception) {
                    // Kamera uygulaması yoksa ya da açılamazsa uygulama çökmesin
                    Toast.makeText(context, "Kamera açılamadı. Galeriden seçebilirsin.", Toast.LENGTH_LONG).show()
                }
            },
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = {
                galeri.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier
                .weight(1f)
                .height(50.dp),
            shape = RoundedCornerShape(50)
        ) { Text("Galeriden seç") }
    }
}

@Composable
fun FotoOnizleme(foto: Bitmap, enFazlaYukseklik: Dp = 320.dp) {
    Image(
        bitmap = foto.asImageBitmap(),
        contentDescription = null,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = enFazlaYukseklik)
            .clip(KartSekli),
        contentScale = ContentScale.Fit
    )
}

// ================= Durum göstergeleri =================
@Composable
fun DurumBandi(mesaj: String, hata: Boolean, onKapat: () -> Unit) {
    val yazi = if (hata) Color(0xFF7A2E1A) else Color(0xFF2E5A36)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (hata) Color(0xFFF6E1DA) else Color(0xFFE3EDE4))
            .clickable { onKapat() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(mesaj, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = yazi)
        Text("✕", color = yazi, modifier = Modifier.padding(start = 10.dp))
    }
}

@Composable
fun YukleniyorKatmani(metin: String = "Analiz ediliyor…") {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xAAEFE8DF))
            .clickable(onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        Surface(shape = KartSekli, color = Krem, shadowElevation = 8.dp) {
            Column(
                Modifier.padding(horizontal = 36.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = Karamel)
                Spacer(Modifier.height(14.dp))
                Text(metin, style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
            }
        }
    }
}

// ================= Analiz sonuç kartları =================
@Composable
fun VucutSonucKarti(v: VucutSonucu) {
    StilKarti {
        Text("VÜCUT TİPİN", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
        if (v.basarili) {
            Text(v.tip ?: "-", style = MaterialTheme.typography.headlineMedium, color = Kahve)
            Text(v.aciklama ?: "", style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Etiket("Omuz / kalça: ${v.omuzKalca}")
                Etiket("Bel / kalça: ${v.belKalca}")
            }
        } else {
            Text(v.hata ?: "Vücut analizi yapılamadı.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF7A2E1A))
        }
    }
}

@Composable
fun CiltSonucKarti(c: CiltSonucu) {
    StilKarti {
        Text("TEN RENGİN", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
        if (c.basarili) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    Modifier
                        .size(width = 56.dp, height = 28.dp)
                        .clip(RoundedCornerShape(50))
                        .background(hexRenk(c.renkHex))
                )
                Column {
                    Text(c.tenTonu ?: "-", style = MaterialTheme.typography.titleLarge, color = Kahve)
                    Text("Alt ton: ${c.altTon}", style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
                    Text("Renk mevsimi: ${c.mevsim}", style = MaterialTheme.typography.bodyMedium, color = YumusakMetin)
                }
            }
            c.aciklamaNotu?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
            }
        } else {
            Text(c.hata ?: "Cilt analizi yapılamadı.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF7A2E1A))
        }
    }
}

@Composable
fun KilitliKart(baslik: String, aciklama: String, onPremium: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KartSekli)
            .clickable { onPremium() },
        shape = KartSekli,
        color = KaramelAcik
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(baslik, style = MaterialTheme.typography.titleMedium, color = Kahve)
                Text(aciklama, style = MaterialTheme.typography.bodySmall, color = YumusakMetin)
            }
            Text("Premium →", style = MaterialTheme.typography.labelLarge, color = Kahve)
        }
    }
}

@Composable
fun YonlendirmeKarti(metin: String, buton: String, onClick: () -> Unit) {
    StilKarti {
        Text(metin, style = MaterialTheme.typography.bodyLarge, color = KoyuMetin, textAlign = TextAlign.Start)
        IkincilButon(buton, onClick = onClick, modifier = Modifier.fillMaxWidth())
    }
}

// ================= Bilgilendirme bileşenleri =================
@Composable
fun GizlilikNotu() {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFE9E4E0))
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            "Gizlilik: Fotoğrafın gönderilmeden önce küçültülür, sunucuda yalnızca analiz için " +
                    "bellekte işlenir ve hiçbir yere kaydedilmez. Analiz bitince silinir.",
            style = MaterialTheme.typography.bodySmall,
            color = YumusakMetin
        )
    }
}

@Composable
fun IpucuKarti(baslik: String, maddeler: List<String>) {
    StilKarti(zemin = Color(0xFFF6EFE6)) {
        Text(baslik, style = MaterialTheme.typography.titleMedium, color = Kahve)
        maddeler.forEachIndexed { i, madde ->
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(KaramelAcik),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${i + 1}", style = MaterialTheme.typography.labelSmall, color = Kahve)
                }
                Spacer(Modifier.width(12.dp))
                Text(madde, style = MaterialTheme.typography.bodyMedium, color = KoyuMetin)
            }
        }
    }
}

@Composable
fun BaglantiDurumu(baglanti: Boolean?, onTekrar: () -> Unit) {
    val (nokta, metin) = when (baglanti) {
        true -> Color(0xFF3B8C4A) to "Sunucu: Bağlı"
        false -> Color(0xFFB3412B) to "Sunucu: Bağlantı yok"
        null -> Vizon to "Sunucu kontrol ediliyor…"
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(Krem)
            .border(1.dp, CizgiRengi, RoundedCornerShape(50))
            .clickable { onTekrar() }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(nokta)
        )
        Spacer(Modifier.width(10.dp))
        Text(metin, style = MaterialTheme.typography.bodyMedium, color = KoyuMetin, modifier = Modifier.weight(1f))
        Text(
            if (baglanti == false) "Tekrar dene ↻" else "Yenile ↻",
            style = MaterialTheme.typography.labelLarge,
            color = Karamel
        )
    }
}


// Pro kilidi: deneme hakkı varsa "kullan", yoksa Pro'ya yönlendirir (düz kilitli ekran yerine)
@Composable
fun ProKilidi(
    baslik: String,
    aciklama: String,
    kredi: Int,
    onDene: () -> Unit,
    onPremium: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier.fillMaxWidth(), shape = KartSekli, color = Kahve) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("PRO", style = MaterialTheme.typography.labelSmall, color = Karamel, letterSpacing = 2.sp)
            Text(baslik, style = MaterialTheme.typography.titleMedium, color = Krem)
            Text(aciklama, style = MaterialTheme.typography.bodySmall, color = Krem.copy(alpha = 0.8f))
            if (kredi > 0) {
                Button(
                    onClick = onDene,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Karamel, contentColor = Kahve),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Deneme hakkını kullan ($kredi)") }
                TextButton(onClick = onPremium, modifier = Modifier.fillMaxWidth()) { Text("Pro ile aç", color = Krem) }
            } else {
                Button(
                    onClick = onPremium,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Karamel, contentColor = Kahve),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Pro ile aç") }
            }
        }
    }
}
