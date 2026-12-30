package com.mahimmazidul.tiringbiring.notification

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The permission states from `docs/QA.md`, as a test rather than a paragraph. The interesting row is
 * the last two: once the system has stopped showing the dialog, saying "Allow notifications" again
 * would be a lie, so the button has to become a way into the system settings instead.
 */
class NotificationAccessTest {

    @Test
    fun allowedWhenTheAppMayPost() {
        assertThat(access(allowed = true, sdk = TIRAMISU, rationale = false, asked = true))
            .isEqualTo(NotificationAccess.Allowed)
    }

    @Test
    fun askableOnAFreshInstallWhereNoQuestionHasBeenAsked() {
        assertThat(access(allowed = false, sdk = TIRAMISU, rationale = false, asked = false))
            .isEqualTo(NotificationAccess.Askable)
    }

    @Test
    fun askableAfterOneRefusalBecauseAndroidWillStillShowTheDialog() {
        assertThat(access(allowed = false, sdk = TIRAMISU, rationale = true, asked = true))
            .isEqualTo(NotificationAccess.Askable)
    }

    @Test
    fun settingsOnceTheDialogCanNoLongerAppear() {
        assertThat(access(allowed = false, sdk = TIRAMISU, rationale = false, asked = true))
            .isEqualTo(NotificationAccess.NeedsSettings)
    }

    @Test
    fun settingsOnABuildOlderThanThirteenWhereThereIsNoDialogToShow() {
        assertThat(access(allowed = false, sdk = TIRAMISU - 1, rationale = true, asked = false))
            .isEqualTo(NotificationAccess.NeedsSettings)
    }

    private fun access(
        allowed: Boolean,
        sdk: Int,
        rationale: Boolean,
        asked: Boolean,
    ): NotificationAccess = notificationAccess(
        allowed = allowed,
        sdkInt = sdk,
        rationale = rationale,
        asked = asked,
    )

    private companion object {
        /** `android.os.Build.VERSION_CODES.TIRAMISU`, written out so this test needs no Android. */
        const val TIRAMISU = 33
    }
}
