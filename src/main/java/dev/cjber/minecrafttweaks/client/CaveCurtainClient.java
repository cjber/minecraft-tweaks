package dev.cjber.minecrafttweaks.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexBuffer.Usage;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.architectury.event.events.client.ClientCommandRegistrationEvent;
import dev.architectury.event.events.client.ClientCommandRegistrationEvent.ClientCommandSourceStack;
import dev.cjber.minecrafttweaks.cavecurtain.CaveBoundary;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainConfig;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainFade;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainGeometry;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainStyle;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.platform.ClientPlatformHooks;
import dev.cjber.minecrafttweaks.platform.CurtainRenderContext;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Cave Curtain: hides the sky that shows through missing terrain while the camera is underground.
 */
public final class CaveCurtainClient {
  private static final Direction[] SIDES = Direction.values();
  private static final CurtainFade FADE = new CurtainFade();

  private static KeyMapping toggleKey;
  private static VertexBuffer curtain;
  private static Matrix4f view;
  private static boolean drawn;

  private CaveCurtainClient() {}

  public static void init() {
    ClientPlatformHooks hooks = ClientPlatformHooks.get();
    toggleKey =
        new KeyMapping(
            "key.minecrafttweaks.cave_curtain",
            InputConstants.Type.KEYSYM,
            75,
            "key.categories.minecrafttweaks");
    hooks.registerKeyMapping(toggleKey);
    hooks.onRenderAfterSetup(CaveCurtainClient::render);
    hooks.onRenderAfterTranslucent(CaveCurtainClient::hideClouds);
    hooks.onEndClientTick(CaveCurtainClient::tick);
    ClientCommandRegistrationEvent.EVENT.register(
        (dispatcher, registryAccess) ->
            dispatcher.register(
                ClientCommandRegistrationEvent.literal("cavecurtain")
                    .executes(CaveCurtainClient::statusCommand)
                    .then(
                        ClientCommandRegistrationEvent.literal("toggle")
                            .executes(
                                context -> {
                                  CurtainConfig config = ConfigFile.get().caveCurtain;
                                  boolean enabled = config.toggle();
                                  ConfigFile.save();
                                  response(
                                      context,
                                      Component.translatable(
                                          enabled
                                              ? "message.minecrafttweaks.cave_curtain.on"
                                              : "message.minecrafttweaks.cave_curtain.off"));
                                  return 1;
                                }))
                    .then(
                        ClientCommandRegistrationEvent.literal("on")
                            .executes(
                                context -> {
                                  ConfigFile.get().caveCurtain.setEnabled(true);
                                  ConfigFile.save();
                                  response(
                                      context,
                                      Component.translatable(
                                          "message.minecrafttweaks.cave_curtain.on"));
                                  return 1;
                                }))
                    .then(
                        ClientCommandRegistrationEvent.literal("off")
                            .executes(
                                context -> {
                                  ConfigFile.get().caveCurtain.setEnabled(false);
                                  ConfigFile.save();
                                  response(
                                      context,
                                      Component.translatable(
                                          "message.minecrafttweaks.cave_curtain.off"));
                                  return 1;
                                }))
                    .then(
                        ClientCommandRegistrationEvent.literal("color")
                            .then(
                                ClientCommandRegistrationEvent.argument(
                                        "hex", StringArgumentType.greedyString())
                                    .executes(
                                        context -> {
                                          String value =
                                              StringArgumentType.getString(context, "hex");
                                          CurtainConfig config = ConfigFile.get().caveCurtain;
                                          if (!config.setColorHex(value)) {
                                            failure(
                                                context,
                                                Component.translatable(
                                                    "message.minecrafttweaks.cave_curtain.invalid_color",
                                                    value));
                                            return 0;
                                          }
                                          ConfigFile.save();
                                          response(
                                              context,
                                              Component.translatable(
                                                  "message.minecrafttweaks.cave_curtain.color",
                                                  config.colorHex()));
                                          return 1;
                                        })))
                    .then(
                        ClientCommandRegistrationEvent.literal("opacity")
                            .then(
                                ClientCommandRegistrationEvent.argument(
                                        "value", IntegerArgumentType.integer(0, 255))
                                    .executes(
                                        context -> {
                                          int value =
                                              IntegerArgumentType.getInteger(context, "value");
                                          CurtainConfig config = ConfigFile.get().caveCurtain;
                                          config.setOpacity(value);
                                          ConfigFile.save();
                                          response(
                                              context,
                                              Component.translatable(
                                                  "message.minecrafttweaks.cave_curtain.opacity",
                                                  config.getOpacity()));
                                          return 1;
                                        })))
                    .then(
                        ClientCommandRegistrationEvent.literal("fade")
                            .then(
                                ClientCommandRegistrationEvent.argument(
                                        "ticks",
                                        IntegerArgumentType.integer(
                                            0, CurtainConfig.MAX_FADE_TICKS))
                                    .executes(
                                        context -> {
                                          int value =
                                              IntegerArgumentType.getInteger(context, "ticks");
                                          CurtainConfig config = ConfigFile.get().caveCurtain;
                                          config.setFadeTicks(value);
                                          ConfigFile.save();
                                          response(
                                              context,
                                              Component.translatable(
                                                  "message.minecrafttweaks.cave_curtain.fade",
                                                  config.getFadeTicks()));
                                          return 1;
                                        })))
                    .then(
                        ClientCommandRegistrationEvent.literal("reset")
                            .executes(
                                context -> {
                                  ConfigFile.get().caveCurtain.reset();
                                  ConfigFile.save();
                                  response(
                                      context,
                                      Component.translatable(
                                          "message.minecrafttweaks.cave_curtain.reset"));
                                  return 1;
                                }))
                    .then(
                        ClientCommandRegistrationEvent.literal("reload")
                            .executes(
                                context -> {
                                  ConfigFile.load();
                                  response(
                                      context,
                                      Component.translatable(
                                          "message.minecrafttweaks.cave_curtain.reloaded"));
                                  return 1;
                                }))
                    .then(
                        ClientCommandRegistrationEvent.literal("status")
                            .executes(CaveCurtainClient::statusCommand))));
  }

