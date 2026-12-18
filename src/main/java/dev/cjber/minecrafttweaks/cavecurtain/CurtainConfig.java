package dev.cjber.minecrafttweaks.cavecurtain;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.util.Locale;

public final class CurtainConfig {
   public static final int DEFAULT_COLOR = 1052692;
   public static final int DEFAULT_OPACITY = 255;
   public static final int DEFAULT_FADE_TICKS = 4;
   public static final int MAX_FADE_TICKS = 40;
   private boolean enabled = true;
   private int color = 1052692;
   private int opacity = 255;
   private int fadeTicks = 4;

   public boolean isEnabled() {
      return this.enabled;
   }

   public CurtainConfig setEnabled(boolean enabled) {
      this.enabled = enabled;
      return this;
   }

   public boolean toggle() {
      this.enabled = !this.enabled;
      return this.enabled;
   }

   public int getColor() {
      return this.color;
   }

   public boolean setColorHex(String value) {
      Integer parsed = parseColor(value);
      if (parsed == null) {
         return false;
      }

      this.color = parsed;
      return true;
   }

   public String colorHex() {
      return String.format(Locale.ROOT, "#%06x", this.color);
   }

   public static Integer parseColor(String value) {
      if (value == null) {
         return null;
      }

      String text = value.trim();
      if (text.startsWith("#")) {
         text = text.substring(1);
      }

      if (text.length() != 6) {
         return null;
      }

      for (int i = 0; i < 6; i++) {
         if (Character.digit(text.charAt(i), 16) < 0) {
            return null;
         }
      }

      return Integer.parseInt(text, 16);
   }

   public int getOpacity() {
      return this.opacity;
   }

   public CurtainConfig setOpacity(int opacity) {
      this.opacity = Math.max(0, Math.min(255, opacity));
      return this;
   }

   public int getFadeTicks() {
      return this.fadeTicks;
   }

   public CurtainConfig setFadeTicks(int fadeTicks) {
      this.fadeTicks = Math.max(0, Math.min(40, fadeTicks));
      return this;
   }

   public CurtainConfig reset() {
      this.enabled = true;
      this.color = 1052692;
      this.opacity = 255;
      this.fadeTicks = 4;
      return this;
   }

   public JsonObject toJson() {
      JsonObject json = new JsonObject();
      json.addProperty("enabled", this.enabled);
      json.addProperty("color", this.colorHex());
      json.addProperty("opacity", this.opacity);
      json.addProperty("fade_ticks", this.fadeTicks);
      return json;
   }

   public static CurtainConfig fromJson(JsonObject json) {
      CurtainConfig config = new CurtainConfig();
      JsonElement enabledValue = json.get("enabled");
      if (enabledValue != null && enabledValue.isJsonPrimitive() && enabledValue.getAsJsonPrimitive().isBoolean()) {
         config.enabled = enabledValue.getAsBoolean();
      }

      JsonElement colorValue = json.get("color");
      if (colorValue != null && colorValue.isJsonPrimitive() && colorValue.getAsJsonPrimitive().isString()) {
         Integer parsed = parseColor(colorValue.getAsString());
         if (parsed != null) {
            config.color = parsed;
         }
      }

      JsonElement opacityValue = json.get("opacity");
      if (opacityValue != null && opacityValue.isJsonPrimitive() && opacityValue.getAsJsonPrimitive().isNumber()) {
         config.opacity = Math.max(0, Math.min(255, opacityValue.getAsInt()));
      }

      JsonElement fadeValue = json.get("fade_ticks");
      if (fadeValue != null && fadeValue.isJsonPrimitive() && fadeValue.getAsJsonPrimitive().isNumber()) {
         config.fadeTicks = Math.max(0, Math.min(40, fadeValue.getAsInt()));
      }

      return config;
   }

   public static CurtainConfig fromJsonString(String text) {
      try {
         JsonElement element = JsonParser.parseString(text);
         return !element.isJsonObject() ? new CurtainConfig() : fromJson(element.getAsJsonObject());
      } catch (JsonParseException | IllegalStateException e) {
         return new CurtainConfig();
      }
   }
}
