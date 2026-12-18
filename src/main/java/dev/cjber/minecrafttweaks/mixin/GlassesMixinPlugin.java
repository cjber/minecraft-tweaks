package dev.cjber.minecrafttweaks.mixin;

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
    // Mixin prepares configs before ModList exists, so ask the loading mod list for this loader.
    ClassLoader loader = GlassesMixinPlugin.class.getClassLoader();
    try {
      Class<?> fabric = Class.forName("net.fabricmc.loader.api.FabricLoader", false, loader);
      Object instance = fabric.getMethod("getInstance").invoke(null);
      return (Boolean) fabric.getMethod("isModLoaded", String.class).invoke(instance, "trinkets");
    } catch (ClassNotFoundException ignored) {
      // Forge or NeoForge.
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Could not ask Fabric whether Trinkets is loaded", e);
    }
    try {
      Class<?> loading;
      try {
        loading = Class.forName("net.minecraftforge.fml.loading.LoadingModList", false, loader);
      } catch (ClassNotFoundException ignored) {
        loading = Class.forName("net.neoforged.fml.loading.LoadingModList", false, loader);
      }
      Object list = loading.getMethod("get").invoke(null);
      if (list == null) {
        return false;
      }
      Object file =
          list.getClass().getMethod("getModFileById", String.class).invoke(list, "curios");
      return file != null;
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Could not ask the loader whether Curios is loaded", e);
    }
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
