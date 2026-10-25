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
