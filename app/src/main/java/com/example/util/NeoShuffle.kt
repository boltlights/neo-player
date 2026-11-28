package com.example.util

import kotlin.random.Random

/**
 * Shuffle rules shared with Neo for Windows (ported, not shared code).
 *
 * The queue itself is kept in play order: shuffling reorders the list (the playing song moved
 * to the front) and the unshuffled order is remembered elsewhere so shuffle off puts it back.
 * Every song plays once before anything repeats; nothing is picked at random on the fly.
 */
object NeoShuffle {

    /** [first] (if given and in the list) at the front, everything else in a plain random order. */
    fun <T> shuffleKeepingFirst(items: List<T>, first: T?, random: Random = Random.Default): List<T> {
        val rest = items.toMutableList()
        val keep = if (first != null && rest.remove(first)) first else null
        rest.shuffle(random)
        return if (keep != null) listOf(keep) + rest else rest
    }

    /**
     * A new round for Repeat All with shuffle on, used when playback wraps from the last song to
     * [nowPlaying] (the old first song, already playing). It stays first and the rest get a fresh
     * order, so the song that just ended never plays twice in a row. Lists of two or fewer songs
     * are left alone, like on Windows.
     */
    fun <T> newRound(items: List<T>, nowPlaying: T, random: Random = Random.Default): List<T> {
        if (items.size <= 2) return items
        return shuffleKeepingFirst(items, nowPlaying, random)
    }
}
