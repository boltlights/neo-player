package com.example.util

import com.example.data.TrackEntity

/**
 * Library search.
 *
 * - If the whole search is the name of a genre in the library ("rock", "hip hop"), only songs of
 *   that genre are shown, so playing or shuffling the results gives just that genre.
 * - Otherwise every word must match the title, artist, album, album artist, genre, year or tags.
 *   Lyrics and file names are not searched: they made a search for "rock" or "love" pull in
 *   hundreds of unrelated songs.
 * - Results are ranked: exact title, title starting with the search, title containing it, then
 *   artist, then album, then the rest. Within a rank the library's sort order is kept.
 * - Prefixes still work: genre:, year:, tag: (or #).
 */
object LibrarySearch {

    fun search(tracks: List<TrackEntity>, query: String): List<TrackEntity> {
        val q = normalize(query)
        if (q.isEmpty()) return tracks
        val terms = q.split(' ').filter { it.isNotEmpty() }

        val plain = terms.none { it.startsWith("genre:") || it.startsWith("year:") || it.startsWith("tag:") || it.startsWith("#") }
        if (plain) {
            val genreHits = tracks.filter { genreParts(it).any { g -> g == q } }
            if (genreHits.isNotEmpty()) return genreHits
        }

        val matched = tracks.filter { t -> terms.all { matchesTerm(t, it) } }
        return matched
            .withIndex()
            .sortedWith(compareBy({ rank(it.value, q) }, { it.index }))
            .map { it.value }
    }

    private fun matchesTerm(t: TrackEntity, raw: String): Boolean {
        val term = raw.removePrefix("#").removePrefix("tag:").removePrefix("genre:").removePrefix("year:")
        if (term.isEmpty()) return true
        return when {
            raw.startsWith("year:") -> (t.year?.toString() ?: "").contains(term)
            raw.startsWith("genre:") -> normalize(t.genre ?: "").contains(term)
            raw.startsWith("tag:") || raw.startsWith("#") -> normalize(t.customTags ?: "").contains(term)
            else -> normalize(t.title).contains(term) ||
                normalize(t.artist).contains(term) ||
                normalize(t.album).contains(term) ||
                normalize(t.albumArtist ?: "").contains(term) ||
                normalize(t.genre ?: "").contains(term) ||
                (t.year?.toString() ?: "") == term ||
                normalize(t.customTags ?: "").contains(term)
        }
    }

    private fun rank(t: TrackEntity, q: String): Int {
        val title = normalize(t.title)
        return when {
            title == q -> 0
            title.startsWith(q) -> 1
            title.contains(q) -> 2
            normalize(t.artist).contains(q) || normalize(t.albumArtist ?: "").contains(q) -> 3
            normalize(t.album).contains(q) -> 4
            else -> 5
        }
    }

    /** "Hip-Hop/Rap; Pop" -> ["hip hop", "rap", "pop", "hip hop/rap; pop"]. */
    private fun genreParts(t: TrackEntity): List<String> {
        val g = t.genre?.trim().orEmpty()
        if (g.isEmpty() || g.equals("unknown", ignoreCase = true)) return emptyList()
        return g.split('/', ';', ',', '|').map { normalize(it) }.filter { it.isNotEmpty() } + normalize(g)
    }

    private val ACCENTS = Regex("[\\u0300-\\u036F]")
    private val APOSTROPHES = Regex("['\u2019\u2018`]")
    private val SPACES = Regex("\\s+")

    /**
     * Lower case, hyphens/underscores as spaces, single spaces; accents and apostrophes dropped, so
     * "beyonce" finds "Beyoncé" and "dont" finds "Don't".
     */
    fun normalize(s: String): String {
        val plain = if (s.all { it.code < 0x80 }) s
            else java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replace(ACCENTS, "")
        return plain.lowercase().replace(APOSTROPHES, "").replace('-', ' ').replace('_', ' ').replace(SPACES, " ").trim()
    }
}
