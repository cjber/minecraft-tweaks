package dev.cjber.minecrafttweaks.glasses;

import net.minecraft.util.Identifier;

/**
 * Glasses keep the clearsight namespace from the stand-alone mod, so worlds that used it keep their
 * glasses, prescriptions and advancements. Never rename these.
 */
public final class Ids {
  public static final String NAMESPACE = "clearsight";

  private Ids() {}

  public static Identifier of(String path) {
    return Identifier.of(NAMESPACE, path);
  }
}
