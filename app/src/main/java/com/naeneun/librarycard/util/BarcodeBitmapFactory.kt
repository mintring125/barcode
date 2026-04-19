package com.naeneun.librarycard.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix

object BarcodeBitmapFactory {
    fun createCode128(
        value: String,
        width: Int,
        height: Int,
        barColor: Int = Color.BLACK,
        backgroundColor: Int = Color.WHITE
    ): Bitmap {
        val matrix = MultiFormatWriter().encode(value, BarcodeFormat.CODE_128, width, height)
        return matrix.toBitmap(barColor, backgroundColor)
    }

    private fun BitMatrix.toBitmap(barColor: Int, backgroundColor: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(x, y, if (get(x, y)) barColor else backgroundColor)
            }
        }
        return bitmap
    }
}
