package dev.cjber.minecrafttweaks.client;

import com.mojang.math.Axis;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.emi.trinkets.api.client.TrinketRenderer;
import dev.emi.trinkets.api.client.TrinketRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

/** Draws the glasses on the player's face. Loaded only when Trinkets is installed. */
public final class GlassesClient {
  private GlassesClient() {}

  public static void register() {
    TrinketRenderer render =
        (stack,
            slot,
            model,
            matrices,
            consumers,
            light,
            entity,
            limbAngle,
            limbDistance,
            tickDelta,
            progress,
            yaw,
            pitch) -> {
          if (model instanceof HumanoidModel<?> biped) {
            matrices.pushPose();
            biped.head.translateAndRotate(matrices);
            matrices.translate(0.0, -0.256, -0.267);
            matrices.mulPose(Axis.ZP.rotationDegrees(180.0F));
            matrices.scale(0.55F, 0.55F, 0.18F);
            Minecraft.getInstance()
                .getItemRenderer()
                .renderStatic(
                    stack,
                    ItemDisplayContext.NONE,
                    light,
                    OverlayTexture.NO_OVERLAY,
                    matrices,
                    consumers,
                    entity.level(),
                    entity.getId());
            matrices.popPose();
          }
        };
    TrinketRendererRegistry.registerRenderer(Glasses.ROUND, render);
    TrinketRendererRegistry.registerRenderer(Glasses.SQUARE, render);
    TrinketRendererRegistry.registerRenderer(Glasses.HALF_MOON, render);
  }
}
