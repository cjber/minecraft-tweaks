package dev.cjber.minecrafttweaks.homestead;

import com.mojang.serialization.MapCodec;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * A figure on a post. Every second it gives each crop in reach a chance of one extra random tick,
 * which is the game's own growth step, so the field ripens faster without any new growth rules.
 */
public final class ScarecrowBlock extends HorizontalFacingBlock {
  public static final MapCodec<ScarecrowBlock> CODEC = createCodec(ScarecrowBlock::new);

  /** Ticks between checks. */
  static final int PERIOD = 20;

  /** One in this many crops gets a growth tick each check. */
  static final int ODDS = 10;

  private static final VoxelShape SHAPE =
      VoxelShapes.union(
          Block.createCuboidShape(6, 0, 6, 10, 9, 10),
          Block.createCuboidShape(1, 6, 7, 15, 9, 9),
          Block.createCuboidShape(3, 9, 3, 13, 16, 13));

  public ScarecrowBlock(Settings settings) {
    super(settings);
    setDefaultState(
        getStateManager().getDefaultState().with(FACING, net.minecraft.util.math.Direction.NORTH));
  }

  @Override
  protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
    builder.add(FACING);
  }

  @Override
  public BlockState getPlacementState(ItemPlacementContext context) {
    return getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
  }

  @Override
  protected VoxelShape getOutlineShape(
      BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
    return SHAPE;
  }

  @Override
  protected void onBlockAdded(
      BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
    if (!oldState.isOf(this)) world.scheduleBlockTick(pos, this, PERIOD);
  }

  @Override
  protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
    world.scheduleBlockTick(pos, this, PERIOD);
    if (!ConfigFile.get().scarecrow) return;
    for (BlockPos crop :
        BlockPos.iterate(
            pos.add(-Reach.SCARECROW_RADIUS, -Reach.SCARECROW_DOWN, -Reach.SCARECROW_RADIUS),
            pos.add(Reach.SCARECROW_RADIUS, Reach.SCARECROW_UP, Reach.SCARECROW_RADIUS))) {
      BlockState cropState = world.getBlockState(crop);
      if (cropState.isIn(BlockTags.CROPS)
          && Reach.scarecrowWatches(
              crop.getX() - pos.getX(), crop.getY() - pos.getY(), crop.getZ() - pos.getZ())
          && random.nextInt(ODDS) == 0) {
        cropState.randomTick(world, crop.toImmutable(), random);
      }
    }
  }
}
