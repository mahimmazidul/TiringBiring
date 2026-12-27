package com.mahimmazidul.tiringbiring.core.ui.media

/**
 * What the app is allowed to do with the microphone right now.
 *
 * Android shows the permission dialog twice and then answers "denied" without showing anything at
 * all. That silent third answer is why a microphone button can look broken: it is asked, the
 * system declines instantly, and no sheet appears. Telling the two refusals apart is the whole
 * point of this type.
 */
enum class MicrophoneAccess {
    /** The microphone is ours; recording can start. */
    GRANTED,

    /** Never asked, or the system will still show its dialog. Ask. */
    ASK,

    /** Asked and refused for good. Only the app's settings page can undo it. */
    BLOCKED,
}

/**
 * The decision, kept out of the composable so it can be tested: [showRationale] is Android's own
 * answer to "would a request still show a dialog?", and it is false both before the first request
 * and after a permanent refusal — [asked] is what separates those two.
 */
fun microphoneAccess(granted: Boolean, asked: Boolean, showRationale: Boolean): MicrophoneAccess =
    when {
        granted -> MicrophoneAccess.GRANTED
        !asked || showRationale -> MicrophoneAccess.ASK
        else -> MicrophoneAccess.BLOCKED
    }
