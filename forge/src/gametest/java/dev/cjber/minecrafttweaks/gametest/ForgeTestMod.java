package dev.cjber.minecrafttweaks.gametest;

import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("minecrafttweaks_test")
public final class ForgeTestMod {
  @SuppressWarnings("removal")
  public ForgeTestMod() {
    FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onRegisterGameTests);
  }

  private void onRegisterGameTests(RegisterGameTestsEvent event) {
    event.register(ForgeGameTests.class);
  }
}
