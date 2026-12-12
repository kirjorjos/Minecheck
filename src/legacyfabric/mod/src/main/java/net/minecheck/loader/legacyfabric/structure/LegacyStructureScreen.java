//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
package net.minecheck.loader.legacyfabric.structure;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;
//? if 1.4.7 {
import net.minecraft.client.Minecraft;
//?}
//? if 1.7.10 {
import net.minecraft.client.MinecraftClient;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
//?}
/** The 1.4.7 structure block's screen: name, offset, size, switches, Save and Load. */
//? if 1.4.7 {
public class LegacyStructureScreen extends Screen {

  private static final int BUTTON_MODE = 0;
  private static final int BUTTON_IGNORE = 1;
  private static final int BUTTON_BOX = 2;
  private static final int BUTTON_SAVE = 3;
  private static final int BUTTON_LOAD = 4;
  private static final int BUTTON_DONE = 5;

  private final int blockX;
  private final int blockY;
  private final int blockZ;

  private TextFieldWidget name;
  private TextFieldWidget offsetX;
  private TextFieldWidget offsetY;
  private TextFieldWidget offsetZ;
  private TextFieldWidget sizeX;
  private TextFieldWidget sizeY;
  private TextFieldWidget sizeZ;

  public LegacyStructureScreen(int x, int y, int z) {
    this.blockX = x;
    this.blockY = y;
    this.blockZ = z;
  }

  @Override
  public void init() {
    buttons.clear();
    int left = width / 2 - 150;
    int top = height / 2 - 80;

    name = field(left + 70, top, 220);
    offsetX = field(left + 70, top + 26, 50);
    offsetY = field(left + 130, top + 26, 50);
    offsetZ = field(left + 190, top + 26, 50);
    sizeX = field(left + 70, top + 52, 50);
    sizeY = field(left + 130, top + 52, 50);
    sizeZ = field(left + 190, top + 52, 50);

    LegacyStructureBlockEntity tile = tile();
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

    buttons.add(new ButtonWidget(BUTTON_MODE, left, top + 84, 90, 20, modeLabel(tile)));
    buttons.add(new ButtonWidget(BUTTON_IGNORE, left + 100, top + 84, 100, 20, ignoreLabel(tile)));
    buttons.add(new ButtonWidget(BUTTON_BOX, left + 210, top + 84, 90, 20, boxLabel(tile)));
    buttons.add(new ButtonWidget(BUTTON_SAVE, left, top + 112, 90, 20, "Save"));
    buttons.add(new ButtonWidget(BUTTON_LOAD, left + 100, top + 112, 90, 20, "Load"));
    buttons.add(new ButtonWidget(BUTTON_DONE, left + 210, top + 112, 90, 20, "Done"));
  }

