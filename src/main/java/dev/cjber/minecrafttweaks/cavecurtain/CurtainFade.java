package dev.cjber.minecrafttweaks.cavecurtain;

/** Tick-based fade-in state for the curtain, free of game types. */
public final class CurtainFade {
  private int ticks;
  private boolean active;

  public void update(boolean active, int fadeTicks) {
    this.active = active;
    if (!active) {
      ticks = 0;
      return;
    }
    if (fadeTicks <= 0) {
      ticks = 0;
      return;
    }
    if (ticks < fadeTicks) ticks++;
  }

  public boolean active() {
    return active;
  }

  public float factor(int fadeTicks) {
    if (!active) return 0.0F;
    if (fadeTicks <= 0) return 1.0F;
    return Math.min(ticks, fadeTicks) / (float) fadeTicks;
  }
}
