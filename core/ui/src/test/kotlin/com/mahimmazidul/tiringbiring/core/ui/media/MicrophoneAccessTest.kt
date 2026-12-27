package com.mahimmazidul.tiringbiring.core.ui.media

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The microphone has three answers, and the third one has no dialog. These cases exist because a
 * button that asks again after Android has stopped asking is indistinguishable from a broken app.
 */
class MicrophoneAccessTest {

    @Test
    fun grantedIsGrantedWhateverElseIsTrue(): Unit {
        assertThat(microphoneAccess(granted = true, asked = false, showRationale = false))
            .isEqualTo(MicrophoneAccess.GRANTED)
        assertThat(microphoneAccess(granted = true, asked = true, showRationale = true))
            .isEqualTo(MicrophoneAccess.GRANTED)
    }

    @Test
    fun beforeTheFirstAskTheSystemStillHasADialogForUs(): Unit {
        // Android reports no rationale before the first request — that is not a refusal.
        assertThat(microphoneAccess(granted = false, asked = false, showRationale = false))
            .isEqualTo(MicrophoneAccess.ASK)
    }

    @Test
    fun aFirstRefusalStillHasADialog(): Unit {
        assertThat(microphoneAccess(granted = false, asked = true, showRationale = true))
            .isEqualTo(MicrophoneAccess.ASK)
    }

    @Test
    fun askedAndNoRationaleIsTheSilentRefusal(): Unit {
        assertThat(microphoneAccess(granted = false, asked = true, showRationale = false))
            .isEqualTo(MicrophoneAccess.BLOCKED)
    }
}
