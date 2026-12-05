package net.minecheck.loader.forge.structure;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.BlockPos;
import net.minecraft.world.WorldServer;
import org.lwjgl.input.Keyboard;

/**
 * The pre-1.9 structure block's screen.
 *
 * <p>The same authoring surface the 1.10+ block has, on this line's widgets: name, offset, size,
 * mode, ignore entities, show bounding box, Save, Load. In single-player both worlds live in this
 * JVM, so the screen edits the integrated server's tile entity directly — no packet is needed and
 * the buttons act on the world that owns the file.
 */
public class GuiLegacyStructure extends GuiScreen {

  private static final int BUTTON_MODE = 0;
  private static final int BUTTON_IGNORE = 1;
  private static final int BUTTON_BOX = 2;
  private static final int BUTTON_SAVE = 3;
  private static final int BUTTON_LOAD = 4;
  private static final int BUTTON_DONE = 5;

  private final BlockPos pos;

  private GuiTextField name;
  private GuiTextField offsetX;
  private GuiTextField offsetY;
  private GuiTextField offsetZ;
  private GuiTextField sizeX;
  private GuiTextField sizeY;
  private GuiTextField sizeZ;

  public GuiLegacyStructure(BlockPos pos) {
    this.pos = pos;
  }

  @Override
  public void initGui() {
    buttonList.clear();
    TileEntityLegacyStructure tile = tile();
    int left = width / 2 - 150;
    int top = height / 2 - 80;

    name = field(0, left + 70, top, 220);
    offsetX = field(1, left + 70, top + 26, 50);
    offsetY = field(2, left + 130, top + 26, 50);
    offsetZ = field(3, left + 190, top + 26, 50);
    sizeX = field(4, left + 70, top + 52, 50);
    sizeY = field(5, left + 130, top + 52, 50);
    sizeZ = field(6, left + 190, top + 52, 50);

    if (tile != null) {
      name.setText(tile.name());
      offsetX.setText(Integer.toString(tile.offsetX()));
      offsetY.setText(Integer.toString(tile.offsetY()));
      offsetZ.setText(Integer.toString(tile.offsetZ()));
      sizeX.setText(Integer.toString(tile.sizeX()));
      sizeY.setText(Integer.toString(tile.sizeY()));
      sizeZ.setText(Integer.toString(tile.sizeZ()));
    } else {
      name.setText("minecheck:structure");
      offsetX.setText("0");
      offsetY.setText("0");
      offsetZ.setText("0");
      sizeX.setText("1");
      sizeY.setText("1");
      sizeZ.setText("1");
    }

    buttonList.add(new GuiButton(BUTTON_MODE, left, top + 84, 90, 20, modeLabel(tile)));
    buttonList.add(new GuiButton(BUTTON_IGNORE, left + 100, top + 84, 100, 20, ignoreLabel(tile)));
    buttonList.add(new GuiButton(BUTTON_BOX, left + 210, top + 84, 90, 20, boxLabel(tile)));
    buttonList.add(new GuiButton(BUTTON_SAVE, left, top + 112, 90, 20, "Save"));
    buttonList.add(new GuiButton(BUTTON_LOAD, left + 100, top + 112, 90, 20, "Load"));
    buttonList.add(new GuiButton(BUTTON_DONE, left + 210, top + 112, 90, 20, "Done"));
  }

  private GuiTextField field(int id, int x, int y, int width) {
    GuiTextField field = new GuiTextField(id, fontRendererObj, x, y, width, 18);
    field.setMaxStringLength(128);
    return field;
  }

  private static String modeLabel(TileEntityLegacyStructure tile) {
    return "Mode: " + (tile == null ? TileEntityLegacyStructure.MODE_SAVE : tile.mode());
  }

  private static String ignoreLabel(TileEntityLegacyStructure tile) {
    return "Ignore entities: " + (tile != null && tile.ignoreEntities() ? "on" : "off");
  }

  private static String boxLabel(TileEntityLegacyStructure tile) {
    return "Bounding box: " + (tile != null && tile.showBoundingBox() ? "on" : "off");
  }

