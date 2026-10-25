package io.github.stivengjekaj.zettastream.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaColorFilter
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.stivengjekaj.zettastream.addon.Display
import io.github.stivengjekaj.zettastream.addon.ListedStream
import io.github.stivengjekaj.zettastream.addon.StreamHealth
import io.github.stivengjekaj.zettastream.addon.StreamInfo
import io.github.stivengjekaj.zettastream.addon.StreamOrder
import io.github.stivengjekaj.zettastream.addon.Video
import io.github.stivengjekaj.zettastream.addon.pickSameSource
import io.github.stivengjekaj.zettastream.diag.Diagnostics
import io.github.stivengjekaj.zettastream.library.Resume
import io.github.stivengjekaj.zettastream.player.Ambient
import io.github.stivengjekaj.zettastream.player.HeaderProxy
import io.github.stivengjekaj.zettastream.player.ColourMatrix
import io.github.stivengjekaj.zettastream.player.PlayerListener
import io.github.stivengjekaj.zettastream.player.PlayerState
import io.github.stivengjekaj.zettastream.player.Timing
import io.github.stivengjekaj.zettastream.player.VideoFilter
import io.github.stivengjekaj.zettastream.player.VlcOptions
import io.github.stivengjekaj.zettastream.player.VlcPlayer
import io.github.stivengjekaj.zettastream.remote.RemoteAction
import io.github.stivengjekaj.zettastream.remote.RemoteKeys
import io.github.stivengjekaj.zettastream.settings.SideBars
import io.github.stivengjekaj.zettastream.settings.SubtitleBackground
import io.github.stivengjekaj.zettastream.settings.SubtitleColor
import io.github.stivengjekaj.zettastream.settings.SubtitleEdge
import io.github.stivengjekaj.zettastream.settings.SubtitleFont
import io.github.stivengjekaj.zettastream.settings.SubtitleSize
import io.github.stivengjekaj.zettastream.settings.ViewerSettings
import io.github.stivengjekaj.zettastream.skip.Skip
import io.github.stivengjekaj.zettastream.skip.SkipAction
import io.github.stivengjekaj.zettastream.skip.SkipKind
import io.github.stivengjekaj.zettastream.skip.SkipRange
import io.github.stivengjekaj.zettastream.ui.AppState
import io.github.stivengjekaj.zettastream.ui.Lite
import io.github.stivengjekaj.zettastream.ui.LivePlayback
import io.github.stivengjekaj.zettastream.ui.Playback
import io.github.stivengjekaj.zettastream.ui.Screen
import io.github.stivengjekaj.zettastream.ui.VideoPlayback
import io.github.stivengjekaj.zettastream.ui.components.FilterOverlay
import io.github.stivengjekaj.zettastream.ui.components.argbImage
import io.github.stivengjekaj.zettastream.ui.nativeRepeat
import io.github.stivengjekaj.zettastream.ui.seasonEpisode
import io.github.stivengjekaj.zettastream.ui.theme.Accent
import io.github.stivengjekaj.zettastream.ui.theme.Corner
import io.github.stivengjekaj.zettastream.ui.theme.OnAccent
import io.github.stivengjekaj.zettastream.ui.theme.Outline
import io.github.stivengjekaj.zettastream.ui.theme.TextPrimary
import io.github.stivengjekaj.zettastream.ui.theme.TextSecondary
import io.github.stivengjekaj.zettastream.ui.torrentSource
import io.github.stivengjekaj.zettastream.ui.videoPlayback
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private const val SEEK_STEP = 10_000L
private const val SEEK_FAST = 30_000L
private const val CONFIRM_WINDOW = 3_000L
private const val COUNTDOWN = 10_000L
private const val LABEL_TIME = 8_000L
private const val PREPARE_AHEAD = 60_000L
private const val VOLUME_STEP = 10

/** A key held this long is a long press. */
private const val LONG_PRESS_MS = 500L

/** The wait after a change of the subtitle style, before the player starts again with it. */
private const val STYLE_SETTLE = 800L

