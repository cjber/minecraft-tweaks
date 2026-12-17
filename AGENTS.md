# Minecraft Tweaks

Fabric mod for Minecraft Java 1.21.1 (Java 21) bundling five switchable tweaks: Cave Curtain (client render), TNT Witness, right-click harvest, farmland protection and double doors (server). Vanilla clients can join a server running it.

## Commands

- Format: `./gradlew spotlessApply`
- Fast compile: `./gradlew classes clientClasses gametestClasses captureClasses`
- Gate: `./gradlew --no-daemon build runGametest` (format check, unit tests, jar, headless gametests)
- Captures: `flock ~/.cache/agent-scratch/mods-restructure/capture.lock scripts/capture.sh` (muted Xvfb client, fresh flat world, writes `docs/screenshots/`)
- Icon: `scripts/make_icon.py`
- Release: set `mod_version` in `gradle.properties`, move the Unreleased notes under `## [x.y.z]` in `CHANGELOG.md`, merge, then push a signed `vx.y.z` tag on `main`. `release.yml` publishes the GitHub release and, when `MODRINTH_TOKEN` and `vars.MODRINTH_PROJECT_ID` are set, Modrinth.

## Conventions

- One config, `config/minecraft-tweaks.json`, parsed by the pure `TweaksConfig`; `ConfigFile` owns the live copy. A new server tweak adds a `TweaksConfig.Feature` so `/tweaks` lists it.
- Rules that need no Minecraft types (config parsing, `FarmlandRule`, curtain maths) have JUnit tests in `src/test`. Every README promise has a gametest in `src/gametest`, including the switched-off case through `Switches.with`.
- TNT Witness attachment ids stay `tnt_witness:owner` and `tnt_witness:placers` so worlds from the stand-alone mod keep their owners. Never rename them.
- Each mixin states why Fabric API has no hook for it. `minecrafttweaks.accesswidener` exposes only `WorldRenderer.builtChunks` for the curtain.
- Server replies use `Text.literal` so vanilla clients read them; client text lives in `assets/minecrafttweaks/lang/en_us.json`.
- Capture mode lives in the test-only `src/capture` source set and runs only when `MINECRAFTTWEAKS_CAPTURE` is set. Never point it at the user's display.
- Copy is British English with no em or en dashes; check README and docs with the `wow-forever-addon` copy checker.

## Standards

Follow `repo-standards`, `game-mod` and `minecraft-mod`.

## Waivers

- RS rulesets, secret scanning, push protection, private vulnerability reporting and auto-merge: unavailable while the repository is private on the free plan. Apply carrionwake's settings when it goes public.
- MOD-9 farmland protection: no screenshot, because an unchanged block cannot show that a landing did nothing. Gametests cover it.
- MOD-21 CurseForge: no CurseForge project exists yet, so `release.yml` publishes to GitHub and Modrinth only.
