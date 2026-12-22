package com.example.stilanaliz

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stilanaliz.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

// Tanıtım ekranındaki illüstrasyon:
// terzi mankeni (vücut analizi) + omuz/bel/kalça ölçü çizgileri + renk paleti yayı (renk analizi)

private val PaletYayi = listOf(
    "#F2795B", "#E3B778", "#8AA9C9", "#C2185B", "#6B7A3A", "#B9A7D6", "#2F5D62", "#CB8A58"
)

private fun mankenYolu(w: Float, h: Float): Path {
    fun x(v: Float) = v * w
    fun y(v: Float) = v * h
    return Path().apply {
        moveTo(x(0.455f), y(0.09f))
        lineTo(x(0.545f), y(0.09f))
        lineTo(x(0.545f), y(0.16f))
        // sağ omuz, kol oyuntusu, göğüs, bel, kalça
        cubicTo(x(0.60f), y(0.17f), x(0.70f), y(0.18f), x(0.72f), y(0.22f))
        cubicTo(x(0.73f), y(0.25f), x(0.70f), y(0.28f), x(0.69f), y(0.31f))
        cubicTo(x(0.71f), y(0.36f), x(0.70f), y(0.42f), x(0.62f), y(0.50f))
        cubicTo(x(0.60f), y(0.53f), x(0.70f), y(0.60f), x(0.70f), y(0.66f))
        cubicTo(x(0.70f), y(0.70f), x(0.67f), y(0.73f), x(0.65f), y(0.75f))
        lineTo(x(0.35f), y(0.75f))
        // sol taraf (simetrik)
        cubicTo(x(0.33f), y(0.73f), x(0.30f), y(0.70f), x(0.30f), y(0.66f))
        cubicTo(x(0.30f), y(0.60f), x(0.40f), y(0.53f), x(0.38f), y(0.50f))
        cubicTo(x(0.30f), y(0.42f), x(0.29f), y(0.36f), x(0.31f), y(0.31f))
        cubicTo(x(0.30f), y(0.28f), x(0.27f), y(0.25f), x(0.28f), y(0.22f))
        cubicTo(x(0.30f), y(0.18f), x(0.40f), y(0.17f), x(0.455f), y(0.16f))
        close()
    }
}

@Composable
fun MankenIllustrasyonu(modifier: Modifier = Modifier, genislik: Dp = 280.dp) {
    val olcer = rememberTextMeasurer()
    val etiketStili = TextStyle(color = Karamel, fontSize = 11.sp, letterSpacing = 1.sp)

    Canvas(modifier.size(width = genislik, height = genislik * 1.14f)) {
        val w = size.width
        val h = size.height

        // Renk paleti yayı
        val merkez = Offset(0.5f * w, 0.42f * h)
        val yaricap = 0.44f * w
        val nokta = 0.032f * w
        PaletYayi.forEachIndexed { i, hex ->
            val aci = Math.toRadians(-165.0 + i * (150.0 / (PaletYayi.size - 1)))
            val konum = Offset(
                merkez.x + yaricap * cos(aci).toFloat(),
                merkez.y + yaricap * sin(aci).toFloat()
            )
            drawCircle(hexRenk(hex), radius = nokta, center = konum)
        }

        // Ayak
        drawLine(Kahve, Offset(0.5f * w, 0.75f * h), Offset(0.5f * w, 0.92f * h), strokeWidth = 0.012f * w)
        drawOval(Kahve, topLeft = Offset(0.38f * w, 0.91f * h), size = Size(0.24f * w, 0.04f * h))

        // Manken gövdesi
        val govde = mankenYolu(w, h)
        drawPath(govde, KaramelAcik)
        drawPath(govde, Kahve, style = Stroke(width = 0.006f * w))
        drawCircle(Kahve, radius = 0.018f * w, center = Offset(0.5f * w, 0.085f * h))

        // Ölçü çizgileri ve etiketleri
        val kesikli = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
        listOf(
            Triple("OMUZ", 0.22f, 0.20f to 0.76f),
            Triple("BEL", 0.50f, 0.26f to 0.74f),
            Triple("KALÇA", 0.66f, 0.20f to 0.76f)
        ).forEach { (ad, yOran, aralik) ->
            val yy = yOran * h
            drawLine(
                Karamel,
                Offset(aralik.first * w, yy),
                Offset(aralik.second * w, yy),
                strokeWidth = 0.007f * w,
                pathEffect = kesikli
            )
            drawText(
                textMeasurer = olcer,
                text = ad,
                topLeft = Offset(aralik.second * w + 0.015f * w, yy - 0.025f * h),
                style = etiketStili
            )
        }
    }
}

@Composable
private fun OzellikKarti(simge: String, baslik: String, aciklama: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = KartSekli,
        color = Krem,
        border = BorderStroke(1.dp, CizgiRengi)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(KaramelAcik),
                contentAlignment = Alignment.Center
            ) {
                Text(simge, color = Kahve, fontSize = 20.sp)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    baslik,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Kahve
                )
                Text(aciklama, style = MaterialTheme.typography.bodySmall, color = YumusakMetin, maxLines = 1)
            }
        }
    }
}

@Composable
fun TanitimEkrani(onBasla: () -> Unit) {
    // Tablette (yatay, geniş ekran) çizim solda, yazılar ve düğme sağda: düğme kaydırmadan görünür
    if (LocalTablet.current) {
        Row(
            Modifier
                .fillMaxSize()
                .background(Bej)
                .systemBarsPadding()
                .padding(horizontal = 40.dp, vertical = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(40.dp)
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { MankenIllustrasyonu(genislik = 300.dp) }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) { TanitimIcerigi(onBasla, ortala = false) }
        }
        return
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Bej)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(12.dp))
            // Ortada manken + renk noktaları
            MankenIllustrasyonu(genislik = 250.dp)
            TanitimIcerigi(onBasla, ortala = true)
        }
    }
}

@Composable
private fun ColumnScope.TanitimIcerigi(onBasla: () -> Unit, ortala: Boolean) {
    val hiza = if (ortala) TextAlign.Center else TextAlign.Start
    val yatay = if (ortala) Alignment.CenterHorizontally else Alignment.Start
    Text(
        "Vibe",
        style = MaterialTheme.typography.displayLarge,
        color = Kahve,
        textAlign = hiza,
        modifier = Modifier.align(yatay)
    )
    Text(
        "STİL ANALİZ",
        style = MaterialTheme.typography.labelLarge,
        color = Karamel,
        letterSpacing = 6.sp,
        textAlign = hiza,
        modifier = Modifier.align(yatay)
    )
    Spacer(Modifier.height(6.dp))
    Text(
        "Vücut tipini ve sana yakışan renkleri keşfet.",
        style = MaterialTheme.typography.bodyLarge,
        color = YumusakMetin,
        textAlign = hiza,
        modifier = Modifier.align(yatay)
    )
    Spacer(Modifier.height(if (ortala) 26.dp else 12.dp))
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OzellikKarti("◎", "Vücut Tipi Analizi", "Fotoğrafınla ya da ölçülerinle")
        OzellikKarti("◐", "Renk Analizi", "Ten, saç ve göz rengine göre mevsimin")
        OzellikKarti("◆", "Kişisel Kombinler", "Sana yakışan kesimler ve renkler")
    }
    Spacer(Modifier.height(if (ortala) 28.dp else 16.dp))
    AnaButon("Hadi Başlayalım", onClick = onBasla)
    Spacer(Modifier.height(8.dp))
}
