package dev.cjber.minecrafttweaks.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.glasses.UnaidedSight;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.FogRenderer.FogMode;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
abstract class BlindnessFogMixin {
   private static final float FOG_START_FRACTION = 0.25F;

   @Inject(method = "setupFog", at = @At("TAIL"))
   private static void limitUnaidedSight(Camera camera, FogMode type, float viewDistance, boolean thickFog, float tickDelta, CallbackInfo callback) {
      if (camera.getEntity() instanceof Player player && !player.isSpectator() && player.hasEffect(Glasses.unaided())) {
         float distance = (float)player.getAttributeValue(UnaidedSight.ATTRIBUTE);
         if (distance > 0.0F) {
            float start = distance * 0.25F;
            RenderSystem.setShaderFogStart(Math.min(RenderSystem.getShaderFogStart(), start));
            RenderSystem.setShaderFogEnd(Math.min(RenderSystem.getShaderFogEnd(), distance));
         }
      }
   }
}
