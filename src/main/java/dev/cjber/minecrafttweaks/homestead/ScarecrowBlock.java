package dev.cjber.minecrafttweaks.homestead;

//? if >=1.21 && <26.4 {
import com.mojang.serialization.MapCodec;
//?}
import dev.cjber.minecrafttweaks.config.ConfigFile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A figure on a post. Every second it gives each crop in reach a chance of one extra random tick,
 * which is the game's own growth step, so the field ripens faster without any new growth rules.
 */
// Overriding block behaviour means overriding methods vanilla marks deprecated for callers.
@SuppressWarnings("deprecation")
public final class ScarecrowBlock extends HorizontalDirectionalBlock {
  //? if >=1.21 && <26.4 {
  public static final MapCodec<ScarecrowBlock> CODEC = simpleCodec(ScarecrowBlock::new);
  //?}

  /** Ticks between checks. */
  static final int PERIOD = 20;

  /** One in this many crops gets a growth tick each check. */
  static final int ODDS = 10;

  private static final VoxelShape SHAPE =
      Shapes.or(
          Block.box(6, 0, 6, 10, 9, 10),
          Block.box(1, 6, 7, 15, 9, 9),
          Block.box(3, 9, 3, 13, 16, 13));

  public ScarecrowBlock(Properties properties) {
    super(properties);
    registerDefaultState(getStateDefinition().any().setValue(FACING, Direction.NORTH));
  }

  //? if >=1.21 && <26.4 {
  @Override
  protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
    return CODEC;
  }
  //?}

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
  }

  @Override
  public VoxelShape getShape(
      BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
    return SHAPE;
  }

  @Override
  public void onPlace(
      BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify) {
    if (!oldState.is(this)) world.scheduleTick(pos, this, PERIOD);
  }

  @Override
  public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
    world.scheduleTick(pos, this, PERIOD);
    if (!ConfigFile.get().scarecrow) return;
    for (BlockPos crop :
        BlockPos.betweenClosed(
            pos.offset(-Reach.SCARECROW_RADIUS, -Reach.SCARECROW_DOWN, -Reach.SCARECROW_RADIUS),
            pos.offset(Reach.SCARECROW_RADIUS, Reach.SCARECROW_UP, Reach.SCARECROW_RADIUS))) {
      BlockState cropState = world.getBlockState(crop);
      if (cropState.is(BlockTags.CROPS)
          && Reach.scarecrowWatches(
              crop.getX() - pos.getX(), crop.getY() - pos.getY(), crop.getZ() - pos.getZ())
          && random.nextInt(ODDS) == 0) {
        cropState.randomTick(world, crop.immutable(), random);
      }
    }
  }
}
