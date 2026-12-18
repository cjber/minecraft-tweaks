package dev.cjber.minecrafttweaks.homestead;

import dev.cjber.minecrafttweaks.config.ConfigFile;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** A copper nozzle on a pedestal. {@link Homestead#waters} makes farmland near it count as wet. */
public final class SprinklerBlock extends Block {
  private static final VoxelShape SHAPE =
      VoxelShapes.union(
          Block.createCuboidShape(4, 0, 4, 12, 3, 12),
          Block.createCuboidShape(7, 3, 7, 9, 10, 9),
          Block.createCuboidShape(5, 10, 5, 11, 13, 11));

  public SprinklerBlock(Settings settings) {
    super(settings);
  }

  @Override
  protected VoxelShape getOutlineShape(
      BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
    return SHAPE;
  }

  /** Droplets arc out of the nozzle, so a player can see which sprinklers are working. */
  @Override
  public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
    if (!ConfigFile.get().sprinkler) return;
    for (int i = 0; i < 3; i++) {
      double angle = random.nextDouble() * Math.PI * 2;
      world.addParticle(
          ParticleTypes.SPLASH,
          pos.getX() + 0.5,
          pos.getY() + 0.85,
          pos.getZ() + 0.5,
          Math.cos(angle) * 0.25,
          0.3,
          Math.sin(angle) * 0.25);
    }
  }
}
