package com.example.stilanaliz

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

// Kombin kartındaki küçük kıyafet çizimleri.
// Her parça, kişinin renk paletinden gelen renkle boyanır.

private val TenRengi = Color(0xFFE9C9AE)
private val KenarRengi = Color(0x33000000)

// Oransal (0-1) noktalardan kapalı bir şekil oluşturur
private fun sekilYolu(w: Float, h: Float, vararg noktalar: Pair<Float, Float>): Path {
    val yol = Path()
    noktalar.forEachIndexed { i, (x, y) ->
        if (i == 0) yol.moveTo(x * w, y * h) else yol.lineTo(x * w, y * h)
    }
    yol.close()
    return yol
}

private fun ustYolu(sekil: String?, w: Float, h: Float): Path = when (sekil) {
    "kazak" -> sekilYolu(
        w, h,
        0.40f to 0.05f, 0.27f to 0.08f, 0.12f to 0.36f, 0.20f to 0.38f, 0.31f to 0.18f,
        0.32f to 0.42f, 0.68f to 0.42f, 0.69f to 0.18f, 0.80f to 0.38f, 0.88f to 0.36f,
        0.73f to 0.08f, 0.60f to 0.05f, 0.50f to 0.09f
    )
    "ceket" -> sekilYolu(
        w, h,
        0.40f to 0.05f, 0.26f to 0.08f, 0.11f to 0.38f, 0.19f to 0.40f, 0.30f to 0.18f,
        0.30f to 0.47f, 0.70f to 0.47f, 0.70f to 0.18f, 0.81f to 0.40f, 0.89f to 0.38f,
        0.74f to 0.08f, 0.60f to 0.05f, 0.50f to 0.24f
    )
    else -> sekilYolu( // bluz
        w, h,
        0.38f to 0.05f, 0.28f to 0.08f, 0.15f to 0.18f, 0.22f to 0.24f, 0.31f to 0.17f,
        0.32f to 0.41f, 0.68f to 0.41f, 0.69f to 0.17f, 0.78f to 0.24f, 0.85f to 0.18f,
        0.72f to 0.08f, 0.62f to 0.05f, 0.50f to 0.13f
    )
}

private fun altYolu(sekil: String?, w: Float, h: Float): Path = when (sekil) {
    "kalem_etek" -> sekilYolu(w, h, 0.32f to 0.40f, 0.68f to 0.40f, 0.66f to 0.74f, 0.34f to 0.74f)
    "pantolon" -> sekilYolu(
        w, h,
        0.32f to 0.40f, 0.68f to 0.40f, 0.66f to 0.91f, 0.53f to 0.91f,
        0.50f to 0.52f, 0.47f to 0.91f, 0.34f to 0.91f
    )
    "genis_pantolon" -> sekilYolu(
        w, h,
        0.32f to 0.40f, 0.68f to 0.40f, 0.77f to 0.91f, 0.53f to 0.91f,
        0.50f to 0.54f, 0.47f to 0.91f, 0.23f to 0.91f
    )
    else -> sekilYolu(w, h, 0.33f to 0.40f, 0.67f to 0.40f, 0.84f to 0.74f, 0.16f to 0.74f) // A kesim etek
}

private fun etekMi(sekil: String?) = sekil != "pantolon" && sekil != "genis_pantolon"

@Composable
fun KiyafetCizimi(parcalar: List<KombinParcasi>, modifier: Modifier = Modifier) {
    val ust = parcalar.firstOrNull { it.tur == "ust" }
    val alt = parcalar.firstOrNull { it.tur == "alt" }
    val ayakkabi = parcalar.firstOrNull { it.tur == "ayakkabi" }

    Canvas(modifier.size(width = 84.dp, height = 136.dp)) {
        val w = size.width
        val h = size.height

        // Etek giyiliyorsa bacaklar görünür
        if (alt != null && etekMi(alt.sekil)) {
            drawRect(TenRengi, topLeft = Offset(0.39f * w, 0.72f * h), size = Size(0.07f * w, 0.20f * h))
            drawRect(TenRengi, topLeft = Offset(0.54f * w, 0.72f * h), size = Size(0.07f * w, 0.20f * h))
        }

        // Alt parça
        if (alt != null) {
            val yol = altYolu(alt.sekil, w, h)
            drawPath(yol, hexRenk(alt.hex))
            drawPath(yol, KenarRengi, style = Stroke(width = 2f))
        }

        // Üst parça (belde alt parçanın üstüne biner)
        if (ust != null) {
            val yol = ustYolu(ust.sekil, w, h)
            drawPath(yol, hexRenk(ust.hex))
            drawPath(yol, KenarRengi, style = Stroke(width = 2f))
            if (ust.sekil == "ceket") {
                drawLine(KenarRengi, Offset(0.5f * w, 0.24f * h), Offset(0.5f * w, 0.47f * h), strokeWidth = 2f)
            }
        }

        // Ayakkabılar
        val ayakkabiRengi = hexRenk(ayakkabi?.hex ?: "#562B1A")
        drawOval(ayakkabiRengi, topLeft = Offset(0.30f * w, 0.91f * h), size = Size(0.19f * w, 0.06f * h))
        drawOval(ayakkabiRengi, topLeft = Offset(0.51f * w, 0.91f * h), size = Size(0.19f * w, 0.06f * h))
    }
}
