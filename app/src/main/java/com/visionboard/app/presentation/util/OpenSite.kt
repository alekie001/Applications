package com.visionboard.app.presentation.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.ui.graphics.toArgb
import com.visionboard.app.presentation.ui.theme.GreenDeep

/** Opens the installed app [appPackage], or else [url] in a browser tab. */
fun openSite(context: Context, url: String, appPackage: String? = null) {
    val installed = appPackage?.let { context.packageManager.getLaunchIntentForPackage(it) }
    if (installed != null) context.startActivity(installed) else openPage(context, url)
}

/** Opens a page in a browser tab on top of the app. */
fun openPage(context: Context, url: String) {
    val colors = CustomTabColorSchemeParams.Builder().setToolbarColor(GreenDeep.toArgb()).build()
    try {
        CustomTabsIntent.Builder().setDefaultColorSchemeParams(colors).setShowTitle(true).build()
            .launchUrl(context, Uri.parse(url))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No browser is installed to open this page", Toast.LENGTH_LONG).show()
    }
}
