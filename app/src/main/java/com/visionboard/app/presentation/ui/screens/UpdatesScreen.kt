package com.visionboard.app.presentation.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.visionboard.app.presentation.ui.theme.*
import com.visionboard.app.presentation.viewmodel.Feed
import com.visionboard.app.presentation.viewmodel.UpdatesViewModel

/** A place to open. With an [app] package, the installed app is preferred over the website. */
private class Site(val name: String, val url: String, val app: String? = null)

private val eventSites = listOf(
    Site("TicketYetu", "https://ticketyetu.com"),
    Site("Madfun", "https://madfun.com")
)

// Linked, not listed: their posts and messages aren't free for another app to read.
// Each package here also needs a <queries> entry in the manifest.
private val socialSites = listOf(
    Site("WhatsApp", "https://www.whatsapp.com", "com.whatsapp"),
    Site("WhatsApp Business", "https://business.whatsapp.com", "com.whatsapp.w4b"),
    Site("Facebook", "https://www.facebook.com", "com.facebook.katana"),
    Site("Instagram", "https://www.instagram.com", "com.instagram.android"),
    Site("X (Twitter)", "https://x.com", "com.twitter.android"),
    Site("Snapchat", "https://www.snapchat.com", "com.snapchat.android"),
    Site("Substack", "https://substack.com", "com.substack.app")
)

private fun openSite(context: Context, site: Site) {
    val installed = site.app?.let { context.packageManager.getLaunchIntentForPackage(it) }
    if (installed != null) context.startActivity(installed) else openPage(context, site.url)
}

/** Opens a page in a browser tab on top of the app. */
private fun openPage(context: Context, url: String) {
    val colors = CustomTabColorSchemeParams.Builder().setToolbarColor(GreenDeep.toArgb()).build()
    try {
        CustomTabsIntent.Builder().setDefaultColorSchemeParams(colors).setShowTitle(true).build()
            .launchUrl(context, Uri.parse(url))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No browser is installed to open this page", Toast.LENGTH_LONG).show()
    }
}

@Composable
fun UpdatesScreen(viewModel: UpdatesViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize().background(White).padding(bottom = 60.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Ink)
            }
            Text("Updates", style = MaterialTheme.typography.headlineSmall, color = Ink, modifier = Modifier.weight(1f))
            if (tab == 0) {
                IconButton(onClick = viewModel::refresh) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = GreenDark)
                }
            }
        }
        TabRow(selectedTabIndex = tab, containerColor = White, contentColor = GreenDark) {
            listOf("Tech", "Nearby", "Social").forEachIndexed { index, label ->
                Tab(selected = tab == index, onClick = { tab = index }, text = { Text(label) })
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (tab == 0) {
                feed("Hacker News", viewModel.stories) { openPage(context, it) }
                feed("New on GitHub this week", viewModel.projects) { openPage(context, it) }
            } else if (tab == 1) {
                sites("Find events near you on these sites.", eventSites) { openSite(context, it) }
            } else {
                sites("Open your apps.", socialSites) { openSite(context, it) }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.sites(
    intro: String,
    sites: List<Site>,
    onOpen: (Site) -> Unit
) {
    item { Text(intro, style = MaterialTheme.typography.bodyMedium, color = InkMuted) }
    items(sites) { site -> UpdateRow(site.name, site.url.removePrefix("https://")) { onOpen(site) } }
}

private fun androidx.compose.foundation.lazy.LazyListScope.feed(title: String, feed: Feed, onOpen: (String) -> Unit) {
    item {
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = GreenDeep)
            if (feed.loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 6.dp), color = BrandGreen)
            if (feed.failed) {
                Text(
                    if (feed.items.isEmpty()) "Couldn't load. Check your connection and tap refresh."
                    else "Couldn't refresh. Showing the last saved results.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorRed
                )
            }
        }
    }
    items(feed.items) { UpdateRow(it.title, it.detail) { onOpen(it.url) } }
}

@Composable
private fun UpdateRow(title: String, detail: String, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GreenWash)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = Ink)
        Text(
            detail,
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
