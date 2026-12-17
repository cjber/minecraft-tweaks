package dev.cjber.minecrafttweaks.capture.mixin;

import dev.cjber.minecrafttweaks.capture.FarmScene;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Puts the camera where the farm scene wants it. The game draws the client's own player only
 * through a camera focused on them, so a free view of the player at work has to move that camera.
 * Fabric API has no event to set the camera's position or rotation.
 */
@Mixin(Camera.class)
abstract class CameraMixin {
  @Shadow
  protected abstract void setPos(Vec3d pos);

  @Shadow
  protected abstract void setRotation(float yaw, float pitch);

  @Inject(method = "update", at = @At("TAIL"))
  private void minecrafttweaks$frameScene(
      BlockView area,
      Entity focusedEntity,
      boolean thirdPerson,
      boolean inverseView,
      float tickDelta,
      CallbackInfo info) {
    FarmScene.Camera camera = FarmScene.camera;
    if (camera == null) return;
    setPos(camera.pos());
    setRotation(camera.yaw(), camera.pitch());
  }
}