  @Override
  protected void actionPerformed(GuiButton button) throws IOException {
    if (!button.enabled) {
      return;
    }
    if (button.id == BUTTON_DONE) {
      mc.displayGuiScreen(null);
      return;
    }
    if (button.id == BUTTON_MODE) {
      TileEntityLegacyStructure tile = tile();
      String next =
          tile == null || !TileEntityLegacyStructure.MODE_SAVE.equals(tile.mode())
              ? TileEntityLegacyStructure.MODE_SAVE
              : TileEntityLegacyStructure.MODE_LOAD;
      if (tile != null) {
        tile.setMode(next);
      }
      button.displayString = "Mode: " + next;
      return;
    }
    if (button.id == BUTTON_IGNORE) {
      TileEntityLegacyStructure tile = tile();
      if (tile != null) {
        tile.setIgnoreEntities(!tile.ignoreEntities());
        button.displayString = ignoreLabel(tile);
      }
      return;
    }
    if (button.id == BUTTON_BOX) {
      TileEntityLegacyStructure tile = tile();
      if (tile != null) {
        tile.setShowBoundingBox(!tile.showBoundingBox());
        button.displayString = boxLabel(tile);
      }
      return;
    }
    if (button.id == BUTTON_SAVE || button.id == BUTTON_LOAD) {
      if (!apply()) {
        return;
      }
      TileEntityLegacyStructure tile = tile();
      boolean ok = tile != null && (button.id == BUTTON_SAVE ? tile.save() : tile.load());
      button.displayString = ok ? (button.id == BUTTON_SAVE ? "Saved" : "Loaded") : "Failed";
    }
  }

  /** Copies the fields onto the integrated server's tile entity. */
  private boolean apply() {
    TileEntityLegacyStructure tile = tile();
    if (tile == null) {
      return false;
    }
    tile.setName(name.getText());
    tile.setOffset(
        integer(offsetX, 0), integer(offsetY, 0), integer(offsetZ, 0));
    tile.setSize(integer(sizeX, 1), integer(sizeY, 1), integer(sizeZ, 1));
    return true;
  }

  private static int integer(GuiTextField field, int fallback) {
    try {
      return Integer.parseInt(field.getText().trim());
    } catch (RuntimeException e) {
      return fallback;
    }
  }

  /** The server-side block at this screen's position, or null when it is not loaded. */
  private TileEntityLegacyStructure tile() {
    Minecraft client = Minecraft.getMinecraft();
    IntegratedServer server = client.getIntegratedServer();
    if (server == null || client.theWorld == null) {
      return null;
    }
    WorldServer world = server.worldServerForDimension(client.theWorld.provider.getDimensionId());
    return world == null ? null : MinecheckStructureCompat.at(world, pos);
  }

  @Override
  public void updateScreen() {
    super.updateScreen();
    name.updateCursorCounter();
    offsetX.updateCursorCounter();
    offsetY.updateCursorCounter();
    offsetZ.updateCursorCounter();
    sizeX.updateCursorCounter();
    sizeY.updateCursorCounter();
    sizeZ.updateCursorCounter();
  }

  @Override
  protected void keyTyped(char typedChar, int keyCode) throws IOException {
    if (keyCode == Keyboard.KEY_RETURN) {
      apply();
      return;
    }
    if (name.textboxKeyTyped(typedChar, keyCode)
        || offsetX.textboxKeyTyped(typedChar, keyCode)
        || offsetY.textboxKeyTyped(typedChar, keyCode)
        || offsetZ.textboxKeyTyped(typedChar, keyCode)
        || sizeX.textboxKeyTyped(typedChar, keyCode)
        || sizeY.textboxKeyTyped(typedChar, keyCode)
        || sizeZ.textboxKeyTyped(typedChar, keyCode)) {
      return;
    }
    super.keyTyped(typedChar, keyCode);
  }

  @Override
  protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
    super.mouseClicked(mouseX, mouseY, mouseButton);
    name.mouseClicked(mouseX, mouseY, mouseButton);
    offsetX.mouseClicked(mouseX, mouseY, mouseButton);
    offsetY.mouseClicked(mouseX, mouseY, mouseButton);
    offsetZ.mouseClicked(mouseX, mouseY, mouseButton);
    sizeX.mouseClicked(mouseX, mouseY, mouseButton);
    sizeY.mouseClicked(mouseX, mouseY, mouseButton);
    sizeZ.mouseClicked(mouseX, mouseY, mouseButton);
  }

  @Override
  public void drawScreen(int mouseX, int mouseY, float partialTicks) {
    drawDefaultBackground();
    int left = width / 2 - 150;
    int top = height / 2 - 80;
    fontRendererObj.drawStringWithShadow("Structure Block", left, top - 18, 0xFFFFFF);
    fontRendererObj.drawString("Name", left, top + 5, 0xA0A0A0);
    fontRendererObj.drawString("Offset", left, top + 31, 0xA0A0A0);
    fontRendererObj.drawString("Size", left, top + 57, 0xA0A0A0);
    name.drawTextBox();
    offsetX.drawTextBox();
    offsetY.drawTextBox();
    offsetZ.drawTextBox();
    sizeX.drawTextBox();
    sizeY.drawTextBox();
    sizeZ.drawTextBox();
    super.drawScreen(mouseX, mouseY, partialTicks);
  }
}
