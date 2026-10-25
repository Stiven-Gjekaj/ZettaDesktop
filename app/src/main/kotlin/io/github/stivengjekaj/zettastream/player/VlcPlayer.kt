package io.github.stivengjekaj.zettastream.player

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.stivengjekaj.zettastream.diag.Diagnostics
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import uk.co.caprica.vlcj.factory.MediaPlayerFactory
import uk.co.caprica.vlcj.factory.discovery.NativeDiscovery
import uk.co.caprica.vlcj.media.MediaSlaveType
import uk.co.caprica.vlcj.player.base.MediaPlayer
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter
import uk.co.caprica.vlcj.player.embedded.EmbeddedMediaPlayer
import uk.co.caprica.vlcj.player.embedded.videosurface.CallbackVideoSurface
import uk.co.caprica.vlcj.player.embedded.videosurface.VideoSurfaceAdapters
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.BufferFormat
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.BufferFormatCallback
import uk.co.caprica.vlcj.player.embedded.videosurface.callback.RenderCallback
import java.nio.ByteBuffer
import javax.swing.SwingUtilities

/** The state of the player, as the screen shows it. */
enum class PlayerState { Idle, Buffering, Ready, Ended }

/** One audio or subtitle track of the stream. */
data class Track(val id: Int, val label: String)

/** What the player tells the screen. Each call comes on the main thread. */
interface PlayerListener {
    fun onState(state: PlayerState) {}
    fun onPlaying(playing: Boolean) {}
    fun onError() {}
    fun onTracksChanged() {}
}

/**
 * Plays one stream with libvlc. VLC decodes the video and draws the subtitles into it. Each
 * frame goes into [frame] as I420, and the screen changes it to RGB on the graphics chip, so the
 * filters and the ambient fill work on the picture as they do on a TV.
 */
class VlcPlayer(private var options: List<String>, private val listener: PlayerListener) {
    private var factory = MediaPlayerFactory(options)
    private var player: EmbeddedMediaPlayer = factory.mediaPlayers().newEmbeddedMediaPlayer()

    /** The newest frame of the video. */
    var frame by mutableStateOf<VideoFrame?>(null)
        private set

    /** The size of the video in pixels. 0 before the first frame. */
    @Volatile var videoWidth = 0
        private set
    @Volatile var videoHeight = 0
        private set

    /** A tiny copy of the frame, [Ambient.WIDTH] by [Ambient.HEIGHT], for the ambient fill. */
    @Volatile var tiny: IntArray? = null
        private set

    private var mrl: String? = null
    private var mediaOptions: Array<String> = emptyArray()
    // The last frames. The screen can still draw the one before the newest, so a frame closes
    // only when it is three frames old.
    private val recent = ArrayDeque<VideoFrame>()
    private var planes = arrayOf(ByteArray(0), ByteArray(0), ByteArray(0))
    private var lastTiny = 0L
    @Volatile private var released = false

    /** The subtitle files that the app added, and the track that VLC made for each. */
    private val added = mutableMapOf<String, Int>()

    init {
        attach()
    }

    private fun attach() {
        player.videoSurface().set(CallbackVideoSurface(Formats(), Renderer(), true, VideoSurfaceAdapters.getVideoSurfaceAdapter()))
        player.events().addMediaPlayerEventListener(Events())
    }

    private fun main(block: () -> Unit) = SwingUtilities.invokeLater { if (!released) block() }

    private inner class Formats : BufferFormatCallback {
        override fun getBufferFormat(sourceWidth: Int, sourceHeight: Int): BufferFormat {
            videoWidth = sourceWidth
            videoHeight = sourceHeight
            return i420(sourceWidth, sourceHeight)
        }

        override fun newFormatSize(bufferWidth: Int, bufferHeight: Int, displayWidth: Int, displayHeight: Int) = Unit

        override fun allocatedBuffers(buffers: Array<out ByteBuffer>) = Unit
    }

