package dev.cjber.minecrafttweaks.homestead;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
//? if <1.21.11 {
import net.minecraft.resources.ResourceLocation;
//?} else {
/*import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
*///?}
//? if <26.4 {
import net.minecraft.world.level.block.SoundType;
//?} else {
/*import net.minecraft.world.level.block.sounds.BlockSoundSets;
*///?}

/** The Sprinkler and Scarecrow blocks: content for the farm that the switchable tweaks lack. */
public final class Homestead {
  public static final String NAMESPACE = "minecrafttweaks";

  public static final DeferredRegister<Block> BLOCKS =
      DeferredRegister.create(NAMESPACE, Registries.BLOCK);
  public static final DeferredRegister<Item> ITEMS =
      DeferredRegister.create(NAMESPACE, Registries.ITEM);

  public static final RegistrySupplier<Block> SPRINKLER =
      BLOCKS.register(
          "sprinkler",
          () ->
              new SprinklerBlock(
                  Properties.of()
                      .mapColor(MapColor.COLOR_ORANGE)
                      .strength(1.5F, 3.0F)
                      //? if <26.4 {
                      .sound(SoundType.COPPER)
                      //?} else {
                      /*.sound(BlockSoundSets.COPPER)
                      *///?}
                      .requiresCorrectToolForDrops()
                      //? if >=1.21.11 {
                      /*.setId(ResourceKey.create(Registries.BLOCK, id("sprinkler")))
                      *///?}
                      .noOcclusion()));
  public static final RegistrySupplier<Block> SCARECROW =
      BLOCKS.register(
          "scarecrow",
          () ->
              new ScarecrowBlock(
                  Properties.of()
                      .mapColor(MapColor.COLOR_YELLOW)
                      .strength(0.8F)
                      //? if <26.4 {
                      .sound(SoundType.GRASS)
                      //?} else {
                      /*.sound(BlockSoundSets.GRASS)
                      *///?}
                      //? if <26.3 {
                      .pushReaction(PushReaction.DESTROY)
                      //?} else {
                      /*.pushReaction(PushReaction.POPPED)
                      *///?}
                      //? if >=1.21.11 {
                      /*.setId(ResourceKey.create(Registries.BLOCK, id("scarecrow")))
                      *///?}
                      .noOcclusion()));
  public static final RegistrySupplier<Item> SPRINKLER_ITEM =
      ITEMS.register("sprinkler", () -> new BlockItem(SPRINKLER.get(), itemProperties("sprinkler")));
  public static final RegistrySupplier<Item> SCARECROW_ITEM =
      ITEMS.register(
          "scarecrow", () -> new BlockItem(SCARECROW.get(), itemProperties("scarecrow")));

  private static Item.Properties itemProperties(String path) {
    Item.Properties properties = new Item.Properties();
    //? if >=1.21.11 {
    /*properties.setId(ResourceKey.create(Registries.ITEM, id(path)));
    // Both items place a block, which holds their name.
    properties.useBlockDescriptionPrefix();
    *///?}
    return properties;
  }

  private Homestead() {}

  //? if <1.21 {
  /*public static ResourceLocation id(String path) {
    return new ResourceLocation(NAMESPACE, path);
  }
  *///?} elif <1.21.11 {
  public static ResourceLocation id(String path) {
    return ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
  }
  //?} else {
  /*public static Identifier id(String path) {
    return Identifier.fromNamespaceAndPath(NAMESPACE, path);
  }
  *///?}

  public static void register() {
    BLOCKS.register();
    ITEMS.register();
    CreativeTabRegistry.append(CreativeModeTabs.FUNCTIONAL_BLOCKS, SPRINKLER_ITEM, SCARECROW_ITEM);
  }

  /** True when a switched-on sprinkler stands within reach of this farmland. */
  public static boolean waters(LevelReader world, BlockPos farmland) {
    if (!ConfigFile.get().sprinkler) {
      return false;
    }
    int r = Reach.SPRINKLER_RADIUS;
    for (BlockPos pos :
        BlockPos.betweenClosed(farmland.offset(-r, 0, -r), farmland.offset(r, 2, r))) {
      if (world.getBlockState(pos).is(SPRINKLER.get())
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
