<div align="center">
  <a href="../README.md"><img src="../assets/brand/icon-full.svg" alt="ZettaStream" height="44"></a>
</div>

# Decisions

Each entry gives a choice and its reason.

## Compose Multiplatform, not a web stack

The Android app is Kotlin and Jetpack Compose. Compose Multiplatform runs the
same code on the desktop. The logic packages moved with no change, and the
screens moved with few changes. A web stack, such as Tauri or Electron, needs
a new version of each screen and each rule.

## VLC for the player

Media3 runs only on Android. VLC plays each format that the TV plays and more,
such as MKV with HEVC and ASS subtitles. vlcj is the Java binding of VLC. Its
callback surface gives each frame to Compose, so the filters, the ambient fill,
and the overlays draw over the video with no extra window.

## VLC in the package

A viewer must not install a second app before the first video. The Windows
and macOS packages hold a copy of VLC 3. Linux has VLC in each package manager,
so the Linux packages use it.

## YUV to RGB on the graphics chip

VLC can give RGB frames, but then it changes each frame on the processor. The
macOS profiler showed that `libswscale` of VLC took most of the time. The app
now asks for I420 and changes the colours in a shader.

The measurements on an Apple silicon Mac, with the Mux HLS test stream in the
full screen, are the average of 20 samples, one each second:

| Version | Processor (one core is 100%) | Memory |
| ------- | ---------------------------- | ------ |
| RGB from VLC | 58.4% | 666 MB |
| I420 and a shader | 28.1% | 544 MB |
| VLC alone, for comparison | 9.7% | 247 MB |

NV12 needs fewer copies, but the raster images of Skia do not accept its
two-channel plane, so the app uses I420.

### Where the rest of the time goes

A second set of tests split the time of HD playback. The numbers of one day
are near each other, but they change from day to day by about 8 points, so
compare only the numbers in this table.

| Test | Processor |
| ---- | --------- |
| VLC alone, with its own window | 8% |
| The player with no window, and no copy of the frames | 17% to 18.5% |
| The player with no window | 21.9% |
| The app, and new frames do not draw the window again | 25.0% |
| The app, and the video is not drawn | 33.8% |
| The app, with black side bars | 33.8% |
| The app | 35% to 37.5% |

- VLC 3 must copy each frame out of the hardware decoder for a callback
  surface. That costs about 10 points. Only VLC 4 can give frames to the
  graphics chip of the app, and VLC 4 has no stable release.
- To draw the window again for each frame costs about 9 points. A separate
  graphics layer for the video did not change this.
- The copies of the app cost about 3.5 points. A copy straight into the memory
  of Skia did not change this (36.2% against 36.9%).
- NV12 from VLC saved about 1.5 points, which is near the noise.
- The ambient fill costs about 4 points. Black side bars in Settings remove it.

The next large step is VLC 4, with vlcj 5, when VLC 4 is stable.

The JVM settings `-Xmx`, `-Xss`, and the serial collector gave no clear change
in memory on Home (334 MB to 381 MB, against 355 MB), so the app keeps the
defaults. The Java heap holds only 15 MB to 35 MB. Most of the memory is native:
the windows of the graphics chip, VLC, and Skia.

## A new player for a new subtitle style

VLC reads the subtitle style when the player starts. A change in the options
panel starts a new player at the same position, after the viewer stops for
0.8 seconds. The filters on Android work in the same way.

## The layout of the TV

The computer uses the layout of the TV: the icon bar at the left, and the
arrow keys move the focus. A wide window has space for it. The icon bar also
opens under the mouse.

## Letters for the colour buttons

A keyboard has no colour buttons. W is the watchlist, V is watched, S is the
sources, and F is the filter. The number keys and the arrows do the same as on
the remote.

## A local proxy for the headers

VLC sends only the user agent and the referrer. Some addons need other
headers, such as Origin. `HeaderProxy` serves the stream on 127.0.0.1 and
sends the headers. It also changes the absolute links of an HLS playlist, so
that each part of the stream goes through it.

## Unsigned packages

A signature costs money each year on Windows and on macOS. The README tells
how to open an unsigned package.

## No package for an Intel Mac

libtorrent4j has no build for macOS on Intel, and GitHub has few Intel runners.
