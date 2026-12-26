package dev.cjber.minecrafttweaks.homestead;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A copper nozzle on a pedestal. {@link Homestead#waters} makes farmland near it count as wet. */
// Overriding block behaviour means overriding methods vanilla marks deprecated for callers.
@SuppressWarnings("deprecation")
public final class SprinklerBlock extends Block {
  private static final VoxelShape SHAPE =
      Shapes.or(
          Block.box(4, 0, 4, 12, 3, 12),
          Block.box(7, 3, 7, 9, 10, 9),
          Block.box(5, 10, 5, 11, 13, 11));

  public SprinklerBlock(Properties properties) {
    super(properties);
  }

  @Override
  public VoxelShape getShape(
      BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  /** Droplets arc out of the nozzle, so a player can see which sprinklers are working. */
  @Override
  public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
    if (!SprinklerSpray.isSpraying()) {
      return;
    }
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
