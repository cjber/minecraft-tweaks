package dev.cjber.minecrafttweaks.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.glasses.UnaidedSight;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fabric API has no fog hook, so the unaided sight limit narrows the fog after vanilla sets it. Fog
 * starts at a quarter of the limit and reaches full strength at the limit.
 */
@Mixin(BackgroundRenderer.class)
abstract class BlindnessFogMixin {
  private static final float FOG_START_FRACTION = 0.25F;

  @Inject(method = "applyFog", at = @At("TAIL"))
  private static void limitUnaidedSight(
      Camera camera,
      BackgroundRenderer.FogType type,
      float viewDistance,
      boolean thickFog,
      float tickDelta,
      CallbackInfo callback) {
    if (camera.getFocusedEntity() instanceof PlayerEntity player
        && !player.isSpectator()
        && player.hasStatusEffect(Glasses.unaided())) {
      float distance = (float) player.getAttributeValue(UnaidedSight.ATTRIBUTE);
      if (distance > 0) {
        float start = distance * FOG_START_FRACTION;
        RenderSystem.setShaderFogStart(Math.min(RenderSystem.getShaderFogStart(), start));
        RenderSystem.setShaderFogEnd(Math.min(RenderSystem.getShaderFogEnd(), distance));
      }
    }
  }
}
