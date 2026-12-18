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

## Screenshots

![A player with a hoe at sunset harvesting a strip of ripe wheat towards the camera, with fresh shoots behind them leading back to a farmhouse](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/harvest.png)

Right-click harvest picks a ripe plant and replants it in one go. The farm was built for the shot.

![A player beside a cottage with both front doors standing open](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/double-doors.png)

Double doors: the player clicked one door and both opened. The cottage was built for the shot.

![Two carrot beds beside a path: a bare dirt lane is trampled through the left bed, while the right bed is whole with a player walking across it](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/farmland.png)

Farmland protection: the player landed on matching spots in both beds, mirrored across the path, with the tweak off for the left bed and on for the right. Only the left bed was trampled. The beds were built for the shot.

![The death screen reading Ember was blown up by Builder](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/tnt-witness.png)

TNT Witness: the death message names the player who placed the TNT.

![A mine tunnel with rails and a chest minecart, with bright sky showing at the far end where the terrain has not loaded](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/cave-curtain-off.png)

Cave Curtain off: the next stretch of the tunnel has not loaded, so sky shows through. The tunnel was built and that stretch unloaded for the shot.

![The same tunnel with the far end dark](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/cave-curtain.png)

Cave Curtain on: the same gap is dark.

![A player on a hilltop, with thick fog hiding the village below](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/glasses-off.png)

Poor sight: an operator has limited how far this player can see, so fog hides the village below.

![The same player wearing round glasses, with the village below in clear view](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/glasses.png)

With round glasses on, the village is clear.

## Compatibility

If you use another harvest, door or trampling mod, switch off the matching tweak here. Cave Curtain uses the vanilla renderer, so Sodium may show no curtain.

Source and issues: https://github.com/cjber/minecraft-tweaks
