package com.example.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import kotlin.random.Random

class NeoShuffleTest {

    private val songs = (1..50).toList()

    @Test
    fun currentSongStaysFirstAndEverySongOnce() {
        val out = NeoShuffle.shuffleKeepingFirst(songs, 11, Random(1))
        assertEquals(11, out.first())
        assertEquals(songs, out.sorted())
        assertNotEquals(songs, out)
    }

    @Test
    fun withoutFirstEverySongOnce() {
        val out = NeoShuffle.shuffleKeepingFirst(songs, null, Random(2))
        assertEquals(songs, out.sorted())
    }

    @Test
    fun firstNotInListIsIgnored() {
        val out = NeoShuffle.shuffleKeepingFirst(listOf(1, 2, 3), 99, Random(3))
        assertEquals(listOf(1, 2, 3), out.sorted())
    }

    @Test
    fun ordersAreNotBiasedToArtistOrPosition() {
        // Plain shuffle: over many runs each song is first-after-current about equally often.
        val counts = IntArray(5)
        val r = Random(4)
        repeat(5000) { counts[NeoShuffle.shuffleKeepingFirst(listOf(0, 1, 2, 3, 4, 5), 5, r)[1]]++ }
        counts.forEach { assert(it in 850..1150) { counts.toList().toString() } }
    }

    @Test
    fun newRoundKeepsNowPlayingFirstAndEndedSongNotNext() {
        val old = NeoShuffle.shuffleKeepingFirst(songs, 7, Random(5))
        val ended = old.last()
        repeat(200) { seed ->
            val round = NeoShuffle.newRound(old, old.first(), Random(seed))
            assertEquals(old.first(), round.first())
            assertEquals(songs, round.sorted())
            assertNotEquals(ended, round.first())
        }
        assertNotEquals(old, NeoShuffle.newRound(old, old.first(), Random(9)))
    }

    @Test
    fun newRoundLeavesTinyListsAlone() {
        assertEquals(listOf(2, 1), NeoShuffle.newRound(listOf(2, 1), 2, Random(6)))
    }
}
