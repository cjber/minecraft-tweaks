package dev.cjber.minecrafttweaks.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.cjber.minecrafttweaks.cavecurtain.CaveBoundary;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainConfig;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainFade;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainGeometry;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainStyle;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.server.network.ChunkFilter;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

/**
 * Cave Curtain: hides the sky that shows through missing terrain while the camera is underground.
 */
public final class CaveCurtainClient implements ClientModInitializer {
  private static final Direction[] SIDES = Direction.values();
  private static final CurtainFade FADE = new CurtainFade();

  private static KeyBinding toggleKey;
  private static VertexBuffer curtain;
  private static Matrix4f view;
  private static boolean drawn;

  @Override
  public void onInitializeClient() {
    toggleKey =
        KeyBindingHelper.registerKeyBinding(
            new KeyBinding(
                "key.minecrafttweaks.cave_curtain",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                "key.categories.minecrafttweaks"));
    WorldRenderEvents.AFTER_SETUP.register(CaveCurtainClient::render);
    WorldRenderEvents.AFTER_TRANSLUCENT.register(CaveCurtainClient::hideClouds);
    ClientTickEvents.END_CLIENT_TICK.register(CaveCurtainClient::tick);
    ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
        dispatcher.register(
            ClientCommandManager.literal("cavecurtain")
                .executes(CaveCurtainClient::statusCommand)
                .then(
                    ClientCommandManager.literal("toggle")
                        .executes(context -> {
                          CurtainConfig config = ConfigFile.get().caveCurtain;
                          boolean enabled = config.toggle();
                          ConfigFile.save();
                          context
                              .getSource()
                              .sendFeedback(
                                  Text.translatable(
                                      enabled
                                          ? "message.minecrafttweaks.cave_curtain.on"
                                          : "message.minecrafttweaks.cave_curtain.off"));
                          return 1;
                        }))
                .then(
                    ClientCommandManager.literal("on")
                        .executes(context -> {
                          ConfigFile.get().caveCurtain.setEnabled(true);
                          ConfigFile.save();
                          context
                              .getSource()
                              .sendFeedback(
                                  Text.translatable("message.minecrafttweaks.cave_curtain.on"));
                          return 1;
                        }))
                .then(
                    ClientCommandManager.literal("off")
                        .executes(context -> {
                          ConfigFile.get().caveCurtain.setEnabled(false);
                          ConfigFile.save();
                          context
                              .getSource()
                              .sendFeedback(
                                  Text.translatable("message.minecrafttweaks.cave_curtain.off"));
                          return 1;
                        }))
                .then(
                    ClientCommandManager.literal("color")
                        .then(
                            ClientCommandManager.argument("hex", StringArgumentType.greedyString())
                                .executes(context -> {
                                  String value = StringArgumentType.getString(context, "hex");
                                  CurtainConfig config = ConfigFile.get().caveCurtain;
                                  if (!config.setColorHex(value)) {
                                    context
                                        .getSource()
                                        .sendError(
                                            Text.translatable(
                                                "message.minecrafttweaks.cave_curtain.invalid_color",
                                                value));
                                    return 0;
                                  }
                                  ConfigFile.save();
                                  context
                                      .getSource()
                                      .sendFeedback(
                                          Text.translatable(
                                              "message.minecrafttweaks.cave_curtain.color",
                                              config.colorHex()));
                                  return 1;
                                })))
                .then(
                    ClientCommandManager.literal("opacity")
                        .then(
                            ClientCommandManager.argument(
                                    "value", IntegerArgumentType.integer(0, 255))
                                .executes(context -> {
                                  int value = IntegerArgumentType.getInteger(context, "value");
                                  CurtainConfig config = ConfigFile.get().caveCurtain;
                                  config.setOpacity(value);
                                  ConfigFile.save();
                                  context
                                      .getSource()
                                      .sendFeedback(
                                          Text.translatable(
                                              "message.minecrafttweaks.cave_curtain.opacity",
                                              config.getOpacity()));
                                  return 1;
                                })))
                .then(
                    ClientCommandManager.literal("fade")
                        .then(
                            ClientCommandManager.argument(
                                    "ticks",
                                    IntegerArgumentType.integer(0, CurtainConfig.MAX_FADE_TICKS))
                                .executes(context -> {
                                  int value = IntegerArgumentType.getInteger(context, "ticks");
                                  CurtainConfig config = ConfigFile.get().caveCurtain;
                                  config.setFadeTicks(value);
                                  ConfigFile.save();
                                  context
                                      .getSource()
                                      .sendFeedback(
                                          Text.translatable(
                                              "message.minecrafttweaks.cave_curtain.fade",
                                              config.getFadeTicks()));
                                  return 1;
                                })))
                .then(
                    ClientCommandManager.literal("reset")
                        .executes(context -> {
                          ConfigFile.get().caveCurtain.reset();
                          ConfigFile.save();
                          context
                              .getSource()
                              .sendFeedback(
                                  Text.translatable("message.minecrafttweaks.cave_curtain.reset"));
                          return 1;
                        }))
                .then(
                    ClientCommandManager.literal("reload")
                        .executes(context -> {
                          ConfigFile.load();
                          context
                              .getSource()
                              .sendFeedback(
                                  Text.translatable(
                                      "message.minecrafttweaks.cave_curtain.reloaded"));
                          return 1;
                        }))
                .then(
                    ClientCommandManager.literal("status")
                        .executes(CaveCurtainClient::statusCommand))));
  }

  private static int statusCommand(
      com.mojang.brigadier.context.CommandContext<FabricClientCommandSource> context) {
    CurtainConfig config = ConfigFile.get().caveCurtain;
    context
        .getSource()
        .sendFeedback(
            Text.translatable(
                config.isEnabled()
                    ? "message.minecrafttweaks.cave_curtain.status.on"
                    : "message.minecrafttweaks.cave_curtain.status.off",
                config.colorHex(),
                config.getOpacity(),
                config.getFadeTicks()));
    return 1;
  }

  private static void tick(MinecraftClient client) {
    CurtainConfig config = ConfigFile.get().caveCurtain;
    while (toggleKey.wasPressed()) {
      boolean enabled = config.toggle();
      ConfigFile.save();
      if (client.player != null) {
        client.player.sendMessage(
            Text.translatable(
                enabled
                    ? "message.minecrafttweaks.cave_curtain.on"
                    : "message.minecrafttweaks.cave_curtain.off"),
            true);
      }
    }

    boolean active = false;
    if (config.isEnabled() && client.world != null) {
      var camera = client.getCameraEntity();
      if (camera != null) active = CaveBoundary.underground(client.world, camera.getBlockPos());
    }
    FADE.update(active, config.getFadeTicks());
  }

  private static void render(WorldRenderContext context) {
    drawn = false;
    CurtainConfig config = ConfigFile.get().caveCurtain;
    if (!config.isEnabled()) return;
    ClientWorld world = context.world();
    BlockPos eye = context.camera().getBlockPos();
    if (!CaveBoundary.underground(world, eye)) return;
    float factor = FADE.factor(config.getFadeTicks());
    if (factor <= 0.0F) return;
    int color = CurtainStyle.argb(config.getColor(), config.getOpacity(), factor);

    WorldRenderer renderer = context.worldRenderer();
    int distance = (int) renderer.getViewDistance();
    Vec3d camera = context.camera().getPos();
    BufferBuilder vertices =
        Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
    CaveBoundary.Face face =
        (x1, y1, z1, x2, y2, z2, side) -> {
          float leftX = (float) (x1 - camera.x);
          float nearZ = (float) (z1 - camera.z);
          float rightX = (float) (x2 - camera.x);
          float farZ = (float) (z2 - camera.z);
          float low = (float) (y1 - camera.y);
          float high = (float) (y2 - camera.y);
          vertices.vertex(context.positionMatrix(), leftX, low, nearZ).color(color);
          vertices
              .vertex(context.positionMatrix(), rightX, low, y1 == y2 ? nearZ : farZ)
              .color(color);
          vertices.vertex(context.positionMatrix(), rightX, high, farZ).color(color);
          vertices
              .vertex(context.positionMatrix(), leftX, high, y1 == y2 ? farZ : nearZ)
              .color(color);
        };

    for (ChunkBuilder.BuiltChunk section : renderer.builtChunks) {
      BlockPos origin = section.getOrigin();
      int chunkX = origin.getX() >> 4;
      int chunkZ = origin.getZ() >> 4;
      WorldChunk chunk = world.getChunkManager().getWorldChunk(chunkX, chunkZ, false);
      if (chunk == null) {
        continue;
      }
      for (Direction side : SIDES) {
        BlockPos neighbor = section.getNeighborPosition(side);
        if (world.isOutOfHeightLimit(neighbor)) continue;
        int x = neighbor.getX() >> 4;
        int z = neighbor.getZ() >> 4;
        boolean withinDistance =
            ChunkFilter.isWithinDistanceExcludingEdge(
                eye.getX() >> 4, eye.getZ() >> 4, distance, x, z);
        boolean withinHeight = Math.abs((eye.getY() & ~15) - neighbor.getY()) <= 16 * distance;
        boolean loaded = world.getChunkManager().isChunkLoaded(x, z);
        boolean ready = loaded && renderer.isRenderingReady(neighbor);
        if (!CurtainGeometry.needsCurtain(withinDistance, withinHeight, loaded, ready)) continue;
        if (side.getAxis().isVertical()) {
          CaveBoundary.cap(
              chunk, side == Direction.UP ? origin.getY() + 16 : origin.getY(), side, face);
        } else {
          CaveBoundary.edge(chunk, origin.getY(), side, face);
        }
      }
    }

    BuiltBuffer mesh = vertices.endNullable();
    if (mesh == null) return;
    if (curtain == null) curtain = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
    curtain.bind();
    curtain.upload(mesh);
    view = new Matrix4f(RenderSystem.getModelViewMatrix());
    drawn = true;
    // The sky is already drawn. Leave depth untouched so every later terrain pixel wins,
    // even when the renderer retains an old mesh after a chunk unload.
    RenderSystem.depthMask(false);
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    RenderSystem.disableCull();
    try {
      drawCurtain();
    } finally {
      RenderSystem.enableCull();
      RenderSystem.disableBlend();
      RenderSystem.depthMask(true);
    }
  }

  /**
   * Clouds are drawn after the terrain, so they would show on top of the curtain. Once the terrain
   * is finished, the curtain goes into the depth buffer alone and the clouds behind it are skipped.
   */
  private static void hideClouds(WorldRenderContext context) {
    if (!drawn) return;
    RenderSystem.enableDepthTest();
    RenderSystem.depthMask(true);
    RenderSystem.colorMask(false, false, false, false);
    RenderSystem.disableCull();
    try {
      drawCurtain();
    } finally {
      RenderSystem.enableCull();
      RenderSystem.colorMask(true, true, true, true);
    }
  }

  private static void drawCurtain() {
    curtain.bind();
    curtain.draw(view, RenderSystem.getProjectionMatrix(), GameRenderer.getPositionColorProgram());
    VertexBuffer.unbind();
  }
}
