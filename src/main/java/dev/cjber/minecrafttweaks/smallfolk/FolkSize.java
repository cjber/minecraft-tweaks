package dev.cjber.minecrafttweaks.smallfolk;

//? if >=1.21 {
import java.util.Optional;

/** The sizes a player can pick. The ids are saved with the player, so never rename them. */
public enum FolkSize {
  NORMAL("normal", "normal size"),
  DWARF("dwarf", "a dwarf"),
  GOBLIN("goblin", "a goblin");

  public final String id;

  /** How a sentence such as "You are now a dwarf" names the size. */
  public final String phrase;

  FolkSize(String id, String phrase) {
    this.id = id;
    this.phrase = phrase;
  }

  public static Optional<FolkSize> byId(String id) {
    for (FolkSize size : values()) {
      if (size.id.equals(id)) return Optional.of(size);
    }
    return Optional.empty();
  }

  /** The player's height at this size as a share of the usual height. */
  public double scale(double dwarfScale, double goblinScale) {
    return switch (this) {
      case NORMAL -> 1.0;
      case DWARF -> dwarfScale;
      case GOBLIN -> goblinScale;
    };
  }
}
//?}
