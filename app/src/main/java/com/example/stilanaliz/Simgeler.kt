package com.example.stilanaliz

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Çizgi simgeler: ek kütüphane gerektirmeden Canvas ile çizilir (24x24 birimlik ızgara)
enum class Simge { EV, ANALIZ, ASKI, PUSULA, PAYLAS, KAYDET, KAMERA, PROFIL, GERI, ARA, KAPAT, ILERI }

@Composable
fun SimgeCiz(simge: Simge, renk: Color, boyut: Dp = 24.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(boyut)) {
        val b = size.width / 24f
        val cizgi = Stroke(width = 1.8f * b, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun p(x: Float, y: Float) = Offset(x * b, y * b)
        fun yol(vararg n: Pair<Float, Float>) = Path().apply {
            moveTo(n[0].first * b, n[0].second * b)
            n.drop(1).forEach { lineTo(it.first * b, it.second * b) }
        }
        when (simge) {
            Simge.EV -> {
                drawPath(yol(3f to 11f, 12f to 3.5f, 21f to 11f), renk, style = cizgi)
                drawPath(yol(5.5f to 9.5f, 5.5f to 20f, 18.5f to 20f, 18.5f to 9.5f), renk, style = cizgi)
                drawPath(yol(10f to 20f, 10f to 14f, 14f to 14f, 14f to 20f), renk, style = cizgi)
            }
            Simge.ANALIZ -> {
                listOf(7f to 9f, 12f to 15f, 17f to 6f).forEachIndexed { i, (y, x) ->
                    val yy = 6f + i * 6f
                    drawLine(renk, p(3f, yy), p(21f, yy), strokeWidth = cizgi.width, cap = StrokeCap.Round)
                    drawCircle(Color.White, 2.4f * b, p(x, yy))
                    drawCircle(renk, 2.4f * b, p(x, yy), style = cizgi)
                }
            }
            Simge.ASKI -> {
                drawArc(renk, 180f, 270f, false, p(9.5f, 3f), Size(5f * b, 5f * b), style = cizgi)
                drawPath(yol(12f to 8f, 12f to 10f, 21f to 17f, 3f to 17f, 12f to 10f), renk, style = cizgi)
            }
            Simge.PUSULA -> {
                drawCircle(renk, 9f * b, p(12f, 12f), style = cizgi)
                drawPath(yol(15.5f to 8.5f, 13.2f to 13.2f, 8.5f to 15.5f, 10.8f to 10.8f).apply { close() }, renk)
            }
            Simge.PAYLAS -> {
                drawPath(yol(8f to 10f, 5f to 10f, 5f to 21f, 19f to 21f, 19f to 10f, 16f to 10f), renk, style = cizgi)
                drawLine(renk, p(12f, 15f), p(12f, 3f), strokeWidth = cizgi.width, cap = StrokeCap.Round)
                drawPath(yol(8f to 7f, 12f to 3f, 16f to 7f), renk, style = cizgi)
            }
            Simge.KAYDET -> drawPath(yol(6f to 3f, 18f to 3f, 18f to 21f, 12f to 16f, 6f to 21f).apply { close() }, renk, style = cizgi)
            Simge.KAMERA -> {
                drawRoundRect(renk, p(3f, 7f), Size(18f * b, 13f * b), CornerRadius(3f * b), style = cizgi)
                drawPath(yol(8f to 7f, 9.5f to 4f, 14.5f to 4f, 16f to 7f), renk, style = cizgi)
                drawCircle(renk, 3.5f * b, p(12f, 13.5f), style = cizgi)
            }
            Simge.PROFIL -> {
                drawCircle(renk, 3.8f * b, p(12f, 8.5f), style = cizgi)
                drawArc(renk, 180f, 180f, false, p(4.5f, 14f), Size(15f * b, 12f * b), style = cizgi)
            }
            Simge.GERI -> {
                drawLine(renk, p(20f, 12f), p(4f, 12f), strokeWidth = cizgi.width, cap = StrokeCap.Round)
                drawPath(yol(10f to 6f, 4f to 12f, 10f to 18f), renk, style = cizgi)
            }
            Simge.ILERI -> {
                drawLine(renk, p(4f, 12f), p(20f, 12f), strokeWidth = cizgi.width, cap = StrokeCap.Round)
                drawPath(yol(14f to 6f, 20f to 12f, 14f to 18f), renk, style = cizgi)
            }
            Simge.ARA -> {
                drawCircle(renk, 6.5f * b, p(10.5f, 10.5f), style = cizgi)
                drawLine(renk, p(15.5f, 15.5f), p(20.5f, 20.5f), strokeWidth = cizgi.width, cap = StrokeCap.Round)
            }
            Simge.KAPAT -> {
                drawLine(renk, p(6f, 6f), p(18f, 18f), strokeWidth = cizgi.width, cap = StrokeCap.Round)
                drawLine(renk, p(18f, 6f), p(6f, 18f), strokeWidth = cizgi.width, cap = StrokeCap.Round)
            }
        }
    }
}
