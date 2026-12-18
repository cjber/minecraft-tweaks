package dev.cjber.minecrafttweaks.forge;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.platform.ClientPlatformHooks;
import dev.cjber.minecrafttweaks.platform.CurtainRenderContext;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public final class ForgeClientPlatformHooks implements ClientPlatformHooks {
  private final IEventBus modBus;

  public ForgeClientPlatformHooks(IEventBus modBus) {
    this.modBus = modBus;
  }

  @Override
  public void registerKeyMapping(KeyMapping mapping) {
    modBus.addListener(
        EventPriority.NORMAL,
        false,
        RegisterKeyMappingsEvent.class,
        event -> event.register(mapping));
  }

  @Override
  public void onEndClientTick(Consumer<Minecraft> callback) {
    MinecraftForge.EVENT_BUS.addListener(
        EventPriority.NORMAL,
        false,
        TickEvent.ClientTickEvent.class,
        event -> {
          if (event.phase == TickEvent.Phase.END) {
            callback.accept(Minecraft.getInstance());
          }
        });
  }

  @Override
  public void onRenderAfterSetup(Consumer<CurtainRenderContext> callback) {
    MinecraftForge.EVENT_BUS.addListener(
        EventPriority.NORMAL,
        false,
        RenderLevelStageEvent.class,
        event -> {
          if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level == null) return;
            callback.accept(
                new CurtainRenderContext(
                    minecraft.level,
                    event.getLevelRenderer(),
                    event.getCamera(),
                    RenderSystem.getModelViewMatrix()));
          }
        });
  }

  @Override
  public void onRenderAfterTranslucent(Runnable callback) {
    MinecraftForge.EVENT_BUS.addListener(
        EventPriority.NORMAL,
        false,
        RenderLevelStageEvent.class,
        event -> {
          if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            callback.run();
          }
        });
  }

  @Override
  public void registerGlassesRenderer() {
    if (!dev.architectury.platform.Platform.isModLoaded("curios")) return;
    CuriosRendererRegistry.register(Glasses.ROUND.get(), Renderer::new);
    CuriosRendererRegistry.register(Glasses.SQUARE.get(), Renderer::new);
    CuriosRendererRegistry.register(Glasses.HALF_MOON.get(), Renderer::new);
  }

  private static final class Renderer implements ICurioRenderer {
    @Override
    public <
            T extends net.minecraft.world.entity.LivingEntity,
            M extends net.minecraft.client.model.EntityModel<T>>
        void render(
            ItemStack stack,
            SlotContext slotContext,
            PoseStack poseStack,
            RenderLayerParent<T, M> renderLayerParent,
            MultiBufferSource buffer,
            int packedLight,
            float limbSwing,
            float limbSwingAmount,
            float partialTick,
            float ageInTicks,
            float netHeadYaw,
            float headPitch) {
      if (renderLayerParent.getModel() instanceof HumanoidModel<?> biped) {
        poseStack.pushPose();
        biped.head.translateAndRotate(poseStack);
        poseStack.translate(0.0, -0.256, -0.267);
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.scale(0.55F, 0.55F, 0.18F);
        Minecraft.getInstance()
            .getItemRenderer()
            .renderStatic(
                stack,
                ItemDisplayContext.NONE,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                slotContext.entity().level(),
                slotContext.entity().getId());
        poseStack.popPose();
      }
    }
  }
}
