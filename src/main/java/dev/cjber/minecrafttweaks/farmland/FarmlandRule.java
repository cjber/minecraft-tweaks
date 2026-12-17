package dev.cjber.minecrafttweaks.farmland;

/** Whether a landing that vanilla would turn into dirt keeps the farmland instead. */
public final class FarmlandRule {
  private FarmlandRule() {}

  public static boolean protects(
      boolean enabled,
      boolean protectMobs,
      boolean featherFallingOnly,
      boolean isPlayer,
      boolean wearsFeatherFalling) {
    if (!enabled) return false;
    if (!isPlayer && !protectMobs) return false;
    return !featherFallingOnly || wearsFeatherFalling;
  }
}
