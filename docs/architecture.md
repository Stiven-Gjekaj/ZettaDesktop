<div align="center">
  <a href="../README.md"><img src="../assets/brand/icon-full.svg" alt="ZettaStream" height="44"></a>
</div>

# Architecture

ZettaStream Desktop is one Kotlin app in one Gradle module, `app`. It uses
Compose Multiplatform for the desktop, on Java 21. VLC plays the video.

The code comes from [ZettaStream](https://github.com/Stiven-Gjekaj/ZettaStream)
for Android. The packages keep the same names, so a change on one side is
easy to find on the other side.

## The path of a stream

```
source list -> addons -> catalog -> title -> streams -> player
```

This path is the same as on Android. The
[architecture of ZettaStream](https://github.com/Stiven-Gjekaj/ZettaStream/blob/main/docs/architecture.md)
tells each step.

## Packages

```
app/src/main/kotlin/io/github/stivengjekaj/zettastream/
  addon/      the Stremio addon protocol. The same as on Android
  iptv/       M3U playlists, XMLTV guides, the live repository. The same
  source/     the source list and its storage. The same
  library/    the watchlist, the history, and the backup. The same
  settings/   the viewer settings. The same
  profile/    the profiles and the avatars. The same
  skip/       the intro times from AniSkip. The same
  torrent/    the torrent engine, its local server, and the native library
  player/     VLC, its options, the header proxy, the filters, the ambient fill
  remote/     the action of each key of the computer
  update/     the check for a newer release on GitHub
  net/        the HTTP client
  diag/       the last events, for Settings, Diagnostics
  ui/         the screen state, the theme, the components, and the screens
  Main.kt          the window, the key routing, and the root of the interface
  AppContainer.kt  the objects that live as long as the app
  AppDirs.kt       the data and cache folders of each system
```

## What is different from Android

| Part | Android | Desktop |
| ---- | ------- | ------- |
| Player | Media3 ExoPlayer | VLC 3 through vlcj |
| Subtitle style | The subtitle view of Media3 | Options of VLC. A change starts a new player at the same position |
| Video filters | Effects on the graphics chip | A colour matrix on the paint of the video |
| Ambient fill | PixelCopy from the video surface | A tiny copy of each frame from VLC |
| Headers of a stream | OkHttp sends them | VLC sends the user agent and the referrer. `HeaderProxy` sends the others |
| Keys | Remote control codes | Compose keys. `RemoteKeys` maps them to the same actions |
| Sources | A QR code and a page on the phone | A text field in Settings, Sources |
| Backup | The page on the phone | A file dialog in Settings |
| Update | Download and install the APK | Open the release page in the browser |
| Data | The private storage of the app | `AppDirs`: the usual folder of each system |

The removed parts are the Watch Next row of Android TV, the pairing page, voice
search, picture in picture, the frame rate switch, and the remote control test.

## The player

`VlcPlayer` makes a libvlc player with a callback video surface. VLC decodes
each frame into three I420 planes: brightness, and two planes of colour at half
the size. The player makes a Skia image of each plane. `VideoFrame` draws them
with a shader that changes YUV to RGB on the graphics chip. VLC draws the
subtitles into the frame.

The screen reads the newest frame only while it draws. A new frame draws the
video again, but it does not compose the controls again.

An earlier version asked VLC for RGB. Then VLC changed each frame from YUV to
RGB on the processor, and that took more than half of one core for an HD
stream. [decisions.md](decisions.md) gives the measurements.

Each event of VLC goes to the screen on the Swing thread. The screen never
calls VLC on the thread of a VLC event.

A package for Windows or macOS holds a copy of VLC in its resources.
`VlcLibrary` loads it from there. A start from the source, and the Linux
packages, use the VLC of the computer.

## Keys

The window gives each key to the player first, through `AppState.keyCapture`.
Then the focused part of the screen gets it. A key that nobody used goes to
`AppState.onUnhandledKey`, which runs the action from `RemoteKeys`. Esc goes
back.

AWT gives no repeat count for a held key. `RepeatKeys` finds a repeat as a
second press with no release between.

## Torrents

`TorrentEngine` is the same as on Android. `TorrentNative` copies the
libtorrent library for the system out of the jar of libtorrent4j, and tells
libtorrent4j where it is. libtorrent4j has builds for Windows x64, macOS on
Apple silicon, and Linux x64.

## Packages

`tools/bundle-vlc.sh` copies VLC into `app/resources/<system>/vlc`. Compose
puts the files of that folder into the package. The release workflow does
this for each system, builds the packages, and attaches them to the release.
