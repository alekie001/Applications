package com.visionboard.app.presentation.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.ActivityNotFoundException
import android.content.Context
import com.visionboard.app.R
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import coil.compose.AsyncImage
import com.visionboard.app.data.local.ImageStore
import com.visionboard.app.models.Event
import com.visionboard.app.models.StickyNote
import com.visionboard.app.models.VisionItem
import com.visionboard.app.notifications.remindersAreExact
import com.visionboard.app.presentation.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/* Each editor adds a new item, or changes the one it is given. What was typed survives rotation. */

val VisionCategories = listOf("Career", "Family", "Finance", "Health", "Home", "Learning", "Spiritual", "Travel")

private val ReminderChoices = listOf(
    -1 to "None", 0 to "On time", 15 to "15 min", 60 to "1 hour", 24 * 60 to "1 day", 7 * 24 * 60 to "1 week"
)

private val NoteColors = listOf(
    Triple("#DDF2D6", GreenPale, "Pale green"),
    Triple("#8FD17C", GreenSoft, "Light green"),
    Triple("#43B02A", BrandGreen, "Bright green"),
    Triple("#FFFFFF", White, "White")
)

/** Asks before anything is deleted for good. */
@Composable
fun ConfirmDelete(what: String, onDelete: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Popup,
        title = { Text("Delete $what?", color = Ink) },
        text = { Text("This can't be undone.") },
        confirmButton = {
            TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Keep") } }
    )
}

@Composable
private fun Editor(
    title: String,
    saving: Boolean = false,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Popup,
        title = { Text(title, color = Ink) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        },
        confirmButton = { TextButton(enabled = !saving, onClick = onSave) { Text("Save", color = Accent) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = InkMuted) } }
    )
}

@Composable
private fun TextInput(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    error: String? = null,
    minLines: Int = 1,
    maxLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = maxLines == 1,
        minLines = minLines,
        maxLines = maxLines,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        modifier = Modifier.fillMaxWidth()
    )
}

/** One choice out of a few, in a row that scrolls sideways. */
@Composable
fun <T> ChoiceChips(
    choices: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.forEach { (value, label) ->
            FilterChip(
                selected = value == selected,
                onClick = { onSelect(value) },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Page,
                    labelColor = Ink,
                    selectedContainerColor = Accent,
                    selectedLabelColor = OnAccent
                )
            )
        }
    }
}

@Composable
private fun FieldLabel(text: String) =
    Text(text, style = MaterialTheme.typography.labelMedium, color = InkMuted)

private suspend fun saveImage(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    runCatching {
        context.contentResolver.openInputStream(uri)!!.use { input ->
            Uri.fromFile(ImageStore.copyPhoto(input, File(context.filesDir, "vision_images"))).toString()
        }
    }.getOrNull()
}

