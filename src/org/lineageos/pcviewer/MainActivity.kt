package org.lineageos.pcviewer

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import org.lineageos.pcviewer.core.CropRequest
import org.lineageos.pcviewer.core.Gallery
import org.lineageos.pcviewer.ui.ViewerScreen
import org.lineageos.pcviewer.ui.ViewerTheme

open class MainActivity : ComponentActivity() {
    private val vm: ViewerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        savedInstanceState ?: show(intent)
        setContent {
            LaunchedEffect(Unit) { for (output in vm.cropResults) finishCrop(output) }
            ViewerTheme { ViewerScreen(vm) }
        }
    }

    /** Playback pauses when the window leaves the screen. */
    override fun onStop() {
        super.onStop()
        vm.pausePlayback()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        show(intent)
    }

    /**
     * VIEW, QUICK_VIEW and EDIT all carry the file in the data; the file manager's quick view adds the
     * folder's other files as clip items and the shown one's position as EXTRA_INDEX.
     */
    private fun show(intent: Intent?) {
        intent ?: return
        if (intent.action == CropRequest.ACTION) return startCrop(intent)
        val clip = intent.clipData
        val siblings = clip?.let { (0 until it.itemCount).mapNotNull { i -> it.getItemAt(i).uri } }.orEmpty()
        val index = intent.getIntExtra(Intent.EXTRA_INDEX, -1).takeIf { it >= 0 }
        val data: Uri? = intent.data
        if (data == null && siblings.isEmpty()) return
        vm.show(Gallery.of(data, siblings, index))
    }

    /** The image to crop is the data; the crop goes to EXTRA_OUTPUT, else over the image itself. */
    private fun startCrop(intent: Intent) {
        val source = intent.data ?: return finishCrop(null)
        val output = intent.getParcelableExtra(MediaStore.EXTRA_OUTPUT, Uri::class.java) ?: source
        val extras = intent.extras
        vm.startCrop(source, output, CropRequest.of { name -> extras?.takeIf { it.containsKey(name) }?.getInt(name) })
    }

    private fun finishCrop(output: Uri?) {
        if (output == null) {
            setResult(RESULT_CANCELED)
        } else {
            setResult(RESULT_OK, Intent().setData(output).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
        }
        finish()
    }

    // These activities declare uiMode in configChanges, so a theme switch does not recreate them and the
    // caption the shell draws (it reads the window's light/dark system bars appearance, set once from
    // the theme at creation) would keep the old color. Update it by hand on a live switch.
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val isNight = newConfig.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        val light = WindowInsetsController.APPEARANCE_LIGHT_CAPTION_BARS or
            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
            WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
        window.insetsController?.setSystemBarsAppearance(if (isNight) 0 else light, light)
    }
}
