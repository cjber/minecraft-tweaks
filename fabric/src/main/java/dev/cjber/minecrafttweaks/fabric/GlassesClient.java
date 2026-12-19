package dev.cjber.minecrafttweaks.fabric;

import dev.cjber.minecrafttweaks.glasses.Glasses;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
//? if <1.21.11 {
import dev.emi.trinkets.api.client.TrinketRenderer;
import dev.emi.trinkets.api.client.TrinketRendererRegistry;
//?} elif <26.4 {
/*import dev.emi.trinkets.api.client.TrinketRenderer;
import dev.emi.trinkets.api.client.TrinketRendererRegistry;
import net.minecraft.client.renderer.item.ItemStackRenderState;
*///?} else {
/*import eu.pb4.trinkets.api.client.TrinketRenderer;
import eu.pb4.trinkets.api.client.TrinketRendererRegistry;
import net.minecraft.client.renderer.item.ItemStackRenderState;
*///?}

/** Draws the glasses on the player's face. Loaded only when Trinkets is installed. */
public final class GlassesClient {
  private GlassesClient() {}

  public static void register() {
    //? if <1.21.11 {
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
            matrices.mulPose(new org.joml.Quaternionf().rotationZ((float)Math.PI));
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
    //?} elif <26.4 {
    /*TrinketRenderer render =
        (stack, slot, model, matrices, collector, light, state, limbSwing, limbSwingAmount) -> {
          if (model instanceof HumanoidModel<?> biped) {
            matrices.pushPose();
            biped.head.translateAndRotate(matrices);
            matrices.translate(0.0, -0.256, -0.267);
            matrices.mulPose(new org.joml.Matrix4f().rotationZ((float)Math.PI));
            matrices.scale(0.55F, 0.55F, 0.18F);
            ItemStackRenderState item = new ItemStackRenderState();
            Minecraft.getInstance()
                .getItemModelResolver()
                .updateForTopItem(
                    item, stack, ItemDisplayContext.NONE, Minecraft.getInstance().level, null, 0);
            item.submit(matrices, collector, light, OverlayTexture.NO_OVERLAY, 0);
            matrices.popPose();
          }
        };
    *///?} else {
    /*TrinketRenderer render =
        (stack, slot, model, matrices, collector, light, state, limbSwing, limbSwingAmount) -> {
          if (model instanceof HumanoidModel<?> biped) {
            matrices.pushPose();
            biped.head.translateAndRotate(matrices);
            matrices.translate(0.0, -0.256, -0.267);
            matrices.mulPose(new org.joml.Matrix4f().rotationZ((float)Math.PI));
            matrices.scale(0.55F, 0.55F, 0.18F);
            ItemStackRenderState item = new ItemStackRenderState();
            Minecraft.getInstance()
                .getItemModelResolver()
                .updateForTopItem(
                    item, stack, ItemDisplayContext.NONE, Minecraft.getInstance().level, null, 0);
            item.submit(matrices, collector, light, OverlayTexture.NO_OVERLAY, 0);
            matrices.popPose();
          }
        };
    *///?}
    TrinketRendererRegistry.registerRenderer(Glasses.ROUND.get(), render);
    TrinketRendererRegistry.registerRenderer(Glasses.SQUARE.get(), render);
    TrinketRendererRegistry.registerRenderer(Glasses.HALF_MOON.get(), render);
  }
}
