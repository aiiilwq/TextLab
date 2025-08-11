import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    navController: NavController,
    viewModel: EditorViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    var showSaveSuccess by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.setBackgroundImage(context, it) }
    }

    val shareLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = {}
    )

    fun shareToInstagram(context: Context, launcher: ActivityResultLauncher<Intent>) {
        viewModel.getShareableFile(context)?.let { file ->
            try {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    file
                )

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/*"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    `package` = "com.instagram.android"
                }

                launcher.launch(intent)
            } catch (e: Exception) {
                showError = "Ошибка при отправке в Instagram: ${e.localizedMessage}"
            }
        } ?: run {
            showError = "Не удалось создать файл для публикации"
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Редактор текста",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { imagePicker.launch("image/*") }) {
                        Icon(Icons.Default.Image, contentDescription = "Выбрать фон")
                    }
                }
            )
        },
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FloatingActionButton(
                    onClick = {
                        viewModel.saveToGallery(
                            context = context,
                            onSuccess = { showSaveSuccess = true },
                            onError = { error -> showError = error }
                        )
                    }
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Сохранить")
                }

                FloatingActionButton(
                    onClick = { shareToInstagram(context, shareLauncher) }
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Поделиться")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Превью изображения
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                when {
                    state.processedImage != null -> Image(
                        bitmap = state.processedImage!!.asImageBitmap(),
                        contentDescription = "Обработанное изображение",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                    else -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(48.dp))
                        Text(
                            text = "Добавьте фоновое изображение",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Настройки текста
            OutlinedTextField(
                value = state.text,
                onValueChange = { viewModel.updateText(it) },
                label = { Text("Введите текст") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Выбор цвета текста
            Text("Цвет текста:", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("Черный", "Красный", "Синий", "Зеленый").forEachIndexed { index, colorName ->
                    val color = when (index) {
                        0 -> Color.Black
                        1 -> Color.Red
                        2 -> Color.Blue
                        3 -> Color.Green
                        else -> Color.Black
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .selectable(
                                selected = state.textColor == color,
                                onClick = { viewModel.updateTextColor(index) },
                                role = Role.RadioButton
                            )
                            .padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(color)
                        )
                        Text(colorName, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Размер текста
            Text("Размер текста: ${state.textSize.toInt()}px",
                style = MaterialTheme.typography.labelLarge)
            Slider(
                value = state.textSize,
                onValueChange = { viewModel.updateTextSize(it) },
                valueRange = 12f..144f,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Позиция текста
            Text("Позиция текста:", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("Центр", "Верх", "Низ", "Лево", "Право").forEachIndexed { index, positionName ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .selectable(
                                selected = state.textPosition.ordinal == index,
                                onClick = { viewModel.updateTextPosition(index) },
                                role = Role.RadioButton
                            )
                            .padding(8.dp)
                    ) {
                        Icon(
                            when (index) {
                                0 -> Icons.Default.CenterFocusStrong
                                1 -> Icons.Default.ArrowUpward
                                2 -> Icons.Default.ArrowDownward
                                3 -> Icons.Default.ArrowBack
                                4 -> Icons.Default.ArrowForward
                                else -> Icons.Default.CenterFocusStrong
                            },
                            contentDescription = null
                        )
                        Text(positionName, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        if (showSaveSuccess) {
            AlertDialog(
                onDismissRequest = { showSaveSuccess = false },
                title = { Text("Успешно!") },
                text = { Text("Изображение сохранено в галерею") },
                confirmButton = {
                    TextButton(onClick = { showSaveSuccess = false }) {
                        Text("OK")
                    }
                }
            )
        }

        showError?.let { error ->
            AlertDialog(
                onDismissRequest = { showError = null },
                title = { Text("Ошибка") },
                text = { Text(error) },
                confirmButton = {
                    TextButton(onClick = { showError = null }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}