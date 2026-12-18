package dev.cjber.minecrafttweaks.client;

//? if <1.21.11 {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

/** Draws a worn pair of glasses on the wearer's face, for each loader's accessory renderer. */
public final class GlassesModel {
  private GlassesModel() {}

  public static void render(
      ItemStack stack,
      LivingEntity wearer,
      HumanoidModel<?> model,
      PoseStack poseStack,
      MultiBufferSource buffer,
      int light) {
    poseStack.pushPose();
    model.head.translateAndRotate(poseStack);
    poseStack.translate(0.0, -0.256, -0.267);
    poseStack.mulPose(new Quaternionf().rotationZ((float) Math.PI));
    poseStack.scale(0.55F, 0.55F, 0.18F);
    Minecraft.getInstance()
        .getItemRenderer()
        .renderStatic(
            stack,
            ItemDisplayContext.NONE,
            light,
            OverlayTexture.NO_OVERLAY,
            poseStack,
            buffer,
            wearer.level(),
            wearer.getId());
    poseStack.popPose();
  }
}
//?}
