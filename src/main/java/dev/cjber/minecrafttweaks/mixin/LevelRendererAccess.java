package dev.cjber.minecrafttweaks.mixin;

//? if <1.21 {
/*import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// Cave Curtain reads the sections in view; 1.20.1 keeps them in a private field.
@Mixin(LevelRenderer.class)
public interface LevelRendererAccess {
  @Accessor("renderChunksInFrustum")
  ObjectArrayList<?> minecrafttweaks$renderChunksInFrustum();
}
*///?}
