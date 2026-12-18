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
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

@SuppressWarnings("deprecation")
public final class ScarecrowBlock extends HorizontalDirectionalBlock {
   //? if >=1.21 && <26.4 {
   public static final MapCodec<ScarecrowBlock> CODEC = simpleCodec(ScarecrowBlock::new);
   //?}
   static final int PERIOD = 20;
   static final int ODDS = 10;
   private static final VoxelShape SHAPE = Shapes.or(
      Block.box(6.0, 0.0, 6.0, 10.0, 9.0, 10.0), new VoxelShape[]{Block.box(1.0, 6.0, 7.0, 15.0, 9.0, 9.0), Block.box(3.0, 9.0, 3.0, 13.0, 16.0, 13.0)}
   );

   public ScarecrowBlock(Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)((BlockState)this.getStateDefinition().any()).setValue(FACING, Direction.NORTH));
   }

   //? if >=1.21 && <26.4 {
   protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }
   //?}

   public void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify) {
      if (!oldState.is(this)) {
         world.scheduleTick(pos, this, 20);
      }
   }

   public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
      world.scheduleTick(pos, this, 20);
      if (ConfigFile.get().scarecrow) {
         for (BlockPos crop : BlockPos.betweenClosed(pos.offset(-6, -2, -6), pos.offset(6, 3, 6))) {
            BlockState cropState = world.getBlockState(crop);
            if (cropState.is(BlockTags.CROPS)
               && Reach.scarecrowWatches(crop.getX() - pos.getX(), crop.getY() - pos.getY(), crop.getZ() - pos.getZ())
               && random.nextInt(10) == 0) {
               cropState.randomTick(world, crop.immutable(), random);
            }
         }
      }
   }
}
