# Night Shot — Linux Desktop UI

A standalone **Compose Multiplatform (Desktop)** build of the Night Shot UI for
Arch Linux / general Linux desktops.

This module is independent of the Android app in `../app`.

## How the UI stretches

The phone layout is reused as-is. `AdaptiveDensityBox` measures the window's
short side and uniformly upscales Compose's `Density` (dp/sp), clamped between
`1.0x` and `2.6x` (reference short side `520dp`). This makes every panel, card,
font and icon scale up and fill a Linux desktop window without rewriting the
individual components or breaking their proportions. Resize the window freely —
the scale recalculates live.

## Requirements (Arch Linux)

```bash
sudo pacman -S jdk17-openjdk gradle
```

## Run

```bash
cd linux-ui-responsive
gradle run
```

## Package

```bash
gradle packageDeb     # .deb in build/compose/binaries/main/deb
gradle packageRpm     # .rpm in build/compose/binaries/main/rpm
```

### Arch Linux package

The GitHub Actions workflow (`.github/workflows/build-linux.yml`) runs inside
an `archlinux:latest` container, builds the app, and produces a native Arch
package `night-shot-1.0.0-1-x86_64.pkg.tar.zst` using `makepkg` and
`linux-ui-responsive/arch/PKGBUILD`.

Install it with:

```bash
sudo pacman -U night-shot-1.0.0-1-x86_64.pkg.tar.zst
night-shot
```

## Structure

```
linux-ui-responsive/
├── build.gradle.kts
├── settings.gradle.kts
└── src/main/kotlin/com/nightshot/music/
    ├── Main.kt                  # Desktop window entry point
    ├── data/
    │   ├── DemoCatalog.kt       # Offline demo feed for the UI preview
    │   └── model/Models.kt      # Same models as Android
    └── ui/
        ├── Adaptive.kt          # Uniform density upscaling ("stretch to fit")
        ├── ARMusicApp.kt        # Desktop app shell (demo playback state)
        ├── theme/Theme.kt       # Same AR palette / glass theme
        ├── glass/ARGlass.kt     # Panels, headers, track table, cover art
        ├── components/MiniPlayer.kt
        └── screens/             # Home, Search, Library, Profile, Player, Settings, About
```

> The desktop preview uses an in-memory demo catalog and simulated playback
> (no streaming engine); the visuals and interactions match the Android screens.
