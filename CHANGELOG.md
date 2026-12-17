# Changelog

## [Unreleased]

- Add glasses, folded in from the stand-alone Clearsight Glasses mod. Round, square and half-moon frames go in the Trinkets face slot, clear Blindness and award the Second Sight advancement, and turn up in village and stronghold chests and from the wandering trader. Operators can give a player a prescription with `/attribute`, and fog closes in until they wear glasses. Switch the tweak or the Blindness cure off under `glasses` in the config or with `/tweaks glasses off`. Trinkets is optional.
- Rename the mod to Homestead Tweaks. The mod id, the jar name and `config/minecraft-tweaks.json` are unchanged, so existing installs keep working.

## [1.0.0]

- Bring Cave Curtain and TNT Witness together in one mod, with a section for each in `config/minecraft-tweaks.json`. Settings from `config/cave-curtain.json` are copied over on first launch.
- Add right-click harvest for grown crops, nether wart and cocoa, with Fortune and replanting from the drops.
- Add farmland protection from trampling, with options for mobs and Feather Falling.
- Add double doors that open and close together, with sneak to open one.
- Add the operator `/tweaks` command to list, switch and reload the server tweaks.
