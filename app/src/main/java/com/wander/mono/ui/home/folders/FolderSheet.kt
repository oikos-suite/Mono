package com.wander.mono.ui.home.folders

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wander.mono.R
import com.wander.mono.data.HomeFolder
import com.wander.mono.data.cleanFolderName
import com.wander.mono.data.settings.IconMode
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.sheet.ArrivingIcon
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.components.sheet.SheetColumn
import com.wander.mono.ui.components.sheet.SheetDismiss
import com.wander.mono.ui.components.sheet.SheetHeader
import com.wander.mono.ui.components.sheet.SheetNamePage
import com.wander.mono.ui.components.sheet.SheetPager
import com.wander.mono.ui.components.sheet.SheetRow
import com.wander.mono.ui.components.sheet.rememberSheetPages

private enum class FolderPage { Options, Rename }

/** The options of the folder being held, if any: its tile flying in from its row, its name, and undoing it. */
@Composable
internal fun FolderSheet(folders: FolderViewModel, icons: AppIcons) {
    val options by folders.options.collectAsStateWithLifecycle()
    options?.let { folder ->
        MonoSheet(onDismissRequest = { folders.showOptions(null) }) { dismiss ->
            val pages = rememberSheetPages(FolderPage.Options)
            SheetPager(pages) { page ->
                when (page) {
                    FolderPage.Options -> FolderOptions(
                        folder, folders, icons, onRename = { pages.open(FolderPage.Rename) }, dismiss,
                    )
                    FolderPage.Rename -> FolderNamePage(
                        folder,
                        onSave = { name ->
                            folders.rename(folder.id, name)
                            pages.back()
                        },
                        onBack = pages::back,
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderOptions(
    folder: HomeFolder,
    folders: FolderViewModel,
    icons: AppIcons,
    onRename: () -> Unit,
    dismiss: SheetDismiss,
) {
    SheetColumn {
        SheetHeader(
            title = folder.name,
            leading = if (icons.mode == IconMode.TextOnly) {
                null
            } else {
                { ArrivingIcon(folder.id) { FolderTile(folder.apps, icons, open = false, size = 56.dp) } }
            },
            supporting = {
                Text(
                    pluralStringResource(R.plurals.folder_app_count, folder.apps.size, folder.apps.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
        )
        SheetRow(R.drawable.sym_edit, stringResource(R.string.folder_rename), onClick = onRename)
        SheetRow(R.drawable.sym_folder_off, stringResource(R.string.folder_ungroup)) {
            dismiss { folders.dissolve(folder.id) }
        }
    }
}

/** Names [folder], or a new one with none; a name with nothing but spaces cannot be saved. */
@Composable
internal fun FolderNamePage(folder: HomeFolder?, onSave: (String) -> Unit, onBack: () -> Unit) {
    SheetNamePage(
        title = stringResource(if (folder == null) R.string.folder_new_title else R.string.folder_rename_title),
        label = stringResource(R.string.folder_name_field),
        name = folder?.name.orEmpty(),
        save = stringResource(if (folder == null) R.string.folder_create else R.string.rename_save),
        onSave = onSave,
        onBack = onBack,
        accepts = { cleanFolderName(it).isNotEmpty() },
    )
}
