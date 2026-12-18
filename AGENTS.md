# Homestead Tweaks

Fabric, Forge and NeoForge mod for Minecraft Java Edition 1.20.1, 1.21.1, 1.21.11 and 26.4.1: a craftable Sprinkler and Scarecrow plus six switchable tweaks: Cave Curtain (client render), TNT Witness, right-click harvest, farmland protection, double doors and glasses (server, with a client fog mixin and renderer). The two blocks need the mod on the server and every client. Trinkets adds the glasses items on Fabric; Curios does on Forge and NeoForge.

## Compatibility

| Minecraft | Loaders | Java | Accessory mod |
| --- | --- | --- | --- |
| 1.20.1 | Fabric, Forge | 17 | Trinkets on Fabric, Curios on Forge |
| 1.21.1 | Fabric, NeoForge | 21 | Trinkets on Fabric, Curios on NeoForge |
| 1.21.11 | Fabric, NeoForge | 21 | Trinkets on Fabric, Curios on NeoForge |
| 26.4.1 | Fabric, NeoForge | 25 | Trinkets Updated on Fabric, Curios on NeoForge |

Every cell has the full feature set and the same shared gametest suite. Every loader needs Architectury API; Fabric cells also need Fabric API, while Forge and NeoForge cells need only their loader and Architectury API.

## Commands

- Format: `./gradlew spotlessApply`
- Fast compile: `./gradlew --no-daemon --max-workers=2 :fabric:1.21.1:classes :fabric:1.21.1:gametestClasses` (swap in another cell project)
- Cell gate: `./gradlew --no-daemon --max-workers=2 :1.21.1:test :fabric:1.21.1:build :fabric:1.21.1:runGameTest` (format check, unit tests, jar, headless gametests). Cells are `:fabric:<version>` on every version, `:forge:1.20.1`, and `:neoforge:<version>` on 1.21.1 and later.
- Captures: `flock ~/.cache/agent-scratch/mods-restructure/capture.lock scripts/capture.sh` (muted Xvfb client, new world with a fixed seed, writes `docs/screenshots/`)
- Icon: `scripts/make_icon.py`
- Release: set `mod_version` in `gradle.properties`, move the Unreleased notes under `## [x.y.z]` in `CHANGELOG.md`, merge, then push a signed `vx.y.z` tag on `main`. `release.yml` builds and gametests every cell, publishes the GitHub release and every jar on Modrinth when `MODRINTH_TOKEN` and `vars.MODRINTH_PROJECT_ID` are set. When `vars.CURSEFORGE_PROJECT_ID` is set it also checks the 2 h CurseForge release gap (skip it with the `rollback` input for a regression fix) and uploads every jar with its own game versions and loader using the `CF_API_KEY` secret.
- Store copy lives in `docs/store.md` and `docs/store.json`. `store-drift.yml` compares this copy with the live store pages and reports any difference in the `store-drift` issue.

## Conventions

- One source tree via Stonecutter and Architectury Loom. Shared code lives in `src/main/java` and shared gametests in `src/gametest/java`; loader code and game test wrappers live in `fabric/src`, `forge/src` and `neoforge/src`. Loader-only packages stay under `dev.cjber.minecrafttweaks.fabric`, `.forge` and `.neoforge` so loader classes never share a package with the common jar. Version differences use Stonecutter `//? if` branches; after editing shared sources run `./gradlew --no-daemon --max-workers=2 "Refresh active project"` before compiling another cell.
- Shared sources use Mojang official mappings on 1.20.1, 1.21.1 and 1.21.11. 26.4.1 is unbeautified with `fabric.loom.disableObfuscation=true`. `gradle/resources.gradle` transforms metadata, data pack layouts, recipe and advancement shapes, pack formats, and the Curios player slot JSON per cell.
- One config, `config/minecraft-tweaks.json`, parsed by the pure `TweaksConfig`; `ConfigFile` owns the live copy. A new server tweak adds a `TweaksConfig.Feature` so `/tweaks` lists it.
- Rules that need no Minecraft types (config parsing, `FarmlandRule`, curtain maths) have JUnit tests in `src/test`. Every README promise has a gametest in `src/gametest`, including the switched-off case through `Switches.with`, and every loader wrapper runs the same shared tests.
- TNT Witness attachment ids stay `tnt_witness:owner` and `tnt_witness:placers` so worlds from the stand-alone mod keep their owners. Never rename them.
- Glasses ids stay in the `clearsight` namespace (items, `unaided_sight`, `unaided_blindness`, `second_sight`, assets and data) so worlds from the stand-alone mod keep them. Never rename them. Trinkets is a soft dependency on Fabric and Curios is a soft dependency on Forge and NeoForge: `Glasses.register()`, the glasses mixin configs (gated by `GlassesMixinPlugin`), `PlatformHooks`, `ClientPlatformHooks` and the loader entrypoints all check the matching accessory mod. `gradle/resources.gradle` writes the Curios player entity data and `curios:head` tag for Forge and NeoForge. Code that names Trinkets, Curios or loader types stays out of always-loaded common classes.
- Gametest players are the loader's `FakePlayer`, whose tick does nothing and which have no advancement tracker; call `Glasses.updateSight` directly, and use `Players.advancement` (via each loader test hook's mock server player) where a test needs the mixin or advancements. Keep loader test hooks in the loader gametest source sets and make every shared gametest pass on all cells.
- Each mixin states why Fabric API has no hook for it. `minecrafttweaks.accesswidener` exposes only `LevelRenderer.visibleSections` for the curtain on Fabric 1.21.1 and 1.21.11; 1.20.1 reads the field reflectively and 26.4.1 uses the public getter, so those cells carry no access widener.
- Server replies use `Text.literal` so vanilla clients read them; client text lives in `assets/minecrafttweaks/lang/en_us.json`.
- Capture mode lives in the test-only capture source set (`fabric/src/capture`) and runs only when `MINECRAFTTWEAKS_CAPTURE` is set. Never point it at the user's display.
- Copy is British English with no em or en dashes; check README and docs with the `wow-forever-addon` copy checker.

## Standards

Follow `repo-standards`, `game-mod` and `minecraft-mod`.
