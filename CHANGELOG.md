# Changelog

## [Unreleased]

## [2.3.0] - 2026-12-30

- Add Small Folk: press `J` to play at Normal, Dwarf or Goblin size. The size stays through death and rejoining, with the same reach, step height, jump, speed and health. Servers can allow one choice per player, change both heights or switch it off under `small_folk`. It needs Minecraft 1.21.1 or later and is absent on 1.20.1.

## [2.2.0] - 2026-12-30

- Play on Minecraft 26.3 with Fabric or NeoForge, or on 26.4 with the same Fabric jar as 26.4.1.
- On Minecraft 1.21.11 and newer, the Sprinkler and Scarecrow items show their names instead of translation keys.
- On Minecraft 26.4.1, Cave Curtain no longer lifts while the terrain behind it is still fading in.

## [2.1.1] - 2026-12-29

- A broken `config/minecraft-tweaks.json` is now left as it is: current settings stay in place and reloading reports the error instead of overwriting your file with defaults. Changing a setting in game no longer overwrites edits you have not reloaded yet.
- A Sprinkler switched off with `/tweaks sprinkler off` no longer keeps spraying: its water particles now stop for every player on the server.

## [2.1.0] - 2026-12-25

- Cave Curtain no longer leaves a sky-coloured frame around itself: the fog at the edge of your render distance is off while you are underground.
- The Sprinkler and Scarecrow recipes now appear in the recipe book once you pick up an ingredient.
- Fix startup crashes on Fabric without Trinkets and Forge without Curios.
- Fix a crash when saving a player with Unaided Blindness.
- `/tweaks` names the accessory mod you need if glasses are unavailable.
- Loading a world without Trinkets or Curios no longer reports missing glasses tags.
- Run on Fabric and Forge for Minecraft 1.20.1, and on Fabric and NeoForge for Minecraft 1.21.1, 1.21.11 and 26.4.1. On Forge and NeoForge the glasses go in the Curios head slot; on Fabric for 1.21.11 and 26.4.1 they use Trinkets Updated.
- Every loader now needs Architectury API alongside the mod.

## [2.0.0] - 2026-12-19

- Cave Curtain also hides the clouds that showed through it.
- Add the Sprinkler, a copper block that waters farmland within four blocks, so fields need no water channels. Craft it from copper ingots and a hopper.
- Add the Scarecrow, which speeds up crops within six blocks. Craft it from a carved pumpkin, a hay bale and sticks.
- Switch them with `/tweaks sprinkler` and `/tweaks scarecrow`, or under `sprinkler` and `scarecrow` in the config. The new blocks need the mod on the server and on every client, so vanilla clients can no longer join.
- New icon: a scarecrow.

## [1.1.0]

- Add glasses, folded in from the Clearsight Glasses mod. Round, square and half-moon frames go in the Trinkets face slot. They clear Blindness, award the Second Sight advancement, and turn up in village and stronghold chests and from the wandering trader. Operators can set a prescription with `/attribute`, and fog closes in until the player wears glasses. Switch them off under `glasses` in the config or with `/tweaks glasses off`. Trinkets is optional. Worlds from Clearsight Glasses keep their glasses.
- Rename the mod to Homestead Tweaks. The mod id, the jar name and `config/minecraft-tweaks.json` are unchanged, so existing installs keep working.

## [1.0.0]

- Bring Cave Curtain and TNT Witness together in one mod, with a section for each in `config/minecraft-tweaks.json`. Settings from `config/cave-curtain.json` are copied over on first launch.
- Add right-click harvest for grown crops, nether wart and cocoa, with Fortune and replanting from the drops.
- Add farmland protection from trampling, with options for mobs and Feather Falling.
- Add double doors that open and close together, with sneak to open one.
- Add the operator `/tweaks` command to list, switch and reload the server tweaks.
