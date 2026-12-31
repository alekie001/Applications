package com.visionboard.app.presentation.share

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.visionboard.app.data.local.ImageStore
import com.visionboard.app.utils.PreferenceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Receives a picture shared from Canva or another app. It copies it while the permission to read
 * it lasts, then brings the app forward, where it waits for a title.
 */
class ShareActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) return // The first copy is still running.

        val uri = sharedUri()
        lifecycleScope.launch {
            val saved = withContext(Dispatchers.IO) { uri?.let(::copy) }
            if (saved == null) {
                Toast.makeText(this@ShareActivity, "VisionBoard+ can't add that file", Toast.LENGTH_LONG).show()
            } else {
                val preferences = PreferenceManager(this@ShareActivity)
                preferences.pendingDesign?.let { File(it).delete() }
                preferences.pendingDesign = saved.path
                startActivity(packageManager.getLaunchIntentForPackage(packageName))
            }
            finish()
        }
    }

    @Suppress("DEPRECATION") // The typed version needs API 33.
    private fun sharedUri(): Uri? {
        if (intent.action != Intent.ACTION_SEND) return null
        val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            intent.getParcelableExtra(Intent.EXTRA_STREAM)
        } ?: return null
        val type = contentResolver.getType(uri) ?: intent.type
        return uri.takeIf { isAcceptableShare(it.scheme, it.authority, type, packageName) }
    }

    private fun copy(uri: Uri): File? = runCatching {
        val file = contentResolver.openInputStream(uri)!!.use { input ->
            ImageStore.copyPhoto(input, File(filesDir, "vision_images"))
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        if (bounds.outWidth > 0) file else null.also { file.delete() }
    }.getOrNull()
}
