import android.content.ContentValues
import android.content.Context
import android.graphics.*
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class EditorViewModel : ViewModel() {
    private val _state = MutableStateFlow(EditorState())
    val state = _state.asStateFlow()

    private var currentBitmap: Bitmap? = null
    private var backgroundImageUri: Uri? = null

    // Цвета для текста
    private val availableColors = listOf(
        Color.Black,
        Color.Red,
        Color.Blue,
        Color.Green
    )

    // Позиции текста
    private val textPositions = listOf(
        TextPosition.CENTER,
        TextPosition.TOP,
        TextPosition.BOTTOM,
        TextPosition.LEFT,
        TextPosition.RIGHT
    )

    fun updateText(text: String) {
        _state.value = _state.value.copy(text = text)
        processImageWithLastContext()
    }

    fun updateTextColor(index: Int) {
        if (index in availableColors.indices) {
            _state.value = _state.value.copy(textColor = availableColors[index])
            processImageWithLastContext()
        }
    }

    fun updateTextSize(size: Float) {
        _state.value = _state.value.copy(textSize = size)
        processImageWithLastContext()
    }

    fun updateTextPosition(index: Int) {
        if (index in textPositions.indices) {
            _state.value = _state.value.copy(textPosition = textPositions[index])
            processImageWithLastContext()
        }
    }

    fun setBackgroundImage(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it)
                    }
                }
                bitmap?.let {
                    backgroundImageUri = uri
                    currentBitmap = it
                    processImage(context)
                }
            } catch (e: Exception) {
                Log.e("EditorViewModel", "Error setting background image", e)
            }
        }
    }

    fun saveToGallery(context: Context, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val savedUri = withContext(Dispatchers.IO) {
                    // Используем processedImage, который уже содержит текст
                    val bitmap = _state.value.processedImage ?: run {
                        // Если processedImage null, создаем новый с текстом
                        currentBitmap?.let { baseBitmap ->
                            val resultBitmap = baseBitmap.copy(Bitmap.Config.ARGB_8888, true)
                            val canvas = Canvas(resultBitmap)
                            drawTextOnCanvas(context, canvas, resultBitmap.width, resultBitmap.height)
                            resultBitmap
                        }
                    }

                    bitmap?.let { saveBitmapToGallery(context, it) }
                }

                if (savedUri != null) {
                    onSuccess()
                } else {
                    onError("Failed to save image")
                }
            } catch (e: Exception) {
                Log.e("EditorViewModel", "Error saving to gallery", e)
                onError(e.message ?: "Unknown error occurred")
            }
        }
    }

    private suspend fun saveBitmapToGallery(context: Context, bitmap: Bitmap): Uri? {
        return withContext(Dispatchers.IO) {
            try {
                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, "textlab_${System.currentTimeMillis()}.jpg")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
                    }
                }

                val uri = context.contentResolver.insert(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    contentValues
                )

                uri?.let {
                    context.contentResolver.openOutputStream(it)?.use { out ->
                        if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)) {
                            throw IOException("Failed to compress bitmap")
                        }
                    }
                    it
                }
            } catch (e: Exception) {
                Log.e("EditorViewModel", "Error in saveBitmapToGallery", e)
                null
            }
        }
    }

    fun getShareableFile(context: Context): File? {
        return try {
            val file = File(context.cacheDir, "share_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                _state.value.processedImage?.compress(Bitmap.CompressFormat.PNG, 100, out)
                    ?: return null
            }
            file
        } catch (e: IOException) {
            Log.e("EditorViewModel", "Error creating shareable file", e)
            null
        }
    }

    private var lastUsedContext: Context? = null

    private fun processImageWithLastContext() {
        lastUsedContext?.let { context ->
            processImage(context)
        }
    }

    private fun processImage(context: Context) {
        lastUsedContext = context
        currentBitmap?.let { baseBitmap ->
            try {
                val resultBitmap = baseBitmap.copy(Bitmap.Config.ARGB_8888, true)
                val canvas = Canvas(resultBitmap)
                drawTextOnCanvas(context, canvas, resultBitmap.width, resultBitmap.height)
                _state.value = _state.value.copy(processedImage = resultBitmap)
                Log.d("EditorViewModel", "Image processed successfully")
            } catch (e: Exception) {
                Log.e("EditorViewModel", "Error processing image", e)
            }
        }
    }

    private fun drawTextOnCanvas(context: Context, canvas: Canvas, width: Int, height: Int) {
        val paint = Paint().apply {
            color = _state.value.textColor.toArgb()
            textSize = _state.value.textSize
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }

        val text = _state.value.text
        if (text.isEmpty()) return

        // Рассчитываем границы текста
        val textBounds = Rect()
        paint.getTextBounds(text, 0, text.length, textBounds)

        // Устанавливаем выравнивание в зависимости от позиции
        when (_state.value.textPosition) {
            TextPosition.TOP -> {
                paint.textAlign = Paint.Align.CENTER
                val x = width / 2f
                val y = textBounds.height() + 20f
                canvas.drawText(text, x, y, paint)
            }
            TextPosition.BOTTOM -> {
                paint.textAlign = Paint.Align.CENTER
                val x = width / 2f
                val y = height - 20f
                canvas.drawText(text, x, y, paint)
            }
            TextPosition.LEFT -> {
                paint.textAlign = Paint.Align.LEFT
                val x = 20f
                val y = height / 2f - (paint.descent() + paint.ascent()) / 2f
                canvas.drawText(text, x, y, paint)
            }
            TextPosition.RIGHT -> {
                paint.textAlign = Paint.Align.RIGHT
                val x = width - 20f
                val y = height / 2f - (paint.descent() + paint.ascent()) / 2f
                canvas.drawText(text, x, y, paint)
            }
            else -> { // CENTER
                paint.textAlign = Paint.Align.CENTER
                val x = width / 2f
                val y = height / 2f - (paint.descent() + paint.ascent()) / 2f
                canvas.drawText(text, x, y, paint)
            }
        }
    }
}

data class EditorState(
    val text: String = "Ваш текст",
    val textColor: Color = Color.Black,
    val textSize: Float = 64f,
    val textPosition: TextPosition = TextPosition.CENTER,
    val processedImage: Bitmap? = null
)

enum class TextPosition {
    CENTER, TOP, BOTTOM, LEFT, RIGHT
}