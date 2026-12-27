package com.wander.mono.ui.sheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wander.mono.ui.components.AppIcons
import com.wander.mono.ui.components.sheet.MonoSheet
import com.wander.mono.ui.components.sheet.SheetPager
import com.wander.mono.ui.components.sheet.rememberSheetPages
import com.wander.mono.ui.home.folders.FolderNamePage
import com.wander.mono.ui.home.folders.FolderViewModel

/**
 * Long-press options for one app ([AppOptionsPage]), its icon flying in from the row that was held. What
 * needs a choice (its name, folder, swipe left, daily limit) opens as a page of the same sheet, and back
 * returns to the options.
 */
@Composable
fun AppSheet(
    state: AppSheetState,
    icons: AppIcons,
    usageToday: SheetUsage,
    sheet: AppSheetViewModel,
    structure: AppSheetStructureViewModel = viewModel(),
    folders: FolderViewModel = viewModel(),
) {
    val key = state.app.key
    val shape by remember(key) { structure.of(key) }.collectAsStateWithLifecycle(null)
    MonoSheet(onDismissRequest = sheet::dismiss) { dismiss ->
        val pages = rememberSheetPages(AppSheetPage.Options)
        SheetPager(pages) { page ->
            when (page) {
                AppSheetPage.Options -> AppOptionsPage(
                    state, shape, icons, usageToday, sheet, structure, folders, pages::open, dismiss,
                )
                AppSheetPage.Rename -> RenamePage(
                    state.app,
                    onRename = { name ->
                        structure.rename(key, name)
                        pages.back()
                    },
                    onBack = pages::back,
                )
                AppSheetPage.Folder -> FolderPage(
                    shape?.folders.orEmpty(),
                    onAdd = { folder -> dismiss { folders.addTo(folder, key) } },
                    onNew = { pages.open(AppSheetPage.NewFolder) },
                    onBack = pages::back,
                )
                AppSheetPage.NewFolder -> FolderNamePage(
                    folder = null,
                    onSave = { name -> dismiss { folders.create(name, key) } },
                    onBack = pages::back,
                )
                AppSheetPage.SwipeLeft -> SwipeLeftPage(
                    state,
                    shape?.swipe,
                    onSet = { action ->
                        structure.setSwipe(key, action)
                        pages.back()
                    },
                    onBack = pages::back,
                )
                AppSheetPage.DailyLimit -> DailyLimitPage(
                    state.app,
                    shape?.dailyLimit,
                    onSet = { minutes ->
                        structure.setLimit(key, minutes)
                        pages.back()
                    },
                    onBack = pages::back,
                )
            }
        }
    }
}
