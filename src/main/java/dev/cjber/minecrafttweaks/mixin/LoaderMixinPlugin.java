package dev.cjber.minecrafttweaks.mixin;

import dev.cjber.minecrafttweaks.platform.EarlyLoader;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Applies the mixins whose target a loader patches only on that loader, so each keeps a required
 * injection that fails loudly if its target changes. Every other mixin applies everywhere.
 */
public final class LoaderMixinPlugin implements IMixinConfigPlugin {
  private static final Map<String, EarlyLoader> LOADER_ONLY =
      Map.of(
          "FireBlockMixin", EarlyLoader.FABRIC,
          "ForgeFireBlockMixin", EarlyLoader.FORGE,
          "NeoForgeFireBlockMixin", EarlyLoader.NEOFORGE);

  private String mixinPackage;

  @Override
  public void onLoad(String mixinPackage) {
    this.mixinPackage = mixinPackage + ".";
  }

  @Override
  public String getRefMapperConfig() {
    return null;
  }

  @Override
  public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
    EarlyLoader only = LOADER_ONLY.get(mixinClassName.substring(mixinPackage.length()));
    return only == null || only == EarlyLoader.current();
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
