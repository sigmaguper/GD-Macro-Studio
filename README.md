# GD Macro Studio — prototype 0.1.0

<p align="center">
  <img src="logo.png" alt="GD Macro Studio logo" width="220" />
</p>

This is an initial source scaffold, not a finished macro bot and not yet a tested `.geode` release.

## Target environment

- Geometry Dash: **2.2091 (Android)**
- Geode: **v6.1.0**
- Android ABI: **arm64-v8a (Android64)**

These values match the target environment reported by the project owner. Geode v6.1.0 is an official stable release with Android32 and Android64 packages.

## Build

Use the Geode CLI and SDK v6.1.0, CMake, Git, and the Android NDK. Install matching Android64 SDK binaries, then build:

```sh
geode sdk install-binaries -p android64
geode build -p android64
```

## Important

- The metadata targets Android GD 2.2091 and Geode v6.1.0. The source has not yet been compiled or tested against this environment.
- The floating launcher is attached to the main menu layer, so it is naturally absent while a level is active.
- The pause button uses defensive node lookup. The pause-menu node ID can differ between game versions and must be checked in-game.
- Recorder data is currently in-memory only. No binary format adapter is claimed as implemented.
- Noclip, speedhack, TPS forcing, and automated completion are not implemented in this scaffold.
- Macro playback and test modifiers must be clearly disclosed in any exported run; macro completions are not legitimate personal completions or leaderboard records.
