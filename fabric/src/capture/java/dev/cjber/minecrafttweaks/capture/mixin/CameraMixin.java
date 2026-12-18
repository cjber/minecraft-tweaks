package dev.cjber.minecrafttweaks.capture.mixin;

import dev.cjber.minecrafttweaks.capture.FreeCamera;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Puts the camera where the scene wants it. The game draws the client's own player only through a
 * camera focused on them, so a free view of the player at work has to move that camera. Fabric API
 * has no event to set the camera's position or rotation.
 */
@Mixin(Camera.class)
abstract class CameraMixin {
  @Shadow
  protected abstract void setPosition(Vec3 pos);

  @Shadow
  protected abstract void setRotation(float yaw, float pitch);

  @Inject(method = "setup", at = @At("TAIL"))
  private void minecrafttweaks$frameScene(
      BlockGetter area,
      Entity focusedEntity,
      boolean thirdPerson,
      boolean inverseView,
      float tickDelta,
      CallbackInfo info) {
    FreeCamera.View view = FreeCamera.view;
    if (view == null) return;
    setPosition(view.pos());
    setRotation(view.yaw(), view.pitch());
  }
}
