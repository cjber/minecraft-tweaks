package dev.cjber.minecrafttweaks.platform;

import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Loader hooks for the client entrypoint. Only loaded on the client. */
public interface ClientPlatformHooks {
  static ClientPlatformHooks get() {
    if (Holder.INSTANCE == null) {
      throw new IllegalStateException("Client platform hooks have not been installed");
    }
    return Holder.INSTANCE;
  }

  static void set(ClientPlatformHooks hooks) {
    Holder.INSTANCE = hooks;
  }

  final class Holder {
    private static ClientPlatformHooks INSTANCE;
  }

  void registerKeyMapping(KeyMapping mapping);

  void onEndClientTick(Consumer<Minecraft> callback);

  void onRenderAfterSetup(Consumer<CurtainRenderContext> callback);

  //? if <1.21.11 {
  /** Runs once the translucent terrain is drawn, before the clouds. */
  void onRenderAfterTranslucent(Runnable callback);
  //?}

  void registerGlassesRenderer();
}
