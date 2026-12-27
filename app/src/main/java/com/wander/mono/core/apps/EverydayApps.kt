package com.wander.mono.core.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The apps this phone uses for what everyone does every day (calls, messages, the web, photos…), asked of
 * Android by what they answer, so first-run setup can offer them by name rather than guess packages.
 */
@Singleton
class EverydayApps @Inject constructor(@ApplicationContext private val context: Context) {
    /** Their packages, the most common need first, each once. */
    suspend fun packages(): List<String> = withContext(Dispatchers.IO) {
        needs.mapNotNull(::answering).distinct()
    }

    /** The user's own choice for [need], or the first app that offers it; null when none does. */
    private fun answering(need: Intent): String? {
        val manager = context.packageManager
        val offering = manager.queryIntentActivities(need, 0).map { it.activityInfo.packageName }
        val chosen = manager.resolveActivity(need, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
        // With no choice made, Android answers with its own chooser, which is not one of them.
        return chosen?.takeIf { it in offering } ?: offering.firstOrNull()
    }

    private companion object {
        val needs = listOf(
            Intent(Intent.ACTION_DIAL),
            app(Intent.CATEGORY_APP_MESSAGING),
            Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
            app(Intent.CATEGORY_APP_BROWSER),
            app(Intent.CATEGORY_APP_GALLERY),
            app(Intent.CATEGORY_APP_CALENDAR),
            app(Intent.CATEGORY_APP_EMAIL),
            app(Intent.CATEGORY_APP_MAPS),
            app(Intent.CATEGORY_APP_MUSIC),
            app(Intent.CATEGORY_APP_CONTACTS),
        )

        fun app(category: String): Intent = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, category)
    }
}
