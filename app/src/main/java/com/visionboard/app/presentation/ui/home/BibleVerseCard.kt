package com.visionboard.app.presentation.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.visionboard.app.R
import com.visionboard.app.domain.verse.VerseState
import com.visionboard.app.domain.verse.VerseVersion
import com.visionboard.app.presentation.ui.components.VisionBoardCard
import com.visionboard.app.presentation.ui.theme.Accent
import com.visionboard.app.presentation.ui.theme.ErrorRed
import com.visionboard.app.presentation.ui.theme.Ink
import com.visionboard.app.presentation.ui.theme.InkMuted
import com.visionboard.app.presentation.util.openPage

/** Copied exactly from https://api.esv.org/. Must be shown wherever ESV text is. */
const val ESV_NOTICE =
    "Scripture quotations marked “ESV” are from the ESV® Bible (The Holy Bible, English Standard Version®), " +
        "© 2001 by Crossway, a publishing ministry of Good News Publishers. Used by permission. All rights " +
        "reserved. The ESV text may not be quoted in any publication made available to the public by a Creative " +
        "Commons license. The ESV may not be translated into any other language.\n\n" +
        "Users may not copy or download more than 500 verses of the ESV Bible or more than one half of any book " +
        "of the ESV Bible."

/** The day's verse. The Bible button switches between the World English Bible and the ESV. */
@Composable
fun BibleVerseCard(verse: VerseState, onSwitch: () -> Unit, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val esvShown = verse.shown == VerseVersion.ESV
    VisionBoardCard(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${verse.reference} (${verse.shown.label})",
                style = MaterialTheme.typography.titleSmall,
                color = Accent,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onSwitch, modifier = Modifier.size(48.dp)) {
                Image(
                    painterResource(R.drawable.ic_bible),
                    contentDescription = if (verse.chosen == VerseVersion.ESV) "Read in World English Bible" else "Read in ESV",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        if (verse.loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(bottom = 8.dp))
        Text(
            text = verse.text,
            style = MaterialTheme.typography.bodyLarge,
            color = Ink,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        verse.problem?.let { problem ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    problem,
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorRed,
                    modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }
                )
                TextButton(onClick = onRetry) { Text("Try again") }
            }
        }
        if (esvShown) EsvCredit(Modifier.padding(top = 8.dp))
    }
}

/** The notice and link that Crossway asks for. */
@Composable
fun EsvCredit(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(modifier) {
        Text(ESV_NOTICE, style = MaterialTheme.typography.labelSmall, color = InkMuted)
        TextButton(
            onClick = { openPage(context, "https://www.esv.org") },
            contentPadding = PaddingValues(0.dp)
        ) { Text("www.esv.org") }
    }
}
