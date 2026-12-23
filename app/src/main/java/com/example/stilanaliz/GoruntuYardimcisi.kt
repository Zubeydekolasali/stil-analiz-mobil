package com.example.stilanaliz

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import java.io.ByteArrayOutputStream

object GoruntuYardimcisi {

    fun uridenBitmap(context: Context, uri: Uri): Bitmap? {
        return if (Build.VERSION.SDK_INT >= 28) {
            val kaynak = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(kaynak) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
        }
    }

    fun kucult(bitmap: Bitmap, maxKenar: Int = 1080): Bitmap {
        val buyukKenar = maxOf(bitmap.width, bitmap.height)
        if (buyukKenar <= maxKenar) return bitmap
        val oran = maxKenar.toFloat() / buyukKenar
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * oran).toInt(),
            (bitmap.height * oran).toInt(),
            true
        )
    }

    fun jpegBaytlari(bitmap: Bitmap): ByteArray {
        val akis = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, akis)
        return akis.toByteArray()
    }

    fun base64tenBitmap(metin: String): Bitmap? {
        val baytlar = Base64.decode(metin, Base64.DEFAULT)
        return BitmapFactory.decodeByteArray(baytlar, 0, baytlar.size)
    }
}
