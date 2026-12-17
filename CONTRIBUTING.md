# Contributing

Use Java 21 and the Gradle wrapper. Run `./gradlew spotlessApply` to format Java, `./gradlew classes clientClasses gametestClasses` for a fast compile check, and `./gradlew build runGametest` for the full gate: unit tests, jar and Fabric gametests.

Unit tests in `src/test` cover the config file, the farmland rule, and Cave Curtain's colour, fade and face geometry. Gametests in `src/gametest` cover each tweak in a running server, including the switched-off case.

`scripts/capture.sh` rebuilds `docs/screenshots/` from a new world with a fixed seed and natural terrain. The capture client lives in the test-only `src/capture` source set and stays out of the release jar. It runs muted on its own Xvfb display. `scripts/make_icon.py` rebuilds `media/icon-400.png` from the 1.21.1 client jar textures.

Every player-facing change adds a line under `## [Unreleased]` in `CHANGELOG.md`.
