package dev.cjber.minecrafttweaks.glasses;

import net.minecraft.resources.ResourceLocation;

public final class Ids {
   public static final String NAMESPACE = "clearsight";

   private Ids() {
   }

   public static ResourceLocation of(String path) {
      return ResourceLocation.fromNamespaceAndPath("clearsight", path);
   }
}
