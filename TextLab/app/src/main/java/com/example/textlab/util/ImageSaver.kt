// ImageSaver.kt
package com.example.textlab.util

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Color
import java.io.FileOutputStream

object ImageSaver {
    fun saveTextAsImage(
        text: String,
        textColor: Color,
        fontSize: Float,
        outputFile: String
    ): Boolean {
        return try {
            val bitmap = Bitmap.createBitmap(1080, 1080, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // Здесь должна быть логика рисования текста
            // (Для реальной реализации нужен кастомный Paint)

            FileOutputStream(outputFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}