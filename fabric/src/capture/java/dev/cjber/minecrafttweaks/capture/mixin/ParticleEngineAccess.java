package dev.cjber.minecrafttweaks.capture.mixin;

import java.util.Map;
import java.util.Queue;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads the live particles. Fabric API and the game only offer a total count. */
@Mixin(ParticleEngine.class)
public interface ParticleEngineAccess {
  @Accessor
  Map<ParticleRenderType, Queue<Particle>> getParticles();
}
