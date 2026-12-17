package dev.cjber.minecrafttweaks.cavecurtain;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.util.Locale;

/** Player settings, independent of Minecraft types so they can be unit tested. */
public final class CurtainConfig {
  public static final int DEFAULT_COLOR = 0x101014;
  public static final int DEFAULT_OPACITY = 255;
  public static final int DEFAULT_FADE_TICKS = 4;
  public static final int MAX_FADE_TICKS = 40;

  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  private boolean enabled = true;
  private int color = DEFAULT_COLOR;
  private int opacity = DEFAULT_OPACITY;
  private int fadeTicks = DEFAULT_FADE_TICKS;

  public boolean isEnabled() {
    return enabled;
  }

  public CurtainConfig setEnabled(boolean enabled) {
    this.enabled = enabled;
    return this;
  }

  public boolean toggle() {
    enabled = !enabled;
    return enabled;
  }

  public int getColor() {
    return color;
  }

  public boolean setColorHex(String value) {
    Integer parsed = parseColor(value);
    if (parsed == null) return false;
    color = parsed;
    return true;
  }

  public String colorHex() {
    return String.format(Locale.ROOT, "#%06x", color);
  }

  public static Integer parseColor(String value) {
    if (value == null) return null;
    String text = value.trim();
    if (text.startsWith("#")) text = text.substring(1);
    if (text.length() != 6) return null;
    for (int i = 0; i < 6; i++) {
      if (Character.digit(text.charAt(i), 16) < 0) return null;
    }
    return Integer.parseInt(text, 16);
  }

  public int getOpacity() {
    return opacity;
  }

  public CurtainConfig setOpacity(int opacity) {
    this.opacity = Math.max(0, Math.min(255, opacity));
    return this;
  }

  public int getFadeTicks() {
    return fadeTicks;
  }

  public CurtainConfig setFadeTicks(int fadeTicks) {
    this.fadeTicks = Math.max(0, Math.min(MAX_FADE_TICKS, fadeTicks));
    return this;
  }

  public CurtainConfig reset() {
    enabled = true;
    color = DEFAULT_COLOR;
    opacity = DEFAULT_OPACITY;
    fadeTicks = DEFAULT_FADE_TICKS;
    return this;
  }

  public JsonObject toJson() {
    JsonObject json = new JsonObject();
    json.addProperty("enabled", enabled);
    json.addProperty("color", colorHex());
    json.addProperty("opacity", opacity);
    json.addProperty("fade_ticks", fadeTicks);
    return json;
  }

  public String toJsonString() {
    return GSON.toJson(toJson()) + System.lineSeparator();
  }

  public static CurtainConfig fromJson(JsonObject json) {
    CurtainConfig config = new CurtainConfig();
    JsonElement enabledValue = json.get("enabled");
    if (enabledValue != null
        && enabledValue.isJsonPrimitive()
        && enabledValue.getAsJsonPrimitive().isBoolean()) {
      config.enabled = enabledValue.getAsBoolean();
    }
    JsonElement colorValue = json.get("color");
    if (colorValue != null
        && colorValue.isJsonPrimitive()
        && colorValue.getAsJsonPrimitive().isString()) {
      Integer parsed = parseColor(colorValue.getAsString());
      if (parsed != null) config.color = parsed;
    }
    JsonElement opacityValue = json.get("opacity");
    if (opacityValue != null
        && opacityValue.isJsonPrimitive()
        && opacityValue.getAsJsonPrimitive().isNumber()) {
      config.opacity = Math.max(0, Math.min(255, opacityValue.getAsInt()));
    }
    JsonElement fadeValue = json.get("fade_ticks");
    if (fadeValue != null
        && fadeValue.isJsonPrimitive()
        && fadeValue.getAsJsonPrimitive().isNumber()) {
      config.fadeTicks = Math.max(0, Math.min(MAX_FADE_TICKS, fadeValue.getAsInt()));
    }
    return config;
  }

  public static CurtainConfig fromJsonString(String text) {
    try {
      JsonElement element = JsonParser.parseString(text);
      if (!element.isJsonObject()) return new CurtainConfig();
      return fromJson(element.getAsJsonObject());
    } catch (JsonParseException | IllegalStateException e) {
      return new CurtainConfig();
    }
  }
}
