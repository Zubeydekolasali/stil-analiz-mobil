package com.example.stilanaliz

import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.journeyapps.barcodescanner.BarcodeEncoder

// ===================================================================
// QR STİL KARTI (Hafta 12): kullanıcının stil profilini QR koda çevirir,
// ekranda gösterir ve PNG olarak kaydeder.
// Klasik XML ekran + findViewById + Intent ile açılan ayrı bir Activity.
// ===================================================================
class QrStilKartiActivity : AppCompatActivity() {

    private var qrBitmap: Bitmap? = null
    private var qrMetni = ""

    // Kullanıcının seçtiği yere PNG dosyası olarak kaydetme
    private val dosyaKaydet = registerForActivityResult(
        ActivityResultContracts.CreateDocument("image/png")
    ) { uri ->
        val bitmap = qrBitmap
        if (uri != null && bitmap != null) {
            try {
                val kaydedildi = contentResolver.openOutputStream(uri)?.use {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                } ?: false
                val mesaj = if (kaydedildi) "QR stil kartı kaydedildi" else "Dosya kaydedilemedi"
                Toast.makeText(this, mesaj, Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Kaydetme sırasında hata oluştu", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_qr_stil_karti)

        val ana = findViewById<ConstraintLayout>(R.id.qrAna)
        val txtBilgi = findViewById<TextView>(R.id.txtQrBilgi)
        val imgQR = findViewById<ImageView>(R.id.imgQR)
        val btnKaydet = findViewById<Button>(R.id.btnQrKaydet)
        val btnGeri = findViewById<Button>(R.id.btnQrGeri)

        val kenar = (24 * resources.displayMetrics.density).toInt()   // 24dp -> piksel
        ViewCompat.setOnApplyWindowInsetsListener(ana) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            // XML'deki 24dp kenar boşluğu korunur, üstüne sistem çubuklarının payı eklenir
            v.setPadding(kenar + bars.left, kenar + bars.top, kenar + bars.right, kenar + bars.bottom)
            insets
        }

        // Ekran dönünce metin kaybolmasın (onSaveInstanceState ile saklanır)
        qrMetni = savedInstanceState?.getString("qrMetni")
            ?: stilKartiMetni(
                intent.getStringExtra(EK_VUCUT),
                intent.getStringExtra(EK_MEVSIM),
                intent.getStringExtra(EK_RENKLER)
            )

        txtBilgi.text = qrMetni
        try {
            qrBitmap = qrOlustur(qrMetni)
            imgQR.setImageBitmap(qrBitmap)
        } catch (e: Exception) {
            qrBitmap = null
            Toast.makeText(this, "QR kod oluşturulamadı", Toast.LENGTH_SHORT).show()
        }

        btnKaydet.setOnClickListener {
            if (qrBitmap == null) {
                Toast.makeText(this, "Önce QR kod oluşturulmalı", Toast.LENGTH_SHORT).show()
            } else {
                dosyaKaydet.launch("stil_karti.png")
            }
        }
        btnGeri.setOnClickListener { finish() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("qrMetni", qrMetni)
        super.onSaveInstanceState(outState)
    }

    private fun qrOlustur(metin: String): Bitmap {
        val yazici = QRCodeWriter()
        val ipuclari = mapOf(EncodeHintType.CHARACTER_SET to "UTF-8")  // Türkçe karakterler için
        val matris = yazici.encode(metin, BarcodeFormat.QR_CODE, 600, 600, ipuclari)
        return BarcodeEncoder().createBitmap(matris)
    }

    companion object {
        const val EK_VUCUT = "vucut_tipi"
        const val EK_MEVSIM = "mevsim"
        const val EK_RENKLER = "renkler"
    }
}

// QR'a yazılacak metin. Android'e bağlı olmadığı için birim testiyle denenir.
fun stilKartiMetni(vucut: String?, mevsim: String?, renkler: String?): String = buildString {
    append("STİL ANALİZ · Stil Kartı\n")
    append("Vücut tipi: ${vucut ?: "-"}\n")
    append("Renk mevsimi: ${mevsim ?: "-"}")
    if (!renkler.isNullOrBlank()) append("\nRenklerim: $renkler")
}
