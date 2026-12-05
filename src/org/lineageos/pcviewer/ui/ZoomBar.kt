package org.lineageos.pcviewer.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.RotateLeft
import androidx.compose.material.icons.automirrored.outlined.RotateRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.FitScreen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.lineageos.pcviewer.R
import org.lineageos.pcviewer.ViewerContent
import org.lineageos.pcviewer.ViewerViewModel

/** Whether the shown content has a zoom to control. */
fun hasZoom(content: ViewerContent) = content is ViewerContent.Image || content is ViewerContent.Pdf

/** The floating zoom bar: the page of a PDF or the rotation of an image, then zoom out, percent, zoom in, fit. */
@Composable
fun ZoomBar(vm: ViewerViewModel, modifier: Modifier = Modifier) {
    val content = vm.content
    val percent = vm.image?.percent ?: (vm.pdfZoom * 100).toInt()
    ChromePill(modifier) {
        if (content is ViewerContent.Image) {
            BarButton(Icons.AutoMirrored.Outlined.RotateLeft, R.string.rotate_left, vm::rotateLeft)
            BarButton(Icons.AutoMirrored.Outlined.RotateRight, R.string.rotate_right, vm::rotateRight)
            PillDivider()
        }
        if (content is ViewerContent.Pdf) {
            Text(
                stringResource(R.string.page_indicator, vm.pdfPage + 1, content.document.pageCount),
                modifier = Modifier.padding(horizontal = 14.dp),
                style = MaterialTheme.typography.labelLarge.tabular(),
            )
            PillDivider()
        }
        BarButton(Icons.Filled.Remove, R.string.zoom_out, vm::zoomOut)
        TextButton(onClick = vm::fit, modifier = Modifier.widthIn(min = 64.dp)) {
            Text(stringResource(R.string.zoom_percent, percent), style = MaterialTheme.typography.labelLarge.tabular(), textAlign = TextAlign.Center)
        }
        BarButton(Icons.Filled.Add, R.string.zoom_in, vm::zoomIn)
        BarButton(Icons.Outlined.FitScreen, R.string.zoom_fit, vm::fit)
    }
}

@Composable
private fun BarButton(icon: ImageVector, label: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick) { Icon(icon, contentDescription = stringResource(label)) }
}
