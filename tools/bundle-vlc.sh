#!/usr/bin/env bash
# Copies libvlc and its plugins into app/resources/<system>/vlc, so that the package plays
# video on a computer with no VLC. Linux uses the VLC of the system, so it needs no copy.
#
# macOS: the script copies from /Applications/VLC.app. Install VLC first.
# Windows: the script downloads VLC from VideoLAN and checks its SHA-256.
set -euo pipefail

VLC_VERSION="3.0.24"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"

case "$(uname -s)" in
    Darwin)
        if [ "$(uname -m)" != "arm64" ]; then
            echo "This script makes the Apple silicon package only." >&2
            exit 1
        fi
        src="/Applications/VLC.app/Contents/MacOS"
        [ -d "$src/lib" ] || { echo "Install VLC in /Applications first." >&2; exit 1; }
        out="$ROOT/app/resources/macos-arm64/vlc"
        rm -rf "$out"
        mkdir -p "$out"
        cp -R "$src/lib" "$src/plugins" "$out/"
        ;;
    MINGW*|MSYS*|CYGWIN*)
        out="$ROOT/app/resources/windows-x64/vlc"
        work="$(mktemp -d)"
        zip="vlc-$VLC_VERSION-win64.zip"
        base="https://download.videolan.org/pub/videolan/vlc/$VLC_VERSION/win64"
        curl -fsSL -o "$work/$zip" "$base/$zip"
        curl -fsSL -o "$work/$zip.sha256" "$base/$zip.sha256"
        (cd "$work" && sha256sum -c "$zip.sha256")
        unzip -q "$work/$zip" -d "$work"
        rm -rf "$out"
        mkdir -p "$out"
        cp "$work/vlc-$VLC_VERSION/libvlc.dll" "$work/vlc-$VLC_VERSION/libvlccore.dll" "$out/"
        cp -R "$work/vlc-$VLC_VERSION/plugins" "$out/"
        rm -rf "$work"
        ;;
    *)
        echo "Linux uses the VLC of the system. Nothing to copy."
        exit 0
        ;;
esac
echo "Copied VLC to $out ($(du -sh "$out" | cut -f1))"
