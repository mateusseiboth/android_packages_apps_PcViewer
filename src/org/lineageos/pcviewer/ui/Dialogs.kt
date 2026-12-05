package org.lineageos.pcviewer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import org.lineageos.pcviewer.FolderAccess
import org.lineageos.pcviewer.R
import org.lineageos.pcviewer.ViewerDialog
import org.lineageos.pcviewer.ViewerViewModel
import org.lineageos.pcviewer.core.FileNames
import org.lineageos.pcviewer.core.NameProblem

/** Shows the dialog the view model asks for; each kind has its own composable. */
@Composable
fun ViewerDialogs(vm: ViewerViewModel) {
    when (val dialog = vm.dialog) {
        ViewerDialog.Details -> DetailsDialog(vm.content, vm::dismissDialog)
        is ViewerDialog.Rename -> RenameDialog(dialog.name, vm::rename, vm::dismissDialog)
        is ViewerDialog.Delete -> DeleteDialog(dialog.name, vm::confirmDelete, vm::dismissDialog)
        is ViewerDialog.DiscardEdits -> DiscardDialog(dialog.name, vm::answerDiscard)
        null -> Unit
    }
}

/** The frame of every dialog: a big rounded card with an icon tile, the title, the content and the buttons. */
@Composable
fun ViewerAlert(
    icon: ImageVector,
    accent: Accent,
    title: String,
    onDismiss: () -> Unit,
    confirm: @Composable () -> Unit,
    dismiss: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = CARD_SHAPE,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = { IconTile(icon, accent, size = 48.dp) },
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        text = content,
        confirmButton = confirm,
        dismissButton = dismiss,
    )
}

@Composable
private fun RenameDialog(name: String, onRename: (String) -> Unit, onDismiss: () -> Unit) {
    var field by remember { mutableStateOf(TextFieldValue(name, TextRange(0, FileNames.baseLength(name)))) }
    val problem = FileNames.problemWith(field.text)
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val confirm = { field.text.trim().takeIf { problem == null && it != name }?.let(onRename) ?: onDismiss() }
    ViewerAlert(
        Icons.Outlined.DriveFileRenameOutline,
        Accent.PRIMARY,
        stringResource(R.string.rename_title),
        onDismiss,
        confirm = { Button(onClick = { confirm() }, enabled = problem == null) { Text(stringResource(R.string.rename)) } },
        dismiss = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    ) {
        OutlinedTextField(
            value = field,
            onValueChange = { field = it },
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
            singleLine = true,
            shape = ROW_SHAPE,
            isError = problem != null,
            supportingText = { problem?.let { Text(problemText(it)) } },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { confirm() }),
        )
    }
}

@Composable
private fun problemText(problem: NameProblem): String = when (problem) {
    NameProblem.Empty -> stringResource(R.string.name_empty)
    NameProblem.StartsWithDot -> stringResource(R.string.name_dot)
    is NameProblem.InvalidCharacter -> stringResource(R.string.name_char, problem.character.toString())
}

@Composable
private fun DeleteDialog(name: String, onDelete: () -> Unit, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    ViewerAlert(
        Icons.Outlined.Delete,
        Accent.ERROR,
        stringResource(R.string.delete_title),
        onDismiss,
        confirm = {
            Button(onClick = onDelete, colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError)) {
                Text(stringResource(R.string.delete))
            }
        },
        dismiss = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    ) { Text(stringResource(R.string.delete_message, name)) }
}

@Composable
private fun DiscardDialog(name: String, onAnswer: (Boolean) -> Unit) {
    ViewerAlert(
        Icons.Outlined.Tune,
        Accent.TERTIARY,
        stringResource(R.string.discard_title),
        onDismiss = { onAnswer(false) },
        confirm = { TextButton(onClick = { onAnswer(true) }) { Text(stringResource(R.string.discard)) } },
        dismiss = { Button(onClick = { onAnswer(false) }) { Text(stringResource(R.string.keep_editing)) } },
    ) { Text(stringResource(R.string.discard_message, name)) }
}

/** Asks for a protected PDF's password, in place of the pages. */
@Composable
fun PdfPasswordState(name: String, wrongPassword: Boolean, onOpen: (String) -> Unit) {
    var password by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val wrongHint: @Composable () -> Unit = { Text(stringResource(R.string.pdf_password_wrong)) }
    StateCard {
        Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            IconTile(Icons.Outlined.Lock, Accent.TERTIARY, size = 64.dp, shape = RoundedCornerShape(20.dp))
            Text(stringResource(R.string.pdf_password_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text(
                name,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
                label = { Text(stringResource(R.string.pdf_password_hint)) },
                singleLine = true,
                shape = ROW_SHAPE,
                isError = wrongPassword,
                supportingText = wrongHint.takeIf { wrongPassword },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { onOpen(password) }),
            )
            Button(onClick = { onOpen(password) }, enabled = password.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.open))
            }
        }
    }
}

/** Offers access to the folder of a file opened on its own, so previous and next can step through it. */
@Composable
fun FolderBanner(access: FolderAccess, onAllow: () -> Unit, onDismiss: () -> Unit, modifier: Modifier) {
    val text = R.string.folder_media.takeIf { access == FolderAccess.Media } ?: R.string.folder_tree
    Surface(
        modifier = modifier.padding(horizontal = 16.dp).widthIn(max = 640.dp),
        shape = RoundedCornerShape(20.dp),
        color = chromeColor(),
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 8.dp,
    ) {
        Row(
            Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IconTile(Icons.Outlined.FolderOpen, Accent.SECONDARY, size = 40.dp, shape = RoundedCornerShape(12.dp))
            Text(stringResource(text), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.not_now)) }
            Button(onClick = onAllow) { Text(stringResource(R.string.allow)) }
        }
    }
}
