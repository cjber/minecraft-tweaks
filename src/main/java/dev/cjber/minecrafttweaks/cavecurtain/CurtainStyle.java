package dev.cjber.minecrafttweaks.cavecurtain;

/** Colour and alpha maths for the curtain mesh, free of game types. */
public final class CurtainStyle {
  private CurtainStyle() {}

  public static int alpha(int opacity, float fadeFactor) {
    int clampedOpacity = Math.max(0, Math.min(255, opacity));
    float clampedFactor = Math.max(0.0F, Math.min(1.0F, fadeFactor));
    return Math.round(clampedOpacity * clampedFactor);
  }

  public static int argb(int rgb, int opacity, float fadeFactor) {
    return (alpha(opacity, fadeFactor) << 24) | (rgb & 0xFFFFFF);
  }
}
