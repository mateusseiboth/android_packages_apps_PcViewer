package org.lineageos.pcviewer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.lineageos.pcviewer.Picture
import org.lineageos.pcviewer.R
import org.lineageos.pcviewer.ViewerContent
import org.lineageos.pcviewer.ViewerViewModel
import org.lineageos.pcviewer.core.FileKind

/**
 * Two floating pills: the file name (and its place in the folder) on the left, the actions the shown content
 * allows on the right. Editing swaps the actions for Cancel and Save.
 */
@Composable
fun TopBar(vm: ViewerViewModel, actions: ScreenActions, typing: MutableState<Boolean>, hold: MutableState<Boolean>) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TitlePill(vm, Modifier.weight(1f, fill = false).padding(end = 12.dp))
        ChromePill {
            if (vm.isEditing) return@ChromePill EditingActions(vm, hold)
            ViewingActions(vm, actions, typing, hold)
        }
    }
}

@Composable
private fun TitlePill(vm: ViewerViewModel, modifier: Modifier) {
    val place = vm.gallery?.takeIf { it.size > 1 }
    ChromePill(modifier) {
        Text(
            vm.item?.name ?: stringResource(R.string.app_name),
            modifier = Modifier.weight(1f, fill = false).padding(start = 16.dp, end = 16.dp.takeIf { place == null } ?: 8.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        place?.let {
            TonalLabel(stringResource(R.string.page_indicator, it.position, it.size), Accent.PRIMARY, Modifier.padding(end = 10.dp))
        }
    }
}

@Composable
private fun EditingActions(vm: ViewerViewModel, hold: MutableState<Boolean>) {
    TextButton(onClick = vm::cancelEdit) { Text(stringResource(R.string.cancel)) }
    Button(onClick = vm::saveEdit, modifier = Modifier.padding(start = 4.dp)) { Text(stringResource(R.string.save)) }
    Box {
        IconButton(onClick = { hold.value = true }) {
            Icon(Icons.Filled.ArrowDropDown, contentDescription = stringResource(R.string.save_as))
        }
        DropdownMenu(expanded = hold.value, onDismissRequest = { hold.value = false }, shape = ROW_SHAPE) {
            DropdownMenuItem(text = { Text(stringResource(R.string.save_as)) }, onClick = {
                hold.value = false
                vm.saveEditAs()
            })
        }
    }
}

@Composable
private fun ViewingActions(vm: ViewerViewModel, actions: ScreenActions, typing: MutableState<Boolean>, hold: MutableState<Boolean>) {
    val content = vm.content
    val search = vm.pdfSearch
    if (content is ViewerContent.Pdf && search != null) SearchField(vm, typing)
    if (content is ViewerContent.Pdf && search == null) BarIcon(Icons.Outlined.Search, R.string.find_in_pdf, vm::openSearch)
    if ((content as? ViewerContent.Image)?.picture is Picture.Still) BarIcon(Icons.Outlined.Tune, R.string.edit, vm::startEdit)
    if (content.item?.kind == FileKind.TEXT) BarIcon(Icons.Outlined.Edit, R.string.edit_file, actions.edit)
    if (content.item != null) BarIcon(Icons.Outlined.Share, R.string.share, actions.share)
    MoreMenu(vm, actions, hold)
}

/** Find in PDF: the query, "3 / 12", previous, next and close. */
@Composable
private fun SearchField(vm: ViewerViewModel, typing: MutableState<Boolean>) {
    val search = vm.pdfSearch ?: return
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val clear = Color.Transparent
    TextField(
        value = search.query,
        onValueChange = vm::setSearchQuery,
        modifier = Modifier.width(280.dp).focusRequester(focus).onFocusChanged { typing.value = it.isFocused },
        placeholder = { Text(stringResource(R.string.find_in_pdf)) },
        singleLine = true,
        shape = PILL_SHAPE,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = clear,
            unfocusedIndicatorColor = clear,
            disabledIndicatorColor = clear,
            errorIndicatorColor = clear,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { vm.searchNext() }),
        suffix = {
            search.query.takeIf { it.isNotBlank() }?.let {
                Text(
                    stringResource(R.string.match_count, search.cursor.position, search.cursor.count),
                    style = MaterialTheme.typography.labelMedium.tabular(),
                )
            }
        },
    )
    BarIcon(Icons.Filled.KeyboardArrowUp, R.string.find_previous, vm::searchPrevious)
    BarIcon(Icons.Filled.KeyboardArrowDown, R.string.find_next, vm::searchNext)
    BarIcon(Icons.Filled.Close, R.string.find_close) {
        typing.value = false
        vm.closeSearch()
    }
}

@Composable
private fun MoreMenu(vm: ViewerViewModel, actions: ScreenActions, hold: MutableState<Boolean>) {
    val hasFile = vm.item != null
    val printable = vm.content is ViewerContent.Image || vm.content is ViewerContent.Pdf || vm.content is ViewerContent.Text
    val entries = listOf(
        MenuEntry(R.string.open_other, Icons.Outlined.FolderOpen, true, actions.open),
        MenuEntry(R.string.rename, Icons.Outlined.DriveFileRenameOutline, hasFile, vm::requestRename),
        MenuEntry(R.string.print, Icons.Outlined.Print, printable, vm::print),
        MenuEntry(R.string.file_info, Icons.Outlined.Info, hasFile, vm::showDetails),
        MenuEntry(R.string.trash, Icons.Outlined.Delete, hasFile, vm::trash),
    )
    Box {
        BarIcon(Icons.Filled.MoreVert, R.string.more_options) { hold.value = true }
        DropdownMenu(expanded = hold.value, onDismissRequest = { hold.value = false }, shape = ROW_SHAPE) {
            entries.forEach { entry ->
                DropdownMenuItem(
                    text = { Text(stringResource(entry.label)) },
                    leadingIcon = { Icon(entry.icon, contentDescription = null) },
                    enabled = entry.enabled,
                    onClick = {
                        hold.value = false
                        entry.onClick()
                    },
                )
            }
        }
    }
}

private data class MenuEntry(val label: Int, val icon: ImageVector, val enabled: Boolean, val onClick: () -> Unit)

@Composable
private fun BarIcon(icon: ImageVector, label: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick) { Icon(icon, contentDescription = stringResource(label)) }
}
