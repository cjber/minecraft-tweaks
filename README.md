# Homestead Tweaks

Homestead Tweaks is one Fabric mod with six small survival tweaks for Minecraft Java Edition 1.21.1. Right-click grown crops to harvest and replant them, keep farmland from being trampled, open double doors together, see who placed the TNT that killed you, stop the sky showing through unloaded terrain in caves, and wear glasses that clear Blindness. Each tweak can be switched off on its own.

[![CI](https://github.com/cjber/minecraft-tweaks/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/minecraft-tweaks/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/minecraft-tweaks)](https://github.com/cjber/minecraft-tweaks/releases)

Download it from [Modrinth](https://modrinth.com/mod/homestead-tweaks), [CurseForge](https://www.curseforge.com/minecraft/mc-mods/minecraft-tweaks) or [GitHub Releases](https://github.com/cjber/minecraft-tweaks/releases).

![A wheat field where the front row has been harvested and replanted, with wheat and seeds lying on the ground](docs/screenshots/harvest.png)

Right-click harvest: the front row of wheat was right-clicked once per crop. Each plant is back at its first stage and the harvest lies on the ground.

## Install

Homestead Tweaks runs on Minecraft Java Edition 1.21.1 with Java 21, Fabric Loader 0.20.1 or later and Fabric API. Download the jar from [Releases](https://github.com/cjber/minecraft-tweaks/releases) and put it in the `mods` folder alongside Fabric API.

- In singleplayer, install it on your client and every tweak works.
- On a server, install it on the server for harvest, farmland, doors and TNT names. Players can join with a vanilla client.
- Cave Curtain draws on the client, so each player who wants it installs the mod on their own client. It also works on servers without the mod.
- Glasses need [Trinkets](https://modrinth.com/mod/trinkets) for the face slot. Without Trinkets the glasses are simply absent and everything else works. With it, install both on the server and on every client, since the glasses are new items.

## Quickstart

1. Plant wheat, let it grow, and right-click it. You get the harvest and the crop is replanted.
2. Jump on farmland. It stays farmland.
3. Place two doors side by side and open one. Both open. Sneak to open just one.
4. Craft glasses from glass panes and gold nuggets and put them in the face slot.
5. Type `/tweaks` as an operator to see which tweaks are on.

## Right-click harvest

Right-click a fully grown crop to collect its drops and leave a fresh plant in its place. It works on wheat, carrots, potatoes, beetroot, nether wart, cocoa and modded crops that use the vanilla crop block. Fortune on your held tool applies, and the new plant takes one seed from the drops when there is one, as if you had replanted it by hand. Young crops are left alone, and sneaking skips the harvest so you can still place blocks against a crop.

## Farmland protection

Landing on farmland no longer turns it to dirt. Fall damage still applies. By default the protection covers players and mobs. Set `protect_from_mobs` to `false` to let mobs trample, or set `feather_falling_only` to `true` so only players and mobs wearing Feather Falling boots are protected.

## Double doors

![A spruce cabin with both oak doors standing open after one was clicked](docs/screenshots/double-doors.png)

Opening one door of a matched pair opens the other. A pair is two doors side by side that face the same way with their hinges on the outer edges, which is how the game places a second door next to the first. Sneak to open only the door you click. Iron doors still need redstone.

## TNT Witness

![The death screen reading Ember was blown up by Builder](docs/screenshots/tnt-witness.png)

Ember stood next to TNT that another player, Builder, placed beside a redstone block. The death message names Builder.

The death message names the player who placed a TNT block or TNT minecart, or who lit it directly. The name carries through redstone, activator rails, fire, chain explosions and pistons, and is saved with the world. Unowned TNT keeps the usual message. Worlds that used the stand-alone TNT Witness mod keep their recorded owners.

## Cave Curtain

![A torchlit stone room where the doorway to an unloaded chunk is filled by a dark curtain](docs/screenshots/cave-curtain.png)

A torchlit stone room with a missing chunk behind the doorway. The dark curtain fills the gap.

![The same stone room with the curtain off and daylight showing through the doorway](docs/screenshots/cave-curtain-off.png)

The same room with the curtain off. Daylight shows through the missing chunk.

![The curtain set to purple at opacity 220](docs/screenshots/cave-curtain-colour.png)

The curtain set to colour `#5a2d82` at opacity 220.

When you are under an opaque roof, terrain that has not loaded yet shows open sky. Cave Curtain draws a dark curtain over that gap and leaves daylight through loaded cave mouths and skylights. It fades in over a few ticks, and it only appears in dimensions with skylight. Press `K` to toggle it; change the key under Controls.

## Glasses

Three frames, round, square and half-moon, that sit in the Trinkets face slot (`head/face`) and leave your helmet alone. They all craft from glass panes and gold nuggets in a different shape. Round glasses also turn up in village cartographer chests and from the wandering trader, square ones in toolsmith chests and half-moon ones in stronghold libraries.

Wearing glasses clears Blindness, and the Second Sight advancement is awarded the first time they do. Set `cure_blindness` to `false` to keep Blindness as it is.

Glasses also work as a prescription. An operator can give a player poor sight with `/attribute <player> clearsight:unaided_sight base set 12`, the distance in blocks they can see clearly. Fog closes in at that distance until they put glasses on, and the setting stays through death. A value of 0 means normal sight, and spectators are never affected. The fog is drawn on the client, so players need the mod installed to see it.

## Configuration

The mod writes `config/minecraft-tweaks.json` on first launch with one section per tweak:

```json
{
  "cave_curtain": { "enabled": true, "color": "#101014", "opacity": 255, "fade_ticks": 4 },
  "tnt_witness": { "enabled": true },
  "right_click_harvest": { "enabled": true },
  "farmland": { "enabled": true, "protect_from_mobs": true, "feather_falling_only": false },
  "double_doors": { "enabled": true },
  "glasses": { "enabled": true, "cure_blindness": true }
}
```

A missing or invalid value falls back to its default, and the file is rewritten in full on load.

![Chat replies from the tweaks and cavecurtain commands](docs/screenshots/commands.png)

Chat replies after switching farmland protection off and on, listing the tweaks, and setting the curtain colour and opacity.

Operators change the server tweaks in game with `/tweaks`. Replies are plain text, so vanilla clients can read them.

| Command | Effect |
| --- | --- |
| `/tweaks` or `/tweaks status` | List each server tweak and whether it is on |
| `/tweaks <tweak> on` or `off` | Switch `tnt_witness`, `right_click_harvest`, `farmland`, `double_doors` or `glasses` and save the file |
| `/tweaks reload` | Reload `config/minecraft-tweaks.json` |

Cave Curtain has its own client commands:

| Command | Effect |
| --- | --- |
| `/cavecurtain on`, `off` or `toggle` | Turn the curtain on or off |
| `/cavecurtain color #1b2a44` | Set the colour as six hex digits |
| `/cavecurtain opacity 190` | Set opacity from 0 to 255 |
| `/cavecurtain fade 8` | Set the fade-in time from 0 to 40 ticks |
| `/cavecurtain status` | Show the current curtain settings |
| `/cavecurtain reset` | Restore the curtain defaults |
| `/cavecurtain reload` | Reload the config file |

## Compatibility

- Needs Fabric API. Server tweaks work with vanilla clients, except glasses, which add items. Trinkets is optional and only glasses use it.
- If you use another harvest, door or trampling mod, switch off the matching section here so the two do not both act on one click.
- Cave Curtain draws on the vanilla terrain renderer. Renderer replacements such as Sodium may show no curtain.
- Replaces the stand-alone Cave Curtain, TNT Witness and Clearsight Glasses mods. Remove those jars when you install this one. Worlds from Clearsight Glasses keep their glasses, prescriptions and advancements. On first launch, settings from `config/cave-curtain.json` are copied into the `cave_curtain` section.

## Development

Use JDK 21 and the Gradle wrapper. Run `./gradlew spotlessApply` to format Java. `./gradlew build runGametest` compiles, runs the unit tests and the Fabric gametests, and writes the jar to `build/libs/`. `scripts/capture.sh` starts a client on its own Xvfb display, builds a fresh flat world and rewrites `docs/screenshots/`. `scripts/make_icon.py` rebuilds the icon from the game's textures.

See [CONTRIBUTING.md](CONTRIBUTING.md) for setup and test notes. Report security issues through the [security policy](https://github.com/cjber/.github/blob/main/SECURITY.md).

## Licence

MIT. See [LICENSE](LICENSE) and [THIRD_PARTY.md](THIRD_PARTY.md).
