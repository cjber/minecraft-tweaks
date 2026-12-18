package dev.cjber.minecrafttweaks.capture;

import net.minecraft.world.phys.Vec3;

/** A camera placed by a scene, so a shot can show the client's own player from outside. */
public final class FreeCamera {
  /** Where the camera stands and the way it looks. */
  public record View(Vec3 pos, float yaw, float pitch) {
    /** The view from {@code from} towards {@code at}. */
    static View looking(Vec3 from, Vec3 at) {
      Vec3 to = at.subtract(from);
      return new View(
          from,
          (float) Math.toDegrees(Math.atan2(-to.x, to.z)),
          (float) Math.toDegrees(-Math.atan2(to.y, Math.hypot(to.x, to.z))));
    }
  }

  /** The scene's camera, or null for the player's own. */
  public static View view;

  private FreeCamera() {}
}
