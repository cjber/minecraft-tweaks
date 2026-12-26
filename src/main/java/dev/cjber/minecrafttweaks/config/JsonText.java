package dev.cjber.minecrafttweaks.config;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.io.StringReader;

/** Parses config text. Free of game types so it can be unit tested. */
public final class JsonText {
  private JsonText() {}

  /**
   * Throws a JsonParseException with a one-line reason when the text is not a JSON object. Reads
   * through a strict JsonReader because JsonParser is always lenient: it takes a typo such as flase
   * for a string, which would then fall back to a default and be written over.
   */
  public static JsonObject parseObject(String text) {
    JsonReader reader = new JsonReader(new StringReader(text));
    JsonElement root;
    try {
      root = new Gson().getAdapter(JsonElement.class).read(reader);
      reader.peek(); // Throws when anything follows the first value.
    } catch (IOException | JsonParseException | NumberFormatException e) {
      // Older Gson throws NumberFormatException for a bad unicode escape.
      throw new JsonParseException("invalid JSON" + location(reader), e);
    }
    if (!root.isJsonObject()) throw new JsonParseException("expected a JSON object");
    return root.getAsJsonObject();
  }

  /** " at line 1 column 3 path $.a"; the reader offers its line and column only in toString. */
  private static String location(JsonReader reader) {
    return reader.toString().replaceFirst("^JsonReader", "");
  }
}
