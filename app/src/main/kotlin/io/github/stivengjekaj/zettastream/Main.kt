package io.github.stivengjekaj.zettastream

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.disk.DiskCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import io.github.stivengjekaj.zettastream.remote.RemoteKeys
import io.github.stivengjekaj.zettastream.iptv.Channel
import io.github.stivengjekaj.zettastream.ui.AppState
import io.github.stivengjekaj.zettastream.ui.LivePlayback
import io.github.stivengjekaj.zettastream.ui.RepeatKeys
import io.github.stivengjekaj.zettastream.ui.Screen
import io.github.stivengjekaj.zettastream.ui.components.FocusReturn
import io.github.stivengjekaj.zettastream.ui.components.RailWidth
import io.github.stivengjekaj.zettastream.ui.components.Toast
import io.github.stivengjekaj.zettastream.ui.components.TvRail
import io.github.stivengjekaj.zettastream.ui.components.focusRing
import io.github.stivengjekaj.zettastream.ui.screens.AutoPlayScreen
import io.github.stivengjekaj.zettastream.ui.screens.CatalogScreen
import io.github.stivengjekaj.zettastream.ui.screens.DetailScreen
import io.github.stivengjekaj.zettastream.ui.screens.EditProfileScreen
import io.github.stivengjekaj.zettastream.ui.screens.HomeRowsScreen
import io.github.stivengjekaj.zettastream.ui.screens.HomeScreen
import io.github.stivengjekaj.zettastream.ui.screens.LibraryScreen
import io.github.stivengjekaj.zettastream.ui.screens.LiveScreen
import io.github.stivengjekaj.zettastream.ui.screens.PlayerScreen
import io.github.stivengjekaj.zettastream.ui.screens.ProfilesScreen
import io.github.stivengjekaj.zettastream.ui.screens.SearchScreen
import io.github.stivengjekaj.zettastream.ui.screens.SettingsScreen
import io.github.stivengjekaj.zettastream.ui.screens.SourcesScreen
import io.github.stivengjekaj.zettastream.ui.screens.StreamsScreen
import io.github.stivengjekaj.zettastream.ui.theme.Background
import io.github.stivengjekaj.zettastream.ui.theme.Corner
import io.github.stivengjekaj.zettastream.ui.theme.ZettaTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okio.Path.Companion.toOkioPath
import java.io.File

fun main() {
    val dirs = AppDirs.current()
    application {
        val container = remember { AppContainer(dirs) }
        // The computer uses the layout of the TV: the icon bar at the left, and the arrow keys move the focus.
        val app = remember { AppState(container, isTv = true) }
        val size = startSize()
        val state = rememberWindowState(size = size, position = startPosition(size))
        // The player asks for the full screen. The window follows it.
        LaunchedEffect(app.fullScreen) {
            state.placement = if (app.fullScreen) WindowPlacement.Fullscreen else WindowPlacement.Floating
        }
        Window(
            onCloseRequest = ::exitApplication,
            state = state,
            title = "ZettaStream",
            icon = painterResource("icon.png"),
            // The player and the screens get each key first. A key that nobody used goes to the app actions.
            onPreviewKeyEvent = { event ->
                (event.nativeKeyEvent as? java.awt.event.KeyEvent)?.let(RepeatKeys::track)
                if (event.type == KeyEventType.KeyDown) app.keyPresses++
                app.keyCapture?.invoke(event) == true
            },
            onKeyEvent = { event ->
                if (event.type == KeyEventType.KeyDown && RemoteKeys.isBack(event.key)) {
                    app.back {}
                    true
                } else {
                    app.onUnhandledKey(event)
                }
            },
        ) {
            window.minimumSize = java.awt.Dimension(800, 520)
            setSingletonImageLoaderFactory { context ->
                ImageLoader.Builder(context)
                    .components { add(OkHttpNetworkFetcherFactory(callFactory = { container.imageHttp })) }
                    .diskCache {
                        DiskCache.Builder()
                            .directory(File(container.cacheDir, "images").toOkioPath())
                            .maxSizeBytes(IMAGE_CACHE_BYTES)
                            .build()
                    }
                    .build()
            }
            ZettaTheme {
                // As on a TV, a control is only as large as it looks, so the focus ring fits it.
                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                    Root(app)
                }
            }
        }
    }
}

