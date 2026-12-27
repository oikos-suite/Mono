package com.wander.mono.ui.onboarding

import androidx.annotation.StringRes
import com.wander.mono.R

/** The main button's label on [step]; [retry] once notification access was asked for and is still off. */
@StringRes
internal fun primaryLabel(step: OnboardingStep, retry: Boolean): Int = when (step) {
    OnboardingStep.Welcome -> R.string.onboarding_welcome_action
    OnboardingStep.DefaultHome -> R.string.onboarding_home_action
    OnboardingStep.Favorites -> R.string.onboarding_favorites_action
    OnboardingStep.NotificationAccess ->
        if (retry) R.string.onboarding_access_retry else R.string.onboarding_access_action
    OnboardingStep.Calendar -> R.string.onboarding_calendar_action
}

/** Whether [this] asks Android for something, which can wait: the others are only read or picked from. */
internal val OnboardingStep.canWait: Boolean
    get() = this != OnboardingStep.Welcome && this != OnboardingStep.Favorites

internal val OnboardingStep.title: Int
    @StringRes get() = when (this) {
        OnboardingStep.Welcome -> R.string.onboarding_welcome_title
        OnboardingStep.DefaultHome -> R.string.onboarding_home_title
        OnboardingStep.Favorites -> R.string.onboarding_favorites_title
        OnboardingStep.NotificationAccess -> R.string.onboarding_access_title
        OnboardingStep.Calendar -> R.string.onboarding_calendar_title
    }

internal val OnboardingStep.body: Int
    @StringRes get() = when (this) {
        OnboardingStep.Welcome -> R.string.onboarding_welcome_body
        OnboardingStep.DefaultHome -> R.string.onboarding_home_body
        OnboardingStep.Favorites -> R.string.onboarding_favorites_body
        OnboardingStep.NotificationAccess -> R.string.onboarding_access_body
        OnboardingStep.Calendar -> R.string.onboarding_calendar_body
    }
