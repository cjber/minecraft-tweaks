package dev.cjber.minecrafttweaks.mixin;

//? if <1.21 {
/*import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// Cave Curtain reads each visible section; 1.20.1 wraps it in a package-private holder.
@Mixin(targets = "net.minecraft.client.renderer.LevelRenderer$RenderChunkInfo")
public interface RenderChunkInfoAccess {
  @Accessor("chunk")
  ChunkRenderDispatcher.RenderChunk minecrafttweaks$chunk();
}
*///?}
