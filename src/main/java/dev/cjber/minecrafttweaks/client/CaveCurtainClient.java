package dev.cjber.minecrafttweaks.client;

import com.mojang.blaze3d.platform.InputConstants;
//? if <1.21.11 {
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
//? if <1.21 {
/*import com.mojang.blaze3d.vertex.Tesselator;
*///?} else {
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
//?}
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexBuffer.Usage;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
//? if <26.3 {
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
//?}
*///?}
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.architectury.event.events.client.ClientCommandRegistrationEvent;
import dev.architectury.event.events.client.ClientCommandRegistrationEvent.ClientCommandSourceStack;
import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.cjber.minecrafttweaks.cavecurtain.CaveBoundary;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainConfig;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainFade;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainGeometry;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainStyle;
import dev.cjber.minecrafttweaks.config.ConfigFile;
import dev.cjber.minecrafttweaks.homestead.SprinklerSpray;
import dev.cjber.minecrafttweaks.platform.ClientPlatformHooks;
import dev.cjber.minecrafttweaks.platform.CurtainRenderContext;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.Optional;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
//? if <1.21.11 {
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
//? if <1.21 {
/*import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
*///?} else {
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
//?}
//?} else {
/*import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
*///?}
//? if >=26.3 {
/*import net.minecraft.util.Util;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
//? if <1.21 {
//?} else {
import net.minecraft.server.level.ChunkTrackingView;
//?}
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
  //? if <1.21.11 {
  private static VertexBuffer curtain;
  private static Matrix4f view;
  private static boolean drawn;
  //?}
  //? if >=1.21.11 {
  /*private static final KeyMapping.Category CATEGORY =
      KeyMapping.Category.register(
          net.minecraft.resources.Identifier.fromNamespaceAndPath("minecrafttweaks", "controls"));
  *///?}

  private CaveCurtainClient() {}

  public static void init() {
    ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> SprinklerSpray.setSpraying(true));
    ClientPlatformHooks hooks = ClientPlatformHooks.get();
    //? if <1.21.11 {
    toggleKey =
        new KeyMapping(
            "key.minecrafttweaks.cave_curtain",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_K,
            "key.categories.minecrafttweaks");
    //?} elif <26.3 {
    /*toggleKey =
        new KeyMapping(
            "key.minecrafttweaks.cave_curtain",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_K,
            CATEGORY);
    *///?} else {
    /*toggleKey =
        new KeyMapping(
            "key.minecrafttweaks.cave_curtain",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_K,
            CATEGORY);
    *///?}
    hooks.registerKeyMapping(toggleKey);
    hooks.onRenderAfterSetup(CaveCurtainClient::render);
    //? if <1.21.11 {
    hooks.onRenderAfterTranslucent(CaveCurtainClient::hideClouds);
    //?}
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
                                  response(
                                      context,
                                      saved(
                                          Component.translatable(
                                              enabled
                                                  ? "message.minecrafttweaks.cave_curtain.on"
                                                  : "message.minecrafttweaks.cave_curtain.off")));
                                  return 1;
                                }))
                    .then(
                        ClientCommandRegistrationEvent.literal("on")
                            .executes(
                                context -> {
                                  ConfigFile.get().caveCurtain.setEnabled(true);
                                  response(
                                      context,
                                      saved(
                                          Component.translatable(
                                              "message.minecrafttweaks.cave_curtain.on")));
                                  return 1;
                                }))
                    .then(
                        ClientCommandRegistrationEvent.literal("off")
                            .executes(
                                context -> {
                                  ConfigFile.get().caveCurtain.setEnabled(false);
                                  response(
                                      context,
                                      saved(
                                          Component.translatable(
                                              "message.minecrafttweaks.cave_curtain.off")));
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
                                          response(
                                              context,
                                              saved(
                                                  Component.translatable(
                                                      "message.minecrafttweaks.cave_curtain.color",
                                                      config.colorHex())));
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
                                          response(
                                              context,
                                              saved(
                                                  Component.translatable(
                                                      "message.minecrafttweaks.cave_curtain.opacity",
                                                      config.getOpacity())));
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
                                          response(
                                              context,
                                              saved(
                                                  Component.translatable(
                                                      "message.minecrafttweaks.cave_curtain.fade",
                                                      config.getFadeTicks())));
                                          return 1;
                                        })))
                    .then(
                        ClientCommandRegistrationEvent.literal("reset")
                            .executes(
                                context -> {
                                  ConfigFile.get().caveCurtain.reset();
                                  response(
                                      context,
                                      saved(
                                          Component.translatable(
                                              "message.minecrafttweaks.cave_curtain.reset")));
                                  return 1;
                                }))
                    .then(
                        ClientCommandRegistrationEvent.literal("reload")
                            .executes(
                                context -> {
                                  Optional<String> error = ConfigFile.load();
                                  if (error.isPresent()) {
                                    failure(
                                        context,
                                        Component.translatable(
                                            "message.minecrafttweaks.cave_curtain.reload_failed",
                                            error.get()));
                                    return 0;
                                  }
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

  private static Camera mainCamera(Minecraft client) {
    //? if <26.3 {
    return client.gameRenderer.getMainCamera();
    //?} else {
    /*return client.gameRenderer.mainCamera();
    *///?}
  }

  /** The end of the render distance fog, given vanilla's start and end. */
  public static float fogEnd(float start, float end) {
    CurtainConfig config = ConfigFile.get().caveCurtain;
    Minecraft client = Minecraft.getInstance();
    // Fog only gives way to a visible curtain: a third person camera can leave the player's cave.
    if (config.getOpacity() == 0
        || client.level == null
        || !CaveBoundary.underground(client.level, cameraBlock(mainCamera(client))))
      return end;
    return FADE.fogEnd(start, end, config.getFadeTicks());
  }

  private static void response(
      CommandContext<ClientCommandSourceStack> context, Component message) {
    context.getSource().arch$sendSuccess(() -> message, false);
  }

  private static void failure(
      CommandContext<ClientCommandSourceStack> context, Component message) {
    context.getSource().arch$sendFailure(message);
  }

  private static Component saved(Component message) {
    return ConfigFile.save()
        .<Component>map(
            reason ->
                Component.translatable(
                    "message.minecrafttweaks.cave_curtain.not_saved", message, reason))
        .orElse(message);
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
      Component message =
          Component.translatable(
              enabled
                  ? "message.minecrafttweaks.cave_curtain.on"
                  : "message.minecrafttweaks.cave_curtain.off");
      if (ConfigFile.save().isPresent()) {
        message =
            Component.translatable(
                "message.minecrafttweaks.cave_curtain.not_saved_short", message);
      }
      if (client.player != null) {
        //? if <26.3 {
        client.player.displayClientMessage(message, true);
        //?} else {
        /*client.player.sendOverlayMessage(message);
        *///?}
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

  private static BlockPos cameraBlock(Camera camera) {
    //? if <1.21.11 {
    return camera.getBlockPosition();
    //?} else {
    /*return camera.blockPosition();
    *///?}
  }

  private static Vec3 cameraPosition(Camera camera) {
    //? if <1.21.11 {
    return camera.getPosition();
    //?} else {
    /*return camera.position();
    *///?}
  }

  private static int viewDistance(CurtainRenderContext context) {
    //? if <26.3 {
    return (int) context.renderer().getLastViewDistance();
    //?} else {
    /*return Minecraft.getInstance().options.getEffectiveRenderDistance();
    *///?}
  }

  private static void render(CurtainRenderContext context) {
    //? if <1.21.11 {
    drawn = false;
    //?}
    CurtainConfig config = ConfigFile.get().caveCurtain;
    if (!config.isEnabled()) return;
    ClientLevel world = context.world();
    BlockPos eye = cameraBlock(context.camera());
    if (!CaveBoundary.underground(world, eye)) return;
    float factor = FADE.factor(config.getFadeTicks());
    if (factor <= 0.0F) return;
    int color = CurtainStyle.argb(config.getColor(), config.getOpacity(), factor);
    int distance = viewDistance(context);
    Vec3 camera = cameraPosition(context.camera());
    //? if <1.21.11 {
    //? if <1.21 {
    /*BufferBuilder vertices = Tesselator.getInstance().getBuilder();
    vertices.begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
    *///?} else {
    BufferBuilder vertices =
        Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
    //?}
    Matrix4f matrix = context.positionMatrix();
    VertexSink sink =
        //? if <1.21 {
        /*(x, y, z, argb) -> vertices.vertex(matrix, x, y, z).color(argb).endVertex();
        *///?} else {
        (x, y, z, argb) -> vertices.addVertex(matrix, x, y, z).setColor(argb);
        //?}
    emitQuads(world, context.renderer(), eye, camera, distance, color, sink);
    //? if <1.21 {
    /*BufferBuilder.RenderedBuffer built = vertices.endOrDiscardIfEmpty();
    if (built == null) return;
    if (curtain == null) curtain = new VertexBuffer(Usage.DYNAMIC);
    curtain.bind();
    curtain.upload(built);
    *///?} else {
    MeshData built = vertices.build();
    if (built == null) return;
    if (curtain == null) curtain = new VertexBuffer(Usage.DYNAMIC);
    curtain.bind();
    curtain.upload(built);
    //?}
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
    //?} else {
    /*SubmitNodeCollector collector = context.collector();
    //? if <26.3 {
    if (collector == null) {
      MultiBufferSource.BufferSource source = Minecraft.getInstance().renderBuffers().bufferSource();
      VertexConsumer consumer = source.getBuffer(RenderTypes.debugQuads());
      emitQuads(
          world,
          context.renderer(),
          eye,
          camera,
          distance,
          color,
          (x, y, z, argb) -> consumer.addVertex(x, y, z).setColor(argb));
      source.endBatch(RenderTypes.debugQuads());
      return;
    }
    //?}
    collector.submitCustomGeometry(
        new PoseStack(),
        RenderTypes.debugQuads(),
        (pose, consumer) ->
            emitQuads(
                world,
                context.renderer(),
                eye,
                camera,
                distance,
                color,
                (x, y, z, argb) -> consumer.addVertex(pose, x, y, z).setColor(argb)));
    *///?}
  }

  //? if <1.21.11 {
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
  //?}

  private interface VertexSink {
    void vertex(float x, float y, float z, int argb);
  }

  private static void emitQuads(
      ClientLevel world,
      LevelRenderer renderer,
      BlockPos eye,
      Vec3 camera,
      int distance,
      int color,
      VertexSink sink) {
    //? if <1.21.11 {
    CaveBoundary.Face face =
        (x1, y1, z1, x2, y2, z2, side) -> {
          float leftX = (float) (x1 - camera.x);
          float nearZ = (float) (z1 - camera.z);
          float rightX = (float) (x2 - camera.x);
          float farZ = (float) (z2 - camera.z);
          float low = (float) (y1 - camera.y);
          float high = (float) (y2 - camera.y);
          sink.vertex(leftX, low, nearZ, color);
          sink.vertex(rightX, low, y1 == y2 ? nearZ : farZ, color);
          sink.vertex(rightX, high, farZ, color);
          sink.vertex(leftX, high, y1 == y2 ? farZ : nearZ, color);
        };
    ObjectListIterator<?> mesh =
        ((dev.cjber.minecrafttweaks.mixin.LevelRendererAccess) renderer)
            .minecrafttweaks$visibleSections()
            .iterator();
    while (mesh.hasNext()) {
      Object raw = mesh.next();
      //? if <1.21 {
      /*Object section = ((dev.cjber.minecrafttweaks.mixin.RenderChunkInfoAccess) raw).minecrafttweaks$chunk();
      *///?} else {
      Object section = raw;
      //?}
      BlockPos origin = sectionOrigin(section);
      int chunkX = origin.getX() >> 4;
      int chunkZ = origin.getZ() >> 4;
      LevelChunk chunk = world.getChunkSource().getChunk(chunkX, chunkZ, false);
      if (chunk == null) continue;
      for (Direction side : SIDES) {
        BlockPos neighbor =
            origin.offset(side.getStepX() * 16, side.getStepY() * 16, side.getStepZ() * 16);
        if (world.isOutsideBuildHeight(neighbor)) continue;
        int x = neighbor.getX() >> 4;
        int z = neighbor.getZ() >> 4;
        boolean withinDistance = inViewDistance(eye.getX() >> 4, eye.getZ() >> 4, distance, x, z);
        boolean withinHeight = Math.abs((eye.getY() & -16) - neighbor.getY()) <= 16 * distance;
        boolean loaded = world.getChunkSource().hasChunk(x, z);
        boolean ready = loaded && sectionReady(renderer, neighbor);
        if (!CurtainGeometry.needsCurtain(withinDistance, withinHeight, loaded, ready)) continue;
        if (side.getAxis().isVertical()) {
          CaveBoundary.cap(
              chunk, side == Direction.UP ? origin.getY() + 16 : origin.getY(), side, face);
        } else {
          CaveBoundary.edge(chunk, origin.getY(), side, face);
        }
      }
    }
    //?} else {
    /*CaveBoundary.Face face =
        (x1, y1, z1, x2, y2, z2, side) -> {
          float leftX = (float) (x1 - camera.x);
          float nearZ = (float) (z1 - camera.z);
          float rightX = (float) (x2 - camera.x);
          float farZ = (float) (z2 - camera.z);
          float low = (float) (y1 - camera.y);
          float high = (float) (y2 - camera.y);
          sink.vertex(leftX, low, nearZ, color);
          sink.vertex(rightX, low, y1 == y2 ? nearZ : farZ, color);
          sink.vertex(rightX, high, farZ, color);
          sink.vertex(leftX, high, y1 == y2 ? farZ : nearZ, color);
        };
    for (Object raw : visibleSections(renderer)) {
      Object section = unwrapSection(raw);
      BlockPos origin = sectionOrigin(section);
      int chunkX = origin.getX() >> 4;
      int chunkZ = origin.getZ() >> 4;
      LevelChunk chunk = world.getChunkSource().getChunk(chunkX, chunkZ, false);
      if (chunk == null) continue;
      for (Direction side : SIDES) {
        BlockPos neighbor =
            origin.offset(side.getStepX() * 16, side.getStepY() * 16, side.getStepZ() * 16);
        if (world.isOutsideBuildHeight(neighbor)) continue;
        int x = neighbor.getX() >> 4;
        int z = neighbor.getZ() >> 4;
        boolean withinDistance = inViewDistance(eye.getX() >> 4, eye.getZ() >> 4, distance, x, z);
        boolean withinHeight = Math.abs((eye.getY() & -16) - neighbor.getY()) <= 16 * distance;
        boolean loaded = world.getChunkSource().hasChunk(x, z);
        boolean ready = loaded && sectionReady(renderer, neighbor);
        if (!CurtainGeometry.needsCurtain(withinDistance, withinHeight, loaded, ready)) continue;
        if (side.getAxis().isVertical()) {
          CaveBoundary.cap(
              chunk, side == Direction.UP ? origin.getY() + 16 : origin.getY(), side, face);
        } else {
          CaveBoundary.edge(chunk, origin.getY(), side, face);
        }
      }
    }
    *///?}
  }

  //? if <1.21.11 {
  private static BlockPos sectionOrigin(Object section) {
    //? if <1.21 {
    /*return ((ChunkRenderDispatcher.RenderChunk) section).getOrigin();
    *///?} else {
    return ((SectionRenderDispatcher.RenderSection) section).getOrigin();
    //?}
  }

  private static boolean sectionReady(LevelRenderer renderer, BlockPos pos) {
    //? if <1.21 {
    /*return renderer.isChunkCompiled(pos);
    *///?} else {
    return renderer.isSectionCompiled(pos);
    //?}
  }
  //?} else {
  /*private static Iterable<?> visibleSections(LevelRenderer renderer) {
    //? if <26.3 {
    return renderer.getVisibleSections();
    //?} else {
    /^return renderer.visibleSections();
    ^///?}
  }

  private static Object unwrapSection(Object section) {
    return section;
  }

  private static BlockPos sectionOrigin(Object section) {
    return ((SectionRenderDispatcher.RenderSection) section).getRenderOrigin();
  }

  // Package visible for the client game test.
  static boolean sectionReady(LevelRenderer renderer, BlockPos pos) {
    //? if <26.3 {
    return renderer.isSectionCompiledAndVisible(pos);
    //?} else {
    /^double fadeSeconds = Minecraft.getInstance().options.chunkSectionFadeInTime().get();
    return renderer.isSectionCompiledAndVisible(pos, Util.toMillis(fadeSeconds));
    ^///?}
  }
  *///?}

  private static boolean inViewDistance(int eyeX, int eyeZ, int distance, int x, int z) {
    //? if <1.21 {
    /*return Math.abs(x - eyeX) <= distance && Math.abs(z - eyeZ) <= distance;
    *///?} else {
    return ChunkTrackingView.isInViewDistance(eyeX, eyeZ, distance, x, z);
    //?}
  }
}
