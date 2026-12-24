package com.example.util

import com.example.data.TrackEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class LibrarySearchTest {

    private var nextId = 1
    private fun t(title: String, artist: String = "A", genre: String? = null, lyrics: String? = null, album: String = "Al") =
        TrackEntity(id = nextId++, title = title, artist = artist, album = album, durationMs = 1, filePath = "/m/$title.mp3", artPath = null, genre = genre, lyrics = lyrics)

    private val rock1 = t("Song One", genre = "Rock")
    private val rock2 = t("Song Two", genre = "Classic Rock/Blues")
    private val pop = t("Rock With You", artist = "MJ", genre = "Pop")
    private val lyricOnly = t("Quiet", genre = "Jazz", lyrics = "we will rock you")
    private val hiphop = t("Beat", genre = "Hip-Hop")
    private val all = listOf(rock1, rock2, pop, lyricOnly, hiphop)

    private fun ids(l: List<TrackEntity>) = l.map { it.title }

    @Test
    fun genreNameGivesOnlyThatGenre() {
        assertEquals(listOf("Song One"), ids(LibrarySearch.search(all, "rock")))
        assertEquals(listOf("Song Two"), ids(LibrarySearch.search(all, "Classic Rock")))
        assertEquals(listOf("Beat"), ids(LibrarySearch.search(all, "hip hop")))
        assertEquals(listOf("Rock With You"), ids(LibrarySearch.search(all, "POP")))
    }

    @Test
    fun lyricsAreNotSearched() {
        assertEquals(emptyList<String>(), ids(LibrarySearch.search(all, "will")))
    }

    @Test
    fun songTitleRankedFirst() {
        val a = t("Love Me", artist = "X")
        val b = t("Other", artist = "Love Band")
        val c = t("Love")
        assertEquals(listOf("Love", "Love Me", "Other"), ids(LibrarySearch.search(listOf(b, a, c), "love")))
    }

    @Test
    fun multipleWordsMustAllMatch() {
        assertEquals(listOf("Rock With You"), ids(LibrarySearch.search(all, "with mj")))
    }

    @Test
    fun genrePrefixStillWorks() {
        assertEquals(listOf("Song One", "Song Two"), ids(LibrarySearch.search(all, "genre:rock")))
    }

    @Test
    fun blankReturnsEverything() {
        assertEquals(all, LibrarySearch.search(all, "  "))
    }

    @Test
    fun accentsAndApostrophesDontMatter() {
        val a = t("Halo", artist = "Beyonc\u00e9")
        val b = t("Don\u2019t Stop", artist = "FM")
        assertEquals(listOf("Halo"), ids(LibrarySearch.search(listOf(a, b), "beyonce")))
        assertEquals(listOf(b), LibrarySearch.search(listOf(a, b), "dont stop"))
        assertEquals(listOf(b), LibrarySearch.search(listOf(a, b), "don't"))
    }

    @Test
    fun amharicTextIsKept() {
        val a = t("\u1230\u120b\u121d")
        assertEquals(listOf(a), LibrarySearch.search(listOf(a, pop), "\u1230\u120b"))
    }
}
