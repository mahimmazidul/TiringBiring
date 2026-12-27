package com.mahimmazidul.tiringbiring.core.ui.media

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.io.File

/**
 * Recording, without a dependency: a MediaRecorder pointed at a file in the app's own directory,
 * AAC in an MP4 container, which every Android from API 26 can play back.
 *
 * The permission is asked for at the moment the microphone is tapped, not at launch, and a
 * refusal leaves [VoiceRecorderState.canRecord] false so the caller can explain rather than fail.
 */
@Composable
fun rememberVoiceRecorder(directory: String = DEFAULT_DIRECTORY): VoiceRecorderState {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(context.hasMicrophone()) }
    var recording by remember { mutableStateOf(false) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var elapsed by remember { mutableLongStateOf(0L) }
    val recorder = remember { RecorderHandle() }

    // Screenshot harnesses and previews have no activity-result registry; there is nothing to
    // ask, so the recorder stays unavailable instead of throwing.
    val registry = LocalActivityResultRegistryOwner.current
    val permission = if (registry == null) {
        null
    } else {
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
            granted = allowed
        }
    }

    DisposableEffect(Unit) {
        onDispose { recorder.cancel() }
    }

    return remember(granted, recording, elapsed) {
        VoiceRecorderState(
            canRecord = granted,
            isRecording = recording,
            elapsedMillis = elapsed,
            requestPermission = { permission?.launch(Manifest.permission.RECORD_AUDIO) },
            start = {
                if (granted && !recording) {
                    val file = context.voiceNoteFile(directory)
                    if (recorder.start(context, file)) {
                        startedAt = SystemClock.elapsedRealtime()
                        elapsed = 0L
                        recording = true
                    }
                }
            },
            stop = {
                if (recording) {
                    val millis = SystemClock.elapsedRealtime() - startedAt
                    val file = recorder.stop()
                    recording = false
                    elapsed = millis
                    if (file != null && millis >= MIN_DURATION_MILLIS) file else null
                } else {
                    null
                }
            },
        )
    }
}

/** A recording in progress, or the file it just produced. */
data class VoiceRecorderState(
    val canRecord: Boolean,
    val isRecording: Boolean,
    val elapsedMillis: Long,
    val requestPermission: () -> Unit,
    val start: () -> Unit,
    /** Returns the finished file, or null when nothing usable was recorded. */
    val stop: () -> File?,
)

private class RecorderHandle {
    private var recorder: MediaRecorder? = null
    private var file: File? = null

    fun start(context: Context, target: File): Boolean = runCatching {
        val created = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        created.setAudioSource(MediaRecorder.AudioSource.MIC)
        created.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        created.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        created.setAudioEncodingBitRate(BIT_RATE)
        created.setAudioSamplingRate(SAMPLE_RATE)
        created.setOutputFile(target.absolutePath)
        created.prepare()
        created.start()
        recorder = created
        file = target
        true
    }.getOrElse {
        cancel()
        false
    }

    fun stop(): File? {
        val active = recorder ?: return null
        val produced = file
        recorder = null
        return runCatching {
            active.stop()
            produced
        }.getOrElse {
            produced?.delete()
            null
        }.also { active.release() }
    }

    fun cancel() {
        recorder?.let { active -> runCatching { active.reset() } }
        recorder?.release()
        recorder = null
        file?.delete()
        file = null
    }
}

private fun Context.hasMicrophone(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED

private fun Context.voiceNoteFile(directory: String): File {
    val folder = File(filesDir, directory).apply { mkdirs() }
    return File(folder, "note-${System.currentTimeMillis()}.m4a")
}

const val DEFAULT_DIRECTORY = "voice-notes"
private const val BIT_RATE = 64_000
private const val SAMPLE_RATE = 44_100
private const val MIN_DURATION_MILLIS = 400L
