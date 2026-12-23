# Homestead Tweaks

Fabric, Forge and NeoForge mod for Minecraft Java Edition 1.20.1, 1.21.1, 1.21.11 and 26.4.1: a craftable Sprinkler and Scarecrow plus six switchable tweaks: Cave Curtain (client render), TNT Witness, right-click harvest, farmland protection, double doors and glasses (server, with a client fog mixin and renderer). The two blocks need the mod on the server and every client. Trinkets (Trinkets Updated on 1.21.11 and 26.4.1) adds the glasses items on Fabric; Curios does on Forge and NeoForge.

## Compatibility

| Minecraft | Loaders | Java | Accessory mod |
| --- | --- | --- | --- |
| 1.20.1 | Fabric, Forge | 17 | Trinkets on Fabric, Curios on Forge |
| 1.21.1 | Fabric, NeoForge | 21 | Trinkets on Fabric, Curios on NeoForge |
| 1.21.11 | Fabric, NeoForge | 21 | Trinkets Updated on Fabric, Curios on NeoForge |
| 26.4.1 | Fabric, NeoForge | 25 | Trinkets Updated on Fabric, Curios on NeoForge |

Every cell has the full feature set and the same shared gametest suite. Every loader needs Architectury API, and Fabric cells also need Fabric API. Loader metadata requires at least the tested loader build in `versions/<mc>/gradle.properties`.

## Commands

- Format: `./gradlew spotlessApply` (check: `spotlessCheck`, a root task the cell gate does not run). Spotless skips every Java file containing a `//?` Stonecutter marker, because google-java-format rewrites the markers; format those by hand.
- Fast compile: `./gradlew --no-daemon --max-workers=2 :fabric:1.21.1:classes :fabric:1.21.1:gametestClasses` (swap in another cell project)
- Cell gate: `./gradlew --no-daemon --max-workers=2 :1.21.1:test :fabric:1.21.1:build :fabric:1.21.1:runGameTest` (unit tests, jar, headless gametests). Cells are `:fabric:<version>` on every version, `:forge:1.20.1`, and `:neoforge:<version>` on 1.21.1 and later.
- All cells: run the cell gate for each of `:fabric:1.20.1`, `:forge:1.20.1`, `:fabric:1.21.1`, `:neoforge:1.21.1`, `:fabric:1.21.11`, `:neoforge:1.21.11`, `:fabric:26.4.1` and `:neoforge:26.4.1`, with `JAVA_HOME` on JDK 25 for the 26.4.1 cells. CI's `gametest` matrix does this; locally run only the cells a change touches.
- Captures: `flock "$MOD_CAPTURE_LOCK" scripts/capture.sh` (the caller takes the machine-wide capture lock; the script runs `:fabric:1.21.1:runCaptureClient` on a muted Xvfb client in a new world with a fixed seed and writes `docs/screenshots/`)
- Icon: `scripts/make_icon.py`
- Release: set `mod_version` in `gradle.properties`, move the Unreleased notes under `## [x.y.z]` in `CHANGELOG.md`, merge, then push a signed `vx.y.z` tag on `main`. `release.yml` builds and gametests every cell, publishes the GitHub release and every jar on Modrinth when `MODRINTH_TOKEN` and `vars.MODRINTH_PROJECT_ID` are set and the project is approved, unlisted, private or archived. When `vars.CURSEFORGE_PROJECT_ID` is set it also checks the 2 h CurseForge release gap (skip it with the `rollback` input for a regression fix) and uploads every jar with its own game versions and loader using the `CF_API_KEY` secret. A re-run of the same tag skips jars CurseForge or Modrinth already has, and the gap check ignores files of the version being released.
- Store copy lives in `docs/store.md` and `docs/store.json`. `store-drift.yml` compares this copy with the live store pages and reports any difference in the `store-drift` issue.

## Conventions

- Layout: Stonecutter builds one source tree for every Minecraft version in `versions/` (each with its own `gradle.properties` of dependency builds), and Architectury Loom builds the common project (`:<mc>`) plus one loader project per cell (`:fabric:<mc>`, `:forge:1.20.1`, `:neoforge:<mc>`). The active version is set in `stonecutter.gradle`. Shared code lives in `src/main/java` and shared gametests in `src/gametest/java`; loader code and game test wrappers live in `fabric/src`, `forge/src` and `neoforge/src`. Loader-only packages stay under `dev.cjber.minecrafttweaks.fabric`, `.forge` and `.neoforge` so loader classes never share a package with the common jar. Version differences use Stonecutter `//? if` branches; after editing shared sources run `./gradlew --no-daemon --max-workers=2 "Refresh active project"` before compiling another cell.
- Shared sources use Mojang official mappings on 1.20.1, 1.21.1 and 1.21.11. 26.4.1 ships unobfuscated, so its cells build with `fabric.loom.disableObfuscation=true`. `gradle/resources.gradle` transforms metadata, data pack layouts, recipe and advancement shapes, pack formats, and the Curios player slot JSON per cell.
- One config, `config/minecraft-tweaks.json`, parsed by the pure `TweaksConfig`; `ConfigFile` owns the live copy. A new server tweak adds a `TweaksConfig.Feature` so `/tweaks` lists it.
- Rules that need no Minecraft types (config parsing, `FarmlandRule`, curtain maths) have JUnit tests in `src/test`. Every README promise has a gametest in `src/gametest`, including the switched-off case through `Switches.with`, and every loader wrapper runs the same shared tests.
- TNT Witness attachment ids stay `tnt_witness:owner` and `tnt_witness:placers` so worlds from the stand-alone mod keep their owners. Never rename them.
- Glasses ids stay in the `clearsight` namespace (items, `unaided_sight`, `unaided_blindness`, `second_sight`, assets and data) so worlds from the stand-alone mod keep them. Never rename them. Trinkets is a soft dependency on Fabric and Curios is a soft dependency on Forge and NeoForge: `Glasses.register()`, the glasses mixin configs (gated by `GlassesMixinPlugin`), `PlatformHooks`, `ClientPlatformHooks` and the loader entrypoints all check the matching accessory mod. `gradle/resources.gradle` writes the Curios player entity data and `curios:head` tag for Forge and NeoForge. Code that names Trinkets, Curios or loader types stays out of always-loaded common classes.
- Gametest players are the loader's `FakePlayer`, whose `tick` does nothing and which have no advancement tracker. Call `Glasses.updateSight` directly, or `doTick()` to run the real player tick and `PlayerSightMixin`; use `Players.advancement` (each loader test hook's mock server player) where a test needs advancements. Keep loader test hooks in the loader gametest source sets and make every shared gametest pass on all cells.
- Each mixin states why neither Fabric API nor Architectury API has a hook for it. Cave Curtain reads the renderer's visible sections through the `LevelRendererAccess` accessor mixin (with `RenderChunkInfoAccess` on 1.20.1), which `gradle/resources.gradle` registers only on 1.20.1 and 1.21.1; later versions use the public getter.
- Server replies use `Component.literal` so vanilla clients read them; client text lives in `assets/minecrafttweaks/lang/en_us.json`.
- Capture mode lives in the test-only capture source set (`fabric/src/capture`) and runs only when `MINECRAFTTWEAKS_CAPTURE` is set. Never point it at the user's display.
- Copy is British English with no em or en dashes; check README and docs with the `wow-forever-addon` copy checker.

## Standards

Follow `repo-standards`, `game-mod` and `minecraft-mod`.
