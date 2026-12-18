package dev.cjber.minecrafttweaks.homestead;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

@SuppressWarnings("deprecation")
public final class SprinklerBlock extends Block {
  private static final VoxelShape SHAPE =
      Shapes.or(
          Block.box(4.0, 0.0, 4.0, 12.0, 3.0, 12.0),
          new VoxelShape[] {
            Block.box(7.0, 3.0, 7.0, 9.0, 10.0, 9.0), Block.box(5.0, 10.0, 5.0, 11.0, 13.0, 11.0)
          });

  public SprinklerBlock(Properties settings) {
    super(settings);
  }

  public VoxelShape getShape(
      BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
    for (int i = 0; i < 3; i++) {
      double angle = random.nextDouble() * Math.PI * 2.0;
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
