package com.wander.mono.ui.onboarding

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.wander.mono.core.calendar.CalendarAccess

/**
 * What a step's main button does: ask Android for what the step is about, or just move on. Android's
 * answers come back to [onboarding], which moves on by itself when they are yes.
 */
@Composable
internal fun rememberStepRequest(onboarding: OnboardingViewModel): (OnboardingStep) -> Unit {
    val home = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        onboarding.recheck()
    }
    val calendar = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
        onboarding::onCalendarAccess,
    )
    return remember(onboarding, home, calendar) {
        { step ->
            when (step) {
                OnboardingStep.Welcome, OnboardingStep.Favorites -> onboarding.next()
                OnboardingStep.DefaultHome -> try {
                    home.launch(onboarding.homeRequestIntent())
                } catch (_: ActivityNotFoundException) {
                    onboarding.onHomeRequestMissing()
                }
                OnboardingStep.NotificationAccess -> onboarding.openAccessSettings()
                // Granted already in App info: nothing to ask, the setting just goes on.
                OnboardingStep.Calendar -> if (onboarding.hasCalendarAccess()) {
                    onboarding.onCalendarAccess(true)
                } else {
                    calendar.launch(CalendarAccess.PERMISSION)
                }
            }
        }
    }
}
