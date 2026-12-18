package dev.cjber.minecrafttweaks.client.mixin;

import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.glasses.UnaidedSight;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//? if <1.21.11 {
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.FogRenderer.FogMode;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?} elif <26.4 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.nio.ByteBuffer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?} else {
/*import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

/**
 * No loader has a fog hook on every version, so the unaided sight limit narrows the fog after
 * vanilla sets it. Fog starts at a quarter of the limit and reaches full strength at the limit.
 */
@Mixin(FogRenderer.class)
abstract class BlindnessFogMixin {
  @Unique private static final float FOG_START_FRACTION = 0.25F;

  //? if <1.21.11 {
  @Inject(method = "setupFog", at = @At("TAIL"))
  private static void limitUnaidedSight(
      Camera camera,
      FogMode type,
      float viewDistance,
      boolean thickFog,
      float tickDelta,
      CallbackInfo callback) {
    float distance = unaidedLimit(camera);
    if (distance <= 0.0F) return;
    RenderSystem.setShaderFogStart(
        Math.min(RenderSystem.getShaderFogStart(), distance * FOG_START_FRACTION));
    RenderSystem.setShaderFogEnd(Math.min(RenderSystem.getShaderFogEnd(), distance));
  }
  //?} elif <26.4 {
  /*// setupFog writes the fog into a buffer through updateBuffer, so the limit is held for the
  // duration of setupFog and applied to the values updateBuffer receives.
  @Unique private static float limit;

  @Inject(method = "setupFog", at = @At("HEAD"))
  private void beginLimit(
      Camera camera,
      int chunks,
      DeltaTracker delta,
      float darkness,
      ClientLevel level,
      CallbackInfoReturnable<Vector4f> callback) {
    limit = unaidedLimit(camera);
  }

  @Inject(method = "setupFog", at = @At("RETURN"))
  private void endLimit(
      Camera camera,
      int chunks,
      DeltaTracker delta,
      float darkness,
      ClientLevel level,
      CallbackInfoReturnable<Vector4f> callback) {
    limit = 0.0F;
  }

  @WrapMethod(method = "updateBuffer")
  private void clampFog(
      ByteBuffer buffer,
      int offset,
      Vector4f color,
      float environmentalStart,
      float environmentalEnd,
      float renderDistanceStart,
      float renderDistanceEnd,
      float skyEnd,
      float cloudEnd,
      Operation<Void> original) {
    if (limit > 0.0F) {
      float start = limit * FOG_START_FRACTION;
      environmentalStart = Math.min(environmentalStart, start);
      environmentalEnd = Math.min(environmentalEnd, limit);
      renderDistanceStart = Math.min(renderDistanceStart, start);
      renderDistanceEnd = Math.min(renderDistanceEnd, limit);
    }
    original.call(
        buffer,
        offset,
        color,
        environmentalStart,
        environmentalEnd,
        renderDistanceStart,
        renderDistanceEnd,
        skyEnd,
        cloudEnd);
  }
  *///?} else {
  /*@Inject(method = "setupFog", at = @At("RETURN"))
  private void limitUnaidedSight(
      Camera camera,
      int chunks,
      DeltaTracker delta,
      float darkness,
      ClientLevel level,
      boolean bossFog,
      CallbackInfoReturnable<FogData> callback) {
    float distance = unaidedLimit(camera);
    FogData fog = callback.getReturnValue();
    if (distance <= 0.0F || fog == null) return;
    float start = distance * FOG_START_FRACTION;
    fog.environmentalStart = Math.min(fog.environmentalStart, start);
    fog.environmentalEnd = Math.min(fog.environmentalEnd, distance);
    fog.renderDistanceStart = Math.min(fog.renderDistanceStart, start);
    fog.renderDistanceEnd = Math.min(fog.renderDistanceEnd, distance);
  }
  *///?}

  /** The unaided sight limit for the camera's player, or 0 when nothing limits it. */
  @Unique
  private static float unaidedLimit(Camera camera) {
    //? if <1.21.11 {
    if (!(camera.getEntity() instanceof Player player)) return 0.0F;
    //?} else {
    /*if (!(camera.entity() instanceof Player player)) return 0.0F;
    *///?}
    if (player.isSpectator() || !Glasses.hasUnaided(player)) return 0.0F;
    return Math.max((float) UnaidedSight.sight(player), 0.0F);
  }
}
