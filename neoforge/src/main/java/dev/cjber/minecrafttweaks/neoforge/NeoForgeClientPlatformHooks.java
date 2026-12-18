package dev.cjber.minecrafttweaks.neoforge;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import dev.cjber.minecrafttweaks.platform.ClientPlatformHooks;
import dev.cjber.minecrafttweaks.platform.CurtainRenderContext;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;
//? if <1.21.11 {
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
//?} else {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
*///?}
//? if >=26.4 {
/*import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
*///?}
import org.joml.Matrix4f;

public final class NeoForgeClientPlatformHooks implements ClientPlatformHooks {
  private final IEventBus modBus;

  public NeoForgeClientPlatformHooks(IEventBus modBus) {
    this.modBus = modBus;
  }

  @Override
  public void registerKeyMapping(KeyMapping mapping) {
    modBus.addListener(
        RegisterKeyMappingsEvent.class, event -> event.register(mapping));
  }

  @Override
  public void onEndClientTick(Consumer<Minecraft> callback) {
    NeoForge.EVENT_BUS.addListener(
        ClientTickEvent.Post.class, event -> callback.accept(Minecraft.getInstance()));
  }

  @Override
  public void onRenderAfterSetup(Consumer<CurtainRenderContext> callback) {
    //? if <1.21.11 {
    NeoForge.EVENT_BUS.addListener(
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
                    event.getModelViewMatrix()));
          }
        });
    //?} elif <26.4 {
    /*NeoForge.EVENT_BUS.addListener(
        RenderLevelStageEvent.AfterSky.class,
        event -> {
          Minecraft minecraft = Minecraft.getInstance();
          if (minecraft.level == null) return;
          callback.accept(
              new CurtainRenderContext(
                  minecraft.level,
                  event.getLevelRenderer(),
                  minecraft.gameRenderer.getMainCamera(),
                  event.getModelViewMatrix(),
                  event.getPoseStack(),
                  null));
        });
    *///?} else {
    /*NeoForge.EVENT_BUS.addListener(
        SubmitCustomGeometryEvent.class,
        event -> {
          Minecraft minecraft = Minecraft.getInstance();
          if (minecraft.level == null) return;
          callback.accept(
              new CurtainRenderContext(
                  minecraft.level,
                  minecraft.levelRenderer,
                  minecraft.gameRenderer.mainCamera(),
                  new Matrix4f(),
                  event.getPoseStack(),
                  event.getSubmitNodeCollector()));
        });
    *///?}
  }

  @Override
  public void onRenderAfterTranslucent(Runnable callback) {
    //? if <1.21.11 {
    NeoForge.EVENT_BUS.addListener(
        RenderLevelStageEvent.class,
        event -> {
          if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            callback.run();
          }
        });
    //?} else {
    /*NeoForge.EVENT_BUS.addListener(
        RenderLevelStageEvent.AfterTranslucentBlocks.class,
        event -> callback.run());
    *///?}
  }

  @Override
  public void registerGlassesRenderer() {
    if (!dev.architectury.platform.Platform.isModLoaded("curios")) return;
    //? if <1.21.11 {
    CuriosRendererRegistry.register(Glasses.ROUND.get(), Renderer::new);
    CuriosRendererRegistry.register(Glasses.SQUARE.get(), Renderer::new);
    CuriosRendererRegistry.register(Glasses.HALF_MOON.get(), Renderer::new);
    //?} else {
    /*ICurioRenderer.register(Glasses.ROUND.get(), Renderer::new);
    ICurioRenderer.register(Glasses.SQUARE.get(), Renderer::new);
    ICurioRenderer.register(Glasses.HALF_MOON.get(), Renderer::new);
    *///?}
  }

  private static final class Renderer implements ICurioRenderer {
    //? if <1.21.11 {
    @Override
    public <T extends net.minecraft.world.entity.LivingEntity, M extends net.minecraft.client.model.EntityModel<T>>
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
    //?} else {
    /*@Override
    public <S extends LivingEntityRenderState, M extends net.minecraft.client.model.EntityModel<? super S>>
        void render(
            ItemStack stack,
            SlotContext slotContext,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int packedLight,
            S renderState,
            RenderLayerParent<S, M> renderLayerParent,
            EntityRendererProvider.Context rendererContext,
            float limbSwing,
            float limbSwingAmount) {
      if (renderLayerParent.getModel() instanceof HumanoidModel<?> biped) {
        poseStack.pushPose();
        biped.head.translateAndRotate(poseStack);
        poseStack.translate(0.0, -0.256, -0.267);
        poseStack.mulPose(new org.joml.Matrix4f().rotationZ((float)Math.PI));
        poseStack.scale(0.55F, 0.55F, 0.18F);
        ItemStackRenderState item = new ItemStackRenderState();
        Minecraft.getInstance()
            .getItemModelResolver()
            .updateForTopItem(
                item,
                stack,
                ItemDisplayContext.NONE,
                Minecraft.getInstance().level,
                null,
                0);
        item.submit(poseStack, collector, packedLight, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
      }
    }
    *///?}
  }
}
