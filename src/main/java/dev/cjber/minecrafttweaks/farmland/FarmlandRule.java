package dev.cjber.minecrafttweaks.farmland;

public final class FarmlandRule {
  private FarmlandRule() {}

  public static boolean protects(
      boolean enabled,
      boolean protectMobs,
      boolean featherFallingOnly,
      boolean isPlayer,
      boolean wearsFeatherFalling) {
    if (!enabled) {
      return false;
    } else {
      return !isPlayer && !protectMobs ? false : !featherFallingOnly || wearsFeatherFalling;
    }
  }
}
