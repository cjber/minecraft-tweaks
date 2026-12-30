[![Source on GitHub](https://img.shields.io/badge/source-GitHub-181717?logo=github)](https://github.com/cjber/minecraft-tweaks) [![Discord](https://img.shields.io/badge/help-Discord-5865F2?logo=discord&logoColor=white)](https://discord.gg/FpHugGxRJY)
Homestead Tweaks is a farming mod for Minecraft Java Edition. It adds a Sprinkler that waters the soil around it and a Scarecrow that speeds up the crops near it, and bundles small survival tweaks: right-click harvest, farmland protection, double doors, TNT death names, a cave sky curtain, glasses and a choice of player size. Each tweak can be switched off on its own.

![A player with a hoe at sunset harvesting ripe wheat, with a farmhouse behind](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/harvest.png)

Right-click harvest picks a ripe plant and replants it in one go. The farm was built for the shot.

## Sprinkler

A copper block you craft from copper ingots and a hopper. Farmland within four blocks of it, up to two blocks below, counts as watered, so you can lay out a field without digging water channels. It does not need water itself and puts out a light spray you can see. `/tweaks sprinkler off` switches it off and stops the spray for everyone on the server. Break it with a pickaxe to get it back: by hand or with any other tool it drops nothing.

![A copper sprinkler in the middle of a fenced carrot field at sunset, with dark watered soil around it](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/sprinkler.png)

The sprinkler waters the soil around it. The field was built for the shot.

## Scarecrow

A straw scarecrow with a pumpkin head, crafted from a carved pumpkin, a hay bale and sticks. Crops within six blocks of it grow faster, as if they had a few extra growth ticks. It stands in the field and faces the way you placed it. Switch it off with `/tweaks scarecrow off`.

![A scarecrow standing in a wheat field, with grown wheat around it and green shoots further out](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/scarecrow.png)

The wheat near the scarecrow has grown while the shoots further out have not. The field was built for the shot.

## Right-click harvest

Right-click a fully grown crop to collect its drops and leave a fresh plant in its place. It works on wheat, carrots, potatoes, beetroot, nether wart, cocoa and modded crops that use the vanilla crop block. Fortune applies, and the new plant takes one seed from the drops when there is one. Sneak to skip the harvest.

## Farmland protection

Landing on farmland no longer turns it to dirt. Fall damage still applies. You choose whether mobs are covered, or protect only players and mobs wearing Feather Falling boots.

![Two carrot beds beside a path: a bare dirt lane is trampled through the left bed, while the right bed is whole with a player walking across it](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/farmland.png)

The player landed on matching spots in both beds, with the tweak off for the left bed and on for the right. Only the left bed was trampled. The beds were built for the shot.

## Double doors

Opening one door of a matched pair opens the other. Sneak to open only the door you click. Iron doors still need redstone.

![A player beside a cottage with both front doors standing open](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/double-doors.png)

The player clicked one door and both opened. The cottage was built for the shot.

## TNT Witness

The death message names the player who placed or lit the TNT. The name carries through redstone, fire, chain explosions, pistons and TNT minecarts, and is saved with the world.

![The death screen reading Ember was blown up by Builder](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/tnt-witness.png)

Ember stood next to TNT that another player, Builder, placed.

## Cave Curtain

Under an opaque roof, terrain that has not loaded yet shows open sky. Cave Curtain draws a dark curtain over that gap and leaves daylight through cave mouths and skylights. Press `K` to toggle it.

![A mine tunnel with rails and a furnace minecart, with bright sky showing at the far end where the terrain has not loaded](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/cave-curtain-off.png)

Curtain off: the next stretch of the tunnel has not loaded, so sky shows through. The tunnel was built and that stretch unloaded for the shot.

![The same tunnel with the far end dark](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/cave-curtain.png)

Curtain on: the same gap is dark.

## Glasses

Round, square and half-moon frames for the accessory slot: the Trinkets face slot on Fabric (Trinkets Updated on 1.21.11, 26.3, 26.4 and 26.4.1), or the Curios head slot on Forge and NeoForge. Wearing them clears Blindness. Operators can give a player poor sight with `/attribute`, and fog closes in until they put glasses on. Craft them from glass panes and gold nuggets, or find them in village cartographer and toolsmith chests and stronghold libraries.

![A player on a hilltop, with thick fog hiding the village below](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/glasses-off.png)

The player has poor sight and wears no glasses, so fog hides the village.

![The same player wearing round glasses, with the village below in clear view](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/glasses.png)

With round glasses on, the fog is gone.

## Small Folk

Press `J` and pick Normal, Dwarf or Goblin. A dwarf is three quarters of the usual height and a goblin is half, so a goblin fits through a gap one block high. Your model and hitbox shrink together, and you keep the same reach, step height, jump, speed and health. The size stays through death and rejoining, and you can change it whenever you like.

![The size picker showing the player at Normal, Dwarf and Goblin height with a button under each](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/small-folk-picker.png)

The picker draws you at each size.

![A goblin-sized player on a garden path beside a villager who is twice their height](https://raw.githubusercontent.com/cjber/minecraft-tweaks/main/docs/screenshots/small-folk.png)

The player picked Goblin and stands beside a villager. The cottage was built for the shot.

Server owners can let each player choose only once, change both heights or switch it off. Small Folk needs Minecraft 1.21.1 or later: 1.20.1 has no way to scale a player, so the tweak is absent there.

## Compatibility

Use the same Fabric jar for 26.4 and 26.4.1. Every other combination has its own jar.

- Minecraft 1.20.1 needs Fabric Loader 0.20.1 or later and Fabric API, or Forge 47.4.29 or later, on Java 17.
- Minecraft 1.21.1 needs Fabric Loader 0.20.1 or later and Fabric API, or NeoForge 21.1.217 or later, on Java 21.
- Minecraft 1.21.11 needs Fabric Loader 0.20.1 or later and Fabric API, or NeoForge 21.11.48 or later, on Java 21.
- Minecraft 26.3 needs Fabric Loader 0.20.1 or later and Fabric API, or NeoForge 26.3.0.119 or later, on Java 25.
- Minecraft 26.4 needs Fabric Loader 0.20.1 or later and Fabric API on Java 25.
- Minecraft 26.4.1 needs Fabric Loader 0.20.1 or later and Fabric API, or NeoForge 26.4.1.1-beta or later, on Java 25.

Choose the jar for your Minecraft version and loader. Every loader needs Architectury API, and Fabric also needs Fabric API. Install Homestead Tweaks and its dependencies on the server and on every client: the Sprinkler and Scarecrow are new blocks, so a client without the mod cannot join a server running it. The glasses need an accessory mod: Trinkets on Fabric for 1.20.1 and 1.21.1, Trinkets Updated on Fabric for 1.21.11, 26.3, 26.4 and 26.4.1, or Curios on Forge and NeoForge. Without one the glasses are absent and everything else works; with one, install it on the server and on every client too. Cave Curtain draws on the client, so each player who wants it runs the mod on their own client, and it also works on servers without the mod.

- If you use another harvest, door or trampling mod, switch off the matching tweak here.
- Cave Curtain uses the vanilla terrain renderer, so Sodium may show no curtain.
- On 1.21.11, 26.3, 26.4 and 26.4.1, Cave Curtain does not hide clouds, so clouds can show through the curtain.
- Homestead Tweaks replaces the stand-alone Cave Curtain, TNT Witness and Clearsight Glasses mods. Remove those jars first. Worlds from Clearsight Glasses keep their glasses, prescriptions and advancements.

## Support

Free, with nothing locked behind it. If it saves you time, you can [sponsor me on GitHub](https://github.com/sponsors/cjber), which takes no fees, or [buy me a coffee on Ko-fi](https://ko-fi.com/cjber). For help or bug reports, [join me on Discord](https://discord.gg/FpHugGxRJY) or [open an issue](https://github.com/cjber/minecraft-tweaks/issues).

[![Join me on Discord](https://raw.githubusercontent.com/cjber/forever-core/main/docs/discord-button.png)](https://discord.gg/FpHugGxRJY) [![Sponsor me on GitHub](https://raw.githubusercontent.com/cjber/forever-core/main/docs/github-sponsors-button.png)](https://github.com/sponsors/cjber) [![Support me on Ko-fi](https://raw.githubusercontent.com/cjber/forever-core/main/docs/kofi-button.png)](https://ko-fi.com/cjber)

Made by Cillian Berragan · [cillian.dev](https://cillian.dev/) · [GitHub](https://github.com/cjber)
