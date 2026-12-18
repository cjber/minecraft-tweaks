package dev.cjber.minecrafttweaks.homestead;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** The Sprinkler and Scarecrow blocks: content for the farm that the switchable tweaks lack. */
public final class Homestead {
  public static final String NAMESPACE = "minecrafttweaks";

  public static final DeferredRegister<Block> BLOCKS =
      DeferredRegister.create(NAMESPACE, Registries.BLOCK);
  public static final DeferredRegister<Item> ITEMS =
      DeferredRegister.create(NAMESPACE, Registries.ITEM);

  public static final Block SPRINKLER =
      new SprinklerBlock(
          Properties.of()
              .mapColor(MapColor.COLOR_ORANGE)
              .strength(1.5F, 3.0F)
              .sound(SoundType.COPPER)
              .requiresCorrectToolForDrops()
              .noOcclusion());
  public static final Block SCARECROW =
      new ScarecrowBlock(
          Properties.of()
              .mapColor(MapColor.COLOR_YELLOW)
              .strength(0.8F)
              .sound(SoundType.GRASS)
              .noOcclusion()
              .pushReaction(PushReaction.DESTROY));
  public static final Item SPRINKLER_ITEM = new BlockItem(SPRINKLER, new Item.Properties());
  public static final Item SCARECROW_ITEM = new BlockItem(SCARECROW, new Item.Properties());

  static {
    BLOCKS.register("sprinkler", () -> SPRINKLER);
    BLOCKS.register("scarecrow", () -> SCARECROW);
    ITEMS.register("sprinkler", () -> SPRINKLER_ITEM);
    ITEMS.register("scarecrow", () -> SCARECROW_ITEM);
  }

  private Homestead() {}

  public static ResourceLocation id(String path) {
    return ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
  }

  public static void register() {
    BLOCKS.register();
    ITEMS.register();
    CreativeTabRegistry.appendBuiltin(
        BuiltInRegistries.CREATIVE_MODE_TAB.getOrThrow(
            CreativeModeTabs.FUNCTIONAL_BLOCKS),
        SPRINKLER_ITEM,
        SCARECROW_ITEM);
  }

  /** True when a switched-on sprinkler stands within reach of this farmland. */
  public static boolean waters(LevelReader world, BlockPos farmland) {
    if (!ConfigFile.get().sprinkler) return false;
    int r = Reach.SPRINKLER_RADIUS;
    for (BlockPos pos : BlockPos.betweenClosed(farmland.offset(-r, 0, -r), farmland.offset(r, 2, r))) {
      if (world.getBlockState(pos).is(SPRINKLER)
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
