# GD Macro Studio — prototype 0.1.0

This is an initial source scaffold, not a finished macro bot and not yet a tested `.geode` release.

## Build

Install the Geode CLI, a matching Geode SDK, CMake, Git, and the platform toolchain.

```sh
geode build
```

For Android, install the Android NDK and the matching Geode Android binaries, then build for the correct ABI:

```sh
geode sdk install-binaries -p android64
geode build -p android64
```

Use `android32` only if the target Geometry Dash/Geode installation is 32-bit.

## Important

- The metadata currently targets the GD 2.2074 / Geode v5 line as a starter template. Change it to match the exact installed Geometry Dash and Geode versions before building.
- The floating launcher is attached to the main menu layer, so it is naturally absent while a level is active.
- The pause button uses defensive node lookup. The pause-menu node ID can differ between game versions and must be checked in-game.
- Recorder data is currently in-memory only. No binary format adapter is claimed as implemented.
- Noclip, speedhack, TPS forcing, and automated completion are not implemented in this scaffold.
- Macro playback and test modifiers must be clearly disclosed in any exported run; macro completions are not legitimate personal completions or leaderboard records.
