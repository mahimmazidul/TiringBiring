package com.mahimmazidul.tiringbiring.core.ui.components

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Dictation talks to another app, so the two things we own are the question and the reading of
 * the answer. Both are checked here on a real Android runtime, which is the only place an Intent
 * genuinely works.
 */
@RunWith(AndroidJUnit4::class)
class DictationIntentTest {

    @Test
    fun theIntentAsksTheSystemRecogniserForFreeFormSpeech(): Unit {
        val intent = speechIntent("Say the task")

        assertThat(intent.action).isEqualTo(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        assertThat(intent.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL))
            .isEqualTo(RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        assertThat(intent.getStringExtra(RecognizerIntent.EXTRA_PROMPT)).isEqualTo("Say the task")
        assertThat(intent.getIntExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 0)).isEqualTo(3)
    }

    @Test
    fun theIntentAsksForADeviceLanguageRatherThanAHardcodedOne(): Unit {
        val language = speechIntent("Say it").getStringExtra(RecognizerIntent.EXTRA_LANGUAGE)

        assertThat(language).isNotEmpty()
        // A tag the recogniser can match: "en", "en-US", "bn-BD" — never an empty string.
        assertThat(language).matches("[a-zA-Z]{2,3}(-[a-zA-Z0-9]{2,8})*")
    }

    @Test
    fun theIntentIsNotSentToANewTaskSoTheAnswerCanComeBack(): Unit {
        val intent = speechIntent("Say the task")

        // An activity started with NEW_TASK is a fresh task, and a for-result launch across tasks
        // is how a recogniser sheet opens, listens, and then returns nothing at all.
        assertThat(intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK).isEqualTo(0)
    }

    @Test
    fun theFirstUsableResultWins(): Unit {
        val reply = Intent().putStringArrayListExtra(
            RecognizerIntent.EXTRA_RESULTS,
            arrayListOf("   ", "call the dentist", "call the dentist tomorrow"),
        )

        assertThat(firstSpokenWord(reply)).isEqualTo("call the dentist")
    }

    @Test
    fun aReplyIsTrimmed(): Unit {
        val reply = Intent().putStringArrayListExtra(
            RecognizerIntent.EXTRA_RESULTS,
            arrayListOf("  milk and eggs  "),
        )

        assertThat(firstSpokenWord(reply)).isEqualTo("milk and eggs")
    }

    @Test
    fun silenceOrARudeReplyIsAnEmptyStringNotACrash(): Unit {
        assertThat(firstSpokenWord(null)).isEmpty()
        assertThat(firstSpokenWord(Intent())).isEmpty()
        assertThat(
            firstSpokenWord(
                Intent().putStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS,
                    arrayListOf("", "   "),
                ),
            ),
        ).isEmpty()
    }

    @Test
    fun askingWhetherAPhoneCanListenNeverThrows(): Unit {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()

        // Either answer is fine — this is an emulator, and it may or may not ship a recogniser.
        // What must not happen is an exception on a device with none.
        context.canRecognizeSpeech()
    }
}
