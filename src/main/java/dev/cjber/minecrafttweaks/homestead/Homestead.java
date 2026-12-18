package dev.cjber.minecrafttweaks.homestead;

import dev.cjber.minecrafttweaks.config.ConfigFile;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

/** The Sprinkler and Scarecrow blocks: content for the farm that the switchable tweaks lack. */
public final class Homestead {
  public static final String NAMESPACE = "minecrafttweaks";

  public static final Block SPRINKLER =
      new SprinklerBlock(
          AbstractBlock.Settings.create()
              .mapColor(MapColor.ORANGE)
              .strength(1.5F, 3.0F)
              .sounds(BlockSoundGroup.COPPER)
              .requiresTool()
              .nonOpaque());
  public static final Block SCARECROW =
      new ScarecrowBlock(
          AbstractBlock.Settings.create()
              .mapColor(MapColor.YELLOW)
              .strength(0.8F)
              .sounds(BlockSoundGroup.GRASS)
              .nonOpaque()
              .pistonBehavior(PistonBehavior.DESTROY));

  private Homestead() {}

  public static Identifier id(String path) {
    return Identifier.of(NAMESPACE, path);
  }

  public static void register() {
    Registry.register(Registries.BLOCK, id("sprinkler"), SPRINKLER);
    Registry.register(Registries.BLOCK, id("scarecrow"), SCARECROW);
    Item sprinkler =
        Registry.register(
            Registries.ITEM, id("sprinkler"), new BlockItem(SPRINKLER, new Item.Settings()));
    Item scarecrow =
        Registry.register(
            Registries.ITEM, id("scarecrow"), new BlockItem(SCARECROW, new Item.Settings()));
    ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL)
        .register(entries -> {
          entries.add(sprinkler);
          entries.add(scarecrow);
        });
  }

  /** True when a switched-on sprinkler stands within reach of this farmland. */
  public static boolean waters(WorldView world, BlockPos farmland) {
    if (!ConfigFile.get().sprinkler) return false;
    int r = Reach.SPRINKLER_RADIUS;
    for (BlockPos pos : BlockPos.iterate(farmland.add(-r, 0, -r), farmland.add(r, 2, r))) {
      if (world.getBlockState(pos).isOf(SPRINKLER)
          && Reach.sprinklerWaters(
              pos.getX() - farmland.getX(),
              pos.getY() - farmland.getY(),
              pos.getZ() - farmland.getZ())) {
        return true;
      }
    }
    return false;
  }
}
