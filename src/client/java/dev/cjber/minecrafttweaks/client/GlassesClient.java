package dev.cjber.minecrafttweaks.client;

import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.emi.trinkets.api.client.TrinketRenderer;
import dev.emi.trinkets.api.client.TrinketRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.util.math.RotationAxis;

/** Draws the glasses on the player's face. Loaded only when Trinkets is installed. */
final class GlassesClient {
  private GlassesClient() {}

  static void register() {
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
          if (model instanceof BipedEntityModel<?> biped) {
            matrices.push();
            biped.head.rotate(matrices);
            matrices.translate(0, -0.256, -0.267);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180));
            matrices.scale(0.55F, 0.55F, 0.18F);
            MinecraftClient.getInstance()
                .getItemRenderer()
                .renderItem(
                    stack,
                    ModelTransformationMode.NONE,
                    light,
                    OverlayTexture.DEFAULT_UV,
                    matrices,
                    consumers,
                    entity.getWorld(),
                    entity.getId());
            matrices.pop();
          }
        };
    TrinketRendererRegistry.registerRenderer(Glasses.ROUND, render);
    TrinketRendererRegistry.registerRenderer(Glasses.SQUARE, render);
    TrinketRendererRegistry.registerRenderer(Glasses.HALF_MOON, render);
  }
}
