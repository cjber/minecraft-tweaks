package dev.cjber.minecrafttweaks.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainConfig;

/**
 * Every switch in config/minecraft-tweaks.json, one section per feature. Free of game types so the
 * parsing rules can be unit tested. Invalid JSON throws JsonParseException; a missing or mistyped
 * value keeps its default.
 */
public final class TweaksConfig {
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  public CurtainConfig caveCurtain = new CurtainConfig();
  public boolean tntWitness = true;
  public boolean rightClickHarvest = true;
  public boolean farmland = true;
  public boolean farmlandProtectsFromMobs = true;
  public boolean farmlandFeatherFallingOnly = false;
  public boolean doubleDoors = true;
  public boolean glasses = true;
  public boolean glassesCureBlindness = true;
  public boolean sprinkler = true;
  public boolean scarecrow = true;
  //? if >=1.21 {
  public boolean smallFolk = true;
  public boolean smallFolkOneChoice = false;
  public double dwarfScale = 0.75;
  public double goblinScale = 0.5;
  //?}

  /** The server-side features, in the order /tweaks lists them. */
  public enum Feature {
    TNT_WITNESS("tnt_witness"),
    RIGHT_CLICK_HARVEST("right_click_harvest"),
    FARMLAND("farmland"),
    DOUBLE_DOORS("double_doors"),
    GLASSES("glasses"),
    SPRINKLER("sprinkler"),
    SCARECROW("scarecrow"),
    //? if >=1.21 {
    SMALL_FOLK("small_folk"),
    //?}
    ;

    public final String key;

    Feature(String key) {
      this.key = key;
    }
  }

  public boolean isEnabled(Feature feature) {
    return switch (feature) {
      case TNT_WITNESS -> tntWitness;
      case RIGHT_CLICK_HARVEST -> rightClickHarvest;
      case FARMLAND -> farmland;
      case DOUBLE_DOORS -> doubleDoors;
      case GLASSES -> glasses;
      case SPRINKLER -> sprinkler;
      case SCARECROW -> scarecrow;
      //? if >=1.21 {
      case SMALL_FOLK -> smallFolk;
      //?}
    };
  }

  public void setEnabled(Feature feature, boolean enabled) {
    switch (feature) {
      case TNT_WITNESS -> tntWitness = enabled;
      case RIGHT_CLICK_HARVEST -> rightClickHarvest = enabled;
      case FARMLAND -> farmland = enabled;
      case DOUBLE_DOORS -> doubleDoors = enabled;
      case GLASSES -> glasses = enabled;
      case SPRINKLER -> sprinkler = enabled;
      case SCARECROW -> scarecrow = enabled;
      //? if >=1.21 {
      case SMALL_FOLK -> smallFolk = enabled;
      //?}
    }
  }

  public JsonObject toJson() {
    JsonObject json = new JsonObject();
    json.add("cave_curtain", caveCurtain.toJson());
    json.add("tnt_witness", section(tntWitness));
    json.add("right_click_harvest", section(rightClickHarvest));
    JsonObject farm = section(farmland);
    farm.addProperty("protect_from_mobs", farmlandProtectsFromMobs);
    farm.addProperty("feather_falling_only", farmlandFeatherFallingOnly);
    json.add("farmland", farm);
    json.add("double_doors", section(doubleDoors));
    JsonObject glassesSection = section(glasses);
    glassesSection.addProperty("cure_blindness", glassesCureBlindness);
    json.add("glasses", glassesSection);
    json.add("sprinkler", section(sprinkler));
    json.add("scarecrow", section(scarecrow));
    //? if >=1.21 {
    JsonObject folk = section(smallFolk);
    folk.addProperty("one_choice", smallFolkOneChoice);
    folk.addProperty("dwarf_scale", dwarfScale);
    folk.addProperty("goblin_scale", goblinScale);
    json.add("small_folk", folk);
    //?}
    return json;
  }

  public String toJsonString() {
    return GSON.toJson(toJson()) + System.lineSeparator();
  }

  public static TweaksConfig fromJsonString(String text) {
    TweaksConfig config = new TweaksConfig();
    JsonObject json = JsonText.parseObject(text);
    JsonObject curtain = object(json, "cave_curtain");
    if (curtain != null) config.caveCurtain = CurtainConfig.fromJson(curtain);
    config.tntWitness = flag(object(json, "tnt_witness"), "enabled", config.tntWitness);
    config.rightClickHarvest =
        flag(object(json, "right_click_harvest"), "enabled", config.rightClickHarvest);
    JsonObject farm = object(json, "farmland");
    config.farmland = flag(farm, "enabled", config.farmland);
    config.farmlandProtectsFromMobs =
        flag(farm, "protect_from_mobs", config.farmlandProtectsFromMobs);
    config.farmlandFeatherFallingOnly =
        flag(farm, "feather_falling_only", config.farmlandFeatherFallingOnly);
    config.doubleDoors = flag(object(json, "double_doors"), "enabled", config.doubleDoors);
    JsonObject glassesSection = object(json, "glasses");
    config.glasses = flag(glassesSection, "enabled", config.glasses);
    config.glassesCureBlindness =
        flag(glassesSection, "cure_blindness", config.glassesCureBlindness);
    config.sprinkler = flag(object(json, "sprinkler"), "enabled", config.sprinkler);
    config.scarecrow = flag(object(json, "scarecrow"), "enabled", config.scarecrow);
    //? if >=1.21 {
    JsonObject folk = object(json, "small_folk");
    config.smallFolk = flag(folk, "enabled", config.smallFolk);
    config.smallFolkOneChoice = flag(folk, "one_choice", config.smallFolkOneChoice);
    config.dwarfScale = scale(folk, "dwarf_scale", config.dwarfScale);
    config.goblinScale = scale(folk, "goblin_scale", config.goblinScale);
    //?}
    return config;
  }

  private static JsonObject section(boolean enabled) {
    JsonObject json = new JsonObject();
    json.addProperty("enabled", enabled);
    return json;
  }

  private static JsonObject object(JsonObject json, String key) {
    JsonElement value = json.get(key);
    return value != null && value.isJsonObject() ? value.getAsJsonObject() : null;
  }

  //? if >=1.21 {
  /** A share of the usual height, from a quarter to full size. */
  private static double scale(JsonObject json, String key, double fallback) {
    JsonElement value = json == null ? null : json.get(key);
    if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
      return fallback;
    }
    double scale = value.getAsDouble();
    return scale >= 0.25 && scale <= 1.0 ? scale : fallback;
  }
  //?}

  private static boolean flag(JsonObject json, String key, boolean fallback) {
    if (json == null) return fallback;
    JsonElement value = json.get(key);
    if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
      return value.getAsBoolean();
    }
    return fallback;
  }
}