/** The parts of the settings that VLC needs when it starts. A change of one of them starts a new player. */
private fun styleKey(v: ViewerSettings) = listOf(v.subtitleSize, v.subtitleColor, v.subtitleBackground, v.subtitleFont, v.subtitleEdge)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PlayerScreen(app: AppState, playback: Playback) {
    VlcPlayer.missing?.let { reason ->
        Box(Modifier.fillMaxSize().background(Color.Black).padding(48.dp), contentAlignment = Alignment.Center) {
            Text(reason, color = TextPrimary, fontSize = 20.sp)
        }
        return
    }
    val c = app.container
    val viewer by c.settings.settings.collectAsState()
    val os = remember { System.getProperty("os.name") }
    // The subtitle delay is for this video only. The audio delay stays, because it belongs to the sound system.
    val timing = remember { Timing().apply { audioDelayMs = c.settings.settings.value.audioDelayMs } }
    var subtitleDelay by remember { mutableLongStateOf(0L) }
    var channelIndex by remember { mutableIntStateOf((playback as? LivePlayback)?.index ?: 0) }
    var overlayUntil by remember { mutableLongStateOf(System.currentTimeMillis() + 5000) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var buffering by remember { mutableStateOf(true) }
    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(-1L) }
    var prompt by remember { mutableStateOf<String?>(null) }
    var torrentText by remember { mutableStateOf<String?>(null) }
    var optionsOpen by remember { mutableStateOf(false) }
    var okHeld by remember { mutableStateOf(false) }
    var okDownAt by remember { mutableLongStateOf(0L) }
    var skips by remember { mutableStateOf(emptyList<SkipRange>()) }
    val autoSkipped = remember { mutableSetOf<Long>() }
    var countdownEnds by remember { mutableStateOf<Long?>(null) }
    var retries by remember { mutableIntStateOf(0) }
    // The next episode, found in the last minutes of this one: its video ID, and its playback or null.
    var preparedNext by remember { mutableStateOf<Pair<String, VideoPlayback?>?>(null) }
    // True after the first frame plays. Before it, a failed stream gives its place to the next best one.
    var everReady by remember { mutableStateOf(false) }
    // The saved position. Another source can be shorter, so the player checks it when the length is known.
    var resumeAt by remember { mutableLongStateOf(0L) }
    // The furthest position where the stream stopped with an error.
    var faultAt by remember { mutableLongStateOf(0L) }
    val labelUntil = remember { System.currentTimeMillis() + LABEL_TIME }
    var countdownCancelled by remember { mutableStateOf(false) }
    var countdownLeft by remember { mutableIntStateOf(0) }
    var optionsRow by remember { mutableIntStateOf(0) }
    var tracksVersion by remember { mutableIntStateOf(0) }
    var pendingStep by remember { mutableIntStateOf(0) }
    var pendingAt by remember { mutableLongStateOf(0L) }
    var firstSubtitleChoice by remember { mutableStateOf(false) }
    val live by c.live.live.collectAsState()

    // The subtitle files of the addons, with labels, in the order of the settings.
    val subtitleFiles = remember(playback) {
        val subs = (playback as? VideoPlayback)?.subtitles.orEmpty()
        subtitleLabels(arrangeSubtitles(subs, c.settings.settings.value.subtitleLanguage)).map { (sub, label) -> sub.url to label }
    }

    // The player calls the newest handlers of the screen. The screen sets them below, at each draw.
    val events = remember { PlayerEvents() }
    val player = remember { VlcPlayer(VlcOptions.player(c.settings.settings.value, os), events) }

    val title: String
    val subtitle: String
    when (playback) {
        is VideoPlayback -> { title = playback.meta.name; subtitle = if (playback.label != playback.meta.name) playback.label else "" }
        is LivePlayback -> {
            val ch = playback.channels[channelIndex]
            title = ch.name
            val (now, next) = live.guide.nowAndNext(ch.tvgId, System.currentTimeMillis())
            subtitle = listOfNotNull(now?.let { "Now: ${it.title}" }, next?.let { "Next: ${it.title}" }).joinToString("   ")
        }
    }

    fun healthKey(p: VideoPlayback) = StreamHealth.key(p.addonUrl, p.url, p.torrent?.infoHash, p.torrent?.fileIdx)

    /** Marks this stream as one that did not start, then plays the next best one. False when no stream is left. */
    fun tryNext(midStream: Boolean = false): Boolean {
        val p = playback as? VideoPlayback ?: return false
        c.scope.launch { c.health.failed(healthKey(p), p.addonUrl.orEmpty()) }
        val next = p.fallbacks.firstOrNull() ?: return false
        val following = videoPlayback(p.meta, p.videoId, p.label, p.episodes, next, p.subtitles, p.fallbacks.drop(1))
        Diagnostics.log("Player", "${p.sourceLabel} ${if (midStream) "stopped" else "did not start"}, next: ${following.sourceLabel}")
        app.toast = if (midStream) "That stream stopped. Going on with ${following.sourceLabel}" else "That stream did not start. Trying ${following.sourceLabel}"
        app.replace(Screen.Player(following))
        return true
    }

    fun show(text: String? = null) {
        overlayUntil = System.currentTimeMillis() + 4000
        if (text != null) message = text
    }

    fun load(url: String, headers: Map<String, String>, startAt: Long) {
        error = null
        Diagnostics.log("Player", "load ${(playback as? VideoPlayback)?.sourceLabel ?: "channel"} from ${url.substringBefore('?').take(100)}, start at $startAt")
        resumeAt = startAt
        everReady = false
        firstSubtitleChoice = false
        // A header that VLC cannot send goes through the local proxy.
        val source = if (HeaderProxy.needed(headers)) c.proxy.url(url, headers) else url
        player.load(source, VlcOptions.media(headers, (playback as? VideoPlayback)?.torrent != null, c.settings.settings.value), startAt)
    }

    // Loads the video, or the channel when the user changes it.
    LaunchedEffect(channelIndex) {
        when (playback) {
            is VideoPlayback -> {
                val saved = c.library.progress(playback.videoId)
                val startAt = saved?.takeIf { !it.isFinished }?.position ?: 0
                val torrent = playback.torrent
                if (torrent == null) {
                    load(playback.url, playback.headers, startAt)
                } else {
                    // The engine first gets the torrent information from peers, then serves the file locally.
                    torrentText = "Finding peers for the torrent"
                    val (season, episode) = seasonEpisode(playback.videoId)
                    runCatching {
                        c.torrents.open(torrent.infoHash, torrent.sources, torrent.fileIdx, torrent.name, torrent.filename, season, episode)
                    }
                        .onSuccess { Diagnostics.log("Player", "torrent url=$it"); load(it, emptyMap(), startAt) }
                        .onFailure { if (!tryNext()) error = "This torrent does not start (${it.message}). Press S or Esc to choose another source." }
                }
            }
            is LivePlayback -> playback.channels[channelIndex].let { load(it.url, it.headers, 0) }
        }
    }

    fun saveProgress() {
        // A stream that never played has no position of the viewer. Its end must not mark the video as watched.
        if (playback !is VideoPlayback || !everReady) return
        val d = player.length
        if (d <= 0) return
        val p = player.time
        c.scope.launch { c.library.saveProgress(playback.videoId, playback.meta, playback.label, p, d) }
    }

    // A stream that played at once has no list under it. Then the list takes the place of the player.
    fun chooseSource() {
        saveProgress()
        val below = app.stack.getOrNull(app.stack.lastIndex - 1)
        if (playback !is VideoPlayback || (below is Screen.Streams && below.videoId == playback.videoId)) app.back {}
        else app.replace(Screen.Streams(playback.meta, playback.videoId, playback.label, playback.episodes))
    }

    LaunchedEffect(Unit) {
        while (true) {
            position = player.time
            duration = player.length
            delay(500)
            if (player.isPlaying && System.currentTimeMillis() % 10_000 < 500) saveProgress()
            if (retries > 0 && player.time > faultAt + PlayerErrors.RECOVERED_MS) retries = 0
        }
    }

    // While a torrent loads, show its peers and speed.
    LaunchedEffect(Unit) {
        val hash = (playback as? VideoPlayback)?.torrent?.infoHash ?: return@LaunchedEffect
        while (true) {
            withContext(Dispatchers.IO) { c.torrents.state(hash) }?.let { st ->
                torrentText = "Torrent: ${st.peers} peers, %.1f MB/s, %s of %s".format(
                    st.downloadRate / 1_000_000f, StreamInfo.formatSize(st.fileDone), StreamInfo.formatSize(st.fileSize),
                )
            }
            delay(1000)
        }
    }

    // Get the opening and ending times when the length of the episode is known.
    LaunchedEffect(duration > 0) {
        val video = playback as? VideoPlayback ?: return@LaunchedEffect
        if (duration > 0) skips = c.skipTimes.forVideo(video.videoId, duration)
    }

    val hasNext = (playback as? VideoPlayback)?.let { v ->
        val i = v.episodes.indexOfFirst { it.id == v.videoId }
        i >= 0 && i < v.episodes.lastIndex
    } ?: false

    fun markWatched() {
        val video = playback as? VideoPlayback ?: return
        c.scope.launch { c.library.markWatched(video.videoId) }
    }

    /** J: go to the end of the opening, ending, or recap. With no times, jump 85 seconds. */
    fun skip() {
        when (val a = Skip.action(skips, player.time)) {
            is SkipAction.SeekTo -> {
                if (a.kind == SkipKind.Ending) markWatched()
                player.seekTo(a.position)
                show(when (a.kind) { SkipKind.Opening -> "Skipped the opening"; SkipKind.Ending -> "Skipped the ending"; SkipKind.Recap -> "Skipped the recap" })
            }
            is SkipAction.Jump -> { player.seekTo(player.time + a.by); show("Skipped 85 seconds") }
        }
    }

    fun playPause() { if (player.isPlaying) player.pause() else player.play() }

    fun seekBy(ms: Long) {
        if (playback is LivePlayback) return
        val to = (player.time + ms).coerceAtLeast(0)
        player.seekTo(if (duration > 0) to.coerceAtMost(duration - 1000) else to)
        position = to
    }

    fun cycleSubtitles() {
        val choices = TrackChoices.subtitles(player, subtitleFiles)
        if (choices.size == 1) { show("No subtitles"); return }
        val next = choices[(TrackChoices.currentSubtitle(player, choices) + 1) % choices.size]
        TrackChoices.selectSubtitle(player, next)
        tracksVersion++
        show("Subtitles: ${next.label}")
    }

    fun cycleAudio() {
        val choices = TrackChoices.audio(player)
        if (choices.size < 2) { show("Only one audio track"); return }
        val next = choices[(TrackChoices.currentAudio(player, choices) + 1) % choices.size]
        TrackChoices.selectAudio(player, next)
        tracksVersion++
        show("Audio: ${next.label}")
    }

    fun changeVolume(step: Int) {
        player.volume = player.volume + step
        show("Volume ${player.volume}%")
    }

    /** The next episode from the same source and quality. Null when that source has no match. */
    suspend fun sameSourcePlayback(target: Video, label: String): VideoPlayback? {
        val p = playback as? VideoPlayback ?: return null
        val addonUrl = p.addonUrl ?: return null
        val type = p.meta.type
        val stream = c.addons.streamsFrom(addonUrl, type, target.id, withTorrents = c.settings.settings.value.showTorrents)
            ?.let { pickSameSource(it, p.bingeGroup, p.streamName, p.streamInfo, p.torrent != null) } ?: return null
        val subtitles = withTimeoutOrNull(4000) { c.addons.subtitles(type, target.id, Display.imdbAlias(p.meta, target.id, p.episodes)) }.orEmpty()
        return p.copy(
            videoId = target.id,
            label = label,
            url = stream.url.orEmpty(),
            torrent = stream.torrentSource(),
            headers = stream.requestHeaders,
            subtitles = (stream.subtitles + subtitles).distinctBy { it.url },
            bingeGroup = stream.behaviorHints?.bingeGroup ?: p.bingeGroup,
            streamName = stream.name ?: p.streamName,
            streamInfo = StreamInfo.of(stream),
            sourceLabel = c.addons.addons.value.addons.firstOrNull { it.manifestUrl == addonUrl }
                ?.let { StreamOrder.shortLabel(ListedStream(it, stream, StreamInfo.of(stream))) },
            fallbacks = emptyList(),
        )
    }

    fun changeEpisode(step: Int) {
        when (playback) {
            is LivePlayback -> {
                channelIndex = (channelIndex + step).mod(playback.channels.size)
                show()
            }
            is VideoPlayback -> {
                val index = playback.episodes.indexOfFirst { it.id == playback.videoId }
                val target = playback.episodes.getOrNull(index + step)
                if (index < 0 || target == null) { show(if (step > 0) "This is the last episode" else "This is the first episode"); return }
                saveProgress()
                val label = episodeLabel(target)
                val findBest = Screen.AutoPlay(playback.meta, target.id, label, playback.episodes)
                // The next episode was found before the end of this one, so it starts at once.
                val ready = preparedNext?.takeIf { it.first == target.id }
                if (ready != null) {
                    app.replace(ready.second?.let { Screen.Player(it) } ?: findBest)
                    return
                }
                show("Loading $label")
                if (playback.addonUrl == null) { app.replace(findBest); return }
                // Play the next episode from the same source, with no stop at the list of streams.
                c.scope.launch { app.replace(sameSourcePlayback(target, label)?.let { Screen.Player(it) } ?: findBest) }
            }
        }
    }

    /**
     * The first press of the next or previous key only shows a prompt. A second press of
     * the same key within three seconds changes the episode or the channel.
     */
    fun channelPress(step: Int) {
        if (!viewer.confirmChannel) { changeEpisode(step); return }
        val now = System.currentTimeMillis()
        if (pendingStep == step && now - pendingAt < CONFIRM_WINDOW) {
            pendingStep = 0
            changeEpisode(step)
            return
        }
        pendingStep = step
        pendingAt = now
        val what = when (playback) {
            is LivePlayback -> if (step > 0) "the next channel" else "the previous channel"
            is VideoPlayback -> if (step > 0) "the next episode" else "the previous episode"
        }
        prompt = "Press again for $what"
    }

    // Auto-skip and the "Next episode" countdown follow the position.
    LaunchedEffect(position) {
        if (playback !is VideoPlayback) return@LaunchedEffect
        if (viewer.autoSkipIntro) {
            Skip.autoSkip(skips, position, autoSkipped)?.let { range ->
                autoSkipped += range.start
                player.seekTo(range.end)
                show(if (range.kind == SkipKind.Recap) "Skipped the recap" else "Skipped the opening")
            }
        }
        val start = Skip.countdownStart(skips, duration)
        if (hasNext && viewer.autoplayNext && !countdownCancelled && countdownEnds == null && start != null && position >= start) {
            countdownEnds = System.currentTimeMillis() + COUNTDOWN
        }
        // Going back before the start of the countdown stops it.
        if (countdownEnds != null && start != null && position < start) countdownEnds = null
    }

    // About a minute before the countdown, find the next episode, so that it starts at once.
    val nextDue = playback is VideoPlayback && hasNext && playback.addonUrl != null &&
        Skip.countdownStart(skips, duration)?.let { position >= it - PREPARE_AHEAD } == true
    LaunchedEffect(nextDue) {
        val p = playback as? VideoPlayback ?: return@LaunchedEffect
        if (!nextDue || preparedNext != null) return@LaunchedEffect
        val target = p.episodes.getOrNull(p.episodes.indexOfFirst { it.id == p.videoId } + 1) ?: return@LaunchedEffect
        preparedNext = target.id to runCatching { sameSourcePlayback(target, episodeLabel(target)) }.getOrNull()
        Diagnostics.log("Player", "prepared next ${target.id}: ${preparedNext?.second?.sourceLabel ?: "no match, the app will search"}")
    }

    LaunchedEffect(countdownEnds) {
        val ends = countdownEnds ?: return@LaunchedEffect
        while (true) {
            val left = ends - System.currentTimeMillis()
            countdownLeft = ((left + 999) / 1000).toInt().coerceAtLeast(0)
            if (left <= 0) break
            delay(250)
        }
        countdownEnds = null
        countdownCancelled = true
        markWatched()
        changeEpisode(1)
    }

    fun optionRows(): List<OptionRow> {
        tracksVersion.let { } // Read, so that the rows change when the tracks change.
        val subs = TrackChoices.subtitles(player, subtitleFiles)
        val subIndex = TrackChoices.currentSubtitle(player, subs)
        val audio = TrackChoices.audio(player)
        val audioIndex = TrackChoices.currentAudio(player, audio)
        fun pickSub(step: Int) { TrackChoices.selectSubtitle(player, subs[(subIndex + step).mod(subs.size)]); tracksVersion++ }
        fun pickAudio(step: Int) { if (audio.isNotEmpty()) { TrackChoices.selectAudio(player, audio[(audioIndex + step).mod(audio.size)]); tracksVersion++ } }
        // A style change goes to the settings. The effect below applies it.
        fun <T> cycle(options: List<T>, current: T, step: Int, change: (ViewerSettings, T) -> ViewerSettings) {
            val next = options[(options.indexOf(current) + step).mod(options.size)]
            c.scope.launch { c.settings.update { change(it, next) } }
        }
        fun size(step: Int) = cycle(SubtitleSize.entries, viewer.subtitleSize, step) { v, x -> v.copy(subtitleSize = x) }
        val rows = mutableListOf(
            OptionRow("Subtitles", subs.getOrNull(subIndex)?.label ?: "Off", { pickSub(-1) }, { pickSub(1) }),
            OptionRow("Audio", audio.getOrNull(audioIndex)?.label ?: "One track", { pickAudio(-1) }, { pickAudio(1) }),
            OptionRow("Subtitle size", viewer.subtitleSize.label, { size(-1) }, { size(1) }),
            OptionRow("Text color", viewer.subtitleColor.label,
                { cycle(SubtitleColor.entries, viewer.subtitleColor, -1) { v, x -> v.copy(subtitleColor = x) } },
                { cycle(SubtitleColor.entries, viewer.subtitleColor, 1) { v, x -> v.copy(subtitleColor = x) } }),
            OptionRow("Background", viewer.subtitleBackground.label,
                { cycle(SubtitleBackground.entries, viewer.subtitleBackground, -1) { v, x -> v.copy(subtitleBackground = x) } },
                { cycle(SubtitleBackground.entries, viewer.subtitleBackground, 1) { v, x -> v.copy(subtitleBackground = x) } }),
            OptionRow("Font", viewer.subtitleFont.label,
                { cycle(SubtitleFont.entries, viewer.subtitleFont, -1) { v, x -> v.copy(subtitleFont = x) } },
                { cycle(SubtitleFont.entries, viewer.subtitleFont, 1) { v, x -> v.copy(subtitleFont = x) } }),
            OptionRow("Edge", viewer.subtitleEdge.label,
                { cycle(SubtitleEdge.entries, viewer.subtitleEdge, -1) { v, x -> v.copy(subtitleEdge = x) } },
                { cycle(SubtitleEdge.entries, viewer.subtitleEdge, 1) { v, x -> v.copy(subtitleEdge = x) } }),
            OptionRow("Filter", viewer.videoFilter.label,
                { cycle(VideoFilter.entries, viewer.videoFilter, -1) { v, x -> v.copy(videoFilter = x) } },
                { cycle(VideoFilter.entries, viewer.videoFilter, 1) { v, x -> v.copy(videoFilter = x) } }),
            OptionRow("Side bars", viewer.sideBars.label + if (Lite.on && viewer.sideBars == SideBars.Ambient) " (black in Lite mode)" else "",
                { cycle(SideBars.entries, viewer.sideBars, -1) { v, x -> v.copy(sideBars = x) } },
                { cycle(SideBars.entries, viewer.sideBars, 1) { v, x -> v.copy(sideBars = x) } }),
        )
        if (playback is LivePlayback) rows += OptionRow("Channel", "Previous  /  Next", { changeEpisode(-1) }, { changeEpisode(1) })
        fun shiftSubtitles(direction: Int) {
            subtitleDelay = Timing.step(subtitleDelay, direction, Timing.SUBTITLE_STEP, Timing.SUBTITLE_LIMIT)
            timing.subtitleDelayMs = subtitleDelay
            player.setSubtitleDelay(subtitleDelay)
        }
        fun shiftAudio(direction: Int) {
            val next = Timing.step(viewer.audioDelayMs, direction, Timing.AUDIO_STEP, Timing.AUDIO_LIMIT)
            timing.audioDelayMs = next
            player.setAudioDelay(next)
            c.scope.launch { c.settings.update { it.copy(audioDelayMs = next) } }
        }
        rows.add(1, OptionRow("Subtitle delay", Timing.label(subtitleDelay), { shiftSubtitles(-1) }, { shiftSubtitles(1) }))
        rows.add(3, OptionRow("Audio delay", Timing.label(viewer.audioDelayMs), { shiftAudio(-1) }, { shiftAudio(1) }))
        return rows
    }

    fun openOptions() {
        optionsRow = 0
        optionsOpen = true
    }

    /** Keys for the options panel while it is open. */
    fun onOptionsKey(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown) return true
        val enter = event.key == Key.Enter || event.key == Key.NumPadEnter
        // A held Enter repeats. Only its first press counts, so that the long press that opened the panel does not select.
        if (enter && event.nativeRepeat) return true
        val rows = optionRows()
        when (event.key) {
            Key.Escape, Key.Menu, Key.Zero, Key.NumPad0 -> optionsOpen = false
            Key.DirectionUp -> optionsRow = (optionsRow - 1).coerceAtLeast(0)
            Key.DirectionDown -> optionsRow = (optionsRow + 1).coerceAtMost(rows.lastIndex)
            Key.DirectionLeft -> rows.getOrNull(optionsRow)?.onPrevious?.invoke()
            Key.DirectionRight -> rows.getOrNull(optionsRow)?.onNext?.invoke()
            Key.Enter, Key.NumPadEnter -> rows.getOrNull(optionsRow)?.let { r -> r.onSelect?.let { optionsOpen = false; it() } ?: r.onNext() }
        }
        return true
    }

    fun onKey(event: KeyEvent): Boolean {
        if (event.isCtrlPressed || event.isMetaPressed || event.isAltPressed) return false
        if (optionsOpen) return onOptionsKey(event)
        val down = event.type == KeyEventType.KeyDown
        if (down && (event.key == Key.Menu || event.key == Key.Zero || event.key == Key.NumPad0 || event.key == Key.O)) {
            openOptions()
            return true
        }
        // While the countdown runs, Enter plays the next episode now and Esc stops the countdown.
        if (countdownEnds != null && down) {
            when (event.key) {
                Key.Enter, Key.NumPadEnter -> {
                    // The key comes up later. Mark it as used, so that it does not also pause.
                    okHeld = true
                    countdownEnds = System.currentTimeMillis(); return true
                }
                Key.Escape -> { countdownEnds = null; countdownCancelled = true; return true }
            }
        }
        if (event.key == Key.Escape) {
            // Esc leaves the full screen first, as in each video player.
            if (down && app.fullScreen) { app.fullScreen = false; return true }
            return false
        }
        val isOk = event.key == Key.Enter || event.key == Key.NumPadEnter
        // Enter acts when the key comes up, so that holding it can open the options instead.
        if (isOk) {
            when {
                down && !event.nativeRepeat -> { okHeld = false; okDownAt = System.currentTimeMillis() }
                down && !okHeld && System.currentTimeMillis() - okDownAt >= LONG_PRESS_MS -> { okHeld = true; openOptions() }
                !down && !okHeld -> {
                    // While a skip prompt shows, Enter skips, as on the large streaming services.
                    if (Skip.current(skips, player.time) != null) skip() else playPause()
                    show()
                }
            }
            return true
        }
        if (!down) return true
        val isLive = playback is LivePlayback
        when (event.key) {
            Key.DirectionLeft, Key.MediaRewind -> { seekBy(-(if (event.nativeRepeat) SEEK_FAST else SEEK_STEP)); show(); return true }
            Key.DirectionRight, Key.MediaFastForward -> { seekBy(if (event.nativeRepeat) SEEK_FAST else SEEK_STEP); show(); return true }
            Key.DirectionUp -> { changeVolume(VOLUME_STEP); return true }
            Key.DirectionDown -> { changeVolume(-VOLUME_STEP); return true }
            Key.M -> { player.volume = if (player.volume == 0) 100 else 0; show(if (player.volume == 0) "Sound off" else "Sound on"); return true }
        }
        val action = RemoteKeys.player(event.key) ?: return true
        if (event.nativeRepeat) return true
        when (action) {
            RemoteAction.PlayPause -> playPause()
            RemoteAction.Play -> player.play()
            RemoteAction.Pause -> player.pause()
            RemoteAction.Next -> { channelPress(1); return true }
            RemoteAction.Previous -> { channelPress(-1); return true }
            RemoteAction.Subtitles -> cycleSubtitles()
            RemoteAction.AudioTrack -> cycleAudio()
            RemoteAction.SkipIntro -> if (!isLive) skip()
            RemoteAction.Info -> show()
            RemoteAction.Sources -> chooseSource()
            RemoteAction.FullScreen -> app.fullScreen = !app.fullScreen
            else -> RemoteKeys.percentOf(action)?.let { pct ->
                if (!isLive && player.length > 0) { player.seekTo(player.length * pct / 100); show("$pct%") }
            }
        }
        show()
        return true
    }

    events.onError = error@{
        Diagnostics.log("Player", "error at ${player.time} of ${player.length}")
        if (!everReady && tryNext()) return@error
        if (playback is VideoPlayback && everReady) {
            val at = maxOf(player.time, position)
            faultAt = maxOf(faultAt, at)
            when (PlayerErrors.midStream(retries, playback.fallbacks.isNotEmpty())) {
                PlayerErrors.MidStream.Reconnect -> { retries++; show("Reconnecting"); player.reload(at); return@error }
                PlayerErrors.MidStream.SkipAhead -> { retries++; show("Skipping damaged data"); player.reload(at + PlayerErrors.SKIP_MS); return@error }
                // The progress is saved first, so the next source starts at the same position.
                PlayerErrors.MidStream.NextSource -> { saveProgress(); if (tryNext(midStream = true)) return@error }
                PlayerErrors.MidStream.Stop -> Unit
            }
        } else if (PlayerErrors.shouldRetry(retries)) {
            retries++
            show("Reconnecting")
            player.reload()
            return@error
        }
        error = (if (everReady) PlayerErrors.MID_STREAM else PlayerErrors.NO_START) + " " +
            if (playback is LivePlayback) "Press N or P for another channel." else "Press S or Esc to choose another source."
    }

    events.onState = state@{ state ->
        Diagnostics.log("Player", "state=$state pos=${player.time} dur=${player.length}")
        // A saved position past the end of this source starts the video from the beginning.
        if (!everReady && resumeAt > 0 && player.length > 0 && !Resume.fits(resumeAt, player.length)) {
            resumeAt = 0
            player.seekTo(0)
            return@state
        }
        buffering = state == PlayerState.Buffering
        if (state == PlayerState.Ready) {
            if (!everReady && playback is VideoPlayback) c.scope.launch { c.health.played(healthKey(playback), playback.addonUrl.orEmpty()) }
            // A reconnect that is ready for a moment and fails at the same place is not a recovery.
            if (!everReady) retries = 0
            everReady = true
            // A new start of the stream forgets the delays, so give them again.
            player.setSubtitleDelay(timing.subtitleDelayMs)
            player.setAudioDelay(timing.audioDelayMs)
            if (!firstSubtitleChoice) {
                firstSubtitleChoice = true
                // The settings choose the first subtitles: a track of the stream in the language, or else the first file of the addons.
                val settings = c.settings.settings.value
                when {
                    !settings.subtitlesOn -> player.subtitlesOff()
                    player.subtitleTrack() < 0 -> subtitleFiles.firstOrNull()?.let { player.addSubtitle(it.first) }
                }
            }
        }
        if (state == PlayerState.Ended && !everReady) {
            // VLC ends a stream that it cannot open with no error. It counts as a stream that does not start.
            events.onError()
            return@state
        }
        if (state == PlayerState.Ended && playback is VideoPlayback) {
            saveProgress()
            if (c.settings.settings.value.autoplayNext && !countdownCancelled) {
                countdownEnds = null
                countdownCancelled = true
                changeEpisode(1)
            }
        }
    }

    events.onPlaying = { playing = it }
    events.onTracksChanged = { tracksVersion++ }

    DisposableEffect(Unit) {
        app.keyCapture = ::onKey
        onDispose {
            app.keyCapture = null
            app.fullScreen = false
            saveProgress()
            (playback as? VideoPlayback)?.torrent?.let { c.torrents.close(it.infoHash) }
            player.release()
        }
    }

    // A new subtitle style starts the player again at the same position. While the viewer goes
    // through the choices, only the last one restarts the video.
    var styleSet by remember { mutableStateOf(false) }
    LaunchedEffect(styleKey(viewer)) {
        if (!styleSet) { styleSet = true; return@LaunchedEffect }
        delay(STYLE_SETTLE)
        Diagnostics.log("Player", "new subtitle style, restart at ${player.time}")
        player.restart(VlcOptions.player(c.settings.settings.value, os))
    }

    LaunchedEffect(message) { if (message != null) { delay(2500); message = null } }
    LaunchedEffect(prompt, pendingAt) { if (prompt != null) { delay(CONFIRM_WINDOW); prompt = null; pendingStep = 0 } }
    // The overlay goes away by itself. This makes the screen draw again when its time ends.
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(overlayUntil) { delay((overlayUntil - System.currentTimeMillis()).coerceAtLeast(0) + 50); tick++ }

    tick.let { }
    val now = System.currentTimeMillis()
    val overlay = now < overlayUntil || !playing || error != null

    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color.Black)
            // The mouse shows the controls, as a key does.
            .onPointerEvent(PointerEventType.Move) { show() }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { if (optionsOpen) optionsOpen = false else { playPause(); show() } },
                    onDoubleTap = { app.fullScreen = !app.fullScreen },
                )
            },
    ) {
        val screenW = constraints.maxWidth
        val screenH = constraints.maxHeight
        // The ambient fill is behind the video, so it shows only in the bars. Lite mode leaves the bars black.
        if (viewer.sideBars == SideBars.Ambient && !Lite.on) AmbientFill(player, screenW, screenH)
        VideoSurface(player, stretch = viewer.sideBars == SideBars.Stretch, colorFilter = colourFilter(viewer.videoFilter))
        FilterOverlay(viewer.videoFilter)
        // The stream that plays: at the start, and each time the overlay shows.
        val sourceLabel = (playback as? VideoPlayback)?.sourceLabel
        if (sourceLabel != null && (now < labelUntil || overlay)) {
            Text(
                sourceLabel, color = TextPrimary, fontSize = 15.sp,
                modifier = Modifier.align(Alignment.TopStart).padding(24.dp).clip(Corner)
                    .background(Color.Black.copy(alpha = 0.6f)).padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
        if (buffering && error == null) {
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Accent)
                torrentText?.let { Text(it, color = TextSecondary, fontSize = 15.sp, modifier = Modifier.padding(top = 16.dp)) }
            }
        }
        if (overlay) {
            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))))
                    .padding(horizontal = 48.dp, vertical = 28.dp),
            ) {
                Text(title, color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                if (subtitle.isNotBlank()) Text(subtitle, color = TextSecondary, fontSize = 16.sp)
                error?.let { Text(it, color = Color(0xFFFF8A8A), fontSize = 16.sp, modifier = Modifier.padding(top = 8.dp)) }
                if (playback is VideoPlayback && duration > 0) {
                    Spacer(Modifier.height(14.dp))
                    SeekBar(position, duration) { player.seekTo(it); position = it; show() }
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        Text(formatTime(position), color = TextSecondary, fontSize = 14.sp)
                        Spacer(Modifier.weight(1f))
                        Text(formatTime(duration), color = TextSecondary, fontSize = 14.sp)
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ControlButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back") { app.back {} }
                    if (playback is VideoPlayback) ControlButton(Icons.Rounded.Replay10, "Back 10 seconds") { seekBy(-SEEK_STEP); show() }
                    ControlButton(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (playing) "Pause" else "Play") { playPause(); show() }
                    if (playback is VideoPlayback) ControlButton(Icons.Rounded.Forward10, "Forward 10 seconds") { seekBy(SEEK_STEP); show() }
                    if (playback is LivePlayback || hasNext) {
                        ControlButton(Icons.Rounded.SkipPrevious, "Previous") { changeEpisode(-1) }
                        ControlButton(Icons.Rounded.SkipNext, "Next") { changeEpisode(1) }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (playback is LivePlayback) "N and P: channel   O: options   F: full screen"
                        else "Space: pause   Arrows: 10 s and volume   1 to 9: jump   O: options   F: full screen",
                        color = TextSecondary, fontSize = 13.sp,
                    )
                    ControlButton(Icons.Rounded.Settings, "Options") { openOptions() }
                    ControlButton(if (app.fullScreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen, "Full screen") {
                        app.fullScreen = !app.fullScreen
                    }
                }
            }
        }
        if (countdownEnds != null) {
            Column(
                Modifier.align(Alignment.BottomEnd).padding(end = 48.dp, bottom = 180.dp)
                    .clip(Corner).background(Color.Black.copy(alpha = 0.85f)).border(1.dp, Outline, Corner)
                    .clickable { countdownEnds = System.currentTimeMillis() }.padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Text("Next episode in $countdownLeft s", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("Enter or click: play now   Esc: stay", color = TextSecondary, fontSize = 13.sp)
            }
        } else Skip.current(skips, position)?.let { range ->
            val label = when (range.kind) { SkipKind.Opening -> "Skip intro"; SkipKind.Ending -> "Skip ending"; SkipKind.Recap -> "Skip recap" }
            Text(
                "$label: press Enter",
                color = OnAccent, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 48.dp, bottom = 180.dp)
                    .clip(Corner).background(Accent).clickable { skip() }.padding(horizontal = 18.dp, vertical = 10.dp),
            )
        }
        if (optionsOpen) {
            PlayerOptionsPanel(optionRows(), optionsRow, Modifier.align(Alignment.CenterEnd)) { optionsRow = it }
        }
        prompt?.let {
            Text(
                it, color = TextSecondary, fontSize = 15.sp,
                modifier = Modifier.align(Alignment.TopStart).padding(32.dp)
                    .background(Color.Black.copy(alpha = 0.55f)).padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
        message?.let {
            Text(
                it, color = TextPrimary, fontSize = 20.sp,
                modifier = Modifier.align(Alignment.TopEnd).padding(32.dp)
                    .background(Color.Black.copy(alpha = 0.7f)).padding(horizontal = 18.dp, vertical = 10.dp),
            )
        }
    }
}

/** Gives the events of the player to the handlers that the screen sets. */
private class PlayerEvents : PlayerListener {
    var onState: (PlayerState) -> Unit = {}
    var onPlaying: (Boolean) -> Unit = {}
    var onError: () -> Unit = {}
    var onTracksChanged: () -> Unit = {}

    override fun onState(state: PlayerState) = onState.invoke(state)
    override fun onPlaying(playing: Boolean) = onPlaying.invoke(playing)
    override fun onError() = onError.invoke()
    override fun onTracksChanged() = onTracksChanged.invoke()
}

/** The colour filter of the picture, from the matrix of the video filter. Null leaves the colours as they are. */
private fun colourFilter(filter: VideoFilter): ColorFilter? {
    val m = ColourMatrix.of(filter) ?: return null
    // Compose reads the added value of each row from 0 to 255.
    val values = FloatArray(20)
    for (row in 0 until 3) {
        for (col in 0 until 3) values[row * 5 + col] = m[row][col]
        values[row * 5 + 4] = m[row][3] * 255f
    }
    values[18] = 1f
    return ColorFilter.colorMatrix(ColorMatrix(values))
}

/**
 * Draws the newest frame of [player]. The frame is read only while the screen draws, so a new
 * frame draws the video again and does not compose the controls again.
 */
@Composable
private fun VideoSurface(player: VlcPlayer, stretch: Boolean, colorFilter: ColorFilter?) {
    val filter = remember(colorFilter) { colorFilter?.asSkiaColorFilter() }
    Canvas(Modifier.fillMaxSize()) {
        val frame = player.frame ?: return@Canvas
        val w = frame.width.toFloat()
        val h = frame.height.toFloat()
        val scale = minOf(size.width / w, size.height / h)
        val dw = if (stretch) size.width else w * scale
        val dh = if (stretch) size.height else h * scale
        val left = (size.width - dw) / 2
        val top = (size.height - dh) / 2
        drawIntoCanvas { frame.draw(it.nativeCanvas, org.jetbrains.skia.Rect.makeXYWH(left, top, dw, dh), filter) }
    }
}

/** The bar of the position. A click or a drag goes to that place. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SeekBar(position: Long, duration: Long, onSeek: (Long) -> Unit) {
    var width by remember { mutableIntStateOf(1) }
    Canvas(
        Modifier.fillMaxWidth().height(14.dp)
            .onPointerEvent(PointerEventType.Press) { e -> e.changes.firstOrNull()?.let { onSeek((duration * (it.position.x / width)).toLong().coerceIn(0, duration)) } }
            .pointerInput(duration) {
                width = size.width
                detectHorizontalDragGestures { change, _ ->
                    onSeek((duration * (change.position.x / size.width)).toLong().coerceIn(0, duration))
                }
            },
    ) {
        width = size.width.toInt().coerceAtLeast(1)
        val y = size.height / 2 - 2.5.dp.toPx()
        val h = 5.dp.toPx()
        val done = (position.toFloat() / duration).coerceIn(0f, 1f) * size.width
        drawRoundRect(Color.White.copy(alpha = 0.2f), Offset(0f, y), Size(size.width, h), CornerRadius(h / 2))
        drawRoundRect(Accent, Offset(0f, y), Size(done, h), CornerRadius(h / 2))
        drawCircle(Accent, 6.dp.toPx(), Offset(done, size.height / 2))
    }
}

@Composable
private fun ControlButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(
        Modifier.clip(Corner).clickable(onClick = onClick).padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, label, tint = TextPrimary, modifier = Modifier.size(28.dp))
    }
}

/**
 * The blurred colours of the video behind it, like the ambient mode of YouTube. A few times a
 * second, the player keeps a tiny copy of the frame. This blurs it and stretches it behind the video.
 */
@Composable
private fun AmbientFill(player: VlcPlayer, screenWidth: Int, screenHeight: Int) {
    var frame by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(screenWidth, screenHeight) {
        var shown = IntArray(0)
        while (true) {
            val needed = Ambient.needed(player.videoWidth, player.videoHeight, 1f, screenWidth, screenHeight)
            val tiny = player.tiny
            if (needed && tiny != null) {
                val soft = withContext(Dispatchers.Default) { Ambient.blur(tiny, Ambient.WIDTH, Ambient.HEIGHT, 2) }
                // A new picture only for a clear change, such as a new scene.
                if (Ambient.change(soft, shown) >= Ambient.MIN_CHANGE) {
                    shown = soft
                    frame = argbImage(soft, Ambient.WIDTH, Ambient.HEIGHT)
                }
            } else if (!needed) {
                frame = null
                shown = IntArray(0)
            }
            delay(Ambient.INTERVAL_MS)
        }
    }
    frame?.let { image ->
        Box(Modifier.fillMaxSize()) {
            Image(image, null, contentScale = ContentScale.FillBounds, filterQuality = FilterQuality.High, modifier = Modifier.fillMaxSize())
            // A dark layer keeps the eye on the video.
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))
        }
    }
}
