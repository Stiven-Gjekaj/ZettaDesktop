package io.github.stivengjekaj.zettastream.ui

/**
 * One key for types that mean the same thing. Addons write "sport" and
 * "sports", or "tv" and "channel", so the filter shows each kind one time.
 */
fun typeKey(type: String): String = when (val t = type.trim().lowercase()) {
    "sport", "sports", "events" -> "sport"
    "tv", "channel", "channels" -> "tv"
    "movies", "film", "films" -> "movie"
    "show", "shows", "tvshow" -> "series"
    else -> t
}

fun typeLabel(type: String?): String = when (type?.let(::typeKey)) {
    null -> "All"
    "movie" -> "Movies"
    "series" -> "Series"
    "anime" -> "Anime"
    "tv" -> "TV channels"
    "sport" -> "Sports"
    else -> type.replaceFirstChar { it.uppercase() }
}
