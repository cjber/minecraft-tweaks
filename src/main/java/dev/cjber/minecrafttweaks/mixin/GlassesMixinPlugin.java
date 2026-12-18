package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.platform.EarlyLoader;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Glasses need the loader's accessory mod (Trinkets on Fabric, Curios on Forge and NeoForge).
 * Without it the glasses mixins stay out, so the other tweaks keep working and vanilla clients can
 * still join a server that does not have the accessory mod.
 */
public final class GlassesMixinPlugin implements IMixinConfigPlugin {
  @Override
  public void onLoad(String mixinPackage) {}

  @Override
  public String getRefMapperConfig() {
    return null;
  }

  @Override
  public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
    EarlyLoader loader = EarlyLoader.current();
    return loader.isModLoaded(loader == EarlyLoader.FABRIC ? "trinkets" : "curios");
  }

  @Override
  public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

  @Override
  public List<String> getMixins() {
    return null;
  }

  @Override
  public void preApply(
      String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

  @Override
  public void postApply(
      String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
