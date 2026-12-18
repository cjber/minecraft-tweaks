package dev.cjber.minecrafttweaks.client.mixin;

//? if <1.21.11 {
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.FogRenderer.FogMode;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?} elif <26.4 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.nio.ByteBuffer;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.entity.player.Player;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?} else {
/*import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}
import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.glasses.UnaidedSight;

//? if <1.21.11 {
@Mixin(FogRenderer.class)
abstract class BlindnessFogMixin {
   private static final float FOG_START_FRACTION = 0.25F;

   @Inject(method = "setupFog", at = @At("TAIL"))
   private static void limitUnaidedSight(Camera camera, FogMode type, float viewDistance, boolean thickFog, float tickDelta, CallbackInfo callback) {
      float distance = unaidedLimit(camera);
      if (distance > 0.0F) {
         float start = distance * FOG_START_FRACTION;
         RenderSystem.setShaderFogStart(Math.min(RenderSystem.getShaderFogStart(), start));
         RenderSystem.setShaderFogEnd(Math.min(RenderSystem.getShaderFogEnd(), distance));
      }
   }

   private static float unaidedLimit(Camera camera) {
      if (camera.getEntity() instanceof Player player
         && !player.isSpectator()
         && Glasses.hasUnaided(player)) {
         float distance = (float)UnaidedSight.sight(player);
         return distance > 0.0F ? distance : 0.0F;
      }
      return 0.0F;
   }
}
//?} elif <26.4 {
/*@Mixin(FogRenderer.class)
abstract class BlindnessFogMixin {
   @Unique
   private static float minecrafttweaks$limit;

   @Inject(method = "setupFog", at = @At("HEAD"))
   private void beginLimit(Camera camera, int chunks, DeltaTracker delta, float darkness, ClientLevel level, CallbackInfo ci) {
      minecrafttweaks$limit = unaidedLimit(camera);
   }

   @Inject(method = "setupFog", at = @At("RETURN"))
   private void endLimit(Camera camera, int chunks, DeltaTracker delta, float darkness, ClientLevel level, CallbackInfoReturnable<Vector4f> cir) {
      minecrafttweaks$limit = 0.0F;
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
      float distance = minecrafttweaks$limit;
      if (distance > 0.0F) {
         float start = distance * 0.25F;
         environmentalStart = Math.min(environmentalStart, start);
         environmentalEnd = Math.min(environmentalEnd, distance);
         renderDistanceStart = Math.min(renderDistanceStart, start);
         renderDistanceEnd = Math.min(renderDistanceEnd, distance);
      }
      original.call(buffer, offset, color, environmentalStart, environmentalEnd, renderDistanceStart, renderDistanceEnd, skyEnd, cloudEnd);
   }

   private static float unaidedLimit(Camera camera) {
      if (camera.entity() instanceof Player player
         && !player.isSpectator()
         && Glasses.hasUnaided(player)) {
         float distance = (float)UnaidedSight.sight(player);
         return distance > 0.0F ? distance : 0.0F;
      }
      return 0.0F;
   }
}
*///?} else {
/*@Mixin(FogRenderer.class)
abstract class BlindnessFogMixin {
   @Inject(method = "setupFog", at = @At("RETURN"))
   private void limitUnaidedSight(
      Camera camera,
      int chunks,
      DeltaTracker delta,
      float darkness,
      ClientLevel level,
      boolean bossFog,
      CallbackInfoReturnable<FogData> cir) {
      float distance = unaidedLimit(camera);
      if (distance > 0.0F) {
         FogData fog = cir.getReturnValue();
         if (fog != null) {
            float start = distance * 0.25F;
            fog.environmentalStart = Math.min(fog.environmentalStart, start);
            fog.environmentalEnd = Math.min(fog.environmentalEnd, distance);
            fog.renderDistanceStart = Math.min(fog.renderDistanceStart, start);
            fog.renderDistanceEnd = Math.min(fog.renderDistanceEnd, distance);
         }
      }
   }

   private static float unaidedLimit(Camera camera) {
      if (camera.entity() instanceof Player player
         && !player.isSpectator()
         && Glasses.hasUnaided(player)) {
         float distance = (float)UnaidedSight.sight(player);
         return distance > 0.0F ? distance : 0.0F;
      }
      return 0.0F;
   }
}
*///?}
