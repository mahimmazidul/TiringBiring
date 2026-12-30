package com.mahimmazidul.tiringbiring.notification

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

/**
 * The permission states from `docs/QA.md`, as a test rather than a paragraph. The interesting rows
 * are the last two: once the system has stopped showing the dialog, saying "Allow notifications"
 * again would be a lie, so the button has to become a way into the system settings instead.
 */
class NotificationAccessTest {

    @ParameterizedTest(name = "allowed {0}, sdk {1}, rationale {2}, asked {3} expects {4}")
    @CsvSource(
        "true,  33, false, true,  Allowed",
        "false, 33, false, false, Askable",
        "false, 33, true,  true,  Askable",
        "false, 33, false, true,  NeedsSettings",
        "false, 32, true,  false, NeedsSettings",
    )
    fun `decides what the notification row offers`(
        allowed: Boolean,
        sdkInt: Int,
        rationale: Boolean,
        asked: Boolean,
        expected: NotificationAccess,
    ) {
        val access = notificationAccess(
            allowed = allowed,
            sdkInt = sdkInt,
            rationale = rationale,
            asked = asked,
        )

        assertThat(access).isEqualTo(expected)
    }
}
