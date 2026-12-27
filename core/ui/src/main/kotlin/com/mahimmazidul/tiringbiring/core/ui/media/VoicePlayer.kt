package com.mahimmazidul.tiringbiring.core.ui.media

import android.media.MediaPlayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.io.File

/**
 * Playback for voice notes: one player at a time, so tapping a second note stops the first.
 * [playingId] is whatever id the caller handed in, which keeps this free of any knowledge of the
 * database.
 */
@Composable
fun rememberVoicePlayer(onFinished: (String) -> Unit = {}): VoicePlayer {
    var playingId by remember { mutableStateOf<String?>(null) }
    val handle = remember { PlayerHandle() }

    DisposableEffect(Unit) {
        onDispose { handle.release() }
    }

    return remember(playingId) {
        VoicePlayer(
            playingId = playingId,
            toggle = { id, path ->
                if (playingId == id) {
                    handle.release()
                    playingId = null
                } else {
                    handle.release()
                    if (handle.play(path)) {
                        playingId = id
                        handle.onCompletion = {
                            playingId = null
                            onFinished(id)
                        }
                    } else {
                        playingId = null
                    }
                }
            },
            stop = {
                handle.release()
                playingId = null
            },
        )
    }
}

/** Which note is talking, and how to make it start or stop. */
data class VoicePlayer(
    val playingId: String?,
    val toggle: (id: String, path: String) -> Unit,
    val stop: () -> Unit,
)

private class PlayerHandle {
    private var player: MediaPlayer? = null
    var onCompletion: () -> Unit = {}

    fun play(path: String): Boolean {
        if (!File(path).exists()) return false
        return runCatching {
            val created = MediaPlayer().apply {
                setDataSource(path)
                setOnCompletionListener {
                    release()
                    onCompletion()
                }
                prepare()
                start()
            }
            player = created
            true
        }.getOrElse {
            release()
            false
        }
    }

    fun release() {
        player?.let { active ->
            runCatching { active.stop() }
            active.release()
        }
        player = null
    }
}
