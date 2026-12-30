//? if >=26.3 {
/*package dev.cjber.minecrafttweaks.client;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Util;

/^* The Cave Curtain must stay over a chunk section while the game is still fading it in. ^/
public final class CurtainClientGameTest implements FabricClientGameTest {
  @Override
  public void runTest(ClientGameTestContext context) {
    try (TestSingleplayerContext world = context.worldBuilder().create()) {
      world.getConnection().waitForChunksRender();
      BlockPos faded =
          context.computeOnClient(
              client -> {
                // Client game tests turn the fade off, so set the game's default.
                client.options.chunkSectionFadeInTime().set(0.75);
                for (RenderSection section : client.levelRenderer.visibleSections()) {
                  BlockPos pos = section.getRenderOrigin().immutable();
                  if (!CaveCurtainClient.sectionReady(client.levelRenderer, pos)) continue;
                  // Restart its fade within this frame, as if it had just been uploaded.
                  restartFade(section);
                  if (CaveCurtainClient.sectionReady(client.levelRenderer, pos)) {
                    throw new AssertionError("A section still fading in counts as visible");
                  }
                  return pos;
                }
                throw new AssertionError("No rendered section to test");
              });
      context.waitFor(client -> CaveCurtainClient.sectionReady(client.levelRenderer, faded));
    }
  }

  // The game only stamps a section's first upload and has no way to stamp it again.
  private static void restartFade(RenderSection section) {
    try {
      var uploadedTime = RenderSection.class.getDeclaredField("uploadedTime");
      uploadedTime.setAccessible(true);
      uploadedTime.setLong(section, Util.getMillis());
    } catch (ReflectiveOperationException e) {
      throw new AssertionError(e);
    }
  }
}
*///?}
