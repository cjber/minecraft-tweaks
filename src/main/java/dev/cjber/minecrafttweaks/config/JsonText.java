package dev.cjber.minecrafttweaks.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

/** Parses config text. Free of game types so it can be unit tested. */
public final class JsonText {
  private JsonText() {}

  /** Throws a JsonParseException with a one-line reason when the text is not a JSON object. */
  public static JsonObject parseObject(String text) {
    JsonElement root;
    try {
      root = JsonParser.parseString(text);
    } catch (JsonParseException e) {
      throw new JsonParseException(reason(e), e);
    }
    if (!root.isJsonObject()) throw new JsonParseException("expected a JSON object");
    return root.getAsJsonObject();
  }

  /** Gson's own message starts with the class name of its cause; the cause has the plain text. */
  private static String reason(JsonParseException error) {
    Throwable cause = error.getCause();
    String message =
        cause == null || cause.getMessage() == null ? error.getMessage() : cause.getMessage();
    return message.lines().findFirst().orElse("invalid JSON");
  }
}
