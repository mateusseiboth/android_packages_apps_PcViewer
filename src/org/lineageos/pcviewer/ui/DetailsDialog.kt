package org.lineageos.pcviewer.ui

import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.text.DateFormat
import java.util.Date
import org.lineageos.pcviewer.R
import org.lineageos.pcviewer.ViewerContent
import org.lineageos.pcviewer.ViewerItem
import org.lineageos.pcviewer.core.FileKind
import org.lineageos.pcviewer.core.FileKinds
import org.lineageos.pcviewer.core.MediaTime

/** Name, type, size, date and, for images and PDFs, the dimensions or page count. */
@Composable
fun DetailsDialog(content: ViewerContent, onDismiss: () -> Unit) {
    val item = content.item ?: return
    ViewerAlert(
        Icons.Outlined.Info,
        Accent.PRIMARY,
        stringResource(R.string.details_title),
        onDismiss,
        confirm = { Button(onClick = onDismiss) { Text(stringResource(R.string.ok)) } },
    ) {
        Column(
            Modifier.fillMaxWidth().clip(TILE_SHAPE).background(MaterialTheme.colorScheme.surfaceContainerLow).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            detailRows(content, item).forEach { (label, value) -> DetailRow(stringResource(label), value) }
        }
    }
}

@Composable
private fun detailRows(content: ViewerContent, item: ViewerItem): List<Pair<Int, String>> {
    val context = LocalContext.current
    val size = item.size.takeIf { it >= 0 }?.let { Formatter.formatFileSize(context, it) }
    val modified = item.modified?.let { DateFormat.getDateTimeInstance().format(Date(it)) }
    val extra = when (content) {
        is ViewerContent.Image -> R.string.details_dimensions to
            stringResource(R.string.dimensions_value, content.original.width, content.original.height)
        is ViewerContent.Pdf -> R.string.details_pages to content.document.pageCount.toString()
        is ViewerContent.Media -> R.string.details_duration to MediaTime.format(content.playback.duration)
        else -> null
    }
    return listOfNotNull(
        R.string.details_name to item.name,
        R.string.details_type to typeLabel(item),
        size?.let { R.string.details_size to it },
        modified?.let { R.string.details_modified to it },
        extra,
    )
}

@Composable
private fun typeLabel(item: ViewerItem): String {
    val type = FileKinds.typeName(item.mime, item.name)
    val labels = mapOf(
        FileKind.IMAGE to R.string.type_image,
        FileKind.SVG to R.string.type_image,
        FileKind.PDF to R.string.type_pdf,
        FileKind.TEXT to R.string.type_text,
        FileKind.AUDIO to R.string.type_audio,
        FileKind.VIDEO to R.string.type_video,
        FileKind.UNSUPPORTED to R.string.type_other,
    )
    return stringResource(labels.getValue(item.kind), type)
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge.tabular())
    }
}
