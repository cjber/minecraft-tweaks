package dev.cjber.minecrafttweaks.mixin;

//? if <1.21.11 {
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// Cave Curtain reads the sections in view, which LevelRenderer keeps in a private field until
// 1.21.11 adds a getter. An accessor is remapped on every loader, unlike an access widener,
// which NeoForge does not read.
@Mixin(LevelRenderer.class)
public interface LevelRendererAccess {
  //? if <1.21 {
  /*@Accessor("renderChunksInFrustum")
  *///?} else {
  @Accessor("visibleSections")
  //?}
  ObjectArrayList<?> minecrafttweaks$visibleSections();
}
//?}
