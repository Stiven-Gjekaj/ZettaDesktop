<div align="center">

<img src="assets/brand/icon-full.svg" alt="ZettaStream" width="160">

### Anime, movies, series, and live TV in one app for your computer

_Plays your Stremio addons and IPTV playlists on Windows, macOS, and Linux_

<p align="center">
  <img src="https://img.shields.io/badge/Windows-x64-000000?style=for-the-badge&logo=windows&logoColor=white" alt="Windows x64"/>
  <img src="https://img.shields.io/badge/macOS-Apple_silicon-000000?style=for-the-badge&logo=apple&logoColor=white" alt="macOS on Apple silicon"/>
  <img src="https://img.shields.io/badge/Linux-x64-000000?style=for-the-badge&logo=linux&logoColor=white" alt="Linux x64"/>
  <img src="https://img.shields.io/badge/Kotlin-Compose-000000?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin and Compose"/>
</p>

<p align="center">
  <a href="https://github.com/Stiven-Gjekaj/ZettaDesktop/releases/latest"><img src="https://img.shields.io/github/v/release/Stiven-Gjekaj/ZettaDesktop?style=for-the-badge&color=ffffff&labelColor=000000&label=Download" alt="Download the newest release"/></a>
  <a href="https://ko-fi.com/stivengjekaj"><img src="https://img.shields.io/badge/Ko--fi-Support_this_project-000000?style=for-the-badge&logo=ko-fi&logoColor=white" alt="Support this project on Ko-fi"/></a>
</p>

<p align="center">
  <a href="https://github.com/Stiven-Gjekaj/ZettaDesktop/actions/workflows/ci.yml"><img src="https://github.com/Stiven-Gjekaj/ZettaDesktop/actions/workflows/ci.yml/badge.svg" alt="CI"/></a>
  <img src="https://img.shields.io/badge/license-GPL--3.0-black?style=flat-square" alt="GPL-3.0 License"/>
</p>

<p align="center">
  <a href="#install"><b>Install</b></a> |
  <a href="#add-your-sources"><b>Sources</b></a> |
  <a href="#the-keys"><b>Keys</b></a> |
  <a href="#build-from-the-source"><b>Build</b></a> |
  <a href="#support"><b>Support</b></a>
</p>

</div>

---

## Overview