  private TextFieldWidget field(int x, int y, int width) {
    TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, width, 18);
    field.setMaxLength(128);
    return field;
  }

  private static String modeLabel(LegacyStructureBlockEntity tile) {
    return "Mode: " + (tile == null ? LegacyStructureBlockEntity.MODE_SAVE : tile.mode());
  }

  private static String ignoreLabel(LegacyStructureBlockEntity tile) {
    return "Ignore entities: " + (tile != null && tile.ignoreEntities() ? "on" : "off");
  }

  private static String boxLabel(LegacyStructureBlockEntity tile) {
    return "Bounding box: " + (tile != null && tile.showBoundingBox() ? "on" : "off");
  }

  @Override
  protected void buttonClicked(ButtonWidget button) {
    if (!button.active) {
      return;
    }
    if (button.id == BUTTON_DONE) {
      mc.openScreen(null);
      return;
    }
    if (button.id == BUTTON_MODE) {
      LegacyStructureBlockEntity tile = tile();
      String next =
          tile == null || !LegacyStructureBlockEntity.MODE_SAVE.equals(tile.mode())
              ? LegacyStructureBlockEntity.MODE_SAVE
              : LegacyStructureBlockEntity.MODE_LOAD;
      if (tile != null) {
        tile.setMode(next);
      }
      button.message = "Mode: " + next;
      return;
    }
    if (button.id == BUTTON_IGNORE) {
      LegacyStructureBlockEntity tile = tile();
      if (tile != null) {
        tile.setIgnoreEntities(!tile.ignoreEntities());
        button.message = ignoreLabel(tile);
      }
      return;
    }
    if (button.id == BUTTON_BOX) {
      LegacyStructureBlockEntity tile = tile();
      if (tile != null) {
        tile.setShowBoundingBox(!tile.showBoundingBox());
        button.message = boxLabel(tile);
      }
      return;
    }
    if (button.id == BUTTON_SAVE || button.id == BUTTON_LOAD) {
      if (!apply()) {
        return;
      }
      LegacyStructureBlockEntity tile = tile();
      boolean ok = tile != null && (button.id == BUTTON_SAVE ? tile.save() : tile.load());
      button.message = ok ? (button.id == BUTTON_SAVE ? "Saved" : "Loaded") : "Failed";
    }
  }

  private boolean apply() {
    LegacyStructureBlockEntity tile = tile();
    if (tile == null) {
      return false;
    }
    tile.setName(name.getText());
    tile.setOffset(integer(offsetX, 0), integer(offsetY, 0), integer(offsetZ, 0));
    tile.setSize(integer(sizeX, 1), integer(sizeY, 1), integer(sizeZ, 1));
    return true;
  }

  private static int integer(TextFieldWidget field, int fallback) {
    try {
      return Integer.parseInt(field.getText().trim());
    } catch (RuntimeException e) {
      return fallback;
    }
  }

  private LegacyStructureBlockEntity tile() {
    Minecraft client = Minecraft.getMinecraft();
    IntegratedServer server = client.getServer();
    if (server == null || server.worlds.length == 0) {
      return null;
    }
    World world = server.worlds[0];
    return world == null ? null : MinecheckStructureCompat.at(world, blockX, blockY, blockZ);
  }

  @Override
  protected void keyPressed(char typedChar, int keyCode) {
    if (keyCode == Keyboard.KEY_RETURN) {
      apply();
      return;
    }
    if (name.keyPressed(typedChar, keyCode)
        || offsetX.keyPressed(typedChar, keyCode)
        || offsetY.keyPressed(typedChar, keyCode)
        || offsetZ.keyPressed(typedChar, keyCode)
        || sizeX.keyPressed(typedChar, keyCode)
        || sizeY.keyPressed(typedChar, keyCode)
        || sizeZ.keyPressed(typedChar, keyCode)) {
      return;
    }
    super.keyPressed(typedChar, keyCode);
  }

  @Override
  protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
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
  public void render(int mouseX, int mouseY, float delta) {
    renderBackground();
    int left = width / 2 - 150;
    int top = height / 2 - 80;
    textRenderer.draw("Structure Block", left, top - 18, 0xFFFFFF);
    textRenderer.draw("Name", left, top + 5, 0xA0A0A0);
    textRenderer.draw("Offset", left, top + 31, 0xA0A0A0);
    textRenderer.draw("Size", left, top + 57, 0xA0A0A0);
    name.render();
    offsetX.render();
    offsetY.render();
    offsetZ.render();
    sizeX.render();
    sizeY.render();
    sizeZ.render();
    super.render(mouseX, mouseY, delta);
  }
}
//?}
//? if 1.7.10 {
public class LegacyStructureScreen extends Screen {

  private static final int BUTTON_MODE = 0;
  private static final int BUTTON_IGNORE = 1;
  private static final int BUTTON_BOX = 2;
  private static final int BUTTON_SAVE = 3;
  private static final int BUTTON_LOAD = 4;
  private static final int BUTTON_DONE = 5;

  private final int blockX;
  private final int blockY;
  private final int blockZ;

  private TextFieldWidget name;
  private TextFieldWidget offsetX;
  private TextFieldWidget offsetY;
  private TextFieldWidget offsetZ;
  private TextFieldWidget sizeX;
  private TextFieldWidget sizeY;
  private TextFieldWidget sizeZ;

  public LegacyStructureScreen(int x, int y, int z) {
    this.blockX = x;
    this.blockY = y;
    this.blockZ = z;
  }

