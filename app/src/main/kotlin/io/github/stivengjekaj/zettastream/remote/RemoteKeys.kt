package io.github.stivengjekaj.zettastream.remote

import androidx.compose.ui.input.key.Key

/** The actions that the keys do. See docs/decisions.md. */
enum class RemoteAction {
    ToggleMenu, Home, Search, Library, Settings, LiveTv,
    Info, Guide, Watchlist, Watched, Sources, Filter,
    PageUp, PageDown,
    PlayPause, Play, Pause, Next, Previous,
    Subtitles, AudioTrack, SkipIntro, FullScreen,
    Number1, Number2, Number3, Number4, Number5, Number6, Number7, Number8, Number9,
}

/**
 * The keyboard of a computer does the work of the TV remote. The number keys and the
 * arrows do the same as on the remote. Letters do the work of the colour buttons.
 */
object RemoteKeys {
    private val digits = listOf(Key.One, Key.Two, Key.Three, Key.Four, Key.Five, Key.Six, Key.Seven, Key.Eight, Key.Nine)
    private val numPad = listOf(
        Key.NumPad1, Key.NumPad2, Key.NumPad3, Key.NumPad4, Key.NumPad5, Key.NumPad6, Key.NumPad7, Key.NumPad8, Key.NumPad9,
    )

    /** True for a key that goes back one step, as Back on the remote does. */
    fun isBack(key: Key): Boolean = key == Key.Escape || key == Key.Back

    /** The action of a key anywhere in the app, outside the player. */
    fun global(key: Key): RemoteAction? = when (key) {
        Key.Menu, Key.Zero, Key.NumPad0 -> RemoteAction.ToggleMenu
        Key.One, Key.NumPad1 -> RemoteAction.Home
        Key.Two, Key.NumPad2 -> RemoteAction.Search
        Key.Three, Key.NumPad3 -> RemoteAction.Library
        Key.Four, Key.NumPad4 -> RemoteAction.LiveTv
        Key.Five, Key.NumPad5 -> RemoteAction.Settings
        Key.I -> RemoteAction.Info
        Key.G -> RemoteAction.Guide
        Key.W -> RemoteAction.Watchlist
        Key.V -> RemoteAction.Watched
        Key.S -> RemoteAction.Sources
        Key.F -> RemoteAction.Filter
        Key.PageUp -> RemoteAction.PageUp
        Key.PageDown -> RemoteAction.PageDown
        else -> null
    }

    /** The action of a key in the player. */
    fun player(key: Key): RemoteAction? = when (key) {
        Key.MediaPlayPause, Key.Spacebar, Key.K -> RemoteAction.PlayPause
        Key.MediaPlay -> RemoteAction.Play
        Key.MediaPause -> RemoteAction.Pause
        Key.N, Key.MediaNext, Key.PageUp -> RemoteAction.Next
        Key.P, Key.MediaPrevious, Key.PageDown -> RemoteAction.Previous
        Key.C -> RemoteAction.Subtitles
        Key.A -> RemoteAction.AudioTrack
        Key.J -> RemoteAction.SkipIntro
        Key.I -> RemoteAction.Info
        Key.S -> RemoteAction.Sources
        Key.F, Key.F11 -> RemoteAction.FullScreen
        in digits -> RemoteAction.entries[RemoteAction.Number1.ordinal + digits.indexOf(key)]
        in numPad -> RemoteAction.entries[RemoteAction.Number1.ordinal + numPad.indexOf(key)]
        else -> null
    }

    /** The percent of the video that a number key goes to: 1 is 10 percent. */
    fun percentOf(action: RemoteAction): Int? =
        if (action.ordinal in RemoteAction.Number1.ordinal..RemoteAction.Number9.ordinal)
            (action.ordinal - RemoteAction.Number1.ordinal + 1) * 10 else null
}