  private static void response(
      CommandContext<ClientCommandSourceStack> context, Component message) {
    context.getSource().arch$sendSuccess(() -> message, false);
  }

  private static void failure(
      CommandContext<ClientCommandSourceStack> context, Component message) {
    context.getSource().arch$sendFailure(message);
  }

  private static int statusCommand(CommandContext<ClientCommandSourceStack> context) {
    CurtainConfig config = ConfigFile.get().caveCurtain;
    response(
        context,
        Component.translatable(
            config.isEnabled()
                ? "message.minecrafttweaks.cave_curtain.status.on"
                : "message.minecrafttweaks.cave_curtain.status.off",
            config.colorHex(),
            config.getOpacity(),
            config.getFadeTicks()));
    return 1;
  }

  private static void tick(Minecraft client) {
    CurtainConfig config = ConfigFile.get().caveCurtain;
    while (toggleKey.consumeClick()) {
      boolean enabled = config.toggle();
      ConfigFile.save();
      if (client.player != null) {
        client.player.displayClientMessage(
            Component.translatable(
                enabled
                    ? "message.minecrafttweaks.cave_curtain.on"
                    : "message.minecrafttweaks.cave_curtain.off"),
            true);
      }
    }

    boolean active = false;
    if (config.isEnabled() && client.level != null) {
      Entity camera = client.getCameraEntity();
      if (camera != null) {
        active = CaveBoundary.underground(client.level, camera.blockPosition());
      }
    }
    FADE.update(active, config.getFadeTicks());
  }

  private static void render(CurtainRenderContext context) {
    drawn = false;
    CurtainConfig config = ConfigFile.get().caveCurtain;
    if (!config.isEnabled()) return;
    ClientLevel world = context.world();
    BlockPos eye = context.camera().getBlockPosition();
    if (!CaveBoundary.underground(world, eye)) return;
    float factor = FADE.factor(config.getFadeTicks());
    if (factor <= 0.0F) return;
    int color = CurtainStyle.argb(config.getColor(), config.getOpacity(), factor);

    LevelRenderer renderer = context.renderer();
    int distance = (int) renderer.getLastViewDistance();
    Vec3 camera = context.camera().getPosition();
    BufferBuilder vertices =
        Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
    CaveBoundary.Face face =
        (x1, y1, z1, x2, y2, z2, side) -> {
          float leftX = (float) (x1 - camera.x);
          float nearZ = (float) (z1 - camera.z);
          float rightX = (float) (x2 - camera.x);
          float farZ = (float) (z2 - camera.z);
          float low = (float) (y1 - camera.y);
          float high = (float) (y2 - camera.y);
          vertices
              .addVertex(context.positionMatrix(), leftX, low, nearZ)
              .setColor(color);
          vertices
              .addVertex(context.positionMatrix(), rightX, low, y1 == y2 ? nearZ : farZ)
              .setColor(color);
          vertices
              .addVertex(context.positionMatrix(), rightX, high, farZ)
              .setColor(color);
          vertices
              .addVertex(context.positionMatrix(), leftX, high, y1 == y2 ? farZ : nearZ)
              .setColor(color);
        };

    ObjectListIterator<?> mesh = renderer.visibleSections.iterator();
    while (mesh.hasNext()) {
      RenderSection section = (RenderSection) mesh.next();
      BlockPos origin = section.getOrigin();
      int chunkX = origin.getX() >> 4;
      int chunkZ = origin.getZ() >> 4;
      LevelChunk chunk = world.getChunkSource().getChunk(chunkX, chunkZ, false);
      if (chunk == null) continue;
      for (Direction side : SIDES) {
        BlockPos neighbor = section.getRelativeOrigin(side);
        if (world.isOutsideBuildHeight(neighbor)) continue;
        int x = neighbor.getX() >> 4;
        int z = neighbor.getZ() >> 4;
        boolean withinDistance =
            ChunkTrackingView.isInViewDistance(
                eye.getX() >> 4, eye.getZ() >> 4, distance, x, z);
        boolean withinHeight = Math.abs((eye.getY() & -16) - neighbor.getY()) <= 16 * distance;
        boolean loaded = world.getChunkSource().hasChunk(x, z);
        boolean ready = loaded && renderer.isSectionCompiled(neighbor);
        if (!CurtainGeometry.needsCurtain(withinDistance, withinHeight, loaded, ready)) continue;
        if (side.getAxis().isVertical()) {
          CaveBoundary.cap(
              chunk, side == Direction.UP ? origin.getY() + 16 : origin.getY(), side, face);
        } else {
          CaveBoundary.edge(chunk, origin.getY(), side, face);
        }
      }
    }

    MeshData built = vertices.build();
    if (built == null) return;
    if (curtain == null) curtain = new VertexBuffer(Usage.DYNAMIC);
    curtain.bind();
    curtain.upload(built);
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
  private static void hideClouds() {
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
    curtain.drawWithShader(
        view, RenderSystem.getProjectionMatrix(), GameRenderer.getPositionColorShader());
    VertexBuffer.unbind();
  }
}
