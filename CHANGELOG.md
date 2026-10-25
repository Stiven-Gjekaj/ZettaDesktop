# Changelog

## 1.1.0

- The player changes YUV to RGB on the graphics chip. On an Apple silicon
  Mac, HD playback uses 28% to 37% of one core in tests on different days.
  1.0.0 used 58% to 61%
- A new frame draws the video again, but it does not compose the controls again

## 1.0.0

The first release of ZettaStream for Windows, macOS, and Linux.

- The screens, the addons, the playlists, the library, the profiles, and the
  torrents of ZettaStream for Android
- A player with VLC, with the subtitle style, the delays, the filters, the
  ambient side bars, and the next episode countdown
- Mouse controls: a seek bar, buttons, full screen, and an icon bar that
  opens under the mouse
- Keyboard keys for each action of the TV remote
- A local proxy for the stream headers that VLC cannot send
- Save and restore a backup file, the same file as on a TV
- Diagnostics in Settings
- A Ko-fi link in Settings
- Packages for Windows x64, macOS on Apple silicon, and Linux x64
