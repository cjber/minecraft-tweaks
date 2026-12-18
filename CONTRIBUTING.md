# Contributing

Use JDK 21 for Minecraft 1.20.1 to 1.21.11, or JDK 25 for 26.4.1, and the Gradle wrapper. The eight cells are Fabric and Forge on 1.20.1, and Fabric and NeoForge on 1.21.1, 1.21.11 and 26.4.1, built from one source tree with Stonecutter and Architectury Loom.

- `./gradlew spotlessApply` formats the Java, except files with a `//?` Stonecutter marker, which you format by hand.
- `./gradlew --no-daemon --max-workers=2 :fabric:1.21.1:classes :fabric:1.21.1:gametestClasses` is a fast compile check for one cell.
- `./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :1.21.1:test :fabric:1.21.1:build :fabric:1.21.1:runGameTest` is the full gate for one cell: unit tests, the jar and the gametests. Use the matching `:fabric:<version>`, `:forge:1.20.1` or `:neoforge:<version>` project for the other seven cells, one cell at a time, then run `./gradlew --stop`.

Shared code lives in `src/main/java` and shared gametests in `src/gametest/java`; loader entrypoints, hooks and gametest wrappers live under `fabric/src`, `forge/src` and `neoforge/src`. Unit tests in `src/test` cover the config file, the farmland rule, and Cave Curtain's colour, fade and face geometry. Gametests cover each tweak in a running server on every cell, including the switched-off case.

`flock "$MOD_CAPTURE_LOCK" scripts/capture.sh` rebuilds `docs/screenshots/` from a new world with a fixed seed and natural terrain. The capture client stays out of the release jar and runs muted on its own Xvfb display. `scripts/make_icon.py` rebuilds `media/icon-400.png` from the 1.21.1 client jar textures.

Every player-facing change adds a line under `## [Unreleased]` in `CHANGELOG.md`.
