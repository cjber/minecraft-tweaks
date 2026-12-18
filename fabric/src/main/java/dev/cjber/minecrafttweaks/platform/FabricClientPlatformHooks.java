package dev.cjber.minecrafttweaks.platform;

import java.util.function.Consumer;
import dev.cjber.minecrafttweaks.client.GlassesClient;
import dev.cjber.minecrafttweaks.glasses.Glasses;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class FabricClientPlatformHooks implements ClientPlatformHooks {
  @Override
  public void registerKeyMapping(KeyMapping mapping) {
    KeyBindingHelper.registerKeyBinding(mapping);
  }

  @Override
  public void onEndClientTick(Consumer<Minecraft> callback) {
    ClientTickEvents.END_CLIENT_TICK.register(callback::accept);
  }

  @Override
  public void onRenderAfterSetup(Consumer<CurtainRenderContext> callback) {
    WorldRenderEvents.AFTER_SETUP.register(
        (WorldRenderContext context) ->
            callback.accept(
                new CurtainRenderContext(
                    context.world(),
                    context.worldRenderer(),
                    context.camera(),
                    context.positionMatrix())));
  }

  @Override
  public void onRenderAfterTranslucent(Runnable callback) {
    WorldRenderEvents.AFTER_TRANSLUCENT.register((WorldRenderContext context) -> callback.run());
  }

  @Override
  public void registerGlassesRenderer() {
    if (dev.architectury.platform.Platform.isModLoaded("trinkets")) {
      GlassesClient.register();
    }
  }
}
