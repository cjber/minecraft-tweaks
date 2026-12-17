package dev.cjber.minecrafttweaks.doors;

import dev.cjber.minecrafttweaks.config.ConfigFile;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** Opens or closes the matching door beside one a player just used. */
public final class DoubleDoors {
  private DoubleDoors() {}

  /**
   * The other half of a double door: vanilla gives the second door the opposite hinge, so a
   * left-hinged door's partner sits on its right and a right-hinged door's on its left.
   */
  public static BlockPos partner(BlockPos pos, BlockState door) {
    Direction facing = door.get(DoorBlock.FACING);
    Direction side =
        door.get(DoorBlock.HINGE) == DoorHinge.LEFT
            ? facing.rotateYClockwise()
            : facing.rotateYCounterclockwise();
    return pos.offset(side);
  }

  public static void afterUse(PlayerEntity player, World world, BlockPos pos) {
    if (world.isClient || player.isSneaking() || !ConfigFile.get().doubleDoors) return;
    BlockState door = world.getBlockState(pos);
    if (!(door.getBlock() instanceof DoorBlock)) return;
    BlockPos otherPos = partner(pos, door);
    BlockState other = world.getBlockState(otherPos);
    if (other.getBlock() instanceof DoorBlock otherDoor
        && otherDoor.getBlockSetType().canOpenByHand()
        && other.get(DoorBlock.FACING) == door.get(DoorBlock.FACING)
        && other.get(DoorBlock.HINGE) != door.get(DoorBlock.HINGE)
        && other.get(DoorBlock.HALF) == door.get(DoorBlock.HALF)
        && other.get(DoorBlock.OPEN) != door.get(DoorBlock.OPEN)) {
      otherDoor.setOpen(player, world, other, otherPos, door.get(DoorBlock.OPEN));
    }
  }
}
