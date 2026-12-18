package dev.cjber.minecrafttweaks.fabric;

import java.util.function.Consumer;
import dev.cjber.minecrafttweaks.fabric.GlassesClient;
import dev.cjber.minecrafttweaks.platform.ClientPlatformHooks;
import dev.cjber.minecrafttweaks.platform.CurtainRenderContext;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if <26.4 {
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
*///?}
//? if <1.21.11 {
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
//?} elif <26.4 {
/*import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
*///?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
*///?}
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;

public final class FabricClientPlatformHooks implements ClientPlatformHooks {
  @Override
  public void registerKeyMapping(KeyMapping mapping) {
    //? if <26.4 {
    KeyBindingHelper.registerKeyBinding(mapping);
    //?} else {
    /*KeyMappingHelper.registerKeyMapping(mapping);
    *///?}
  }

  @Override
  public void onEndClientTick(Consumer<Minecraft> callback) {
    ClientTickEvents.END_CLIENT_TICK.register(callback::accept);
  }

  @Override
  public void onRenderAfterSetup(Consumer<CurtainRenderContext> callback) {
    //? if <1.21 {
    /*WorldRenderEvents.AFTER_SETUP.register(
        (WorldRenderContext context) ->
            callback.accept(
                new CurtainRenderContext(
                    context.world(),
                    context.worldRenderer(),
                    context.camera(),
                    context.matrixStack().last().pose())));
    *///?} elif <1.21.11 {
    WorldRenderEvents.AFTER_SETUP.register(
        (WorldRenderContext context) ->
            callback.accept(
                new CurtainRenderContext(
                    context.world(),
                    context.worldRenderer(),
                    context.camera(),
                    context.positionMatrix())));
    //?} elif <26.4 {
    /*WorldRenderEvents.BEFORE_ENTITIES.register(
        context -> {
          Minecraft minecraft = Minecraft.getInstance();
          if (minecraft.level != null) {
            callback.accept(
                new CurtainRenderContext(
                    minecraft.level,
                    context.worldRenderer(),
                    minecraft.gameRenderer.getMainCamera(),
                    new Matrix4f(),
                    context.matrices(),
                    context.commandQueue()));
          }
        });
    *///?} else {
    /*LevelRenderEvents.COLLECT_SUBMITS.register(
        context -> {
          Minecraft minecraft = Minecraft.getInstance();
          if (minecraft.level != null) {
            callback.accept(
                new CurtainRenderContext(
                    minecraft.level,
                    context.levelRenderer(),
                    //? if <26.4 {
                    minecraft.gameRenderer.getMainCamera(),
                    //?} else {
                    minecraft.gameRenderer.mainCamera(),
                    //?}
                    new Matrix4f(),
                    context.poseStack(),
                    context.submitNodeCollector()));
          }
        });
    *///?}
  }

  @Override
  public void onRenderAfterTranslucent(Runnable callback) {
    //? if <1.21.11 {
    WorldRenderEvents.AFTER_TRANSLUCENT.register((WorldRenderContext context) -> callback.run());
    //?} elif <26.4 {
    /*WorldRenderEvents.END_MAIN.register(context -> callback.run());
    *///?} else {
    /*LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(context -> callback.run());
    *///?}
  }

  @Override
  public void registerGlassesRenderer() {
    if (dev.architectury.platform.Platform.isModLoaded("trinkets")) {
      GlassesClient.register();
    }
  }
}
