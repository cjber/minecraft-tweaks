package dev.cjber.minecrafttweaks.neoforge;

import dev.cjber.minecrafttweaks.MinecraftTweaks;
import dev.cjber.minecrafttweaks.platform.PlatformHooks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
//? if >=1.21.11 {
/*import net.neoforged.neoforge.event.RegisterGameTestsEvent;
*///?}

@Mod("minecrafttweaks")
public final class NeoForgeEntrypoint {
  public static IEventBus modBus;

  public NeoForgeEntrypoint(IEventBus modBus, ModContainer container) {
    NeoForgeEntrypoint.modBus = modBus;
    PlatformHooks.set(new NeoForgePlatformHooks(modBus));
    MinecraftTweaks.init();
    //? if >=1.21.11 {
    /*modBus.addListener(
        RegisterGameTestsEvent.class,
        event -> {
          try {
            Class<?> tests = Class.forName("dev.cjber.minecrafttweaks.gametest.NeoForgeGameTests");
            tests.getMethod("register", RegisterGameTestsEvent.class).invoke(null, event);
          } catch (ClassNotFoundException ignored) {
            // No test sources in production.
          } catch (java.lang.reflect.InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException runtime) {
              throw runtime;
            }
            throw new RuntimeException(e.getCause());
          } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
          }
        });
    *///?}
  }
}
