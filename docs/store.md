# Homestead Tweaks

Six small survival tweaks in one Fabric mod for Minecraft 1.21.1. Each one can be switched off on its own.

- **Right-click harvest.** Right-click a grown crop to collect it and replant it. Works on wheat, carrots, potatoes, beetroot, nether wart and cocoa. Fortune applies, and the new plant takes one seed from the drops when there is one. Sneak to skip it.
- **Farmland protection.** Jumping or falling on farmland no longer turns it to dirt. Choose whether mobs are covered, or protect only players and mobs wearing armour with Feather Falling.
- **Double doors.** Open one door of a pair and the other opens too. Sneak to open just one. Iron doors still need redstone.
- **TNT Witness.** Death messages name the player who placed or lit the TNT, through redstone, fire, chain explosions, pistons and TNT minecarts.
- **Cave Curtain.** Underground, terrain that has not loaded yet shows open sky. A dark curtain covers that gap while cave mouths and skylights stay bright. Press K to toggle it.
- **Glasses.** Round, square and half-moon frames for the Trinkets face slot. Wearing them clears Blindness. Operators can give a player poor sight with `/attribute`, and fog closes in until they put glasses on. Craft them from glass panes and gold nuggets, or find them in village cartographer chests (round), village toolsmith chests (square) and stronghold libraries (half-moon). Wandering traders sometimes sell the round frames.

## Install

Needs Fabric Loader and Fabric API. In singleplayer, install it on your client. On a server, install it on the server for harvest, farmland, doors and TNT names; players can join with a vanilla client. Cave Curtain runs on each player's own client. Glasses need Trinkets, which is optional, on the server and on every client.

## Settings

Everything lives in `config/minecraft-tweaks.json`. Operators can switch the server tweaks in game with `/tweaks <tweak> on` or `off`, and `/tweaks` lists them. Cave Curtain has `/cavecurtain` commands for colour, opacity and fade.

## Moving from Cave Curtain, TNT Witness or Clearsight Glasses

This mod replaces all three. Remove the old jar. TNT owners saved by TNT Witness carry over, Clearsight Glasses worlds keep their glasses and prescriptions, and Cave Curtain settings are copied into the new config file on first launch.

## Compatibility

If you use another harvest, door or trampling mod, switch off the matching tweak here. Cave Curtain uses the vanilla renderer, so Sodium may show no curtain.

Source and issues: https://github.com/cjber/minecraft-tweaks

## Gallery

1. `docs/screenshots/harvest.png`: Right-click harvest. A replanted row with its harvest on the ground.
2. `docs/screenshots/double-doors.png`: Double doors. Both doors open from one click.
3. `docs/screenshots/tnt-witness.png`: TNT Witness. The death screen names the player who placed the TNT.
4. `docs/screenshots/cave-curtain.png`: Cave Curtain. The curtain covers a missing chunk underground.
5. `docs/screenshots/cave-curtain-off.png`: Cave Curtain off. Sky shows through the missing chunk.
6. `docs/screenshots/cave-curtain-colour.png`: A purple curtain at opacity 220.
7. `docs/screenshots/commands.png`: The /tweaks and /cavecurtain commands in chat.
