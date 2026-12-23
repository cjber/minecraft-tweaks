package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.client.CaveCurtainClient;
import org.spongepowered.asm.mixin.Mixin;
//? if <1.21.11 {
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.FogRenderer.FogMode;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?} elif <26.4 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.nio.ByteBuffer;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
*///?} else {
/*import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

/**
 * The render distance fog fades the last loaded walls to the sky colour in front of the Cave
 * Curtain, so it is pushed away underground. No loader has a fog hook on every version.
 */
@Mixin(FogRenderer.class)
abstract class CurtainFogMixin {
  //? if <1.21.11 {
  @Inject(method = "setupFog", at = @At("TAIL"))
  private static void clearRenderDistanceFog(
      Camera camera,
      FogMode type,
      float viewDistance,
      boolean thickFog,
      float tickDelta,
      CallbackInfo callback) {
    // One pair of values carries every fog, so only the untouched render distance pair moves.
    float start = viewDistance - Mth.clamp(viewDistance / 10.0F, 4.0F, 64.0F);
    if (type != FogMode.FOG_TERRAIN
        || RenderSystem.getShaderFogStart() != start
        || RenderSystem.getShaderFogEnd() != viewDistance) return;
    RenderSystem.setShaderFogEnd(CaveCurtainClient.fogEnd(start, viewDistance));
  }
  //?} elif <26.4 {
  /*@WrapMethod(method = "updateBuffer")
  private void clearRenderDistanceFog(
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
    original.call(
        buffer,
        offset,
        color,
        environmentalStart,
        environmentalEnd,
        renderDistanceStart,
        CaveCurtainClient.fogEnd(renderDistanceStart, renderDistanceEnd),
        skyEnd,
        cloudEnd);
  }
  *///?} else {
  /*@Inject(method = "setupFog", at = @At("RETURN"))
  private void clearRenderDistanceFog(
      Camera camera,
      int chunks,
      DeltaTracker delta,
      float darkness,
      ClientLevel level,
      boolean bossFog,
      CallbackInfoReturnable<FogData> callback) {
    FogData fog = callback.getReturnValue();
    if (fog == null) return;
    fog.renderDistanceEnd =
        CaveCurtainClient.fogEnd(fog.renderDistanceStart, fog.renderDistanceEnd);
  }
  *///?}
}
