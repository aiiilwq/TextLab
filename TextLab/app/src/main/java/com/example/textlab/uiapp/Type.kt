// Type.kt
package com.example.textlab.uiapp

import android.content.Context
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
fun rememberFontFromAssets(context: Context, fontName: String): Typeface? {
    return remember(fontName) {
        try {
            Typeface.createFromAsset(context.assets, "fonts/$fontName")
        } catch (e: Exception) {
            null
        }
    }
}