package com.mahimmazidul.tiringbiring.core.domain.model

/**
 * The shape of a timeline entry on a person's profile.
 *
 * The first five are about contact, so the app can say what happened without the reader typing a
 * word. [EVENT] is the one that carries no assumptions: a new job, a move, a wedding, a loss, or
 * lunch — the words are the reader's own, because a fixed list of life events would be a list of
 * guesses about somebody else's life.
 */
enum class MomentKind {
    NOTE,
    CALL,
    MEET,
    GIFT,
    LETTER,
    EVENT,
}
