@file:Suppress("MagicNumber")

package com.mahimmazidul.tiringbiring.core.ui.components

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mahimmazidul.tiringbiring.core.ui.theme.Edges
import com.mahimmazidul.tiringbiring.core.ui.theme.PillShape
import com.mahimmazidul.tiringbiring.core.ui.theme.TiringTheme
import java.util.Locale

/**
 * Dictation, through the recogniser the phone already ships. There is no speech dependency and
 * no model to download: an `ACTION_RECOGNIZE_SPEECH` intent opens the system sheet, the person
 * talks, and the first result comes back as text. English-first — the intent asks for the
 * device language and the recogniser falls back on its own when it does not have it.
 *
 * If the phone has no recogniser at all (some AOSP builds, some de-Googled setups) [available] is
 * false and the caller can leave the microphone out entirely instead of showing a dead button.
 */
@Composable
fun rememberDictation(prompt: String, onText: (String) -> Unit): Dictation {
    val context = LocalContext.current
    val registry = LocalActivityResultRegistryOwner.current
    var listening by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }

    // A host without an activity-result registry (a preview, a screenshot harness, a widget)
    // cannot start anything, so it is told the microphone is unavailable and draws nothing.
    if (registry == null) {
        return remember { Dictation(available = false, listening = false, start = {}) }
    }

    val available = remember(context) { context.canRecognizeSpeech() }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        listening = false
        val spoken = firstSpokenWord(result.data)
        if (spoken.isNotEmpty()) onText(spoken)
    }

    return remember(available, listening, failed, prompt) {
        Dictation(
            available = available,
            listening = listening,
            failed = failed,
            start = {
                listening = true
                failed = false
                // A phone can advertise a recogniser and still fail to open it. Whatever the
                // reason, the reader gets told instead of tapping a button that does nothing.
                runCatching { launcher.launch(speechIntent(prompt)) }
                    .onFailure {
                        listening = false
                        failed = true
                    }
            },
        )
    }
}

/** What a microphone button needs to know. */
data class Dictation(
    val available: Boolean,
    val listening: Boolean,
    /** The recogniser could not be opened; the caller can say so rather than stay silent. */
    val failed: Boolean = false,
    val start: () -> Unit,
)

/**
 * The microphone: a drawn pip rather than an icon font, so it matches the paper control set and
 * does not drag the whole extended icon pack into a feature module.
 */
@Composable
fun VoiceButton(
    contentDescription: String,
    listening: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TiringTheme.colors
    val fill = if (listening) colors.accent else colors.sunk
    val ink = if (listening) colors.onAccent else colors.soft

    Box(
        modifier = modifier
            .size(BUTTON_SIZE)
            .background(fill, PillShape)
            .border(Edges.hairline, if (listening) colors.accent else colors.line, PillShape)
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(GLYPH_SIZE)) {
            val unit = size.minDimension / 20f
            val stroke = 1.8f * unit
            // capsule
            drawRoundRect(
                color = ink,
                topLeft = Offset(7.4f * unit, 2.4f * unit),
                size = Size(5.2f * unit, 9.6f * unit),
                cornerRadius = CornerRadius(2.6f * unit, 2.6f * unit),
            )
            // stand
            val stand = Path().apply {
                moveTo(5.4f * unit, 9.4f * unit)
                quadraticTo(10f * unit, 16.6f * unit, 14.6f * unit, 9.4f * unit)
            }
            drawPath(stand, ink, style = Stroke(width = stroke, cap = StrokeCap.Round))
            drawLine(
                color = ink,
                start = Offset(10f * unit, 15.2f * unit),
                end = Offset(10f * unit, 18.2f * unit),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * What the recogniser said, from the intent it returned. Pulled out of the composable so it can
 * be tested: the recogniser is another app, and its reply is the part that can be malformed.
 */
fun firstSpokenWord(data: Intent?): String =
    data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        ?.firstOrNull { candidate -> candidate.isNotBlank() }
        ?.trim()
        .orEmpty()

/** True when this phone has an app that can answer a speech intent. */
fun Context.canRecognizeSpeech(): Boolean = try {
    packageManager.queryIntentActivities(
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH),
        0,
    ).isNotEmpty()
} catch (_: Exception) {
    false
}

internal fun speechIntent(prompt: String): Intent =
    Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
        putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
    }

private val BUTTON_SIZE = 38.dp
private val GLYPH_SIZE = 20.dp
