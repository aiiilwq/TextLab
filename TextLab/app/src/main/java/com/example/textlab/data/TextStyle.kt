package com.example.textlab.data

data class TextStyle(
    val content: String = "Ваш текст",
    val fontName: String = "Roboto-Regular.ttf",
    val fontSize: Float = 24f,
    val textColor: Long = 0xFF000000,
    val shadowColor: Long? = null,
    val backgroundColor: Long? = null
)