  @Override
  public void init() {
    super.init();
    buttons.clear();
    LegacyStructureBlockEntity tile = tile();
    int left = width / 2 - 150;
    int top = height / 2 - 80;

    name = field(left + 70, top, 220);
    offsetX = field(left + 70, top + 26, 50);
    offsetY = field(left + 130, top + 26, 50);
    offsetZ = field(left + 190, top + 26, 50);
    sizeX = field(left + 70, top + 52, 50);
    sizeY = field(left + 130, top + 52, 50);
    sizeZ = field(left + 190, top + 52, 50);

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

    buttons.add(new ButtonWidget(BUTTON_MODE, left, top + 84, 90, 20, modeLabel(tile)));
    buttons.add(new ButtonWidget(BUTTON_IGNORE, left + 100, top + 84, 100, 20, ignoreLabel(tile)));
    buttons.add(new ButtonWidget(BUTTON_BOX, left + 210, top + 84, 90, 20, boxLabel(tile)));
    buttons.add(new ButtonWidget(BUTTON_SAVE, left, top + 112, 90, 20, "Save"));
    buttons.add(new ButtonWidget(BUTTON_LOAD, left + 100, top + 112, 90, 20, "Load"));
    buttons.add(new ButtonWidget(BUTTON_DONE, left + 210, top + 112, 90, 20, "Done"));
  }

  private TextFieldWidget field(int x, int y, int width) {
    TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, width, 18);
    field.setMaxLength(128);
    return field;
  }

  private static String modeLabel(LegacyStructureBlockEntity tile) {
    return "Mode: " + (tile == null ? LegacyStructureBlockEntity.MODE_SAVE : tile.mode());
  }

  private static String ignoreLabel(LegacyStructureBlockEntity tile) {
    return "Ignore entities: " + (tile != null && tile.ignoreEntities() ? "on" : "off");
  }

  private static String boxLabel(LegacyStructureBlockEntity tile) {
    return "Bounding box: " + (tile != null && tile.showBoundingBox() ? "on" : "off");
  }

  @Override
  protected void buttonClicked(ButtonWidget button) {
    if (!button.active) {
      return;
    }
    if (button.id == BUTTON_DONE) {
      client.setScreen(null);
      return;
    }
    if (button.id == BUTTON_MODE) {
      LegacyStructureBlockEntity tile = tile();
      String next =
          tile == null || !LegacyStructureBlockEntity.MODE_SAVE.equals(tile.mode())
              ? LegacyStructureBlockEntity.MODE_SAVE
              : LegacyStructureBlockEntity.MODE_LOAD;
      if (tile != null) {
        tile.setMode(next);
      }
      button.message = "Mode: " + next;
      return;
    }
    if (button.id == BUTTON_IGNORE) {
      LegacyStructureBlockEntity tile = tile();
      if (tile != null) {
        tile.setIgnoreEntities(!tile.ignoreEntities());
        button.message = ignoreLabel(tile);
      }
      return;
    }
    if (button.id == BUTTON_BOX) {
      LegacyStructureBlockEntity tile = tile();
      if (tile != null) {
        tile.setShowBoundingBox(!tile.showBoundingBox());
        button.message = boxLabel(tile);
      }
      return;
    }
    if (button.id == BUTTON_SAVE || button.id == BUTTON_LOAD) {
      if (!apply()) {
        return;
      }
      LegacyStructureBlockEntity tile = tile();
      boolean ok = tile != null && (button.id == BUTTON_SAVE ? tile.save() : tile.load());
      button.message = ok ? (button.id == BUTTON_SAVE ? "Saved" : "Loaded") : "Failed";
    }
  }

  private boolean apply() {
    LegacyStructureBlockEntity tile = tile();
    if (tile == null) {
      return false;
    }
    tile.setName(name.getText());
    tile.setOffset(integer(offsetX, 0), integer(offsetY, 0), integer(offsetZ, 0));
    tile.setSize(integer(sizeX, 1), integer(sizeY, 1), integer(sizeZ, 1));
    return true;
  }

  private static int integer(TextFieldWidget field, int fallback) {
    try {
      return Integer.parseInt(field.getText().trim());
    } catch (RuntimeException e) {
      return fallback;
    }
  }

  private LegacyStructureBlockEntity tile() {
    IntegratedServer server = MinecraftClient.getInstance().getServer();
    if (server == null) {
      return null;
    }
    World world = server.getWorld(0);
    return world == null ? null : MinecheckStructureCompat.at(world, blockX, blockY, blockZ);
  }

  @Override
  protected void keyPressed(char typedChar, int keyCode) {
    if (keyCode == Keyboard.KEY_RETURN) {
      apply();
      return;
    }
    if (name.keyPressed(typedChar, keyCode)
        || offsetX.keyPressed(typedChar, keyCode)
        || offsetY.keyPressed(typedChar, keyCode)
        || offsetZ.keyPressed(typedChar, keyCode)
        || sizeX.keyPressed(typedChar, keyCode)
        || sizeY.keyPressed(typedChar, keyCode)
        || sizeZ.keyPressed(typedChar, keyCode)) {
      return;
    }
    super.keyPressed(typedChar, keyCode);
  }

  @Override
  protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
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
  public void render(int mouseX, int mouseY, float delta) {
    renderBackground();
    int left = width / 2 - 150;
    int top = height / 2 - 80;
    textRenderer.draw("Structure Block", left, top - 18, 0xFFFFFF);
    textRenderer.draw("Name", left, top + 5, 0xA0A0A0);
    textRenderer.draw("Offset", left, top + 31, 0xA0A0A0);
    textRenderer.draw("Size", left, top + 57, 0xA0A0A0);
    name.render();
    offsetX.render();
    offsetY.render();
    offsetZ.render();
    sizeX.render();
    sizeY.render();
    sizeZ.render();
    super.render(mouseX, mouseY, delta);
  }
}
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
public class LegacyStructureScreen extends Screen {

