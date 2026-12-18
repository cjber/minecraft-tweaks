package dev.cjber.minecrafttweaks.cavecurtain;

public final class CurtainFade {
   private int ticks;
   private boolean active;

   public void update(boolean active, int fadeTicks) {
      this.active = active;
      if (!active) {
         this.ticks = 0;
      } else if (fadeTicks <= 0) {
         this.ticks = 0;
      } else {
         if (this.ticks < fadeTicks) {
            this.ticks++;
         }
      }
   }

   public float factor(int fadeTicks) {
      if (!this.active) {
         return 0.0F;
      } else {
         return fadeTicks <= 0 ? 1.0F : (float)Math.min(this.ticks, fadeTicks) / fadeTicks;
      }
   }
}
