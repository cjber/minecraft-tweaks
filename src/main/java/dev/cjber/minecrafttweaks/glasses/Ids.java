package dev.cjber.minecrafttweaks.glasses;

//? if <1.21.11 {
import net.minecraft.resources.ResourceLocation;
//?} else {
/*import net.minecraft.resources.Identifier;
*///?}

public final class Ids {
   public static final String NAMESPACE = "clearsight";

   private Ids() {
   }

   //? if <1.21 {
   /*public static ResourceLocation of(String path) {
      return new ResourceLocation(NAMESPACE, path);
   }
   *///?} elif <1.21.11 {
   public static ResourceLocation of(String path) {
      return ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
   }
   //?} else {
   /*public static Identifier of(String path) {
      return Identifier.fromNamespaceAndPath(NAMESPACE, path);
   }
   *///?}
}
