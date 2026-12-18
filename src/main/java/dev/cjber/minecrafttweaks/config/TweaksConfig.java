package dev.cjber.minecrafttweaks.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import dev.cjber.minecrafttweaks.cavecurtain.CurtainConfig;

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

   public boolean isEnabled(TweaksConfig.Feature feature) {
      return switch (feature) {
         case TNT_WITNESS -> this.tntWitness;
         case RIGHT_CLICK_HARVEST -> this.rightClickHarvest;
         case FARMLAND -> this.farmland;
         case DOUBLE_DOORS -> this.doubleDoors;
         case GLASSES -> this.glasses;
         case SPRINKLER -> this.sprinkler;
         case SCARECROW -> this.scarecrow;
      };
   }

   public void setEnabled(TweaksConfig.Feature feature, boolean enabled) {
      switch (feature) {
         case TNT_WITNESS:
            this.tntWitness = enabled;
            break;
         case RIGHT_CLICK_HARVEST:
            this.rightClickHarvest = enabled;
            break;
         case FARMLAND:
            this.farmland = enabled;
            break;
         case DOUBLE_DOORS:
            this.doubleDoors = enabled;
            break;
         case GLASSES:
            this.glasses = enabled;
            break;
         case SPRINKLER:
            this.sprinkler = enabled;
            break;
         case SCARECROW:
            this.scarecrow = enabled;
      }
   }

   public JsonObject toJson() {
      JsonObject json = new JsonObject();
      json.add("cave_curtain", this.caveCurtain.toJson());
      json.add("tnt_witness", section(this.tntWitness));
      json.add("right_click_harvest", section(this.rightClickHarvest));
      JsonObject farm = section(this.farmland);
      farm.addProperty("protect_from_mobs", this.farmlandProtectsFromMobs);
      farm.addProperty("feather_falling_only", this.farmlandFeatherFallingOnly);
      json.add("farmland", farm);
      json.add("double_doors", section(this.doubleDoors));
      JsonObject glassesSection = section(this.glasses);
      glassesSection.addProperty("cure_blindness", this.glassesCureBlindness);
      json.add("glasses", glassesSection);
      json.add("sprinkler", section(this.sprinkler));
      json.add("scarecrow", section(this.scarecrow));
      return json;
   }

   public String toJsonString() {
      return GSON.toJson(this.toJson()) + System.lineSeparator();
   }

   public static TweaksConfig fromJsonString(String text) {
      TweaksConfig config = new TweaksConfig();

      JsonElement root;
      try {
         root = JsonParser.parseString(text);
      } catch (JsonParseException e) {
         return config;
      }

      if (root != null && root.isJsonObject()) {
         JsonObject json = root.getAsJsonObject();
         JsonObject curtain = object(json, "cave_curtain");
         if (curtain != null) {
            config.caveCurtain = CurtainConfig.fromJson(curtain);
         }

         config.tntWitness = flag(object(json, "tnt_witness"), "enabled", config.tntWitness);
         config.rightClickHarvest = flag(object(json, "right_click_harvest"), "enabled", config.rightClickHarvest);
         JsonObject farm = object(json, "farmland");
         config.farmland = flag(farm, "enabled", config.farmland);
         config.farmlandProtectsFromMobs = flag(farm, "protect_from_mobs", config.farmlandProtectsFromMobs);
         config.farmlandFeatherFallingOnly = flag(farm, "feather_falling_only", config.farmlandFeatherFallingOnly);
         config.doubleDoors = flag(object(json, "double_doors"), "enabled", config.doubleDoors);
         JsonObject glassesSection = object(json, "glasses");
         config.glasses = flag(glassesSection, "enabled", config.glasses);
         config.glassesCureBlindness = flag(glassesSection, "cure_blindness", config.glassesCureBlindness);
         config.sprinkler = flag(object(json, "sprinkler"), "enabled", config.sprinkler);
         config.scarecrow = flag(object(json, "scarecrow"), "enabled", config.scarecrow);
         return config;
      } else {
         return config;
      }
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

   private static boolean flag(JsonObject json, String key, boolean fallback) {
      if (json == null) {
         return fallback;
      }

      JsonElement value = json.get(key);
      return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean() ? value.getAsBoolean() : fallback;
   }

   public enum Feature {
      TNT_WITNESS("tnt_witness"),
      RIGHT_CLICK_HARVEST("right_click_harvest"),
      FARMLAND("farmland"),
      DOUBLE_DOORS("double_doors"),
      GLASSES("glasses"),
      SPRINKLER("sprinkler"),
      SCARECROW("scarecrow");

      public final String key;

      Feature(String key) {
         this.key = key;
      }
   }
}
