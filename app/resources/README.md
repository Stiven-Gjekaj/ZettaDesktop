# Resources of the packages

A package of the app holds the files of `common` and of the folder of its system.

- `macos-arm64/vlc`: a copy of `lib` and `plugins` of VLC.app.
- `windows-x64/vlc`: a copy of `libvlc.dll`, `libvlccore.dll`, and `plugins` of VLC for Windows.

`tools/bundle-vlc.sh` makes these copies. Git does not keep them. Linux uses the VLC of the system.
