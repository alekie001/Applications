package com.visionboard.app.presentation.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.visionboard.app.models.StickyNote
import com.visionboard.app.data.local.ImageStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import com.visionboard.app.presentation.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private suspend fun saveImage(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    runCatching {
        context.contentResolver.openInputStream(uri)!!.use { input ->
            Uri.fromFile(ImageStore.copyPhoto(input, File(context.filesDir, "vision_images"))).toString()
        }
    }.getOrNull()
}

@Composable
fun AddVisionItemDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, imagePath: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var titleError by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var imageError by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            imageError = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        title = { Text("Add Vision Item", color = Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (titleError) titleError = false
                    },
                    label = { Text("Title") },
                    singleLine = true,
                    isError = titleError,
                    supportingText = {
                        if (titleError) Text("Title cannot be empty")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GreenWash)
                        .border(0.5.dp, BrandGreen.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .clickable { imagePickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedImageUri != null) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "Selected image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint = BrandGreen.copy(alpha = 0.7f)
                            )
                            Text(
                                "Tap to add an image",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                        }
                    }
                }
                if (imageError) {
                    Text(
                        "Couldn't read that image. Pick another one.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !saving, onClick = {
                if (title.isBlank()) {
                    titleError = true
                } else {
                    saving = true
                    scope.launch {
                        val imagePath = selectedImageUri?.let { saveImage(context, it) }
                        if (selectedImageUri != null && imagePath == null) {
                            imageError = true
                            saving = false
                        } else {
                            onSave(title.trim(), description.trim(), imagePath ?: "")
                        }
                    }
                }
            }) {
                Text("Save", color = GreenDark)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = InkMuted)
            }
        }
    )
}

@Composable
fun AddEventDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, eventTimeMillis: Long, reminderMinutes: Int) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf(false) }

    val calendar = remember { Calendar.getInstance() }
    var selectedMillis by remember { mutableStateOf(calendar.timeInMillis) }
    val dateTimeFormat = remember { SimpleDateFormat("EEE, MMM d, yyyy 'at' h:mm a", Locale.getDefault()) }

    fun openPickers() {
        val cal = Calendar.getInstance().apply { timeInMillis = selectedMillis }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                cal.set(Calendar.YEAR, year)
                cal.set(Calendar.MONTH, month)
                cal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                TimePickerDialog(
                    context,
                    { _, hourOfDay, minute ->
                        cal.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        cal.set(Calendar.MINUTE, minute)
                        cal.set(Calendar.SECOND, 0)
                        selectedMillis = cal.timeInMillis
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    false
                ).show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        title = { Text("Add Event", color = Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (titleError) titleError = false
                    },
                    label = { Text("Event Title") },
                    singleLine = true,
                    isError = titleError,
                    supportingText = {
                        if (titleError) Text("Title cannot be empty")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = { openPickers() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(dateTimeFormat.format(selectedMillis))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank()) {
                    titleError = true
                } else {
                    onSave(title.trim(), description.trim(), selectedMillis, 15)
                }
            }) {
                Text("Save", color = GreenDark)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = InkMuted)
            }
        }
    )
}

@Composable
fun AddStickyNoteDialog(
    onDismiss: () -> Unit,
    onSave: (content: String, color: String) -> Unit,
    note: StickyNote? = null,
    onArchive: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    var content by remember { mutableStateOf(note?.content.orEmpty()) }
    var contentError by remember { mutableStateOf(false) }

    val colorOptions = listOf(
        "#DDF2D6" to GreenTint,
        "#8FD17C" to GreenSoft,
        "#43B02A" to BrandGreen,
        "#FFFFFF" to White
    )
    var selectedColorHex by remember { mutableStateOf(note?.color ?: colorOptions.first().first) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        title = { Text(if (note == null) "Add Sticky Note" else "Edit Note", color = Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = content,
                    onValueChange = {
                        content = it
                        if (contentError) contentError = false
                    },
                    label = { Text("Note (first line is the title)") },
                    isError = contentError,
                    supportingText = {
                        if (contentError) Text("Note cannot be empty")
                    },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "Color",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    colorOptions.forEach { (hex, color) ->
                        val isSelected = selectedColorHex == hex
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = if (isSelected) BrandGreen else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorHex = hex }
                        )
                    }
                }
                if (note != null) {
                    Row {
                        TextButton(onClick = onArchive) {
                            Text(if (note.archived) "Unarchive" else "Archive", color = GreenDark)
                        }
                        TextButton(onClick = onDelete) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (content.isBlank()) {
                    contentError = true
                } else {
                    onSave(content.trim(), selectedColorHex)
                }
            }) {
                Text("Save", color = GreenDark)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = InkMuted)
            }
        }
    )
}