@Composable
fun VisionEditor(
    vision: VisionItem?,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, imagePath: String, category: String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf(vision?.title.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(vision?.description.orEmpty()) }
    var category by rememberSaveable { mutableStateOf(vision?.category.orEmpty()) }
    // This phone's copy, or the address of a newly picked photo that is copied on saving.
    var photo by rememberSaveable { mutableStateOf(vision?.imagePath.orEmpty()) }
    var titleError by rememberSaveable { mutableStateOf(false) }
    var photoError by rememberSaveable { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val pickPhoto = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            photo = uri.toString()
            photoError = false
        }
    }

    fun save() {
        titleError = title.isBlank()
        if (titleError || saving) return
        saving = true
        scope.launch {
            val picked = photo.startsWith("content:")
            val path = if (picked) saveImage(context, Uri.parse(photo)) else photo
            photoError = path == null
            saving = false
            if (path != null) onSave(title.trim(), description.trim(), path, category)
        }
    }

    Editor(if (vision == null) "Add a vision" else "Edit vision", saving, ::save, onDismiss) {
        TextInput(title, { title = it; titleError = false }, "Title", if (titleError) "Give it a title" else null)
        TextInput(description, { description = it }, "Description", minLines = 2, maxLines = 4)
        FieldLabel("Category")
        ChoiceChips(listOf("" to "None") + VisionCategories.map { it to it }, category, { category = it })
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(GreenWash)
                .border(0.5.dp, BrandGreen.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClickLabel = "Choose a photo") {
                    pickPhoto.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                },
            contentAlignment = Alignment.Center
        ) {
            if (photo.isNotEmpty()) {
                AsyncImage(photo, "Chosen photo", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = Accent)
                    Text("Tap to add a photo", style = MaterialTheme.typography.labelMedium, color = InkMuted)
                }
            }
        }
        if (photo.isNotEmpty()) {
            TextButton(onClick = { photo = ""; photoError = false }) { Text("Remove photo", color = Accent) }
        }
        if (photoError) {
            Text(
                "Couldn't read that photo. Pick another one.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

/** The next full hour, on the day that starts at [dayStart] or today if that has passed. */
fun suggestedEventTime(dayStart: Long, now: Long): Long {
    val nextHour = Calendar.getInstance().apply {
        timeInMillis = now
        add(Calendar.HOUR_OF_DAY, 1)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    if (dayStart <= now) return nextHour.timeInMillis
    return Calendar.getInstance().apply {
        timeInMillis = dayStart
        set(Calendar.HOUR_OF_DAY, nextHour.get(Calendar.HOUR_OF_DAY))
    }.timeInMillis
}

private fun pickDateAndTime(context: Context, dark: Boolean, start: Long, onPicked: (Long) -> Unit) {
    val calendar = Calendar.getInstance().apply { timeInMillis = start }
    val theme = if (dark) R.style.Theme_VisionBoard_Picker_Dark else R.style.Theme_VisionBoard_Picker
    DatePickerDialog(
        context,
        theme,
        { _, year, month, day ->
            calendar.set(year, month, day)
            TimePickerDialog(
                context,
                theme,
                { _, hour, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)
                    onPicked(calendar.timeInMillis)
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                android.text.format.DateFormat.is24HourFormat(context)
            ).show()
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}

/** [suggestedTime] is where a new event starts. */
@Composable
fun EventEditor(
    event: Event?,
    suggestedTime: Long,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, eventTime: Long, reminderMinutes: Int) -> Unit
) {
    val context = LocalContext.current
    val dark = LocalAppColors.current.isDark
    var title by rememberSaveable { mutableStateOf(event?.title.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(event?.description.orEmpty()) }
    var time by rememberSaveable { mutableLongStateOf(event?.eventTime ?: suggestedTime) }
    var reminder by rememberSaveable { mutableIntStateOf(event?.reminderMinutes ?: 15) }
    var titleError by rememberSaveable { mutableStateOf(false) }
    // Checked again on coming back from the system's settings.
    var exact by remember { mutableStateOf(remindersAreExact(context)) }
    LifecycleResumeEffect(Unit) {
        exact = remindersAreExact(context)
        onPauseOrDispose {}
    }
    val format = remember { SimpleDateFormat("EEE d MMM yyyy, h:mm a", Locale.getDefault()) }

    Editor(
        title = if (event == null) "Add an event" else "Edit event",
        onSave = {
            titleError = title.isBlank()
            if (!titleError) onSave(title.trim(), description.trim(), time, reminder)
        },
        onDismiss = onDismiss
    ) {
        TextInput(title, { title = it; titleError = false }, "Title", if (titleError) "Give it a title" else null)
        TextInput(description, { description = it }, "Description", minLines = 2, maxLines = 3)
        OutlinedButton(
            onClick = { pickDateAndTime(context, dark, time) { time = it } },
            modifier = Modifier.fillMaxWidth()
        ) { Text(format.format(time), color = Accent) }
        FieldLabel("Remind me before")
        ChoiceChips(ReminderChoices, reminder, { reminder = it })
        if (time <= System.currentTimeMillis()) {
            Text(
                "This time has passed, so there will be no reminder.",
                style = MaterialTheme.typography.labelMedium,
                color = InkMuted
            )
        } else if (reminder >= 0 && !exact) {
            Text(
                "Android may deliver reminders up to an hour late unless you allow exact ones.",
                style = MaterialTheme.typography.labelMedium,
                color = InkMuted
            )
            TextButton(onClick = { allowExactReminders(context) }) { Text("Allow", color = Accent) }
        }
    }
}

private fun allowExactReminders(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val app = Uri.fromParts("package", context.packageName, null)
    try {
        context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, app))
    } catch (e: ActivityNotFoundException) {
        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app))
    }
}

@Composable
fun NoteEditor(
    note: StickyNote?,
    onDismiss: () -> Unit,
    onSave: (content: String, color: String) -> Unit,
    onArchive: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    var content by rememberSaveable { mutableStateOf(note?.content.orEmpty()) }
    var color by rememberSaveable { mutableStateOf(note?.color ?: NoteColors.first().first) }
    var empty by rememberSaveable { mutableStateOf(false) }

    Editor(
        title = if (note == null) "Add a note" else "Edit note",
        onSave = {
            empty = content.isBlank()
            if (!empty) onSave(content.trim(), color)
        },
        onDismiss = onDismiss
    ) {
        TextInput(
            content, { content = it; empty = false }, "Note (first line is the title)",
            if (empty) "Write something first" else null, minLines = 3, maxLines = 8
        )
        FieldLabel("Colour")
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            NoteColors.forEach { (hex, shade, name) ->
                val selected = color.equals(hex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .selectable(selected, role = Role.RadioButton) { color = hex }
                        .semantics { contentDescription = name }
                        .padding(6.dp)
                        .background(shade, CircleShape)
                        .border(if (selected) 3.dp else 1.dp, if (selected) Accent else GreenLine, CircleShape)
                )
            }
        }
        if (note != null) {
            Row {
                TextButton(onClick = onArchive) {
                    Text(if (note.archived) "Unarchive" else "Archive", color = Accent)
                }
                TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}
