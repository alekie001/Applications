package com.visionboard.app.presentation.ui.vision

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.visionboard.app.data.local.BoardBackground
import com.visionboard.app.data.local.ImageStore
import com.visionboard.app.presentation.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private val Presets = listOf(
    BoardBackground.Default,
    BoardBackground.Colors(0xFF8FD17C, 0xFF2A7A1A),
    BoardBackground.Colors(0xFF2A7A1A, 0xFF0F3A09),
    BoardBackground.Colors(0xFF43B02A, 0xFF43B02A),
    BoardBackground.Colors(0xFFFFFFFF, 0xFF43B02A),
    BoardBackground.Colors(0xFFFFFFFF, 0xFFDDF2D6)
)

/** Paints the chosen background. An image is dimmed, and a gradient shows if it cannot be read. */
@Composable
fun BoardBackdrop(background: BoardBackground, modifier: Modifier = Modifier) {
    val colors = background as? BoardBackground.Colors ?: BoardBackground.Default
    Box(modifier = modifier.background(gradient(colors))) {
        if (background is BoardBackground.Image) {
            AsyncImage(
                model = background.path,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)))
        }
    }
}

/** For empty places on the board, readable halfway down a gradient. Images are dimmed, so white works. */
fun emptyStepColor(background: BoardBackground): Color = when (background) {
    is BoardBackground.Colors -> readableOn(lerp(Color(background.top), Color(background.bottom), 0.5f))
    is BoardBackground.Image -> White
}

private fun gradient(colors: BoardBackground.Colors) =
    Brush.verticalGradient(listOf(Color(colors.top), Color(colors.bottom)))

@Composable
fun BackgroundPicker(
    current: BoardBackground,
    onChange: (BoardBackground) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var editingTop by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    val colors = current as? BoardBackground.Colors ?: BoardBackground.Default

    val pickImage = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val path = saveBackgroundImage(context, uri)
                failed = path == null
                if (path != null) onChange(BoardBackground.Image(path))
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Popup,
        title = { Text("Background", color = Ink) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Presets.forEachIndexed { index, preset ->
                        Swatch("Background ${index + 1}", gradient(preset), selected = preset == current, Modifier.weight(1f).aspectRatio(1f)) {
                            onChange(preset)
                        }
                    }
                }

                Text("Your colours", style = MaterialTheme.typography.labelMedium, color = InkMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(true to "Top", false to "Bottom").forEach { (isTop, label) ->
                        val color = Color(if (isTop) colors.top else colors.bottom)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Swatch("$label colour", Brush.verticalGradient(listOf(color, color)), editingTop == isTop, Modifier.size(40.dp)) {
                                editingTop = isTop
                            }
                            Text(label, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                        }
                    }
                }

                ColorSliders(
                    key = editingTop to current,
                    color = if (editingTop) colors.top else colors.bottom,
                    onChange = { picked ->
                        onChange(if (editingTop) colors.copy(top = picked) else colors.copy(bottom = picked))
                    }
                )

                OutlinedButton(onClick = { pickImage.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Choose an image", color = Accent)
                }
                if (failed) {
                    Text(
                        "Couldn't read that image. Pick another one.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done", color = Accent) } }
    )
}

@Composable
private fun Swatch(name: String, brush: Brush, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(brush)
            .border(if (selected) 3.dp else 1.dp, if (selected) Ink else GreenLine, CircleShape)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = name }
    )
}

/** Hue, strength and brightness. The sliders keep their own values so hue survives a grey or black. */
@Composable
private fun ColorSliders(key: Any, color: Long, onChange: (Long) -> Unit) {
    val hsv = remember { FloatArray(3) }
    var values by remember { mutableStateOf(Triple(0f, 0f, 0f)) }
    var lastSent by remember { mutableStateOf<Long?>(null) }

    // Reload the sliders only when the colour changed from outside them.
    remember(key) {
        if (color != lastSent) {
            android.graphics.Color.colorToHSV(color.toInt(), hsv)
            values = Triple(hsv[0], hsv[1], hsv[2])
        }
        key
    }

    fun update(next: Triple<Float, Float, Float>) {
        values = next
        val argb = Color.hsv(next.first, next.second, next.third).toArgb().toLong() and 0xFFFFFFFFL
        lastSent = argb
        onChange(argb)
    }

    Column {
        LabeledSlider("Hue", values.first, 0f..360f) { update(values.copy(first = it)) }
        LabeledSlider("Strength", values.second, 0f..1f) { update(values.copy(second = it)) }
        LabeledSlider("Brightness", values.third, 0f..1f) { update(values.copy(third = it)) }
    }
}

@Composable
private fun LabeledSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = InkMuted)
    Slider(value, onChange, Modifier.semantics { contentDescription = label }, valueRange = range)
}

/** Keeps a private copy of the picked image and removes the one it replaces. */
private suspend fun saveBackgroundImage(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    runCatching {
        val dir = File(context.filesDir, "board_background")
        val file = context.contentResolver.openInputStream(uri)!!.use { ImageStore.copyPhoto(it, dir) }
        dir.listFiles()?.filter { it != file }?.forEach { it.delete() }
        Uri.fromFile(file).toString()
    }.getOrNull()
}
