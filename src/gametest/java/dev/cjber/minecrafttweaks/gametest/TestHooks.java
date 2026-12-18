package dev.cjber.minecrafttweaks.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Loader-specific pieces the shared game tests need. Installed by each loader's test entrypoint.
 */
interface TestHooks {
  static TestHooks get() {
    if (Holder.INSTANCE == null) {
      throw new IllegalStateException("Test hooks have not been installed");
    }
    return Holder.INSTANCE;
  }

  static void set(TestHooks hooks) {
    Holder.INSTANCE = hooks;
  }

  final class Holder {
    private static TestHooks INSTANCE;

    private Holder() {}
  }

  ServerPlayer createPlayer(ServerLevel level, String name);

  ServerPlayer createAdvancementPlayer(GameTestHelper test);

  void clearGlasses(Player player);

  boolean hasWanderingGlassesOffer(ServerLevel level);
}