**ZettaStream Desktop** brings [ZettaStream](https://github.com/Stiven-Gjekaj/ZettaStream)
to Windows, macOS, and Linux. It shows the catalogs of your Stremio addons as
rows of posters, finds the streams for a title in all your addons at the same
time, and plays them. It also plays IPTV playlists as live TV, with a guide.

The app comes with no sources. You add your own list one time.

The desktop app uses the same code as the Android app for the addons, the
playlists, the library, the torrents, and the screens. VLC plays the video.
A backup file from the TV opens on the computer, and a backup file from the
computer opens on the TV.

## Screens

<table>
<tr>
<td width="50%"><img src="assets/screens/home.jpg" alt="Home: a large banner of featured titles"><br><sub>Home starts with a banner of featured titles.</sub></td>
<td width="50%"><img src="assets/screens/rail.jpg" alt="The icon bar, open"><br><sub>The icon bar opens under the mouse, or with 0.</sub></td>
</tr>
<tr>
<td width="50%"><img src="assets/screens/title.jpg" alt="The title page of a film"><br><sub>A title page: the art, the facts, and the buttons.</sub></td>
<td width="50%"><img src="assets/screens/player.jpg" alt="The player with its controls"><br><sub>The player, with controls for the mouse and the keyboard.</sub></td>
</tr>
<tr>
<td width="50%"><img src="assets/screens/settings.jpg" alt="Settings"><br><sub>Settings.</sub></td>
<td width="50%"></td>
</tr>
</table>

## Features

- Rows of posters from the catalogs of each addon
- Streams from all addons at the same time, with badges for quality, HDR,
  and dual audio, and torrents sorted by seeders
- Torrent streams, played while they download, with no seeding after
- Seasons and episodes, with the next episode to watch
- A countdown to the next episode, from the same source and quality
- Play starts the best 1080p stream at once. When a stream fails, the next
  best one starts
- Continue watching, a watchlist, and watched marks, on the computer only
- Subtitles from the stream, from subtitle addons, and from OpenSubtitles
- A subtitle delay and an audio delay in the player options
- Skip the intro of an anime episode at the exact second, from AniSkip
- Side bars of a 4:3 video filled with an ambient blur of the picture, or a
  stretch to fill the screen
- Video filters in the player: CRT, VHS, vintage film, and black and white
- Profiles, as on Netflix: each person has a picture, a history, a
  watchlist, and settings
- A trailer, the cast, and "More like this" on each title page
- Live TV from M3U playlists, with now and next from an XMLTV guide,
  favourite channels, and a guide grid
- Save and restore a backup of the library, the settings, and the sources
- Full screen, a seek bar, and a volume control in the player
- Each screen works with the mouse and with the keyboard alone
- The app tells you when a newer version is on GitHub

## Install

Download the package for your computer from the
[newest release](https://github.com/Stiven-Gjekaj/ZettaDesktop/releases/latest).

| Computer | File | Notes |
| -------- | ---- | ----- |
| Windows 10 or 11, x64 | `ZettaStream-windows-x64.msi` | VLC is in the package |
| macOS 12 or newer, Apple silicon | `ZettaStream-macos-arm64.dmg` | VLC is in the package |
| Linux x64, Debian or Ubuntu | `ZettaStream-linux-x64.deb` | Install VLC first |
| Linux x64, other | `ZettaStream-linux-x64.tar.gz` | Install VLC first |

The packages are not signed, so the system warns you the first time.

**Windows:** SmartScreen says "Windows protected your PC". Select
**More info**, then **Run anyway**.

**macOS:** open the DMG and drag ZettaStream to Applications. The first time,
macOS says that it cannot check the app. Open **System Settings**, then
**Privacy & Security**, and select **Open Anyway**. You can also run this
command one time:

```bash
xattr -dr com.apple.quarantine /Applications/ZettaStream.app
```

**Linux:** install VLC 3 from your package manager, then the package:

```bash
sudo apt install vlc ./ZettaStream-linux-x64.deb
```

There is no package for a Mac with an Intel chip. The app can start there from
the source, but nobody tested it, and torrents do not play, because
libtorrent4j has no build for it.

## Add your sources

ZettaStream reads three kinds of line. Put one URL on each line:

| Line | Example | Gives |
| ---- | ------- | ----- |
| A Stremio addon | `https://.../manifest.json` | Catalogs, titles, streams, subtitles |
| An IPTV playlist | `https://.../playlist.m3u` | Live channels |
| A TV guide | `https://.../guide.xml.gz` | What is on now and next |

Open **Settings**, then **Sources**. Paste your list, and select **Save**.
The new list replaces the old list. The order of the lines sets the order of
the rows on the home screen.

A metadata addon such as Cinemeta gives the rows on the home screen. A stream
addon gives the streams. ZettaStream plays HTTP streams and torrent streams.

## Torrents and your IP address

A torrent stream connects your computer to other people's devices. They can
see your IP address. ZettaStream limits the upload to 4 KB/s, does not seed,
and deletes each torrent when you stop watching, but it cannot hide your IP
address. Use a VPN that permits P2P. The app reminds you at start. It does not
check.

To avoid torrents, turn off **Settings**, **Show torrent streams**.

## The keys

The mouse does each action. The keyboard does each action too, as the remote
control does on a TV.

| Key | Anywhere | In the player |
| --- | -------- | ------------- |
| Arrows, Enter | Move, select | Left and Right: back or forward 10 s. Up and Down: volume |
| Esc | Go back. Leave the icon bar | Leave the full screen, then the player |
| `0` | Go into the icon bar, or leave it | Open or close the options |
| `1` to `5` | Home, Search, Library, Live TV, Settings | `1` to `9`: go to 10% to 90% |
| Space, K | | Pause or play |
| F, F11 | Filter the home screen | Full screen |
| I | Open the focused title | Show the title and the time |
| W | Add to the watchlist, or remove | |
| V | Mark as watched | |
| S | Choose a source | Choose another source |
| G | Live TV | |
| N, P | | Press twice: next or previous episode or channel |
| C | | Next subtitle track |
| A | | Next audio track |
| J | | Skip the intro, ending, or recap (anime). Otherwise jump 85 s |
| M | | Sound off or on |
| O, hold Enter | | Open the options |

In the player, a click pauses and a double click goes to the full screen.

## Build from the source

You need Git. Gradle downloads the Temurin JDK 21 itself.

```bash
git clone https://github.com/Stiven-Gjekaj/ZettaDesktop.git
```

```bash
cd ZettaDesktop && ./gradlew :app:run
```

The app uses the VLC of the computer when it starts from the source, so
install VLC 3 first. To make a package that holds VLC, run
`tools/bundle-vlc.sh`, then the task for your system:

```bash
./gradlew :app:packageDmg
```

The other tasks are `packageMsi` on Windows and `packageDeb` on Linux. The
tests run with `./gradlew :app:test`.

## Documentation

- [docs/architecture.md](docs/architecture.md) tells how the app is made.
- [docs/decisions.md](docs/decisions.md) gives the reason for each choice.
- [CHANGELOG.md](CHANGELOG.md) lists the changes of each release.

## Support

ZettaStream is free. If it is useful to you, you can buy me a coffee on
[Ko-fi](https://ko-fi.com/stivengjekaj). **Settings**, **Support ZettaStream**
opens the same page.

## Legal

ZettaStream contains no content and no sources. You add your own sources, and
you are responsible for them. The app is under the [GPL-3.0-or-later licence](LICENSE). Each copy and fork must keep this licence and publish its source.
The Karla font is under the [SIL Open Font License](licenses/Karla-OFL.txt).
VLC is under the GNU LGPL 2.1 or later, and the packages for Windows and macOS
hold a copy of it.
