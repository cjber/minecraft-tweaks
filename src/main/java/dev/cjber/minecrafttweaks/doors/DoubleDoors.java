package dev.cjber.minecrafttweaks.doors;

import dev.cjber.minecrafttweaks.config.ConfigFile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

/** Opens or closes the matching door beside one a player just used. */
public final class DoubleDoors {
  private DoubleDoors() {}

  /**
   * The other half of a double door: vanilla gives the second door the opposite hinge, so a
   * left-hinged door's partner sits on its right and a right-hinged door's on its left.
   */
  public static BlockPos partner(BlockPos pos, BlockState door) {
    Direction facing = door.getValue(DoorBlock.FACING);
    Direction side =
        door.getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT
            ? facing.getClockWise()
            : facing.getCounterClockWise();
    return pos.relative(side);
  }

  public static void afterUse(Player player, Level world, BlockPos pos) {
    if (world.isClientSide() || player.isShiftKeyDown() || !ConfigFile.get().doubleDoors) return;
    BlockState door = world.getBlockState(pos);
    if (!(door.getBlock() instanceof DoorBlock)) return;
    BlockPos otherPos = partner(pos, door);
    BlockState other = world.getBlockState(otherPos);
    if (other.getBlock() instanceof DoorBlock otherDoor
        && otherDoor.type().canOpenByHand()
        && other.getValue(DoorBlock.FACING) == door.getValue(DoorBlock.FACING)
        && other.getValue(DoorBlock.HINGE) != door.getValue(DoorBlock.HINGE)
        && other.getValue(DoorBlock.HALF) == door.getValue(DoorBlock.HALF)
        && other.getValue(DoorBlock.OPEN) != door.getValue(DoorBlock.OPEN)) {
      otherDoor.setOpen(player, world, other, otherPos, door.getValue(DoorBlock.OPEN));
    }
  }
}