    private inner class Renderer : RenderCallback {
        override fun lock(mediaPlayer: MediaPlayer) = Unit

        override fun display(mediaPlayer: MediaPlayer, nativeBuffers: Array<out ByteBuffer>, format: BufferFormat, displayWidth: Int, displayHeight: Int) {
            val w = format.width
            val h = format.height
            val pitches = format.pitches
            val heights = intArrayOf(h, (h + 1) / 2, (h + 1) / 2)
            val widths = intArrayOf(w, (w + 1) / 2, (w + 1) / 2)
            val images = Array(3) { i ->
                val size = pitches[i] * heights[i]
                if (planes[i].size != size) planes[i] = ByteArray(size)
                nativeBuffers[i].rewind()
                nativeBuffers[i].get(planes[i], 0, minOf(size, nativeBuffers[i].remaining()))
                Image.makeRaster(ImageInfo(widths[i], heights[i], ColorType.GRAY_8, ColorAlphaType.OPAQUE), planes[i], pitches[i])
            }
            val next = VideoFrame(images[0], images[1], images[2], w, h)
            recent.addLast(next)
            if (recent.size > KEPT_FRAMES) recent.removeFirst().close()
            frame = next
            val now = System.currentTimeMillis()
            if (now - lastTiny >= Ambient.INTERVAL_MS) {
                lastTiny = now
                tiny = sample(planes, pitches, w, h)
            }
        }

        override fun unlock(mediaPlayer: MediaPlayer) = Unit
    }

    private inner class Events : MediaPlayerEventAdapter() {
        override fun opening(mediaPlayer: MediaPlayer) = main { listener.onState(PlayerState.Buffering) }
        override fun buffering(mediaPlayer: MediaPlayer, newCache: Float) =
            main { listener.onState(if (newCache >= 100f) PlayerState.Ready else PlayerState.Buffering) }
        override fun playing(mediaPlayer: MediaPlayer) = main { listener.onState(PlayerState.Ready); listener.onPlaying(true) }
        override fun paused(mediaPlayer: MediaPlayer) = main { listener.onPlaying(false) }
        override fun stopped(mediaPlayer: MediaPlayer) = main { listener.onPlaying(false) }
        override fun finished(mediaPlayer: MediaPlayer) = main { listener.onPlaying(false); listener.onState(PlayerState.Ended) }
        override fun error(mediaPlayer: MediaPlayer) = main { listener.onError() }
        override fun elementaryStreamAdded(mediaPlayer: MediaPlayer, type: uk.co.caprica.vlcj.media.TrackType, id: Int) =
            main { listener.onTracksChanged() }
        override fun elementaryStreamSelected(mediaPlayer: MediaPlayer, type: uk.co.caprica.vlcj.media.TrackType, id: Int) =
            main { listener.onTracksChanged() }
    }

    /** Loads [url] with the options of the stream, and plays it from [startAt] milliseconds. */
    fun load(url: String, options: List<String>, startAt: Long) {
        mrl = url
        mediaOptions = (options + if (startAt > 0) listOf(":start-time=${startAt / 1000.0}") else emptyList()).toTypedArray()
        added.clear()
        listener.onState(PlayerState.Buffering)
        player.media().play(url, *mediaOptions)
    }

    /** Loads the same stream again at the same position, for example after a network error. */
    fun reload(at: Long = time) {
        val url = mrl ?: return
        load(url, mediaOptions.filterNot { it.startsWith(":start-time=") }, at)
    }

    /** Starts a new player with [newOptions], at the same position. A new subtitle style needs this. */
    fun restart(newOptions: List<String>) {
        if (newOptions == options) return
        val at = time
        val playing = isPlaying
        val url = mrl
        options = newOptions
        val old = player
        val oldFactory = factory
        factory = MediaPlayerFactory(options)
        player = factory.mediaPlayers().newEmbeddedMediaPlayer()
        attach()
        old.controls().stop()
        old.release()
        oldFactory.release()
        if (url != null) {
            load(url, mediaOptions.filterNot { it.startsWith(":start-time=") }, at)
            if (!playing) player.controls().setPause(true)
        }
    }

    val isPlaying: Boolean get() = player.status().isPlaying
    val time: Long get() = player.status().time().coerceAtLeast(0)

    /** The length in milliseconds, or -1 when it is not known, as for a live channel. */
    val length: Long get() = player.status().length().takeIf { it > 0 } ?: -1

    fun play() = player.controls().play()
    fun pause() = player.controls().setPause(true)
    fun seekTo(ms: Long) = player.controls().setTime(ms.coerceAtLeast(0))

    /** The volume from 0 to 200, where 100 is the volume of the stream. */
    var volume: Int
        get() = player.audio().volume()
        set(value) { player.audio().setVolume(value.coerceIn(0, 200)) }