@Composable
private fun Root(app: AppState) {
    val focusManager = LocalFocusManager.current
    LaunchedEffect(Unit) {
        app.focusManager = focusManager
        startScreen(System.getProperty("zetta.start"))?.let {
            app.open(it)
            if (System.getProperty("zetta.fullscreen") == "true") app.fullScreen = true
        }
        app.latestVersion = app.container.updates.latestVersion()
    }
    LaunchedEffect(app.toast) { if (app.toast != null) { delay(2500); app.toast = null } }

    val screen = app.current
    val states = rememberSaveableStateHolder()
    // A screen that left the stack loses its saved state. When it opens again, it starts fresh.
    val savedKeys = remember { mutableSetOf<String>() }
    SideEffect {
        val onStack = app.stack.map { it.toString() }.toSet()
        (savedKeys - onStack).forEach(states::removeState)
        savedKeys.retainAll(onStack)
        savedKeys += onStack
    }
    val fullScreen = screen is Screen.Player || screen is Screen.Profiles || screen is Screen.EditProfile
    // After a choice in the icon bar, the new screen takes the focus.
    LaunchedEffect(screen) {
        if (app.focusContentSoon) try {
            app.focusContentSoon = false
            // The item that had the focus was on the screen before.
            // When the old item is gone and nothing has the focus, the new screen takes it. A screen that
            // still loads, such as Live TV, has nothing to focus yet, so this tries again until a key press.
            FocusReturn.last = null
            val keys = app.keyPresses
            withFrameNanos { }
            withFrameNanos { }
            repeat(FOCUS_TRIES) {
                if (app.contentFocused || app.keyPresses != keys) return@LaunchedEffect
                runCatching { app.content.requestFocus() }
                delay(FOCUS_RETRY)
            }
        } finally {
            app.screenChanging = false
        }
    }
    Box(Modifier.fillMaxSize().background(Background)) {
        Column(Modifier.fillMaxSize()) {
            // A new key for each screen, so that a player for the next episode starts fresh.
            // Each screen keeps its scroll positions while it is on the stack, so Back returns to the same place.
            // The screen starts after the icon bar. It remembers the item that had the focus, so
            // Right from the bar goes back to it. Each Left press tells the bar if it can take the focus.
            val rail = !fullScreen
            Box(
                Modifier.weight(1f)
                    .then(if (rail) Modifier.padding(start = RailWidth) else Modifier)
                    .onFocusChanged { app.contentFocused = it.hasFocus }
                    .focusRequester(app.content)
                    .focusRestorer()
                    .focusGroup()
                    .onPreviewKeyEvent { event ->
                        if (rail && event.type == KeyEventType.KeyDown && event.key == Key.DirectionLeft) {
                            app.edgeGuard.onLeft(RepeatKeys.repeat)
                        }
                        false
                    },
            ) {
                key(screen) { states.SaveableStateProvider(screen.toString()) { Content(app, screen) } }
            }
        }
        if (!fullScreen) TvRail(app, screen)
        Toast(app.toast, Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp))
    }

    VpnNotice(app)
}

@Composable
private fun Content(app: AppState, screen: Screen) {
    when (screen) {
        Screen.Home -> HomeScreen(app)
        Screen.Search -> SearchScreen(app)
        Screen.Live -> LiveScreen(app)
        Screen.Library -> LibraryScreen(app)
        Screen.Settings -> SettingsScreen(app)
        Screen.Sources -> SourcesScreen(app)
        Screen.HomeRows -> HomeRowsScreen(app)
        is Screen.Detail -> DetailScreen(app, screen.preview)
        is Screen.Streams -> StreamsScreen(app, screen)
        is Screen.AutoPlay -> AutoPlayScreen(app, screen)
        is Screen.Player -> PlayerScreen(app, screen.playback)
        Screen.Profiles -> ProfilesScreen(app)
        is Screen.Catalog -> CatalogScreen(app, screen.row)
        is Screen.EditProfile -> EditProfileScreen(app, screen.id)
    }
}

/**
 * Asks the user to use a VPN at each start, until they turn the notice off.
 * The app does not check for a VPN and does not stop without one.
 */
@Composable
private fun VpnNotice(app: AppState) {
    val settings by app.container.settings.settings.collectAsState()
    var shown by rememberSaveable { mutableStateOf(false) }
    if (shown || !settings.vpnNotice) return
    val ok = remember { FocusRequester() }
    AlertDialog(
        onDismissRequest = { shown = true },
        title = { Text("Use a VPN") },
        text = {
            Text(
                "Torrent streams connect your computer to other people. They can see your IP address, " +
                    "and in many countries a copyright holder can act against it. Use a VPN that permits P2P. " +
                    "ZettaStream does not check this. You can turn off torrent streams, or this notice, in Settings.",
            )
        },
        confirmButton = {
            TextButton(shape = Corner, onClick = { shown = true }, modifier = Modifier.focusRequester(ok).focusRing()) { Text("OK") }
        },
        dismissButton = {
            TextButton(
                shape = Corner,
                onClick = {
                    shown = true
                    app.container.scope.launch { app.container.settings.update { it.copy(vpnNotice = false) } }
                },
                modifier = Modifier.focusRing(),
            ) { Text("Do not show again") }
        },
    )
    LaunchedEffect(Unit) { runCatching { ok.requestFocus() } }
}

/** A new screen tries this many times to take the focus, [FOCUS_RETRY] ms apart, while it loads. */
private const val FOCUS_TRIES = 40
private const val FOCUS_RETRY = 150L

/** The most disk space for the posters and the art. */
private const val IMAGE_CACHE_BYTES = 256L * 1024 * 1024

/** 1280 by 800, or 90 percent of the free space of the main screen when the screen is smaller. */
private fun startSize(): DpSize {
    val free = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().maximumWindowBounds
    return DpSize(minOf(1280, free.width * 9 / 10).dp, minOf(800, free.height * 9 / 10).dp)
}

/**
 * The middle of the main screen. [Alignment.Center] uses the space of all the screens together,
 * so with two screens the window starts at the edge of one.
 */
private fun startPosition(size: DpSize): WindowPosition {
    val free = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().maximumWindowBounds
    return WindowPosition((free.x + (free.width - size.width.value.toInt()) / 2).dp, (free.y + (free.height - size.height.value.toInt()) / 2).dp)
}

/**
 * A screen to open at the start, for a measurement of the speed: `-Dzetta.start=home` opens Home,
 * and `-Dzetta.start=play:<url>` plays the stream at that link. `-Dzetta.fullscreen=true` also fills
 * the screen. Null for a normal start.
 */
fun startScreen(value: String?): Screen? = when {
    value == null -> null
    value == "home" -> Screen.Home
    value.startsWith("play:") -> Screen.Player(LivePlayback(listOf(Channel("Measurement", value.removePrefix("play:"))), 0))
    else -> null
}
