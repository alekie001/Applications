package com.visionboard.app.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.visionboard.app.data.local.BoardBackground
import com.visionboard.app.data.local.BoardBackgroundStore
import com.visionboard.app.presentation.ui.components.ChoiceChips
import com.visionboard.app.presentation.ui.components.ConfirmDelete
import com.visionboard.app.presentation.ui.components.VisionEditor
import com.visionboard.app.presentation.ui.theme.readableOn
import com.visionboard.app.presentation.ui.theme.GreenDark
import com.visionboard.app.presentation.ui.theme.White
import com.visionboard.app.presentation.ui.vision.*
import com.visionboard.app.presentation.viewmodel.VisionViewModel

@Composable
fun VisionScreen(viewModel: VisionViewModel) {
    val visions by viewModel.allVisions.observeAsState(emptyList())
    var adding by rememberSaveable { mutableStateOf(false) }
    var choosingBackground by rememberSaveable { mutableStateOf(false) }
    var openId by rememberSaveable { mutableStateOf<Int?>(null) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }

    var chosenFilter by rememberSaveable { mutableStateOf(FILTER_ALL) }
    val filters = visionFilters(visions)
    // The last item in a category may have just been deleted or moved.
    val filter = chosenFilter.takeIf { it in filters } ?: FILTER_ALL
    val shown = filterVisions(visions, filter)

    val context = LocalContext.current
    val store = remember { BoardBackgroundStore(context) }
    var background by remember { mutableStateOf(store.load()) }

    // Keep the header readable on light colours; images are dimmed so light text works there.
    val topColor = (background as? BoardBackground.Colors)?.let { Color(it.top) }
    val headerColor = topColor?.let(::readableOn) ?: White

    Box(modifier = Modifier.fillMaxSize()) {
        BoardBackdrop(background, Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Vision Board", style = MaterialTheme.typography.headlineSmall, color = headerColor)
                    Text(
                        text = boardSummary(visions.size, visions.count { it.achieved }),
                        style = MaterialTheme.typography.labelMedium,
                        color = headerColor
                    )
                }
                IconButton(onClick = { choosingBackground = true }) {
                    Icon(Icons.Default.Palette, contentDescription = "Change background", tint = headerColor)
                }
            }

            if (filters.isNotEmpty()) {
                ChoiceChips(filters.map { it to it }, filter, { chosenFilter = it }, Modifier.padding(horizontal = 20.dp))
            }

            VisionCollage(
                items = shown,
                emptyColor = emptyStepColor(background),
                onItemClick = { openId = it.id }, onAddClick = { adding = true })
        }

        FloatingActionButton(
            onClick = { adding = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = White,
            contentColor = GreenDark
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add a vision")
        }
    }

    visions.firstOrNull { it.id == openId }?.let { item ->
        fun close() {
            openId = null
            editing = false
            deleting = false
        }
        when {
            editing -> VisionEditor(item, onDismiss = { editing = false }) { title, description, image, category ->
                viewModel.updateVision(item, title, description, image, category)
                editing = false
            }
            deleting -> ConfirmDelete(
                what = "“${item.title.orEmpty()}”",
                onDelete = {
                    viewModel.deleteVision(item)
                    close()
                },
                onDismiss = { deleting = false }
            )
            else -> VisionDetail(
                item = item,
                onEdit = { editing = true },
                onAchieved = {
                    viewModel.setAchieved(item, it)
                    close()
                },
                onDelete = { deleting = true },
                onDismiss = ::close
            )
        }
    }

    if (choosingBackground) {
        BackgroundPicker(
            current = background,
            onChange = {
                background = it
                store.save(it)
            },
            onDismiss = { choosingBackground = false }
        )
    }

    if (adding) {
        VisionEditor(vision = null, onDismiss = { adding = false }) { title, description, image, category ->
            viewModel.addVision(title, description, image, category)
            adding = false
        }
    }
}

private fun boardSummary(count: Int, achieved: Int): String {
    val dreams = if (count == 1) "1 dream" else "$count dreams"
    return when {
        count == 0 -> "Tap + to add your first dream"
        achieved > 0 -> "$dreams · $achieved achieved"
        else -> "$dreams · Tap one to open it"
    }
}
