# Homestead Tweaks

Homestead Tweaks is a farming mod for Minecraft Java Edition. It adds a Sprinkler that waters the soil around it and a Scarecrow that speeds up the crops near it, and bundles small survival tweaks: right-click harvest, farmland protection, double doors, TNT death names, a cave sky curtain, glasses and a choice of player size. Each tweak can be switched off on its own.

[![CI](https://github.com/cjber/minecraft-tweaks/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/minecraft-tweaks/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/minecraft-tweaks)](https://github.com/cjber/minecraft-tweaks/releases)

Download it from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/homestead-tweaks) or [GitHub Releases](https://github.com/cjber/minecraft-tweaks/releases).

![A player with a hoe at sunset harvesting a strip of ripe wheat towards the camera, with fresh shoots behind them leading back to a farmhouse](docs/screenshots/harvest.png)

Right-click harvest picks a ripe plant and replants it in one go. The farm was built for the shot.

## Install

Choose the jar for your [Minecraft version and loader](#compatibility) from [Releases](https://github.com/cjber/minecraft-tweaks/releases). Fabric supports all six versions below. Forge supports 1.20.1. NeoForge supports 1.21.1, 1.21.11, 26.3 and 26.4.1.

On Fabric you need Fabric Loader 0.20.1 or later and [Fabric API](https://modrinth.com/mod/fabric-api); on Forge and NeoForge you need their loader. Every loader also needs [Architectury API](https://modrinth.com/mod/architectury-api). Put the jars in your `mods` folder.

Install it on the server and on every client: the Sprinkler and Scarecrow are new blocks, so a vanilla client cannot join a server running it. An accessory mod is optional and only the glasses use it: [Trinkets](https://modrinth.com/mod/trinkets) on Fabric for 1.20.1 and 1.21.1, [Trinkets Updated](https://modrinth.com/mod/trinkets-updated) on Fabric for 1.21.11, 26.3, 26.4 and 26.4.1, or [Curios](https://modrinth.com/mod/curios) on Forge and NeoForge. Without it the glasses are absent and everything else works. With it, install it on the server and every client too, since the glasses are new items.

Cave Curtain draws on the client, so each player who wants it installs the mod on their own client. It also works on servers without the mod.

## Quickstart

1. Plant wheat, let it grow, and right-click it. You get the harvest and the crop is replanted.
2. Jump on farmland. It stays farmland.
3. Place two doors side by side and open one. Both open. Sneak to open just one.
4. Craft glasses from glass panes and gold nuggets and put them in the accessory slot (the Trinkets face slot on Fabric, or the Curios head slot on Forge and NeoForge).
5. Craft a Sprinkler from copper ingots and a hopper and place it among dry farmland. Craft a Scarecrow from a carved pumpkin, a hay bale and sticks and stand it in a crop field.
6. Press `J` and pick Dwarf or Goblin to play at a smaller size (Minecraft 1.21.1 or later).
7. Type `/tweaks` as an operator to see which tweaks are on.

## Sprinkler

A copper block you craft from copper ingots and a hopper. Farmland within four blocks of it, up to two blocks below, counts as watered, so you can lay out a field without digging water channels. It does not need water itself and puts out a light spray you can see. `/tweaks sprinkler off` switches it off and stops the spray for everyone on the server. Break it with a pickaxe to get it back: by hand or with any other tool it drops nothing.

![A copper sprinkler in the middle of a fenced carrot field at sunset, with dark watered soil around it](docs/screenshots/sprinkler.png)

The sprinkler waters the soil around it. The field was built for the shot.

## Scarecrow

A straw scarecrow with a pumpkin head, crafted from a carved pumpkin, a hay bale and sticks. Crops within six blocks of it grow faster, as if they had a few extra growth ticks. It stands in the field and faces the way you placed it. Switch it off with `/tweaks scarecrow off`.

![A scarecrow standing in a wheat field, with grown wheat around it and green shoots further out](docs/screenshots/scarecrow.png)

The wheat near the scarecrow has grown while the shoots further out have not. The field was built for the shot.

## Right-click harvest

Right-click a fully grown crop to collect its drops and leave a fresh plant in its place. It works on wheat, carrots, potatoes, beetroot, nether wart, cocoa and modded crops that use the vanilla crop block. Fortune on your held tool applies, and the new plant takes one seed from the drops when there is one, as if you had replanted it by hand. Young crops are left alone, and sneaking skips the harvest so you can still place blocks against a crop.

## Farmland protection

Landing on farmland no longer turns it to dirt. Fall damage still applies. By default the protection covers players and mobs. Set `protect_from_mobs` to `false` to let mobs trample, or set `feather_falling_only` to `true` so only players and mobs wearing Feather Falling boots are protected.

![Two carrot beds beside a path: a bare dirt lane is trampled through the left bed, while the right bed is whole with a player walking across it](docs/screenshots/farmland.png)

The player landed on matching spots in both beds, mirrored across the path, with farmland protection off for the left bed and on for the right. Only the left bed was trampled. The beds were built for the shot.

## Double doors

![A player beside a cottage with both front doors standing open](docs/screenshots/double-doors.png)

Opening one door of a matched pair opens the other. A pair is two doors side by side that face the same way with their hinges on the outer edges, which is how the game places a second door next to the first. Sneak to open only the door you click. Iron doors still need redstone.

In the picture the player clicked one door and both opened. The cottage was built for the shot.

## TNT Witness

![The death screen reading Ember was blown up by Builder](docs/screenshots/tnt-witness.png)

Ember stood next to TNT that another player, Builder, placed beside a redstone block. The death message names Builder.

The death message names the player who placed a TNT block or TNT minecart, or who lit it directly. The name carries through redstone, activator rails, fire, chain explosions and pistons, and is saved with the world. Unowned TNT keeps the usual message. Worlds that used the stand-alone TNT Witness mod keep their recorded owners.

## Cave Curtain

![A mine tunnel with rails and a furnace minecart, with bright sky showing at the far end where the terrain has not loaded](docs/screenshots/cave-curtain-off.png)

Curtain off: the next stretch of the tunnel has not loaded, so sky shows through. The tunnel was built and that stretch unloaded for the shot.

![The same tunnel with the far end dark](docs/screenshots/cave-curtain.png)

Curtain on: the same gap is dark.

When you are under an opaque roof, terrain that has not loaded yet shows open sky. Cave Curtain draws a dark curtain over that gap and leaves daylight through loaded cave mouths and skylights. It fades in over a few ticks, and it only appears in dimensions with skylight. Press `K` to toggle it; change the key under Controls.

## Glasses

Three frames, round, square and half-moon, that sit in the accessory slot and leave your helmet alone: the Trinkets face slot on Fabric, or the Curios head slot on Forge and NeoForge. They all craft from glass panes and gold nuggets in a different shape. Round glasses also turn up in village cartographer chests and from the wandering trader, square ones in toolsmith chests and half-moon ones in stronghold libraries.

Wearing glasses clears Blindness, and the Second Sight advancement is awarded the first time they do. Set `cure_blindness` to `false` to keep Blindness as it is.

Glasses also work as a prescription. An operator can give a player poor sight with `/attribute <player> clearsight:unaided_sight base set 12`, the distance in blocks they can see clearly. Fog closes in at that distance until they put glasses on, and the setting stays through death. A value of 0 means normal sight, and spectators are never affected. The fog is drawn on the client, so players need the mod installed to see it.

![A player on a hilltop, with thick fog hiding the village below](docs/screenshots/glasses-off.png)

An operator has set this player's clear sight to 24 blocks and they wear no glasses, so fog hides the village below.

![The same player wearing round glasses, with the village below in clear view](docs/screenshots/glasses.png)

With round glasses on, the fog is gone and the village is clear.

## Small Folk

Press `J` and pick Normal, Dwarf or Goblin. A dwarf is three quarters of the usual height and a goblin is half, so a goblin fits through a gap one block high. Your model and hitbox shrink together, and you keep the same reach, step height, jump, speed and health. The size stays through death and rejoining, and you can change it whenever you like.

![The size picker showing the player at Normal, Dwarf and Goblin height with a button under each](docs/screenshots/small-folk-picker.png)

The picker draws you at each size.

![A goblin-sized player on a garden path beside a villager who is twice their height](docs/screenshots/small-folk.png)

The player picked Goblin and stands beside a villager. The cottage was built for the shot.

`/smallfolk normal`, `/smallfolk dwarf` and `/smallfolk goblin` do the same from chat, for any player. Set `one_choice` to `true` to let each player choose only once, with Normal counting as a choice. An operator can still set anyone's size with `/smallfolk <size> <player>`. `dwarf_scale` and `goblin_scale` set the heights, from 0.25 to 1 times the usual height. Switching the tweak off or removing the mod puts everyone back to their usual size.

Small Folk needs Minecraft 1.21.1 or later. Minecraft 1.20.1 has no way to scale a player, so the tweak is absent there.

## Configuration

The mod writes `config/minecraft-tweaks.json` on first launch with one section per tweak:

```json
{
  "cave_curtain": { "enabled": true, "color": "#101014", "opacity": 255, "fade_ticks": 4 },
  "tnt_witness": { "enabled": true },
  "right_click_harvest": { "enabled": true },
  "farmland": { "enabled": true, "protect_from_mobs": true, "feather_falling_only": false },
  "double_doors": { "enabled": true },
  "glasses": { "enabled": true, "cure_blindness": true },
  "sprinkler": { "enabled": true },
  "scarecrow": { "enabled": true },
  "small_folk": { "enabled": true, "one_choice": false, "dwarf_scale": 0.75, "goblin_scale": 0.5 }
}
```

The `small_folk` section is absent on Minecraft 1.20.1. A missing or invalid value falls back to its default, and the file is rewritten in full on load. A file that is not valid JSON is left as it is: the current settings are kept and reloading reports the error. After you edit the file, reload it before changing settings in game: until then those changes apply but are not saved, so your edits are never overwritten.

Operators change the server tweaks in game with `/tweaks`. Replies are plain text, so vanilla clients can read them.

| Command | Effect |
| --- | --- |
| `/tweaks` or `/tweaks status` | List each server tweak and whether it is on |
| `/tweaks <tweak> on` or `off` | Switch `tnt_witness`, `right_click_harvest`, `farmland`, `double_doors`, `glasses`, `sprinkler`, `scarecrow` or `small_folk` and save the file |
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

Use the same Fabric jar for 26.4 and 26.4.1. Every other combination has its own jar.

| Minecraft | Loader | Loader version | Java |
| --- | --- | --- | --- |
| 1.20.1 | Fabric | Fabric Loader 0.20.1 or later and Fabric API | 17 |
| 1.20.1 | Forge | Forge 47.4.29 or later | 17 |
| 1.21.1 | Fabric | Fabric Loader 0.20.1 or later and Fabric API | 21 |
| 1.21.1 | NeoForge | NeoForge 21.1.217 or later | 21 |
| 1.21.11 | Fabric | Fabric Loader 0.20.1 or later and Fabric API | 21 |
| 1.21.11 | NeoForge | NeoForge 21.11.48 or later | 21 |
| 26.3 | Fabric | Fabric Loader 0.20.1 or later and Fabric API | 25 |
| 26.3 | NeoForge | NeoForge 26.3.0.119 or later | 25 |
| 26.4 | Fabric | Fabric Loader 0.20.1 or later and Fabric API | 25 |
| 26.4.1 | Fabric | Fabric Loader 0.20.1 or later and Fabric API | 25 |
| 26.4.1 | NeoForge | NeoForge 26.4.1.1-beta or later | 25 |

Every loader needs [Architectury API](https://modrinth.com/mod/architectury-api), and Fabric also needs Fabric API. Glasses need Trinkets (Trinkets Updated on 1.21.11, 26.3, 26.4 and 26.4.1) on Fabric, or Curios on Forge and NeoForge; without it the glasses are absent and everything else works.

- The Sprinkler and Scarecrow are new blocks, and glasses are new items. Install the mod on the server and on every client that joins.
- Cave Curtain draws on the client, so each player who wants it runs the mod on their own client. It also works on servers without the mod.
- Small Folk needs Minecraft 1.21.1 or later and is absent on 1.20.1.
- If you use another harvest, door or trampling mod, switch off the matching section here so the two do not both act on one click.
- Cave Curtain draws on the vanilla terrain renderer. Renderer replacements such as Sodium may show no curtain.
- On 1.21.11, 26.3, 26.4 and 26.4.1, Cave Curtain does not hide clouds, so clouds can show through the curtain.
- Replaces the stand-alone Cave Curtain, TNT Witness and Clearsight Glasses mods. Remove those jars when you install this one. Worlds from Clearsight Glasses keep their glasses, prescriptions and advancements. On first launch, settings from `config/cave-curtain.json` are copied into the `cave_curtain` section.

## Development

Use the Gradle wrapper with JDK 21 for Minecraft 1.20.1 to 1.21.11 and JDK 25 for 26.3, 26.4 and 26.4.1. [Stonecutter](https://stonecutter.kikugie.dev/) and Architectury Loom build the mod from one source tree. Run `./gradlew spotlessApply` to format Java. Build and gametest one cell with `./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :1.21.1:test :fabric:1.21.1:build :fabric:1.21.1:runGameTest`; the jar lands in `fabric/versions/1.21.1/build/libs/`. Use the matching `:fabric:<version>`, `:forge:1.20.1` or `:neoforge:<version>` project for the other cells. `scripts/capture.sh` starts a client on its own Xvfb display, builds its scenes in a new world with a fixed seed and rewrites `docs/screenshots/`. `scripts/make_icon.py` draws the icon.

See [CONTRIBUTING.md](CONTRIBUTING.md) for setup and test notes. Report security issues through the [security policy](https://github.com/cjber/.github/blob/main/SECURITY.md).

## Support

Free, with nothing locked behind it. If it saves you time, you can [sponsor me on GitHub](https://github.com/sponsors/cjber), which takes no fees, or [buy me a coffee on Ko-fi](https://ko-fi.com/cjber). For help or bug reports, [join me on Discord](https://discord.gg/FpHugGxRJY) or [open an issue](https://github.com/cjber/minecraft-tweaks/issues).

[![Join me on Discord](https://raw.githubusercontent.com/cjber/forever-core/main/docs/discord-button.png)](https://discord.gg/FpHugGxRJY) [![Sponsor me on GitHub](https://raw.githubusercontent.com/cjber/forever-core/main/docs/github-sponsors-button.png)](https://github.com/sponsors/cjber) [![Support me on Ko-fi](https://raw.githubusercontent.com/cjber/forever-core/main/docs/kofi-button.png)](https://ko-fi.com/cjber)

Made by Cillian Berragan · [cillian.dev](https://cillian.dev/) · [GitHub](https://github.com/cjber)

## Licence

MIT. See [LICENSE](LICENSE) and [THIRD_PARTY.md](THIRD_PARTY.md).