  private static final int BUTTON_MODE = 0;
  private static final int BUTTON_IGNORE = 1;
  private static final int BUTTON_BOX = 2;
  private static final int BUTTON_SAVE = 3;
  private static final int BUTTON_LOAD = 4;
  private static final int BUTTON_DONE = 5;

  private final BlockPos pos;

  private TextFieldWidget name;
  private TextFieldWidget offsetX;
  private TextFieldWidget offsetY;
  private TextFieldWidget offsetZ;
  private TextFieldWidget sizeX;
  private TextFieldWidget sizeY;
  private TextFieldWidget sizeZ;

  public LegacyStructureScreen(BlockPos pos) {
    this.pos = pos;
  }

  @Override
  public void init() {
    super.init();
    buttons.clear();
    LegacyStructureBlockEntity tile = tile();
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

    buttons.add(new ButtonWidget(BUTTON_MODE, left, top + 84, 90, 20, modeLabel(tile)));
    buttons.add(new ButtonWidget(BUTTON_IGNORE, left + 100, top + 84, 100, 20, ignoreLabel(tile)));
    buttons.add(new ButtonWidget(BUTTON_BOX, left + 210, top + 84, 90, 20, boxLabel(tile)));
    buttons.add(new ButtonWidget(BUTTON_SAVE, left, top + 112, 90, 20, "Save"));
    buttons.add(new ButtonWidget(BUTTON_LOAD, left + 100, top + 112, 90, 20, "Load"));
    buttons.add(new ButtonWidget(BUTTON_DONE, left + 210, top + 112, 90, 20, "Done"));
  }

  private TextFieldWidget field(int id, int x, int y, int width) {
    TextFieldWidget field = new TextFieldWidget(id, textRenderer, x, y, width, 18);
    field.setMaxLength(128);
    return field;
  }

  private static String modeLabel(LegacyStructureBlockEntity tile) {
    return "Mode: " + (tile == null ? LegacyStructureBlockEntity.MODE_SAVE : tile.mode());
  }

  private static String ignoreLabel(LegacyStructureBlockEntity tile) {
    return "Ignore entities: " + (tile != null && tile.ignoreEntities() ? "on" : "off");
  }

  private static String boxLabel(LegacyStructureBlockEntity tile) {
    return "Bounding box: " + (tile != null && tile.showBoundingBox() ? "on" : "off");
  }

