package com.mahimmazidul.tiringbiring.core.ui.media

import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.ComponentActivity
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
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File

/**
 * Recording, without a dependency: a MediaRecorder pointed at a file in the app's own directory,
 * AAC in an MP4 container, which every Android from API 26 can play back.
 *
 * The permission is asked for at the moment the microphone is tapped, not at launch.
 * [VoiceRecorderState.access] says which of the three answers the system is currently giving — ask,
 * granted, or refused for good — so the caller can offer the settings page instead of a button
 * that silently does nothing.
 */
@Composable
fun rememberVoiceRecorder(directory: String = DEFAULT_DIRECTORY): VoiceRecorderState {
    val context = LocalContext.current
    val permission = rememberMicrophonePermission()
    val recorder = remember { RecorderHandle() }
    var recording by remember { mutableStateOf(false) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var elapsed by remember { mutableLongStateOf(0L) }

    DisposableEffect(Unit) {
        onDispose { recorder.cancel() }
    }

    return remember(permission.access, recording, elapsed) {
        VoiceRecorderState(
            access = permission.access,
            isRecording = recording,
            elapsedMillis = elapsed,
            requestPermission = permission.request,
            openSettings = permission.openSettings,
            start = {
                if (permission.access == MicrophoneAccess.GRANTED && !recording) {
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

/**
 * The ask itself. Compose finds a result registry by walking up from the view it is drawing into,
 * which finds nothing inside a bottom sheet's dialog window — so `MainActivity` provides its own
 * registry to the whole tree, and this reads that rather than hunting for an activity.
 */
@Composable
private fun rememberMicrophonePermission(): MicrophonePermission {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    var granted by remember { mutableStateOf(context.hasMicrophone()) }
    var asked by remember { mutableStateOf(false) }
    val registry = LocalActivityResultRegistryOwner.current

    // Read on every composition: the system clears the rationale once the permission is granted,
    // and it is the only thing that separates a first refusal from a permanent one.
    val showRationale = activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
        activity,
        Manifest.permission.RECORD_AUDIO,
    )

    val launcher = if (registry == null) {
        null
    } else {
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
            granted = allowed
            asked = true
        }
    }

    return MicrophonePermission(
        access = microphoneAccess(granted = granted, asked = asked, showRationale = showRationale),
        request = {
            asked = true
            launcher?.launch(Manifest.permission.RECORD_AUDIO)
        },
        openSettings = { context.openAppSettings() },
    )
}

private class MicrophonePermission(
    val access: MicrophoneAccess,
    val request: () -> Unit,
    val openSettings: () -> Unit,
)

/** A recording in progress, or the file it just produced. */
data class VoiceRecorderState(
    val access: MicrophoneAccess,
    val isRecording: Boolean,
    val elapsedMillis: Long,
    /** Ask the system. On a permanent refusal this returns without showing anything. */
    val requestPermission: () -> Unit,
    /** Send the reader to the app's settings page, the only place a permanent refusal can be undone. */
    val openSettings: () -> Unit,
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

/** The activity behind whatever wrapper a dialog or a theme handed us, or null in a preview. */
internal fun Context.findActivity(): ComponentActivity? {
    var current = this
    while (current is ContextWrapper) {
        if (current is ComponentActivity) return current
        current = current.baseContext
    }
    return null
}

/** The app's own settings page — the only place a refused permission can be given back. */
internal fun Context.openAppSettings() {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", packageName, null),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { startActivity(intent) }
}

private fun Context.voiceNoteFile(directory: String): File {
    val folder = File(filesDir, directory).apply { mkdirs() }
    return File(folder, "note-${System.currentTimeMillis()}.m4a")
}

const val DEFAULT_DIRECTORY = "voice-notes"
private const val BIT_RATE = 64_000
private const val SAMPLE_RATE = 44_100
private const val MIN_DURATION_MILLIS = 400L