    fun audioTracks(): List<Track> = player.audio().trackDescriptions().filter { it.id() >= 0 }.map { Track(it.id(), it.description()) }
    fun audioTrack(): Int = player.audio().track()
    fun selectAudio(id: Int) { player.audio().setTrack(id) }

    /** The subtitle tracks of the stream itself, not the files that the app added. */
    fun subtitleTracks(): List<Track> = player.subpictures().trackDescriptions()
        .filter { it.id() >= 0 && it.id() !in added.values }
        .map { Track(it.id(), it.description()) }
    fun subtitleTrack(): Int = player.subpictures().track()
    fun subtitlesOff() { player.subpictures().setTrack(-1) }
    fun selectSubtitle(id: Int) { player.subpictures().setTrack(id) }

    /** The track that VLC made for the subtitle file [url], or null before the app added it. */
    fun addedTrack(url: String): Int? = added[url]

    /**
     * Adds the subtitle file at [url] and shows it. VLC gives the file a new track. The app
     * finds that track as the one that was not there before.
     */
    fun addSubtitle(url: String) {
        added[url]?.let { selectSubtitle(it); return }
        val before = player.subpictures().trackDescriptions().map { it.id() }.toSet()
        player.media().addSlave(MediaSlaveType.SUBTITLE, url, true)
        // VLC adds the track a little later. Find it when it is there.
        Thread {
            repeat(SLAVE_TRIES) {
                Thread.sleep(SLAVE_WAIT)
                if (released) return@Thread
                val new = player.subpictures().trackDescriptions().map { it.id() }.firstOrNull { it >= 0 && it !in before && it !in added.values }
                if (new != null) {
                    main { added[url] = new; listener.onTracksChanged() }
                    return@Thread
                }
            }
            Diagnostics.log("Player", "the subtitle file did not load: ${url.take(100)}")
        }.apply { isDaemon = true }.start()
    }

    /** A positive delay shows the subtitles later. */
    fun setSubtitleDelay(ms: Long) = player.subpictures().setDelay(ms * 1000)

    /** A positive delay plays the sound later than the picture. */
    fun setAudioDelay(ms: Long) = player.audio().setDelay(ms * 1000)

    fun release() {
        released = true
        runCatching { player.controls().stop() }
        runCatching { player.release() }
        runCatching { factory.release() }
        recent.forEach { runCatching { it.close() } }
        recent.clear()
    }

    companion object {
        private const val SLAVE_TRIES = 20
        private const val SLAVE_WAIT = 250L

        /** Null when this computer has VLC. Otherwise the reason that the player cannot start. */
        val missing: String? by lazy {
            if (VlcLibrary.prepare() || NativeDiscovery().discover()) null
            else "The player needs VLC 3. Install VLC from videolan.org, then start ZettaStream again."
        }

        /** The number of frames that stay open. The screen draws the newest, or the one before it. */
        private const val KEPT_FRAMES = 3

        /** The I420 format for a video of [width] by [height], with rows of a size that VLC can copy fast. */
        fun i420(width: Int, height: Int): BufferFormat {
            val pitch = (width + 31) / 32 * 32
            val half = ((width + 1) / 2 + 31) / 32 * 32
            val lines = (height + 1) / 2
            return BufferFormat("I420", width, height, intArrayOf(pitch, half, half), intArrayOf(height, lines, lines))
        }

        /** A tiny copy of an I420 frame, with one pixel from each part of the picture. */
        fun sample(planes: Array<ByteArray>, pitches: IntArray, width: Int, height: Int): IntArray {
            val hd = height >= VideoFrame.HD_HEIGHT
            return IntArray(Ambient.WIDTH * Ambient.HEIGHT) { i ->
                val x = ((i % Ambient.WIDTH) * width / Ambient.WIDTH + width / (Ambient.WIDTH * 2)).coerceAtMost(width - 1)
                val y = ((i / Ambient.WIDTH) * height / Ambient.HEIGHT + height / (Ambient.HEIGHT * 2)).coerceAtMost(height - 1)
                val c = (y / 2) * pitches[1] + x / 2
                VideoFrame.argb(
                    planes[0][y * pitches[0] + x].toInt() and 0xFF,
                    planes[1][c].toInt() and 0xFF,
                    planes[2][(y / 2) * pitches[2] + x / 2].toInt() and 0xFF,
                    hd,
                )
            }
        }
    }
}
