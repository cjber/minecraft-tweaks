package dev.cjber.minecrafttweaks.glasses;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.tags.TagFile;
import org.junit.jupiter.api.Test;

class GlassesTagTest {
  @Test
  void tagResolvesWithoutAnAccessoryMod() throws IOException {
    var stream = getClass().getResourceAsStream("/data/clearsight/tags/item/glasses.json");
    try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
      var tag =
          TagFile.CODEC
              .parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
              .result()
              .orElseThrow();
      assertEquals(3, tag.entries().size());
      for (var entry : tag.entries()) {
        assertTrue(entry.verifyIfPresent(item -> false, otherTag -> false), entry::toString);
      }
    }
  }
}
