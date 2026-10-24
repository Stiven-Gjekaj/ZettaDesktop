package io.github.stivengjekaj.zettastream

import io.github.stivengjekaj.zettastream.addon.AddonClient
import io.github.stivengjekaj.zettastream.addon.AddonRepository
import io.github.stivengjekaj.zettastream.addon.StreamHealth
import io.github.stivengjekaj.zettastream.iptv.LiveRepository
import io.github.stivengjekaj.zettastream.library.Backup
import io.github.stivengjekaj.zettastream.library.Library
import io.github.stivengjekaj.zettastream.net.Http
import io.github.stivengjekaj.zettastream.player.HeaderProxy
import io.github.stivengjekaj.zettastream.profile.Avatars
import io.github.stivengjekaj.zettastream.profile.ProfileStore
import io.github.stivengjekaj.zettastream.settings.SettingsStore
import io.github.stivengjekaj.zettastream.skip.SkipTimes
import io.github.stivengjekaj.zettastream.source.SourceStore
import io.github.stivengjekaj.zettastream.torrent.TorrentEngine
import io.github.stivengjekaj.zettastream.ui.Lite
import io.github.stivengjekaj.zettastream.update.UpdateChecker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File

/** Makes the objects that live as long as the app. */
class AppContainer(dirs: AppDirs) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val cacheDir = dirs.cache
    val http = Http.client(dirs.cache)
    // Coil keeps the images in its own disk cache. The HTTP cache does not keep a second copy.
    val imageHttp = http.newBuilder().cache(null).build()
    // Video data is large and is read once. It must not push the answers of the addons out of the cache.
    val videoHttp = http.newBuilder().cache(null).build()
    val sources = SourceStore(File(dirs.files, "sources.txt"), BuildConfig.SEED_SOURCES)
    val addons = AddonRepository(AddonClient(http), sources.sources, scope)
    val live = LiveRepository(http, sources.sources, scope)
    // Each profile has its own library and settings. The sources are the same for all.
    val profiles = ProfileStore(dirs.files)
    private fun current() = profiles.profiles.value.let { d -> d.profiles.firstOrNull { it.id == d.last } ?: d.profiles.first() }
    val library = Library(File(profiles.folder(current().id), "library.json"))
    val avatars = Avatars(http)
    val updates = UpdateChecker(http)
    val skipTimes = SkipTimes(http)
    val settings = SettingsStore(File(profiles.folder(current().id), "settings.json"))
    val health = StreamHealth(File(dirs.files, "health.json"))
    val backup = Backup(library, settings, sources)
    // VLC sends only two headers. This server sends the others.
    val proxy = HeaderProxy(videoHttp)
    val torrents = TorrentEngine(File(dirs.cache, "torrents"), settings.settings, scope)

    /** Changes to the library and the settings of [id]. */
    suspend fun selectProfile(id: String) {
        profiles.select(id)
        library.switchTo(File(profiles.folder(id), "library.json"))
        settings.switchTo(File(profiles.folder(id), "settings.json"))
    }

    init {
        // A computer is not weak, so Auto leaves Lite mode off. The viewer can still turn it on.
        scope.launch { settings.settings.collect { Lite.on = Lite.resolve(it.liteMode, weak = false) } }
    }
}
