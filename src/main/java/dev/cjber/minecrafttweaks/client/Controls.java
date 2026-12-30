package dev.cjber.minecrafttweaks.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/** The mod's keys, grouped under Homestead Tweaks in Controls, and their action bar replies. */
final class Controls {
  //? if >=1.21.11 {
  /*private static final KeyMapping.Category CATEGORY =
      KeyMapping.Category.register(
          net.minecraft.resources.Identifier.fromNamespaceAndPath("minecrafttweaks", "controls"));
  *///?}

  private Controls() {}

  static KeyMapping key(String path, int key) {
    return new KeyMapping(
        "key.minecrafttweaks." + path,
        //? if <26.3 {
        InputConstants.Type.KEYSYM,
        //?} else {
        /*InputConstants.Type.KEYBOARD,
        *///?}
        key,
        //? if <1.21.11 {
        "key.categories.minecrafttweaks");
        //?} else {
        /*CATEGORY);
        *///?}
  }

  static void actionBar(LocalPlayer player, Component message) {
    //? if <26.3 {
    player.displayClientMessage(message, true);
    //?} else {
    /*player.sendOverlayMessage(message);
    *///?}
  }
}
