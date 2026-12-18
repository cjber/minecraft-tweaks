package dev.cjber.minecrafttweaks.platform;

/**
 * The running loader and its mod list, readable while Mixin prepares configs. Common code builds
 * once for two loaders and ModList does not exist yet, so each loader's early API is found by name.
 */
public enum EarlyLoader {
  FABRIC,
  FORGE,
  NEOFORGE;

  private static final ClassLoader CLASSES = EarlyLoader.class.getClassLoader();
  private static final EarlyLoader CURRENT = detect();

  public static EarlyLoader current() {
    return CURRENT;
  }

  public boolean isModLoaded(String id) {
    try {
      if (this == FABRIC) {
        Class<?> fabric = Class.forName("net.fabricmc.loader.api.FabricLoader", false, CLASSES);
        Object instance = fabric.getMethod("getInstance").invoke(null);
        return (boolean) fabric.getMethod("isModLoaded", String.class).invoke(instance, id);
      }
      Class<?> loading = Class.forName(loadingModList(), false, CLASSES);
      Object list = loading.getMethod("get").invoke(null);
      return list != null
          && list.getClass().getMethod("getModFileById", String.class).invoke(list, id) != null;
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Could not ask " + this + " whether " + id + " is loaded", e);
    }
  }

  private String loadingModList() {
    return this == FORGE
        ? "net.minecraftforge.fml.loading.LoadingModList"
        : "net.neoforged.fml.loading.LoadingModList";
  }

  private static EarlyLoader detect() {
    if (present("net.fabricmc.loader.api.FabricLoader")) return FABRIC;
    if (present(FORGE.loadingModList())) return FORGE;
    if (present(NEOFORGE.loadingModList())) return NEOFORGE;
    throw new IllegalStateException("Homestead Tweaks runs on Fabric, Forge or NeoForge");
  }

  private static boolean present(String name) {
    try {
      Class.forName(name, false, CLASSES);
      return true;
    } catch (ClassNotFoundException e) {
      return false;
    }
  }
}
