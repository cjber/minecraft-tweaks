package dev.cjber.minecrafttweaks.platform;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
//? if >=1.21.11 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
*///?}

/** The world render values the curtain needs, in one shape for every loader. */
public record CurtainRenderContext(
    ClientLevel world,
    LevelRenderer renderer,
    Camera camera,
    Matrix4f positionMatrix
    //? if >=1.21.11 {
    /*, PoseStack poseStack, SubmitNodeCollector collector
    *///?}
) {}
