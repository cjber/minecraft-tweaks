package dev.cjber.minecrafttweaks.client;

//? if >=1.21 {
import dev.cjber.minecrafttweaks.smallfolk.FolkSize;
import dev.cjber.minecrafttweaks.smallfolk.SmallFolk;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
//? if <26.3 {
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
//?} else {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if <26.4 {
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
//?} else {
/^import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
^///?}
*///?}
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/** The size picker: the player drawn at each size on one floor line, with a button under each. */
final class SmallFolkScreen extends Screen {
  private static final String TEXT = "gui.minecrafttweaks.small_folk.";
  private static final int COLUMN = 100;
  private static final int BUTTON = 90;

  /** Pixels to a block in the portraits. */
  private static final int ZOOM = 44;

  private static final int WHITE = 0xFFFFFFFF;
  private static final int GREY = 0xFFD0D0D0;
  private static final int YELLOW = 0xFFFFFF55;

  private final SmallFolk.Status status;

  SmallFolkScreen(SmallFolk.Status status) {
    super(Component.translatable(TEXT + "title"));
    this.status = status;
  }

  @Override
  protected void init() {
    for (FolkSize size : FolkSize.values()) {
      Button button =
          Button.builder(Component.translatable(TEXT + size.id), pressed -> choose(size))
              .bounds(centre(size) - BUTTON / 2, floor() + 24, BUTTON, 20)
              .build();
      // Normal is a choice too, so a player with one choice can settle on it.
      boolean current = !status.oneChoice() && status.chosen().orElse(FolkSize.NORMAL) == size;
      button.active = !status.locked() && !current;
      addRenderableWidget(button);
    }
  }

  @Override
  public boolean isPauseScreen() {
    return false;
  }

  private void choose(FolkSize size) {
    minecraft.player.connection.sendCommand("smallfolk " + size.id);
    onClose();
  }

  private int centre(FolkSize size) {
    return width / 2 + (size.ordinal() - 1) * COLUMN;
  }

  /** The line the portraits stand on. */
  private int floor() {
    return height / 2 + 30;
  }

  private Component note() {
    if (status.locked()) return Component.translatable(TEXT + "locked");
    return Component.translatable(TEXT + (status.oneChoice() ? "once" : "free"));
  }

  private Component heightOf(FolkSize size) {
    return Component.translatable(
        TEXT + "height",
        new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT))
            .format(Player.DEFAULT_BB_HEIGHT * status.scale(size)));
  }

  //? if <26.3 {
  @Override
  public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    super.render(graphics, mouseX, mouseY, partialTick);
    graphics.drawCenteredString(font, title, width / 2, floor() - 104, WHITE);
    graphics.drawCenteredString(
        font, note(), width / 2, floor() + 54, status.oneChoice() ? YELLOW : GREY);
    for (FolkSize size : FolkSize.values()) {
      int x = centre(size);
      int tall = portraitHeight(size);
      InventoryScreen.renderEntityInInventoryFollowsMouse(
          graphics,
          x - COLUMN / 2,
          floor() - tall - 10,
          x + COLUMN / 2,
          floor() + 10,
          portraitZoom(size),
          0.0F,
          mouseX,
          mouseY,
          minecraft.player);
      graphics.drawCenteredString(font, heightOf(size), x, floor() + 11, GREY);
    }
  }
  //?} else {
  /*//? if <26.4 {
  @Override
  public void extractRenderState(
      GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    super.extractRenderState(graphics, mouseX, mouseY, partialTick);
  //?} else {
  /^@Override
  public void extractRenderState(GuiGraphicsExtractor graphics) {
    super.extractRenderState(graphics);
  ^///?}
    graphics.centeredText(font, title, width / 2, floor() - 104, WHITE);
    graphics.centeredText(
        font, note(), width / 2, floor() + 54, status.oneChoice() ? YELLOW : GREY);
    for (FolkSize size : FolkSize.values()) {
      int x = centre(size);
      int tall = portraitHeight(size);
      //? if <26.4 {
      InventoryScreen.extractEntityInInventoryFollowsMouse(
          graphics,
          x - COLUMN / 2,
          floor() - tall - 10,
          x + COLUMN / 2,
          floor() + 10,
          portraitZoom(size),
          0.0F,
          mouseX,
          mouseY,
          minecraft.player);
      //?} else {
      /^EntityPortraitWidget.extractEntityInInventoryFollowsMouse(
          graphics,
          x - COLUMN / 2,
          floor() - tall - 10,
          x + COLUMN / 2,
          floor() + 10,
          portraitZoom(size),
          0.0F,
          minecraft.player);
      ^///?}
      graphics.centeredText(font, heightOf(size), x, floor() + 11, GREY);
    }
  }
  *///?}

  /** The game draws a portrait at full size whatever the player's scale, so the zoom shrinks it. */
  private int portraitZoom(FolkSize size) {
    return (int) Math.round(ZOOM * status.scale(size));
  }

  /** Follows the player's pose, so a sneaking player's portraits still stand on the floor line. */
  private int portraitHeight(FolkSize size) {
    Player player = minecraft.player;
    return Math.round(player.getBbHeight() / player.getScale() * portraitZoom(size));
  }
}
//?}
