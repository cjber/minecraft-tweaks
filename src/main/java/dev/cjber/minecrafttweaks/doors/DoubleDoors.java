package dev.cjber.minecrafttweaks.doors;

import dev.cjber.minecrafttweaks.config.ConfigFile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

public final class DoubleDoors {
   private DoubleDoors() {
   }

   public static BlockPos partner(BlockPos pos, BlockState door) {
      Direction facing = (Direction)door.getValue(DoorBlock.FACING);
      Direction side = door.getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT ? facing.getClockWise() : facing.getCounterClockWise();
      return pos.relative(side);
   }

   public static void afterUse(Player player, Level world, BlockPos pos) {
      if (!world.isClientSide() && !player.isShiftKeyDown() && ConfigFile.get().doubleDoors) {
         BlockState door = world.getBlockState(pos);
         if (door.getBlock() instanceof DoorBlock) {
            BlockPos otherPos = partner(pos, door);
            BlockState other = world.getBlockState(otherPos);
            if (other.getBlock() instanceof DoorBlock otherDoor
               && otherDoor.type().canOpenByHand()
               && other.getValue(DoorBlock.FACING) == door.getValue(DoorBlock.FACING)
               && other.getValue(DoorBlock.HINGE) != door.getValue(DoorBlock.HINGE)
               && other.getValue(DoorBlock.HALF) == door.getValue(DoorBlock.HALF)
               && other.getValue(DoorBlock.OPEN) != door.getValue(DoorBlock.OPEN)) {
               otherDoor.setOpen(player, world, other, otherPos, (Boolean)door.getValue(DoorBlock.OPEN));
            }
         }
      }
   }
}