  @Override
  protected void buttonClicked(ButtonWidget button) {
    if (!button.active) {
      return;
    }
    if (button.id == BUTTON_DONE) {
      client.setScreen(null);
      return;
    }
    if (button.id == BUTTON_MODE) {
      LegacyStructureBlockEntity tile = tile();
      String next =
          tile == null || !LegacyStructureBlockEntity.MODE_SAVE.equals(tile.mode())
              ? LegacyStructureBlockEntity.MODE_SAVE
              : LegacyStructureBlockEntity.MODE_LOAD;
      if (tile != null) {
        tile.setMode(next);
      }
      button.message = "Mode: " + next;
      return;
    }
    if (button.id == BUTTON_IGNORE) {
      LegacyStructureBlockEntity tile = tile();
      if (tile != null) {
        tile.setIgnoreEntities(!tile.ignoreEntities());
        button.message = ignoreLabel(tile);
      }
      return;
    }
    if (button.id == BUTTON_BOX) {
      LegacyStructureBlockEntity tile = tile();
      if (tile != null) {
        tile.setShowBoundingBox(!tile.showBoundingBox());
        button.message = boxLabel(tile);
      }
      return;
    }
    if (button.id == BUTTON_SAVE || button.id == BUTTON_LOAD) {
      if (!apply()) {
        return;
      }
      LegacyStructureBlockEntity tile = tile();
      boolean ok = tile != null && (button.id == BUTTON_SAVE ? tile.save() : tile.load());
      button.message = ok ? (button.id == BUTTON_SAVE ? "Saved" : "Loaded") : "Failed";
    }
  }

  private boolean apply() {
    LegacyStructureBlockEntity tile = tile();
    if (tile == null) {
      return false;
    }
    tile.setName(name.getText());
    tile.setOffset(integer(offsetX, 0), integer(offsetY, 0), integer(offsetZ, 0));
    tile.setSize(integer(sizeX, 1), integer(sizeY, 1), integer(sizeZ, 1));
    return true;
  }

  private static int integer(TextFieldWidget field, int fallback) {
    try {
      return Integer.parseInt(field.getText().trim());
    } catch (RuntimeException e) {
      return fallback;
    }
  }

  private LegacyStructureBlockEntity tile() {
    IntegratedServer server = MinecraftClient.getInstance().getServer();
    if (server == null) {
      return null;
    }
    World world = server.getWorld(0);
    return world == null ? null : MinecheckStructureCompat.at(world, pos);
  }

  @Override
  public void tick() {
    super.tick();
    name.tick();
    offsetX.tick();
    offsetY.tick();
    offsetZ.tick();
    sizeX.tick();
    sizeY.tick();
    sizeZ.tick();
  }

  @Override
  protected void keyPressed(char typedChar, int keyCode) {
    if (keyCode == Keyboard.KEY_RETURN) {
      apply();
      return;
    }
    if (name.keyPressed(typedChar, keyCode)
        || offsetX.keyPressed(typedChar, keyCode)
        || offsetY.keyPressed(typedChar, keyCode)
        || offsetZ.keyPressed(typedChar, keyCode)
        || sizeX.keyPressed(typedChar, keyCode)
        || sizeY.keyPressed(typedChar, keyCode)
        || sizeZ.keyPressed(typedChar, keyCode)) {
      return;
    }
    super.keyPressed(typedChar, keyCode);
  }

  @Override
  protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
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
  public void render(int mouseX, int mouseY, float delta) {
    renderBackground();
    int left = width / 2 - 150;
    int top = height / 2 - 80;
    textRenderer.draw("Structure Block", left, top - 18, 0xFFFFFF);
    textRenderer.draw("Name", left, top + 5, 0xA0A0A0);
    textRenderer.draw("Offset", left, top + 31, 0xA0A0A0);
    textRenderer.draw("Size", left, top + 57, 0xA0A0A0);
    name.render();
    offsetX.render();
    offsetY.render();
    offsetZ.render();
    sizeX.render();
    sizeY.render();
    sizeZ.render();
    super.render(mouseX, mouseY, delta);
  }
}
//?}
//?}
