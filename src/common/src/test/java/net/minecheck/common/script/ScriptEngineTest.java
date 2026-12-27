package net.minecheck.common.script;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import net.minecheck.common.config.ConfigData;
import net.minecheck.common.result.ExpectRecord;
import net.minecheck.common.result.RunResult;
import net.minecheck.common.tick.TickClock;
import net.minecheck.platform.api.ClientPlatform;
import net.minecheck.platform.api.ConfigDirProvider;
import net.minecheck.platform.api.CreateWorldOptions;
import net.minecheck.platform.api.GhostSlot;
import net.minecheck.platform.api.PlatformServices;
import net.minecheck.platform.api.RecipeViewer;
import net.minecheck.platform.api.RecipeViewers;
import net.minecheck.platform.api.ServerPlatform;
import net.minecheck.platform.api.plugin.MinecheckPlugin;
import net.minecheck.platform.api.plugin.MinecheckRegistry;
import net.minecheck.platform.api.plugin.PluginStep;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ScriptEngineTest {

  @TempDir Path tempDir;

  /** Fake client: a join completes after {@code joinTicks} isInWorld() calls. */
  static final class FakeClient implements ClientPlatform {
    boolean integratedServer;
    Integer groundY = 64;
    String groundArgs;

    Long worldTimeTicks = 6000L;
    String weatherState = "clear";

    /**
     * True when this client hosts the world; false models one playing on somebody else's server.
     */
    boolean ownsWorld = true;

    final java.util.List<String> weatherChanges = new java.util.ArrayList<>();

    @Override
    public Long worldTime() {
      return worldTimeTicks;
    }

    @Override
    public boolean setWorldTime(long ticks) {
      if (!ownsWorld) {
        return false;
      }
      worldTimeTicks = ticks;
      return true;
    }

    @Override
    public String weather() {
      return weatherState;
    }

    @Override
    public boolean setWeather(String weather) {
      if (!ownsWorld) {
        return false;
      }
      weatherChanges.add(weather);
      weatherState = weather;
      return true;
    }

    /** The saves this client can see; null models a platform with no saves directory. */
    FakeWorldStorage storage;

    @Override
    public net.minecheck.platform.api.WorldStorage worlds() {
      return storage;
    }

    @Override
    public Integer groundHeight(int x, int z) {
      groundArgs = x + "|" + z;
      return groundY;
    }

    boolean chunkLoaded;
    String chunkArgs;

    @Override
    public boolean isChunkLoaded(int chunkX, int chunkZ) {
      chunkArgs = chunkX + "|" + chunkZ;
      return chunkLoaded;
    }

    int joinTicks = 3;
    int ticks = 0;
    boolean joining;
    String joinedWorld;
    String joinedServer;
    boolean left;
    boolean quit;

    // In-memory frames: a 2x2 picture, and a written-frame record for saveScreenshot.
    static final int[] FRAME_PIXELS = {0x01020304, 0x05060708, 0x090A0B0C, 0x0D0E0F10};
    int frameCalls;
    int writeCalls;
    int writtenWidth;
    int writtenHeight;
    int[] writtenPixels;

    CreateWorldOptions createdWorld;

    @Override
    public void joinLocalWorld(String worldName) {
      joinedWorld = worldName;
      joining = true;
    }

    @Override
    public void createWorld(CreateWorldOptions options) {
      createdWorld = options;
      joining = true;
    }

    @Override
    public void joinServer(String address) {
      joinedServer = address;
      joining = true;
    }

    @Override
    public boolean canReachServer(String address) {
      return true; // the fake "server" is this client's own join simulation
    }

    @Override
    public void leaveWorld() {
      left = true;
      joining = false;
    }

    @Override
    public void quit() {
      quit = true;
    }

    @Override
    public void requestFrame(net.minecheck.platform.api.ScreenshotRequest request) {
      frameCalls++;
      request.succeedFrame(
          2, 2, FRAME_PIXELS, net.minecheck.common.screenshot.Digests.sha256(FRAME_PIXELS), 2);
    }

    @Override
    public void writeFrame(net.minecheck.platform.api.ScreenshotRequest request) {
      writeCalls++;
      writtenWidth = request.outWidth();
      writtenHeight = request.outHeight();
      writtenPixels = request.pixels();
      request.succeed(
          java.nio.file.Path.of("/run/screenshots/" + request.name() + ".png"),
          request.outWidth(),
          request.outHeight(),
          4321,
          "png-digest");
    }

    @Override
    public boolean isInWorld() {
      return joining && ++ticks > joinTicks;
    }

    boolean loadingScreen;

    @Override
    public boolean isWorldReady() {
      return isInWorld() && !loadingScreen;
    }

    @Override
    public boolean isOnTitleScreen() {
      return !joining;
    }

    /** When true, {@link #worldLoadProgress()} advances on every poll (a load that keeps going). */
    boolean movingLoad;

    int loadProgressValue;

    @Override
    public float worldLoadProgress() {
      return movingLoad ? loadProgressValue++ : -1f;
    }

    boolean worldGenSettled;

    @Override
    public boolean isWorldGenSettled() {
      return worldGenSettled;
    }

    // Input recording
    final java.util.List<String> keyDowns = new java.util.ArrayList<>();
    final java.util.List<String> keyUps = new java.util.ArrayList<>();
    final java.util.List<Integer> mouseDowns = new java.util.ArrayList<>();
    final java.util.List<Integer> mouseUps = new java.util.ArrayList<>();
    final java.util.List<double[]> scrolls = new java.util.ArrayList<>();
    boolean scrollSupported = true;
    final java.util.List<double[]> mouseMoves = new java.util.ArrayList<>();
    boolean moveMouseSupported = true;
    final java.util.Set<String> unresolvedKeys = new java.util.HashSet<>();

    @Override
    public boolean keyDown(String key) {
      if (unresolvedKeys.contains(key)) {
        return false;
      }
      keyDowns.add(key);
      if (key.equals("key.inventory")) {
        openRequested = true;
      }
      return true;
    }

    @Override
    public void keyUp(String key) {
      keyUps.add(key);
    }

    @Override
    public boolean mouseDown(int button) {
      mouseDowns.add(button);
      if (button == 1) {
        openRequested = true;
      }
      return true;
    }

    @Override
    public void mouseUp(int button) {
      mouseUps.add(button);
    }

    @Override
    public boolean scroll(double deltaY, double deltaX) {
      if (!scrollSupported) {
        return false;
      }
      scrolls.add(new double[] {deltaY, deltaX});
      return true;
    }

    @Override
    public boolean moveMouse(double x, double y) {
      if (!moveMouseSupported) {
        return false;
      }
      mouseMoves.add(new double[] {x, y});
      return true;
    }

    final java.util.List<String> clientCommands = new java.util.ArrayList<>();
    int useItemOnTargetCalls = 0;
    final java.util.List<double[]> guiClicks = new java.util.ArrayList<>();

    @Override
    public void runCommand(String command) {
      clientCommands.add(command);
    }

    net.minecheck.platform.api.CommandResult capturedCommandResult =
        new net.minecheck.platform.api.CommandResult(true, 0, null, java.util.List.of());
    final java.util.List<String> capturedClientCommands = new java.util.ArrayList<>();

    @Override
    public net.minecheck.platform.api.CommandResult runCommandCaptured(String command) {
      capturedClientCommands.add(command);
      return capturedCommandResult;
    }

    @Override
    public boolean isIntegratedServer() {
      return integratedServer;
    }

    @Override
    public void useItemOnTarget() {
      useItemOnTargetCalls++;
      // What the click raycasts at, recorded so a test can check the aim was there when it fired.
      clickedAt.add(getTargetBlock(playerInfo.name()));
      openRequested = true;
    }

    @Override
    public boolean clickGui(int button, double x, double y) {
      guiClicks.add(new double[] {x, y, button});
      return openScreenId != null;
    }

    final java.util.List<String> guiElementClicks = new java.util.ArrayList<>();

    /** Labels/ids the fake screen has, in element order (a label may appear several times). */
    final java.util.List<String> guiElements = new java.util.ArrayList<>();

    /** Models the real pick: match by id, then choose the 1-based {@code index} among matches. */
    @Override
    public boolean clickGuiElement(String elementId, int button, int index) {
      guiElementClicks.add(elementId + ":" + button + ":" + index);
      if (openScreenId == null) {
        return false;
      }
      int matches = 0;
      for (String id : guiElements) {
        if (id.equalsIgnoreCase(elementId)) {
          matches++;
        }
      }
      return (index <= 1 ? 0 : index - 1) < matches;
    }

    final java.util.List<String> slotClicks = new java.util.ArrayList<>();
    net.minecheck.platform.api.SlotInfo heldStack;

    static final net.minecheck.platform.api.SlotInfo EMPTY_SLOT =
        new net.minecheck.platform.api.SlotInfo(true, null, 0, null);
    static final int MAX_STACK = 64;

    /**
     * Models the vanilla PICKUP click on an empty-cursor-aware container: a left-click with an
     * empty cursor takes the whole stack, a right-click takes half; with a held stack a left-click
     * places as much as fits and a right-click places exactly one.
     */
    @Override
    public boolean clickSlot(int slot, int button, String actionType) {
      if (openScreenId == null) {
        return false;
      }
      slotClicks.add(slot + ":" + button + ":" + actionType);
      if (!actionType.equals("pickup")) {
        return true;
      }
      net.minecheck.platform.api.SlotInfo current = slots.getOrDefault(slot, EMPTY_SLOT);
      if (heldStack == null) {
        if (current.empty()) {
          return true;
        }
        int take = button == 0 ? current.count() : (current.count() + 1) / 2;
        heldStack =
            new net.minecheck.platform.api.SlotInfo(false, current.id(), take, current.nbt());
        int left = current.count() - take;
        slots.put(
            slot,
            left == 0
                ? EMPTY_SLOT
                : new net.minecheck.platform.api.SlotInfo(
                    false, current.id(), left, current.nbt()));
        return true;
      }
      boolean compatible = current.empty() || current.id().equals(heldStack.id());
      int room = compatible ? MAX_STACK - (current.empty() ? 0 : current.count()) : 0;
      int place = button == 0 ? Math.min(heldStack.count(), room) : Math.min(1, room);
      if (place > 0) {
        int existing = current.empty() ? 0 : current.count();
        slots.put(
            slot,
            new net.minecheck.platform.api.SlotInfo(
                false, heldStack.id(), existing + place, heldStack.nbt()));
        int left = heldStack.count() - place;
        heldStack =
            left == 0
                ? null
                : new net.minecheck.platform.api.SlotInfo(
                    false, heldStack.id(), left, heldStack.nbt());
      }
      return true;
    }

    final java.util.List<String> typed = new java.util.ArrayList<>();
    boolean typeTextResult = true;

    @Override
    public boolean typeText(String text, String target) {
      typed.add(text + "@" + (target == null ? "" : target));
      return typeTextResult;
    }

    /**
     * Client-thread hops. Real loaders run these inline when already on the client thread and queue
     * them for a later tick otherwise; set {@link #deferClientThread} to model the queued case and
     * drive {@link #runClientTasks()} from the test like a client tick would.
     */
    boolean deferClientThread;

    int runOnClientThreadCalls;
    final java.util.ArrayDeque<Runnable> clientTasks = new java.util.ArrayDeque<>();

    @Override
    public void runOnClientThread(Runnable action) {
      runOnClientThreadCalls++;
      if (deferClientThread) {
        clientTasks.add(action);
      } else {
        action.run();
      }
    }

    void runClientTasks() {
      while (!clientTasks.isEmpty()) {
        clientTasks.poll().run();
      }
    }

    int resourceReloads;
    int reloadPendingTicks;

    @Override
    public void reloadResources() {
      resourceReloads++;
      reloadPendingTicks = 2;
    }

    @Override
    public boolean isResourceReloadSettled() {
      if (reloadPendingTicks > 0) {
        reloadPendingTicks--;
        return false;
      }
      return true;
    }

    final java.util.List<String> openedChats = new java.util.ArrayList<>();

    /** The chat screen was asked for: like a real client it appears a few ticks later. */
    @Override
    public void openChat(String mode) {
      openedChats.add(mode);
      openScreenId = "chat";
      openRequested = true;
      openScreenTicks = 0;
    }

    String openScreenId; // currently open screen id (null = none)
    boolean openRequested;
    int openScreenDelay = 2;
    int openScreenTicks = 0;
    java.util.Map<Integer, net.minecheck.platform.api.SlotInfo> slots = new java.util.HashMap<>();

    void openNow(String id) {
      openScreenId = id;
      openRequested = true;
      openScreenTicks = openScreenDelay + 1;
    }

    private boolean screenOpen() {
      // Screen queries are the fake's tick: each one lets a pending aim get one tick closer.
      if (aimTicksLeft > 0) {
        aimTicksLeft--;
      }
      if (openScreenId == null || !openRequested) {
        return false;
      }
      return ++openScreenTicks > openScreenDelay;
    }

    @Override
    public boolean isScreenOpen(String screenId) {
      if (!screenOpen()) {
        return false;
      }
      return screenId == null || screenId.isEmpty() || screenId.equals(openScreenId);
    }

    @Override
    public int slotCount(String screenId) {
      if (!isScreenOpen(screenId)) {
        return 0;
      }
      // Model a real container: its size covers the highest recorded slot, and every index in
      // between reads as an empty slot (getSlot returns EMPTY for absent keys). A scan over
      // 0..slotCount-1 therefore sees the recorded slots, like it does on a real client.
      int highest = -1;
      for (int index : slots.keySet()) {
        highest = Math.max(highest, index);
      }
      return highest + 1;
    }

    @Override
    public net.minecheck.platform.api.SlotInfo getSlot(int index, String screenId) {
      if (!isScreenOpen(screenId)) {
        throw new IllegalStateException("no open screen matching '" + screenId + "'");
      }
      net.minecheck.platform.api.SlotInfo s = slots.get(index);
      return s == null ? new net.minecheck.platform.api.SlotInfo(true, null, 0, null) : s;
    }

    // Player / look recording
    final java.util.List<float[]> looks = new java.util.ArrayList<>();
    final java.util.List<double[]> lookAts = new java.util.ArrayList<>();
    net.minecheck.platform.api.PlayerInfo playerInfo =
        new net.minecheck.platform.api.PlayerInfo("Dev", 8.5, 65.0, 8.5, "minecraft:overworld");
    net.minecheck.platform.api.BlockPosition targetBlock =
        new net.minecheck.platform.api.BlockPosition(8, 64, 8);

    /**
     * Ticks the crosshair takes to follow a {@code lookAt}. A real client applies the rotation on
     * its own thread, so the crosshair keeps the previous block until the next frame; 0 models one
     * that is already there when the script looks again.
     */
    int aimLagTicks = 0;

    /**
     * The block the last {@code lookAt} aimed at, published once {@link #aimTicksLeft} runs out.
     */
    net.minecheck.platform.api.BlockPosition aimedBlock;

    int aimTicksLeft = 0;

    /** The block under the crosshair at each {@code useItemOnTarget}. */
    final java.util.List<net.minecheck.platform.api.BlockPosition> clickedAt =
        new java.util.ArrayList<>();

    boolean inWorld = true;

    @Override
    public net.minecheck.platform.api.PlayerInfo getPlayer() {
      return inWorld ? playerInfo : null;
    }

    @Override
    public void setLook(float pitch, float yaw) {
      looks.add(new float[] {pitch, yaw});
    }

    @Override
    public void lookAt(double x, double y, double z) {
      lookAts.add(new double[] {x, y, z});
      aimedBlock =
          new net.minecheck.platform.api.BlockPosition(
              (int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
      aimTicksLeft = aimLagTicks;
    }

    @Override
    public net.minecheck.platform.api.BlockPosition getTargetBlock(String entityName) {
      if (!entityName.equals(playerInfo.name())) {
        return null;
      }
      if (aimedBlock == null || aimTicksLeft > 0) {
        return targetBlock;
      }
      return aimedBlock;
    }

    @Override
    public net.minecheck.platform.api.BlockPosition getCrosshairBlock() {
      // The renderer's crosshair lags the same way a real one does: it holds the pre-look block
      // until a frame has been drawn after the rotation changed.
      if (aimedBlock == null || aimTicksLeft > 0) {
        return targetBlock;
      }
      return aimedBlock;
    }

    /** Entities the client currently knows about (what the server has synced to it). */
    java.util.List<net.minecheck.platform.api.EntityInfo> clientEntities =
        new java.util.ArrayList<>();

    net.minecheck.platform.api.BlockPosition signEditorPos;

    @Override
    public boolean openSignEditor(net.minecheck.platform.api.BlockPosition pos) {
      signEditorPos = pos;
      openNow("sign");
      return true;
    }

    @Override
    public java.util.List<net.minecheck.platform.api.EntityInfo> findNearbyEntities(String type) {
      java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
      for (net.minecheck.platform.api.EntityInfo e : clientEntities) {
        if (type != null && !e.type().equals(type)) {
          continue;
        }
        out.add(e);
      }
      return out;
    }

    final java.util.List<String> blockReads = new java.util.ArrayList<>();
    net.minecheck.platform.api.BlockInfo blockInfo;

    @Override
    public net.minecheck.platform.api.BlockInfo getBlock(
        net.minecheck.platform.api.BlockPosition pos) {
      blockReads.add(pos.x() + "," + pos.y() + "," + pos.z());
      return blockInfo;
    }

    final java.util.List<String> serverBlockReads = new java.util.ArrayList<>();
    net.minecheck.platform.api.BlockInfo serverBlockInfo;

    @Override
    public net.minecheck.platform.api.BlockInfo getServerBlock(
        net.minecheck.platform.api.BlockPosition pos) {
      serverBlockReads.add(pos.x() + "," + pos.y() + "," + pos.z());
      return serverBlockInfo;
    }
  }

  /** Fake saves directory: a set of world names, and the deletes it was asked for. */
  static final class FakeWorldStorage implements net.minecheck.platform.api.WorldStorage {
    final java.util.Set<String> names = new java.util.HashSet<>();
    final java.util.List<String> deleted = new java.util.ArrayList<>();

    FakeWorldStorage(String... worlds) {
      names.addAll(java.util.List.of(worlds));
    }

    @Override
    public java.util.List<String> worlds() {
      return java.util.List.copyOf(names);
    }

    @Override
    public boolean exists(String name) {
      return names.contains(name);
    }

    @Override
    public boolean copy(String from, String to) {
      if (!names.contains(from)) {
        return false;
      }
      names.add(to);
      return true;
    }

    @Override
    public boolean delete(String name) {
      deleted.add(name);
      return names.remove(name);
    }

    @Override
    public java.nio.file.Path directory(String name) {
      return java.nio.file.Path.of("/saves", name);
    }
  }

  /** Fake recipe viewer: returns canned slots and records fill requests. */
  static final class FakeRecipeViewer implements RecipeViewer {
    String id = "fake";
    boolean available = true;
    final java.util.Map<String, java.util.List<GhostSlot>> slots = new java.util.HashMap<>();
    final java.util.List<String> fills = new java.util.ArrayList<>();
    boolean fillResult = true;

    @Override
    public String id() {
      return id;
    }

    @Override
    public boolean isAvailable() {
      return available;
    }

    @Override
    public java.util.List<GhostSlot> recipeSlots(String recipeId) {
      return slots.getOrDefault(recipeId, java.util.List.of());
    }

    @Override
    public boolean fillFromRecipe(String recipeId, int maxItems) {
      fills.add(recipeId + ":" + maxItems);
      return fillResult;
    }
  }

  /** Fake server: an online player can be added/removed by the test. */
  static final class FakeServer implements ServerPlatform {
    Integer groundY = 64;
    String groundArgs;

    Long worldTimeTicks = 6000L;
    String weatherState = "clear";

    @Override
    public Long worldTime() {
      return worldTimeTicks;
    }

    @Override
    public boolean setWorldTime(long ticks) {
      worldTimeTicks = ticks;
      return true;
    }

    @Override
    public String weather() {
      return weatherState;
    }

    @Override
    public boolean setWeather(String weather) {
      weatherState = weather;
      return true;
    }

    @Override
    public Integer groundHeight(int x, int z) {
      groundArgs = x + "|" + z;
      return groundY;
    }

    boolean chunkLoaded;
    java.util.List<String> loadedChunks = new java.util.ArrayList<>();

    @Override
    public boolean isChunkLoaded(int chunkX, int chunkZ) {
      return chunkLoaded;
    }

    @Override
    public boolean loadChunk(int chunkX, int chunkZ) {
      loadedChunks.add(chunkX + "|" + chunkZ);
      chunkLoaded = true;
      return true;
    }

    java.util.Set<String> online = new java.util.HashSet<>();
    java.util.List<String> commands = new java.util.ArrayList<>();

    // Spawn recording: raw args as passed by the Lua layer.
    java.util.List<String> spawnedEntities = new java.util.ArrayList<>();
    java.util.List<String> spawnedBlocks = new java.util.ArrayList<>();
    java.util.List<String> spawnedItemDrops = new java.util.ArrayList<>();
    java.util.List<String> spawnedStructures = new java.util.ArrayList<>();
    boolean refuseReplace;

    java.util.List<net.minecheck.platform.api.EntityInfo> entities = new java.util.ArrayList<>();

    final java.util.List<String> blockReads = new java.util.ArrayList<>();
    net.minecheck.platform.api.BlockInfo blockInfo;

    @Override
    public net.minecheck.platform.api.BlockInfo getBlock(
        net.minecheck.platform.api.BlockPosition pos) {
      blockReads.add(pos.x() + "," + pos.y() + "," + pos.z());
      return blockInfo;
    }

    boolean rulesApplied;

    @Override
    public void applyDeterministicRules() {
      rulesApplied = true;
    }

    @Override
    public java.util.List<net.minecheck.platform.api.EntityInfo> findEntities(
        String type, String tag) {
      java.util.List<net.minecheck.platform.api.EntityInfo> out = new java.util.ArrayList<>();
      for (net.minecheck.platform.api.EntityInfo e : entities) {
        if (type != null && !e.type().equals(type)) {
          continue;
        }
        if (tag != null && !e.tags().contains(tag)) {
          continue;
        }
        out.add(e);
      }
      return out;
    }

    @Override
    public int runCommand(String command) {
      commands.add(command);
      return 1;
    }

    @Override
    public boolean isPlayerOnline(String name) {
      return online.contains(name);
    }

    boolean worldGenSettled;

    @Override
    public boolean isWorldGenSettled() {
      return worldGenSettled;
    }

    @Override
    public int spawnEntity(String id, double x, double y, double z, String nbt) {
      spawnedEntities.add(id + "|" + x + "|" + y + "|" + z + "|" + nbt);
      if (id.contains("not_a_mob")) {
        throw new IllegalArgumentException("unknown entity type: " + id);
      }
      return 42;
    }

    @Override
    public boolean spawnBlock(String id, int x, int y, int z, String nbt, boolean replace) {
      spawnedBlocks.add(id + "|" + x + "|" + y + "|" + z + "|" + nbt + "|" + replace);
      return !refuseReplace;
    }

    @Override
    public int spawnItemDrop(String id, int count, double x, double y, double z, String nbt) {
      spawnedItemDrops.add(id + "|" + count + "|" + x + "|" + y + "|" + z + "|" + nbt);
      return 7;
    }

    @Override
    public boolean spawnStructure(String id, int x, int y, int z) {
      spawnedStructures.add(id + "|" + x + "|" + y + "|" + z);
      return true;
    }
  }

  private ScriptEngine serverEngine(
      FakeServer server, ConfigData config, String script, AtomicLong clock) throws Exception {
    Path scriptFile = tempDir.resolve("server-script.lua");
    Files.writeString(scriptFile, script);
    PlatformServices services = serverServices(server);
    return new ScriptEngine(services, config, scriptFile, clock::get);
  }

  /** Services with a real (dedicated) server and no client. */
  private PlatformServices serverServices(FakeServer server) {
    return new PlatformServices() {
      @Override
      public String minecraftVersion() {
        return "1.19.2";
      }

      @Override
      public ConfigDirProvider configDir() {
        return () -> tempDir;
      }

      @Override
      public ClientPlatform client() {
        return null;
      }

      @Override
      public net.minecheck.platform.api.ServerPlatform server() {
        return server;
      }

      @Override
      public boolean dedicatedServer() {
        return true;
      }
    };
  }

  /** Like {@link #serverEngine(FakeServer, ConfigData, String, AtomicLong)} but with plugins. */
  private ScriptEngine serverEngine(
      FakeServer server, ConfigData config, String script, PluginRegistry plugins)
      throws Exception {
    Path scriptFile = tempDir.resolve("server-script.lua");
    Files.writeString(scriptFile, script);
    return new ScriptEngine(
        serverServices(server), config, scriptFile, null, System::currentTimeMillis, plugins);
  }

  /** Services with a mock client and no server. */
  private PlatformServices clientServices(FakeClient client) {
    return new PlatformServices() {
      @Override
      public String minecraftVersion() {
        return "1.19.2";
      }

      @Override
      public ConfigDirProvider configDir() {
        return () -> tempDir;
      }

      @Override
      public ClientPlatform client() {
        return client;
      }

      @Override
      public net.minecheck.platform.api.ServerPlatform server() {
        return null;
      }

      @Override
      public boolean dedicatedServer() {
        return false;
      }
    };
  }

  private ScriptEngine engine(FakeClient client, ConfigData config, String script)
      throws Exception {
    return engine(client, config, script, "1.21.1");
  }

  private ScriptEngine engine(
      FakeClient client, ConfigData config, String script, String minecraftVersion)
      throws Exception {
    Path scriptFile = tempDir.resolve("script.lua");
    Files.writeString(scriptFile, script);
    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return minecraftVersion;
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> tempDir;
          }

          @Override
          public ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return null;
          }

          @Override
          public boolean dedicatedServer() {
            return false;
          }
        };
    return new ScriptEngine(services, config, scriptFile);
  }

  private ScriptEngine engine(FakeClient client, ConfigData config, String script, AtomicLong clock)
      throws Exception {
    Path scriptFile = tempDir.resolve("script.lua");
    Files.writeString(scriptFile, script);
    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return "1.21.1";
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> tempDir;
          }

          @Override
          public ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return null;
          }

          @Override
          public boolean dedicatedServer() {
            return false;
          }
        };
    return new ScriptEngine(services, config, scriptFile, clock::get);
  }

  /** Like {@link #engine(FakeClient, ConfigData, String)} but with a recipe viewer installed. */
  private ScriptEngine engineWithViewer(FakeClient client, RecipeViewer viewer, String script)
      throws Exception {
    return engineWithViewers(client, java.util.List.of(viewer), script);
  }

  /** Like {@link #engineWithViewer} but with every listed viewer installed. */
  private ScriptEngine engineWithViewers(
      FakeClient client, java.util.List<RecipeViewer> viewers, String script) throws Exception {
    Path scriptFile = tempDir.resolve("script.lua");
    Files.writeString(scriptFile, script);
    PlatformServices services =
        new PlatformServices() {
          @Override
          public String minecraftVersion() {
            return "1.19.2";
          }

          @Override
          public ConfigDirProvider configDir() {
            return () -> tempDir;
          }

          @Override
          public ClientPlatform client() {
            return client;
          }

          @Override
          public net.minecheck.platform.api.ServerPlatform server() {
            return null;
          }

          @Override
          public boolean dedicatedServer() {
            return false;
          }

          @Override
          public RecipeViewer recipeViewer() {
            return RecipeViewers.active(viewers);
          }

          @Override
          public RecipeViewer recipeViewer(String id) {
            return RecipeViewers.byId(viewers, id);
          }

          @Override
          public boolean isModLoaded(String modId) {
            return viewers.stream().anyMatch(v -> v.id().equals(modId));
          }
        };
    return new ScriptEngine(services, ConfigData.defaults(), scriptFile);
  }

  /**
   * Like {@link #engine(FakeClient, ConfigData, String, AtomicLong)} but with plugins registered.
   */
  private ScriptEngine engine(
      FakeClient client, ConfigData config, String script, PluginRegistry plugins, AtomicLong clock)
      throws Exception {
    Path scriptFile = tempDir.resolve("script.lua");
    Files.writeString(scriptFile, script);
    return new ScriptEngine(clientServices(client), config, scriptFile, null, clock::get, plugins);
  }

  private void runUntilFinished(ScriptEngine engine, int maxTicks) {
    for (int i = 0; i < maxTicks && !engine.isFinished(); i++) {
      engine.tick();
    }
  }

  @Test
  void readmeMinimalExampleRunsWithThePrefixedClientApi() throws Exception {
    Path dir = Path.of("").toAbsolutePath();
    while (dir != null && !Files.isRegularFile(dir.resolve("README.md"))) {
      dir = dir.getParent();
    }
    assertNotNull(dir, "README.md should be above the test working directory");
    String readme = Files.readString(dir.resolve("README.md"));
    int start = readme.indexOf("```lua");
    int end = readme.indexOf("```", start + 6);
    assertTrue(start >= 0 && end > start, "README should carry a Lua example");
    String snippet = readme.substring(start + 6, end);

    FakeClient client = new FakeClient();
    ScriptEngine engine = engine(client, ConfigData.defaults(), snippet);
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished(), "the README example should finish");
    assertFalse(engine.isFailed(), engine.failureMessage());
    assertNotNull(client.createdWorld, "the example creates a world");
    assertEquals("minecheck_world", client.createdWorld.name());
    assertTrue(client.left, "the example leaves the world");
    assertTrue(client.quit, "the example quits");
  }

  @Test
  void playerNameReadsTheNameTheBuildPinned() throws Exception {
    System.setProperty("minecheck.playerName", "Suite");
    try {
      ScriptEngine named =
          engine(
              new FakeClient(),
              ConfigData.defaults(),
              "assert(minecheck.playerName() == 'Suite', 'the pinned name')\n");
      runUntilFinished(named, 5);
      assertFalse(named.isFailed(), named.failureMessage());

      System.clearProperty("minecheck.playerName");
      ScriptEngine unpinned =
          engine(
              new FakeClient(),
              ConfigData.defaults(),
              "assert(minecheck.playerName() == nil, 'nothing pinned, so the script falls back')\n");
      runUntilFinished(unpinned, 5);
      assertFalse(unpinned.isFailed(), unpinned.failureMessage());
    } finally {
      System.clearProperty("minecheck.playerName");
    }
  }

  @Test
  void createWorldWithReuseJoinsAWorldThatIsAlreadyOnDisk() throws Exception {
    FakeClient client = new FakeClient();
    client.storage = new FakeWorldStorage("suite");
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.createWorld({ name = 'suite', reuse = true })\n"
                + "assert(ok, 'the existing world was joined')\n");

    runUntilFinished(engine, 20);

    assertFalse(engine.isFailed(), engine.failureMessage());
    assertEquals("suite", client.joinedWorld, "joined, not created over");
    assertEquals(null, client.createdWorld);
  }

  @Test
  void createWorldWithReuseCreatesTheWorldWhenThereIsNone() throws Exception {
    FakeClient client = new FakeClient();
    client.storage = new FakeWorldStorage();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.createWorld({ name = 'fresh', reuse = true })\n"
                + "assert(ok)\n");

    runUntilFinished(engine, 20);

    assertFalse(engine.isFailed(), engine.failureMessage());
    assertEquals("fresh", client.createdWorld.name());
    assertEquals(null, client.joinedWorld);
  }

  @Test
  void worldExistsAndDeleteWorldGoThroughTheSavesDirectory() throws Exception {
    FakeClient client = new FakeClient();
    client.storage = new FakeWorldStorage("suite");
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.worldExists('suite'), 'the world is there')\n"
                + "assert(minecheck.client.deleteWorld('suite'), 'deleted')\n"
                + "assert(not minecheck.client.worldExists('suite'), 'and gone')\n"
                + "assert(not minecheck.client.deleteWorld('suite'), 'deleting a missing world is false')\n");

    runUntilFinished(engine, 10);

    assertFalse(engine.isFailed(), engine.failureMessage());
    assertEquals(java.util.List.of("suite", "suite"), client.storage.deleted);
  }

  @Test
  void deleteWorldRefusesWhileAWorldIsOpen() throws Exception {
    FakeClient client = new FakeClient();
    client.storage = new FakeWorldStorage("suite");
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.joinLocalWorld('suite'))\n"
                + "local ok, err = pcall(function() minecheck.client.deleteWorld('suite') end)\n"
                + "assert(not ok, 'a world with its server open must not be deleted')\n"
                + "assert(string.find(err, 'leave the world first', 1, true), err)\n");

    runUntilFinished(engine, 20);

    assertFalse(engine.isFailed(), engine.failureMessage());
    assertTrue(client.storage.deleted.isEmpty(), "nothing was deleted");
  }

  @Test
  void runScriptRunsAStagedScriptAsAPhaseInTheCallersGlobals() throws Exception {
    Files.writeString(
        tempDir.resolve("phase.lua"),
        "_G.phaseSaw = MINECHECK_PHASE\n"
            + "minecheck.expect(MINECHECK_PHASE == 'phase.lua', 'a phase knows its own name')\n");
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "minecheck.runScript('phase.lua')\n"
                + "minecheck.expect(MINECHECK_PHASE == nil, 'the flag is cleared afterwards')\n"
                + "minecheck.expect(phaseSaw == 'phase.lua', 'the phase ran in the caller globals')\n");

    runUntilFinished(engine, 20);

    assertFalse(engine.isFailed(), engine.failureMessage());
  }

  @Test
  void runScriptRaisesOnAMissingScript() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(client, ConfigData.defaults(), "minecheck.runScript('not-there.lua')\n");

    runUntilFinished(engine, 20);

    assertTrue(engine.isFailed());
    assertTrue(engine.failureMessage().contains("no script named"), engine.failureMessage());
  }

  @Test
  void runScriptRefusesANameThatClimbsOutOfTheScriptsDirectory() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(client, ConfigData.defaults(), "minecheck.runScript('../outside.lua')\n");

    runUntilFinished(engine, 20);

    assertTrue(engine.isFailed());
    assertTrue(engine.failureMessage().contains("outside"), engine.failureMessage());
  }

  @Test
  void joinLocalWorldBlocksUntilInWorld() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.joinLocalWorld('test')\n"
                + "assert(ok, 'join failed')\n"
                + "minecheck.log('joined')\n");
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished(), "script should finish");
    assertFalse(engine.isFailed());
    assertEquals("test", client.joinedWorld);
  }

  @Test
  void createWorldBlocksUntilInWorld() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.createWorld({ name = 'test', seed = 42, structures = false })\n"
                + "assert(ok, 'create failed')\n");
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished(), "script should finish");
    assertFalse(engine.isFailed());
    assertEquals("test", client.createdWorld.name());
    assertEquals(42L, client.createdWorld.seed());
    assertFalse(client.createdWorld.mobSpawning(), "deterministic default: no mob spawning");
    assertFalse(client.createdWorld.structures(), "deterministic default: no structures");
  }

  @Test
  void sha256IsComputedByTheJvm() throws Exception {
    ScriptEngine engine =
        engine(
            new FakeClient(),
            ConfigData.defaults(),
            "local digest = minecheck.sha256('abc')\n"
                + "assert(digest == "
                + "'ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad', digest)\n");
    runUntilFinished(engine, 5);
    assertTrue(engine.isFinished(), "script should finish");
    assertFalse(engine.isFailed());
  }

  @Test
  void captureFrameReadsTheFrameWithoutWritingIt() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local frame = minecheck.client.captureFrame()\n"
                + "assert(frame.width == 2 and frame.height == 2, 'frame size')\n"
                + "assert(frame.path == nil, 'captureFrame must not write a file')\n"
                + "assert(frame.pixels == nil, 'pixels are opt-in')\n"
                + "assert(#frame.sha256 == 64, 'the digest is a sha256')\n");
    runUntilFinished(engine, 5);
    assertTrue(engine.isFinished(), "script should finish");
    assertFalse(engine.isFailed());
    assertEquals(1, client.frameCalls);
  }

  @Test
  void saveScreenshotWritesAFrameTheScriptCaptured() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local frame = minecheck.client.captureFrame({ pixels = true })\n"
                + "assert(frame.pixels ~= nil, 'the pixels were asked for')\n"
                + "local shot = minecheck.client.saveScreenshot('from-frame', frame)\n"
                + "assert(shot.path ~= nil, 'saveScreenshot returns the path')\n"
                + "assert(shot.sha256 == 'png-digest', shot.sha256)\n"
                + "assert(shot.bytes == 4321, shot.bytes)\n");
    runUntilFinished(engine, 5);
    assertTrue(engine.isFinished(), "script should finish");
    assertFalse(engine.isFailed(), engine.failureMessage());
    assertEquals(1, client.frameCalls, "the frame came from captureFrame");
    assertEquals(1, client.writeCalls, "the write went through writeFrame");
    assertEquals(2, client.writtenWidth);
    assertEquals(2, client.writtenHeight);
    assertTrue(java.util.Arrays.equals(FakeClient.FRAME_PIXELS, client.writtenPixels));
  }

  @Test
  void saveScreenshotRefusesAFrameWithoutPixels() throws Exception {
    ScriptEngine engine =
        engine(
            new FakeClient(),
            ConfigData.defaults(),
            "local frame = minecheck.client.captureFrame()\n"
                + "local ok, err = pcall(function() minecheck.client.saveScreenshot('no-pixels', frame) end)\n"
                + "assert(not ok, 'a frame without pixels must not be written')\n"
                + "assert(string.find(err, 'captureFrame', 1, true), err)\n");
    runUntilFinished(engine, 5);
    assertTrue(engine.isFinished(), "script should finish");
    assertFalse(engine.isFailed(), engine.failureMessage());
  }

  @Test
  void createWorldWaitsForLoadingScreenToClear() throws Exception {
    FakeClient client = new FakeClient();
    client.loadingScreen = true; // in world, but the "downloading terrain" screen is still up
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            new ConfigData("", null, "exit", 30),
            "local ok = minecheck.client.createWorld({ name = 'test' }, 2)\n"
                + "assert(ok, 'create should not return until ready')\n",
            clock);

    engine.tick(); // script starts, createWorld initiated, yields
    assertFalse(engine.isFinished());

    // Let the join simulation complete: the player exists, but behind the loading screen.
    for (int i = 0; i < 5; i++) {
      engine.tick();
    }
    assertTrue(client.isInWorld(), "player exists behind the loading screen");
    assertFalse(client.isWorldReady(), "but not ready to interact");

    clock.addAndGet(5000); // way past the 2s timeout
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertTrue(engine.isFailed(), "assert(ok) should fail: the world never became ready");
  }

  @Test
  void createWorldLetsASlowLoadRunWhileItIsStillAdvancing() throws Exception {
    FakeClient client = new FakeClient();
    client.joinTicks = Integer.MAX_VALUE; // never becomes ready during the test
    client.movingLoad = true;
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            new ConfigData("", null, "exit", 300),
            "local ok = minecheck.client.createWorld({ name = 'test' }, 300)\n"
                + "assert(ok, 'the load was still moving')\n",
            clock);

    // Two minutes of loading: past any budget sized for the usual machine, and the very window
    // that used to be reported as "createWorld failed" on a loaded CI runner.
    for (int i = 0; i < 120; i++) {
      clock.addAndGet(1000);
      engine.tick();
    }
    assertFalse(engine.isFinished(), "a load that keeps advancing is not failed");
  }

  @Test
  void createWorldGivesUpOnceAMovingLoadStopsMoving() throws Exception {
    FakeClient client = new FakeClient();
    client.joinTicks = Integer.MAX_VALUE;
    client.movingLoad = true;
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            new ConfigData("", null, "exit", 300),
            "local ok = minecheck.client.createWorld({ name = 'test' }, 300)\n"
                + "assert(ok, 'the load stopped moving')\n",
            clock);
    for (int i = 0; i < 5; i++) {
      clock.addAndGet(1000);
      engine.tick();
    }
    assertFalse(engine.isFinished());

    client.movingLoad = false; // the server has gone quiet
    clock.addAndGet(61_000);
    engine.tick();
    assertTrue(engine.isFinished(), "a stalled load is reported without waiting out the ceiling");
    assertTrue(engine.isFailed());
    assertTrue(clock.get() < 300_000L, "the stall, not the ceiling, ended the wait");
  }

  @Test
  void createWorldFallsBackToItsCeilingWithoutAProgressSignal() throws Exception {
    FakeClient client = new FakeClient();
    client.joinTicks = Integer.MAX_VALUE; // and no progress signal: movingLoad stays false
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            new ConfigData("", null, "exit", 300),
            "local ok = minecheck.client.createWorld({ name = 'test' }, 300)\n"
                + "assert(ok, 'no signal, so the ceiling decides')\n",
            clock);
    for (int i = 0; i < 3; i++) {
      clock.addAndGet(1000);
      engine.tick();
    }
    assertFalse(engine.isFinished(), "the load is still inside its ceiling");

    clock.addAndGet(120_000);
    engine.tick();
    assertFalse(engine.isFinished(), "with no signal there is nothing to call stalled");

    clock.addAndGet(181_000);
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished());
    assertTrue(engine.isFailed());
  }

  @Test
  void createWorldAppliesDefaults() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.createWorld({})\n" + "assert(ok)\n");
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals("minecheck_world", client.createdWorld.name());
    assertEquals("creative", client.createdWorld.gamemode());
    assertTrue(client.createdWorld.allowCheats(), "dev helper default: cheats on");
    assertTrue(client.createdWorld.datapacks().isEmpty(), "no datapacks selected by default");
    assertTrue(client.createdWorld.disabledDatapacks().isEmpty());
    assertTrue(client.createdWorld.features().isEmpty());
  }

  @Test
  void createWorldParsesDatapackOptions() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.createWorld({ name = 'packed', datapacks = {"
                + " 'examplemod:data/examplemod/datapacks/templates' },"
                + " disabledDatapacks = { 'minecraft:unused' },"
                + " features = { 'minecraft:trade_rebalance' } })\n"
                + "assert(ok)\n");
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed(), engine.failureMessage());
    assertEquals(
        List.of("examplemod:data/examplemod/datapacks/templates"), client.createdWorld.datapacks());
    assertEquals(List.of("minecraft:unused"), client.createdWorld.disabledDatapacks());
    assertEquals(List.of("minecraft:trade_rebalance"), client.createdWorld.features());
  }

  @Test
  void createWorldRejectsFeaturesBefore1193() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok, err = pcall(function() minecheck.client.createWorld({ features = {"
                + " 'minecraft:trade_rebalance' } }) end)\n"
                + "assert(not ok)\n"
                + "assert(string.find(err, 'features require Minecraft 1.19.3', 1, true), err)\n",
            "1.19.2");
    runUntilFinished(engine, 20);
    assertFalse(engine.isFailed(), engine.failureMessage());
  }

  @Test
  void joinServerBlocksUntilConnected() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.joinServer('localhost:25565')\n"
                + "assert(ok, 'join failed')\n");
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals("localhost:25565", client.joinedServer);
  }

  @Test
  void joinTimesOutWhenWorldNeverLoads() throws Exception {
    FakeClient client = new FakeClient();
    client.joinTicks = Integer.MAX_VALUE; // never joins
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            new ConfigData("", null, "exit", 30),
            "local ok = minecheck.client.joinLocalWorld('test', 1)\n"
                + "assert(ok, 'expected join failure')\n",
            clock);

    engine.tick(); // first tick: script starts, join initiated, yields
    assertFalse(engine.isFinished());
    assertFalse(client.isInWorld());
    clock.addAndGet(5000); // way past the 1s timeout
    runUntilFinished(engine, 10);

    assertTrue(engine.isFinished());
    assertTrue(engine.isFailed(), "assert(ok) should fail the run after timeout");
  }

  @Test
  void leaveWorldWaitsUntilLeft() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.joinLocalWorld('test')\n"
                + "assert(ok)\n"
                + "local left = minecheck.client.leaveWorld()\n"
                + "assert(left, 'leave failed')\n");
    runUntilFinished(engine, 50);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertTrue(client.left);
  }

  @Test
  void quitActionQuitsClient() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine = engine(client, ConfigData.defaults(), "minecheck.client.quit()\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertTrue(client.quit);
  }

  @Test
  void scriptErrorWithContinueModeDoesNotQuit() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(client, new ConfigData("", null, "continue", 30), "error('boom')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertTrue(engine.isFailed());
    assertFalse(client.quit, "failMode=continue should not quit the client");
  }

  @Test
  void scriptErrorWithExitModeQuitsClient() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(), // failMode=exit
            "error('boom')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertTrue(engine.isFailed());
    assertTrue(client.quit, "failMode=exit should quit the client");
  }

  @Test
  void waitForYieldsUntilCondition() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.waitFor(function() return minecheck.side() == 'client' end, 5)\n"
                + "assert(ok, 'waitFor failed')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void waitWithNoDurationYieldsExactlyOneTick() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "minecheck.wait()\n" + "assert(minecheck.side() == 'client', 'script resumed')\n");

    engine.tick(); // starts the script, which waits
    assertFalse(engine.isFinished(), "one tick waits, it does not resume inline");
    engine.tick();
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void waitWithDurationSleepsUntilItElapses() throws Exception {
    FakeClient client = new FakeClient();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(client, ConfigData.defaults(), "minecheck.wait(5)\n" + "assert(true)\n", clock);

    engine.tick();
    clock.addAndGet(4000); // still inside the 5s window
    engine.tick();
    assertFalse(engine.isFinished());
    clock.addAndGet(2000);
    engine.tick();
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void sleepUntilAliasesWaitFor() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.sleepUntil(function() return minecheck.side() == 'client' end, 5)\n"
                + "assert(ok, 'sleepUntil failed')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void waitForWorldGenSettledYieldsUntilClientSettled() throws Exception {
    FakeClient client = new FakeClient();
    client.worldGenSettled = false;
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.waitFor(minecheck.client.worldGenSettled, 30)\n"
                + "assert(ok, 'worldgen never settled')\n",
            clock);
    engine.tick(); // script starts, waitFor polls worldGenSettled (false) and yields
    assertFalse(engine.isFinished());
    client.worldGenSettled = true;
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void waitForWorldGenSettledTimesOutOnClient() throws Exception {
    FakeClient client = new FakeClient();
    client.worldGenSettled = false;
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            new ConfigData("", null, "exit", 30),
            "local ok = minecheck.waitFor(minecheck.client.worldGenSettled, 1)\n"
                + "assert(ok, 'should have timed out')\n",
            clock);
    engine.tick();
    assertFalse(engine.isFinished());
    clock.addAndGet(5000); // past the 1s timeout
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertTrue(engine.isFailed());
  }

  @Test
  void waitForWorldGenSettledReflectsServerGeneration() throws Exception {
    FakeServer server = new FakeServer();
    server.worldGenSettled = false;
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local ok = minecheck.waitFor(minecheck.client.worldGenSettled, 30)\n"
                + "assert(ok, 'server worldgen never settled')\n",
            clock);
    engine.tick(); // server not settled yet -> yields
    assertFalse(engine.isFinished());
    server.worldGenSettled = true;
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void runCommandExecutesConsoleCommand() throws Exception {
    FakeServer server = new FakeServer();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local r = minecheck.client.runCommand('stop')\n"
                + "assert(r.success, 'runCommand failed')\n"
                + "assert(r.result == 1)\n",
            clock);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("stop"), server.commands);
  }

  @Test
  void groundHeightReadsTheClientHeightmap() throws Exception {
    FakeClient client = new FakeClient();
    client.groundY = -60;
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.groundHeight(0, 0) == -60, 'expected the client heightmap')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals("0|0", client.groundArgs);
  }

  @Test
  void groundHeightAnswersNilForAnUnloadedColumnAndFloorsItsArguments() throws Exception {
    FakeClient client = new FakeClient();
    client.groundY = null;
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.groundHeight(4.9, -7.2) == nil, 'an unloaded column has no height')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals("4|-8", client.groundArgs);
  }

  @Test
  void groundHeightReadsTheServerHeightmapOnADedicatedServer() throws Exception {
    FakeServer server = new FakeServer();
    server.groundY = 4;
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "assert(minecheck.client.groundHeight(0, 0) == 4, 'expected the server heightmap')\n",
            clock);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals("0|0", server.groundArgs);
  }

  @Test
  void isChunkLoadedReadsTheClientChunkManager() throws Exception {
    FakeClient client = new FakeClient();
    client.chunkLoaded = true;
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.isChunkLoaded(2, -3), 'expected a loaded chunk')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals("2|-3", client.chunkArgs);
  }

  @Test
  void isChunkLoadedIsFalseForAChunkTheClientLacks() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(not minecheck.client.isChunkLoaded(0, 0), 'an unsent chunk is not loaded')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void loadChunkForceLoadsOnTheServer() throws Exception {
    FakeServer server = new FakeServer();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "assert(minecheck.server.loadChunk(0, 0), 'loadChunk failed')\n"
                + "assert(minecheck.client.isChunkLoaded(0, 0), 'the chunk is loaded afterwards')\n",
            clock);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("0|0"), server.loadedChunks);
  }

  @Test
  void loadChunkRaisesOnAClientBecauseItCannotRequestChunks() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(client, ConfigData.defaults(), "minecheck.server.loadChunk(0, 0)\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertTrue(engine.isFailed());
  }

  @Test
  void waitForChunkYieldsUntilTheClientHasTheChunk() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.server.waitForChunk(0, 0, 5), 'chunk never arrived')\n");
    engine.tick(); // polls once, not there yet -> yields
    assertFalse(engine.isFinished(), "a missing chunk waits, it does not answer inline");
    client.chunkLoaded = true;
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals("0|0", client.chunkArgs);
  }

  @Test
  void waitForChunkReturnsFalseOnTimeout() throws Exception {
    FakeClient client = new FakeClient();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(not minecheck.server.waitForChunk(0, 0, 1), 'a chunk that never arrives is no timeout')\n",
            clock);
    engine.tick();
    clock.addAndGet(2000); // past the 1s budget
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void waitForPlayerBlocksUntilJoin() throws Exception {
    FakeServer server = new FakeServer();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local ok = minecheck.server.waitForPlayer('Dev', 10)\n"
                + "assert(ok, 'waitForPlayer failed')\n",
            clock);
    engine.tick(); // script starts, waitForPlayer yields (Dev offline)
    assertFalse(engine.isFinished());
    server.online.add("Dev");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void waitForPlayerLeaveReturnsTrueImmediatelyWhenNotOnline() throws Exception {
    FakeServer server = new FakeServer();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local ok = minecheck.server.waitForPlayerLeave('Dev', 10)\n"
                + "assert(ok, 'should return true immediately when not online')\n",
            clock);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void waitForPlayerLeaveBlocksUntilLeave() throws Exception {
    FakeServer server = new FakeServer();
    server.online.add("Dev");
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local ok = minecheck.server.waitForPlayerLeave('Dev', 10)\n"
                + "assert(ok, 'waitForPlayerLeave failed')\n",
            clock);
    engine.tick(); // script starts, waitForPlayerLeave yields (Dev still online)
    assertFalse(engine.isFinished());
    server.online.remove("Dev");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void spawnEntityReturnsNetworkIdAndPassesSnbt() throws Exception {
    FakeServer server = new FakeServer();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local r = minecheck.server.spawnEntity('minecraft:cow', { x = 1.5, y = 64, z = -2 }, { NoAI = true, CustomName = '\"Boss\"' })\n"
                + "assert(r.success, 'spawnEntity failed: ' .. tostring(r.error))\n"
                + "assert(r.id == 42, 'expected fake entity id')\n",
            clock);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(1, server.spawnedEntities.size());
    String rec = server.spawnedEntities.get(0);
    assertTrue(rec.startsWith("minecraft:cow|1.5|64.0|-2.0|"), rec);
    // NBT keys go out bare: 1.11 keeps the tags a script passes only without the quotes.
    assertTrue(rec.contains("NoAI:true") && !rec.contains("\"NoAI\":"), rec);
    assertTrue(rec.contains("CustomName:\"\\\"Boss\\\"\""), rec);
  }

  @Test
  void spawnEntitySerializesAnInt64AsAnExactLongTag() throws Exception {
    FakeServer server = new FakeServer();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            // A plain literal here would have rounded before reaching the SNBT writer, which is why
            // the value has to be built with minecheck.int64.
            "local r = minecheck.server.spawnEntity('minecraft:cow', { x = 0, y = 64, z = 0 }, { Seed = minecheck.int64('72623859790382856'), NoAI = true })\n"
                + "assert(r.success, 'spawnEntity failed: ' .. tostring(r.error))\n",
            clock);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    String rec = server.spawnedEntities.get(0);
    assertTrue(rec.contains("Seed:72623859790382856L") && !rec.contains("\"Seed\":"), rec);
    assertTrue(rec.contains("NoAI:true") && !rec.contains("\"NoAI\":"), rec);
  }

  @Test
  void spawnEntityFailureReturnsErrorTable() throws Exception {
    FakeServer server = new FakeServer();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local r = minecheck.server.spawnEntity('minecraft:not_a_mob', { x = 0, y = 64, z = 0 })\n"
                + "assert(not r.success, 'should fail')\n"
                + "assert(r.error ~= nil, 'error should be set')\n",
            clock);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(1, server.spawnedEntities.size());
  }

  @Test
  void spawnBlockSetsBlockWithReplaceFlag() throws Exception {
    FakeServer server = new FakeServer();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local r = minecheck.server.spawnBlock('minecraft:stone', { x = 3, y = 64, z = 4 }, { }, true)\n"
                + "assert(r.success, 'spawnBlock failed: ' .. tostring(r.error))\n"
                + "assert(r.error == nil)\n",
            clock);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(1, server.spawnedBlocks.size());
    assertEquals("minecraft:stone|3|64|4|{}|true", server.spawnedBlocks.get(0));
  }

  @Test
  void spawnBlockWithoutReplaceReportsOccupied() throws Exception {
    FakeServer server = new FakeServer();
    server.refuseReplace = true;
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local r = minecheck.server.spawnBlock('minecraft:stone', { x = 3, y = 64, z = 4 })\n"
                + "assert(not r.success, 'occupied position should not be replaced')\n"
                + "assert(r.error ~= nil)\n",
            clock);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals("minecraft:stone|3|64|4||false", server.spawnedBlocks.get(0));
  }

  @Test
  void spawnItemDropPassesCountAndNbt() throws Exception {
    FakeServer server = new FakeServer();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local r = minecheck.server.spawnItemDrop('minecraft:diamond', { x = 0, y = 65, z = 0 }, 3, { Count = 3 })\n"
                + "assert(r.success, 'spawnItemDrop failed: ' .. tostring(r.error))\n"
                + "assert(r.id == 7)\n",
            clock);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(1, server.spawnedItemDrops.size());
    String rec = server.spawnedItemDrops.get(0);
    assertTrue(rec.startsWith("minecraft:diamond|3|0.0|65.0|0.0|"), rec);
    assertTrue(rec.contains("Count:3") && !rec.contains("\"Count\":"), rec);
  }

  @Test
  void spawnStructurePlacesTemplate() throws Exception {
    FakeServer server = new FakeServer();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local r = minecheck.server.spawnStructure('minecraft:igloo/top', { x = 10, y = 70, z = 10 })\n"
                + "assert(r.success, 'spawnStructure failed: ' .. tostring(r.error))\n"
                + "assert(r.error == nil)\n",
            clock);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("minecraft:igloo/top|10|70|10"), server.spawnedStructures);
  }

  @Test
  void findEntitiesListsMatchingEntities() throws Exception {
    FakeServer server = new FakeServer();
    server.entities =
        java.util.List.of(
            new net.minecheck.platform.api.EntityInfo(
                42, "minecraft:cow", 1.5, 64.0, -2.0, java.util.Set.of("herd")),
            new net.minecheck.platform.api.EntityInfo(
                7, "minecraft:zombie", 3.0, 64.0, 4.0, java.util.Set.of()),
            new net.minecheck.platform.api.EntityInfo(
                9, "minecraft:cow", 5.0, 64.0, 6.0, java.util.Set.of("herd", "target")));
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local function hasTag(e, tag)\n"
                + "  for _, t in pairs(e.tags) do\n"
                + "    if t == tag then return true end\n"
                + "  end\n"
                + "  return false\n"
                + "end\n"
                + "local all = minecheck.server.findEntities()\n"
                + "assert(#all == 3, 'expected 3 entities, got ' .. #all)\n"
                + "local cows = minecheck.server.findEntities('minecraft:cow')\n"
                + "assert(#cows == 2, 'expected 2 cows, got ' .. #cows)\n"
                + "assert(cows[1].id == 42 and cows[1].type == 'minecraft:cow')\n"
                + "assert(cows[1].pos.x == 1.5 and cows[1].pos.y == 64 and cows[1].pos.z == -2)\n"
                + "local herd = minecheck.server.findEntities('minecraft:cow', 'herd')\n"
                + "assert(#herd == 2, 'expected 2 tagged cows, got ' .. #herd)\n"
                + "local tagged = minecheck.server.findEntities(nil, 'target')\n"
                + "assert(#tagged == 1 and tagged[1].id == 9, 'expected the tagged cow')\n"
                + "assert(hasTag(tagged[1], 'herd') and hasTag(tagged[1], 'target'), 'tagged entry reports both tags')\n"
                + "local none = minecheck.server.findEntities('minecraft:ender_dragon')\n"
                + "assert(#none == 0, 'no dragons should match')\n",
            clock);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void findNearbyEntitiesOnAClientReadsTheSyncedEntities() throws Exception {
    FakeClient client = new FakeClient();
    client.clientEntities =
        java.util.List.of(
            new net.minecheck.platform.api.EntityInfo(
                11, "minecraft:vex", 9.5, 65.0, 8.5, java.util.Set.of()),
            new net.minecheck.platform.api.EntityInfo(
                12, "minecraft:pig", 4.0, 65.0, 8.5, java.util.Set.of()));
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local vexes = minecheck.client.findNearbyEntities('minecraft:vex')\n"
                + "assert(#vexes == 1 and vexes[1].id == 11, 'the client sees the synced vex')\n"
                + "assert(vexes[1].pos.x == 9.5, 'entry reports the position the client knows')\n"
                + "assert(#minecheck.client.findNearbyEntities() == 2, 'no filter returns everything it knows')\n"
                + "-- the point of the client-side query: find it, then aim at it\n"
                + "minecheck.client.lookAt(vexes[1].pos.x, vexes[1].pos.y + 0.7, vexes[1].pos.z)\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(1, client.lookAts.size(), "the found entity was aimed at");
    assertEquals(9.5, client.lookAts.get(0)[0]);
    assertEquals(65.7, client.lookAts.get(0)[1]);
    assertEquals(8.5, client.lookAts.get(0)[2]);
  }

  @Test
  void findEntitiesRequiresServer() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok, err = pcall(function() minecheck.server.findEntities() end)\n"
                + "assert(not ok, 'findEntities on a client should fail')\n"
                + "assert(err:find('server%-only') ~= nil, 'error should mention server-only: ' .. tostring(err))\n"
                + "-- the client-side counterpart is the one that works here\n"
                + "assert(#minecheck.client.findNearbyEntities() == 0, 'findNearbyEntities works on a client')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void findNearbyEntitiesWithNothingSyncedIsEmpty() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(#minecheck.client.findNearbyEntities() == 0, 'nothing known: empty, not an error')\n"
                + "assert(#minecheck.client.findNearbyEntities('minecraft:vex') == 0, 'type filter too')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void findNearbyEntitiesRequiresAClient() throws Exception {
    FakeServer server = new FakeServer();
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local ok, err = pcall(function() minecheck.client.findNearbyEntities() end)\n"
                + "assert(not ok, 'findNearbyEntities on a server should fail')\n"
                + "assert(err:find('client%-only') ~= nil, 'error should mention client-only: ' .. tostring(err))\n",
            new AtomicLong(0));
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  /**
   * Runs the suite's own beacon payment check against a scripted client, so both outcomes vanilla
   * allows are exercised without a server and without waiting for the pickup delay.
   */
  private ScriptEngine runBeaconPaymentCheck(FakeClient client) throws Exception {
    Path script = Path.of(System.getProperty("minecheck.scriptsDir", ""), "beacon-payment.lua");
    assertTrue(Files.isRegularFile(script), "the guard must run the suite's own script: " + script);
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine = engine(client, ConfigData.defaults(), Files.readString(script), clock);
    // The script waits 10 s of game time for the pickup; a real clock never gets there inside a
    // test, so the ticks are driven by hand and the clock moves with them.
    for (int i = 0; i < 600 && !engine.isFinished(); i++) {
      engine.tick();
      clock.addAndGet(50);
    }
    assertTrue(engine.isFinished(), "the check script must run to the end");
    return engine;
  }

  private static net.minecheck.platform.api.SlotInfo emerald(int count) {
    return new net.minecheck.platform.api.SlotInfo(false, "minecraft:emerald", count, null);
  }

  private static net.minecheck.platform.api.EntityInfo droppedItem() {
    return new net.minecheck.platform.api.EntityInfo(
        7, "minecraft:item", 8.5, 65.0, 8.5, java.util.Set.of());
  }

  /**
   * The two ways vanilla can end the beacon payment: picked back up, or still lying at the player's
   * feet. A guard that only knew the pickup branch is what made the suite fail one run in four
   * (#129), so both are pinned here.
   */
  @Test
  void beaconPaymentCheckAcceptsAPickupAndADroppedStack() throws Exception {
    FakeClient pickedUp = new FakeClient();
    pickedUp.openNow("inventory");
    pickedUp.slots.put(36, emerald(1));
    ScriptEngine afterPickup = runBeaconPaymentCheck(pickedUp);
    assertFalse(
        afterPickup.isFailed(),
        "a payment picked back up must pass: " + afterPickup.failureMessage());

    FakeClient dropped = new FakeClient();
    dropped.openNow("inventory");
    dropped.slots.put(36, FakeClient.EMPTY_SLOT);
    dropped.clientEntities = java.util.List.of(droppedItem());
    ScriptEngine afterDrop = runBeaconPaymentCheck(dropped);
    assertFalse(
        afterDrop.isFailed(),
        "a payment still on the ground must pass: " + afterDrop.failureMessage());
  }

  @Test
  void beaconPaymentCheckRejectsADuplicatedOrLostEmerald() throws Exception {
    // Two stacks came back out of one emerald. The drop is there so the "came back" check passes
    // and the cap is the check that has to catch it.
    FakeClient duplicated = new FakeClient();
    duplicated.openNow("inventory");
    duplicated.slots.put(36, emerald(2));
    duplicated.clientEntities = java.util.List.of(droppedItem());
    ScriptEngine both = runBeaconPaymentCheck(duplicated);
    assertTrue(both.isFailed(), "two emeralds back from one is a duplication");
    assertTrue(both.failureMessage().contains("duplicate"), both.failureMessage());

    FakeClient lost = new FakeClient();
    lost.openNow("inventory");
    ScriptEngine gone = runBeaconPaymentCheck(lost);
    assertTrue(gone.isFailed(), "neither in the inventory nor on the ground: the emerald was lost");
    assertTrue(gone.failureMessage().contains("came back"), gone.failureMessage());
  }

  @Test
  void openScreenOpensBeaconAndReadsSlots() throws Exception {
    FakeClient client = new FakeClient();
    client.openScreenId = "beacon";
    client.slots.put(
        0,
        new net.minecheck.platform.api.SlotInfo(
            false,
            "minecraft:emerald",
            64,
            java.util.Map.of("display", java.util.Map.of("Name", "Test Gem"))));
    client.slots.put(1, new net.minecheck.platform.api.SlotInfo(true, null, 0, null));
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.openScreen('beacon', { x = 10, y = 65, z = 8 }, 10)\n"
                + "assert(ok, 'beacon screen should open')\n"
                + "assert(minecheck.client.isScreenOpen('beacon') == true)\n"
                + "assert(minecheck.client.isScreenOpen() == true, 'any-screen check should match')\n"
                + "assert(minecheck.client.slotCount('beacon') == 2, 'slot count should be 2')\n"
                + "local s = minecheck.client.getSlot(0, 'beacon')\n"
                + "assert(not s.empty and s.id == 'minecraft:emerald' and s.count == 64)\n"
                + "assert(s.nbt.display.Name == 'Test Gem', 'nested nbt read: ' .. tostring(s.nbt))\n"
                + "local e = minecheck.client.getSlot(1, 'beacon')\n"
                + "assert(e.empty == true, 'second slot should be empty')\n");
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(1, client.lookAts.size());
    assertEquals(10.0, client.lookAts.get(0)[0], 0.001);
    assertEquals(65.0, client.lookAts.get(0)[1], 0.001);
    assertEquals(8.0, client.lookAts.get(0)[2], 0.001);
    assertEquals(1, client.useItemOnTargetCalls, "block right-click should be dispatched");
  }

  @Test
  void openScreenWaitsForTheAimToLandBeforeClicking() throws Exception {
    FakeClient client = new FakeClient();
    client.openScreenId = "chest";
    // Three ticks for the crosshair to follow the rotation: the click raycasts at that moment, so
    // a click dispatched before the aim lands hits air and vanilla's use path drops it silently.
    client.aimLagTicks = 3;
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.openScreen('chest', { x = 2.5, y = -59.5, z = 0.5 }, 10)\n"
                + "assert(ok, 'the chest screen should open')\n");
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(1, client.useItemOnTargetCalls, "the chest is clicked once");
    assertEquals(1, client.clickedAt.size());
    assertEquals(
        new net.minecheck.platform.api.BlockPosition(2, -60, 0),
        client.clickedAt.get(0),
        "the click must wait until the crosshair holds the block the aim named");
  }

  @Test
  void openScreenInventoryPressesInventoryKey() throws Exception {
    FakeClient client = new FakeClient();
    client.openScreenId = "inventory";
    client.slots.put(
        36, new net.minecheck.platform.api.SlotInfo(false, "minecraft:emerald", 64, null));
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.openScreen('inventory', nil, 10)\n"
                + "assert(ok, 'inventory should open')\n"
                + "assert(minecheck.client.isScreenOpen('inventory') == true)\n"
                + "local s = minecheck.client.getSlot(36, 'inventory')\n"
                + "assert(not s.empty and s.id == 'minecraft:emerald' and s.count == 64)\n");
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertTrue(client.keyDowns.contains("key.inventory"), "inventory key should be pressed");
    assertTrue(client.keyUps.contains("key.inventory"));
  }

  @Test
  void slotReadsRequireMatchingOpenScreen() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "-- no screen open: slotCount is 0 and getSlot raises\n"
                + "assert(minecheck.client.slotCount('beacon') == 0, 'no screen -> 0 slots')\n"
                + "local ok, err = pcall(function() minecheck.client.getSlot(0, 'beacon') end)\n"
                + "assert(not ok, 'getSlot without a screen should fail')\n"
                + "assert(err:find('no open screen') ~= nil, 'unexpected error: ' .. tostring(err))\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void clickGuiDispatchesToOpenScreen() throws Exception {
    FakeClient client = new FakeClient();
    client.openNow("beacon");
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.clickGui(120, 80) == true, 'left click on open screen')\n"
                + "assert(minecheck.client.clickGui(120, 80, 1) == true, 'right click on open screen')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(2, client.guiClicks.size());
    assertEquals(120.0, client.guiClicks.get(0)[0], 0.001);
    assertEquals(80.0, client.guiClicks.get(0)[1], 0.001);
    assertEquals(0.0, client.guiClicks.get(0)[2], 0.001);
    assertEquals(1.0, client.guiClicks.get(1)[2], 0.001);
  }

  @Test
  void clickGuiByElementIdClicksThatElementNotAPoint() throws Exception {
    FakeClient client = new FakeClient();
    client.openNow("beacon");
    client.guiElements.addAll(java.util.List.of("Cancel", "Done", "Done"));
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.clickGui('Cancel') == true, 'element by label')\n"
                + "assert(minecheck.client.clickGui('done', 1) == true, 'label is case-insensitive, button passed through')\n"
                + "assert(minecheck.client.clickGui('Done', 0, 2) == true, 'index picks the second match')\n"
                + "assert(minecheck.client.clickGui('Done', 0, 3) == false, 'no third match')\n"
                + "assert(minecheck.client.clickGui('NoSuchButton') == false, 'unknown id -> false')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertTrue(client.guiClicks.isEmpty(), "the element form must not send screen coordinates");
    assertEquals(
        java.util.List.of("Cancel:0:1", "done:1:1", "Done:0:2", "Done:0:3", "NoSuchButton:0:1"),
        client.guiElementClicks);
  }

  @Test
  void clickGuiByElementIdWithoutScreenReturnsFalse() throws Exception {
    FakeClient client = new FakeClient();
    client.guiElements.add("Done");
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.clickGui('Done') == false, 'no screen -> false')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void moveItemMovesStackBetweenSlots() throws Exception {
    FakeClient client = new FakeClient();
    client.openNow("inventory");
    client.slots.put(
        36, new net.minecheck.platform.api.SlotInfo(false, "minecraft:emerald", 64, null));
    client.slots.put(0, new net.minecheck.platform.api.SlotInfo(true, null, 0, null));
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.moveItem(36, 0) == true, 'moveItem dispatched')\n"
                + "local s = minecheck.client.getSlot(0, 'inventory')\n"
                + "assert(not s.empty and s.id == 'minecraft:emerald' and s.count == 64, 'item landed in destination')\n"
                + "assert(minecheck.client.getSlot(36, 'inventory').empty, 'source slot emptied')\n");
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("36:0:pickup", "0:0:pickup"), client.slotClicks);
  }

  @Test
  void moveItemMovesExactlyCountItems() throws Exception {
    FakeClient client = new FakeClient();
    client.openNow("beacon");
    client.slots.put(
        28, new net.minecheck.platform.api.SlotInfo(false, "minecraft:emerald", 64, null));
    client.slots.put(1, FakeClient.EMPTY_SLOT);
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.moveItem(28, 1, 10, 'beacon') == true, 'exact count move')\n"
                + "local d = minecheck.client.getSlot(1, 'beacon')\n"
                + "assert(not d.empty and d.id == 'minecraft:emerald' and d.count == 10, 'destination holds 10: ' .. tostring(d.count))\n"
                + "local s = minecheck.client.getSlot(28, 'beacon')\n"
                + "assert(not s.empty and s.count == 54, 'source keeps the rest: ' .. tostring(s.count))\n");
    runUntilFinished(engine, 40);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(12, client.slotClicks.size());
    assertEquals("28:0:pickup", client.slotClicks.get(0));
    assertEquals("1:1:pickup", client.slotClicks.get(1));
    assertEquals("28:0:pickup", client.slotClicks.get(client.slotClicks.size() - 1));
    assertTrue(client.heldStack == null, "the cursor is left empty");
  }

  @Test
  void moveItemCountAboveStackSizeMovesWholeStack() throws Exception {
    FakeClient client = new FakeClient();
    client.openNow("beacon");
    client.slots.put(
        28, new net.minecheck.platform.api.SlotInfo(false, "minecraft:emerald", 8, null));
    client.slots.put(1, FakeClient.EMPTY_SLOT);
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.moveItem(28, 1, 999, 'beacon') == true, 'count above the stack size')\n"
                + "assert(minecheck.client.getSlot(1, 'beacon').count == 8, 'whole stack moved')\n"
                + "assert(minecheck.client.getSlot(28, 'beacon').empty, 'source emptied')\n");
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("28:0:pickup", "1:0:pickup"), client.slotClicks);
  }

  @Test
  void moveItemZeroCountIsANoOp() throws Exception {
    FakeClient client = new FakeClient();
    client.openNow("beacon");
    client.slots.put(
        28, new net.minecheck.platform.api.SlotInfo(false, "minecraft:emerald", 8, null));
    client.slots.put(1, FakeClient.EMPTY_SLOT);
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.moveItem(28, 1, 0, 'beacon') == false, 'count 0 moves nothing')\n"
                + "assert(minecheck.client.getSlot(28, 'beacon').count == 8, 'source untouched')\n");
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertTrue(client.slotClicks.isEmpty(), "no clicks for a zero-count move");
  }

  @Test
  void moveItemRestoresTheSourceWhenTheDestinationRefusesTheItems() throws Exception {
    FakeClient client = new FakeClient();
    client.openNow("beacon");
    client.slots.put(
        28, new net.minecheck.platform.api.SlotInfo(false, "minecraft:redstone", 8, null));
    client.slots.put(1, new net.minecheck.platform.api.SlotInfo(false, "minecraft:stone", 8, null));
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.moveItem(28, 1, 3, 'beacon') == false, 'incompatible destination -> false')\n"
                + "assert(minecheck.client.getSlot(28, 'beacon').count == 8, 'source restored')\n"
                + "assert(minecheck.client.getSlot(1, 'beacon').count == 8, 'destination untouched')\n",
            clock);
    for (int i = 0; i < 300 && !engine.isFinished(); i++) {
      engine.tick();
      clock.addAndGet(50); // model ~50ms per tick so click timeouts elapse
    }
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("28:0:pickup", "1:1:pickup", "28:0:pickup"), client.slotClicks);
    assertTrue(client.heldStack == null, "the cursor is left empty");
  }

  @Test
  void moveItemRequiresMatchingOpenScreen() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok, err = pcall(function() minecheck.client.moveItem(36, 0) end)\n"
                + "assert(not ok, 'moveItem without a screen should fail')\n"
                + "assert(err:find('no matching open screen') ~= nil, 'unexpected error: ' .. tostring(err))\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void getBlockReadsIdAndBlockEntityNbt() throws Exception {
    FakeClient client = new FakeClient();
    // Energy is a long tag: 72623859790382856 is not representable in a Lua number, so it must
    // arrive as an int64 rather than a rounded double.
    client.blockInfo =
        new net.minecheck.platform.api.BlockInfo(
            "minecraft:beacon",
            java.util.Map.of("Levels", 4.0, "Primary", 1.0, "Energy", 72623859790382856L));
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local b = minecheck.client.getBlock({ x = 8.5, y = 64, z = -4 })\n"
                + "assert(b ~= nil, 'block read')\n"
                + "assert(b.id == 'minecraft:beacon', 'block id: ' .. tostring(b.id))\n"
                + "assert(b.nbt ~= nil and b.nbt.Levels == 4, 'block entity nbt: ' .. tostring(b.nbt))\n"
                + "local energy = b.nbt.Energy\n"
                + "assert(tostring(energy) == '72623859790382856', 'long tag exact: ' .. tostring(energy))\n"
                + "assert(energy > 72623859790382848, 'and compared exactly, not as a rounded double')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("8,64,-4"), client.blockReads);
  }

  /**
   * The server's saved data, not the partial update tag the client was sent: a tank's contents only
   * exist on the server, so a capability suite has to read them there.
   */
  @Test
  void getBlockDataReadsTheHostedServersSavedData() throws Exception {
    FakeClient client = new FakeClient();
    client.blockInfo =
        new net.minecheck.platform.api.BlockInfo(
            "mekanism:basic_fluid_tank", java.util.Map.of("Empty", true));
    client.serverBlockInfo =
        new net.minecheck.platform.api.BlockInfo(
            "mekanism:basic_fluid_tank",
            java.util.Map.of("tanks", java.util.List.of(java.util.Map.of("stored", 4000.0))));
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local b = minecheck.client.getBlockData({ x = 8.5, y = 64, z = -4 })\n"
                + "assert(b ~= nil, 'server block read')\n"
                + "assert(b.id == 'mekanism:basic_fluid_tank', 'block id: ' .. tostring(b.id))\n"
                + "assert(b.nbt.tanks[1].stored == 4000, 'tank contents: ' .. tostring(b.nbt))\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("8,64,-4"), client.serverBlockReads);
    assertEquals(
        0, client.blockReads.size(), "the client's own partial copy is not what this reads");
  }

  /** A client on somebody else's server owns none of that server's data, so the read is nil. */
  @Test
  void getBlockDataIsNilWithoutAHostedWorld() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.getBlockData({ x = 0, y = 64, z = 0 }) == nil, 'no hosted world')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void getBlockDataReadsTheServersWorldFromAServerScript() throws Exception {
    FakeServer server = new FakeServer();
    server.blockInfo =
        new net.minecheck.platform.api.BlockInfo(
            "minecraft:chest", java.util.Map.of("Items", java.util.List.of()));
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local b = minecheck.client.getBlockData({ x = 1, y = 2, z = 3 })\n"
                + "assert(b ~= nil and b.id == 'minecraft:chest', 'server block id')\n"
                + "assert(b.nbt.Items ~= nil, 'server nbt')\n",
            new AtomicLong(0));
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("1,2,3"), server.blockReads);
  }

  @Test
  void getBlockReturnsNilWhenThePositionIsNotLoaded() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.getBlock({ x = 0, y = 0, z = 0 }) == nil, 'unloaded -> nil')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void moveItemTakesItsSourceFromAGhostSlotIngredient() throws Exception {
    FakeClient client = new FakeClient();
    client.openNow("inventory");
    // Planes in the hotbar, an empty destination, and one decoy stack that must not be picked.
    client.slots.put(
        36, new net.minecheck.platform.api.SlotInfo(false, "minecraft:oak_planks", 4, null));
    client.slots.put(
        37, new net.minecheck.platform.api.SlotInfo(false, "minecraft:birch_planks", 2, null));
    FakeRecipeViewer viewer = new FakeRecipeViewer();
    viewer.id = "emi";
    viewer.slots.put(
        "minecraft:stick",
        java.util.List.of(new GhostSlot(0, java.util.List.of("minecraft:oak_planks"))));
    ScriptEngine engine =
        engineWithViewer(
            client,
            viewer,
            "assert(minecheck.client.moveItem({ recipe = 'minecraft:stick', slot = 0 }, 10, 1, 'inventory') == true, 'ghost source resolved')\n"
                + "local s = minecheck.client.getSlot(10, 'inventory')\n"
                + "assert(not s.empty and s.id == 'minecraft:oak_planks' and s.count == 1, 'one oak plank moved')\n"
                + "assert(minecheck.client.getSlot(36, 'inventory').count == 3, 'the rest stayed in the source')\n"
                + "assert(minecheck.client.getSlot(37, 'inventory').count == 2, 'the decoy stack was untouched')\n");
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("36:0:pickup", "10:1:pickup", "36:0:pickup"), client.slotClicks);
  }

  @Test
  void moveItemWithAGhostSlotReferenceReportsUnresolvableCases() throws Exception {
    FakeClient client = new FakeClient();
    client.openNow("inventory");
    FakeRecipeViewer viewer = new FakeRecipeViewer();
    viewer.slots.put(
        "minecraft:stick",
        java.util.List.of(new GhostSlot(0, java.util.List.of("minecraft:oak_planks"))));
    ScriptEngine engine =
        engineWithViewer(
            client,
            viewer,
            // Unknown recipe, unknown slot, and an ingredient the container does not hold: all
            // false, no move.
            "assert(minecheck.client.moveItem({ recipe = 'minecheck:nope', slot = 0 }, 10, 1, 'inventory') == false, 'unknown recipe')\n"
                + "assert(minecheck.client.moveItem({ recipe = 'minecraft:stick', slot = 7 }, 10, 1, 'inventory') == false, 'unknown slot')\n"
                + "assert(minecheck.client.moveItem({ recipe = 'minecraft:stick', slot = 0 }, 10, 1, 'inventory') == false, 'ingredient not in the container')\n"
                // A malformed reference is a programming error, not a silent false.
                + "local ok = pcall(function() minecheck.client.moveItem({ slot = 0 }, 10, 1, 'inventory') end)\n"
                + "assert(ok == false, 'a reference without recipe raises')\n"
                // Viewer slots are display-only: naming one as the destination raises too.
                + "local ok2, err = pcall(function() minecheck.client.moveItem(10, { recipe = 'minecraft:stick', slot = 0 }) end)\n"
                + "assert(ok2 == false, 'a ghost destination raises')\n"
                + "assert(string.find(err, 'display%-only') ~= nil, 'the error explains why: ' .. tostring(err))\n");
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertTrue(
        client.slotClicks.isEmpty(), "nothing is clicked when the reference does not resolve");
  }

  @Test
  void recipeViewerReportsIdAndGhostSlots() throws Exception {
    FakeClient client = new FakeClient();
    FakeRecipeViewer viewer = new FakeRecipeViewer();
    viewer.id = "emi";
    viewer.slots.put(
        "minecraft:stick",
        java.util.List.of(
            new GhostSlot(0, java.util.List.of("minecraft:oak_planks")),
            new GhostSlot(
                1, java.util.List.of("minecraft:birch_planks", "minecraft:spruce_planks"))));
    ScriptEngine engine =
        engineWithViewer(
            client,
            viewer,
            "local v = minecheck.client.recipeViewer()\n"
                + "assert(v ~= nil, 'viewer available')\n"
                + "assert(v.id == 'emi', 'viewer id: ' .. tostring(v.id))\n"
                + "local slots = minecheck.client.getRecipeSlots('minecraft:stick')\n"
                + "assert(#slots == 2, 'two ghost slots: ' .. #slots)\n"
                + "assert(slots[1].index == 0 and slots[1].items[1] == 'minecraft:oak_planks')\n"
                + "assert(#slots[2].items == 2, 'tag-backed slot lists its members')\n"
                + "assert(#minecheck.client.getRecipeSlots('minecraft:unknown') == 0, 'unknown recipe -> empty')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void recipeViewerActionsAreInertWithoutAViewer() throws Exception {
    FakeClient client = new FakeClient();
    FakeRecipeViewer viewer = new FakeRecipeViewer();
    viewer.available = false; // installed but not ready -> treated as absent
    ScriptEngine engine =
        engineWithViewer(
            client,
            viewer,
            "assert(minecheck.client.recipeViewer() == nil, 'no viewer -> nil')\n"
                + "assert(#minecheck.client.getRecipeSlots('minecraft:stick') == 0, 'no viewer -> no slots')\n"
                + "assert(minecheck.client.fillFromRecipe('minecraft:stick') == false, 'no viewer -> false')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertTrue(viewer.fills.isEmpty(), "an unavailable viewer is never asked to fill");
  }

  @Test
  void fillFromRecipeForwardsTheMaxItemsCap() throws Exception {
    FakeClient client = new FakeClient();
    FakeRecipeViewer viewer = new FakeRecipeViewer();
    ScriptEngine engine =
        engineWithViewer(
            client,
            viewer,
            "assert(minecheck.client.fillFromRecipe('minecraft:stick') == true, 'default cap fills')\n"
                + "assert(minecheck.client.fillFromRecipe('minecraft:stick', 8) == true, 'capped fill')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("minecraft:stick:0", "minecraft:stick:8"), viewer.fills);
  }

  @Test
  void recipeViewersActiveSkipsUnavailableProvidersInOrder() {
    FakeRecipeViewer first = new FakeRecipeViewer();
    first.id = "jei";
    first.available = false;
    FakeRecipeViewer second = new FakeRecipeViewer();
    second.id = "emi";

    assertEquals("emi", RecipeViewers.active(java.util.List.of(first, second)).id());
    assertEquals(null, RecipeViewers.active(java.util.List.of()));
    assertEquals(null, RecipeViewers.active(null));
  }

  @Test
  void recipeViewersByIdPicksTheNamedAvailableProvider() {
    FakeRecipeViewer emi = new FakeRecipeViewer();
    emi.id = "emi";
    FakeRecipeViewer jei = new FakeRecipeViewer();
    jei.id = "jei";
    jei.available = false;

    java.util.List<RecipeViewer> viewers = java.util.List.of(emi, jei);
    assertEquals("emi", RecipeViewers.byId(viewers, "emi").id());
    assertEquals(null, RecipeViewers.byId(viewers, "jei"), "installed but not ready -> nil");
    assertEquals(null, RecipeViewers.byId(viewers, "rei"), "not installed -> nil");
    assertEquals(null, RecipeViewers.byId(viewers, null));
    assertEquals(null, RecipeViewers.byId(null, "emi"));
  }

  @Test
  void recipeViewerActionsCanTargetANamedViewer() throws Exception {
    FakeClient client = new FakeClient();
    FakeRecipeViewer emi = new FakeRecipeViewer();
    emi.id = "emi";
    emi.slots.put("minecraft:stick", java.util.List.of(new GhostSlot(0, java.util.List.of("oak"))));
    FakeRecipeViewer jei = new FakeRecipeViewer();
    jei.id = "jei";
    jei.slots.put(
        "minecraft:stick", java.util.List.of(new GhostSlot(0, java.util.List.of("birch"))));
    jei.fillResult = false;

    ScriptEngine engine =
        engineWithViewers(
            client,
            java.util.List.of(emi, jei),
            "assert(minecheck.client.recipeViewer().id == 'emi', 'priority viewer is emi')\n"
                + "assert(minecheck.client.recipeViewer('jei').id == 'jei', 'named viewer is jei')\n"
                + "assert(minecheck.client.recipeViewer('rei') == nil, 'unknown viewer -> nil')\n"
                + "assert(minecheck.isModLoaded('jei') == true, 'jei installed')\n"
                + "assert(minecheck.isModLoaded('rei') == false, 'rei not installed')\n"
                + "local slots = minecheck.client.getRecipeSlots('minecraft:stick', 'jei')\n"
                + "assert(#slots == 1 and slots[1].items[1] == 'birch', 'named viewer slots')\n"
                + "assert(minecheck.client.getRecipeSlots('minecraft:stick')[1].items[1] == 'oak')\n"
                + "assert(minecheck.client.fillFromRecipe('minecraft:stick', nil, 'emi') == true)\n"
                + "assert(minecheck.client.fillFromRecipe('minecraft:stick', 8, 'jei') == false)\n"
                + "assert(minecheck.client.fillFromRecipe('minecraft:stick', 8, 'rei') == false)\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("minecraft:stick:0"), emi.fills);
    assertEquals(
        java.util.List.of("minecraft:stick:8"), jei.fills, "unknown viewer is never asked");
  }

  @Test
  void worldStatePredicatesReflectTheClient() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.isOnTitleScreen() == true, 'starts at the title screen')\n"
                + "assert(minecheck.client.isInWorld() == false, 'not in a world yet')\n"
                + "assert(minecheck.client.joinLocalWorld('world') == true, 'join the world')\n"
                + "assert(minecheck.client.isInWorld() == true, 'in the world after joining')\n"
                + "assert(minecheck.client.isOnTitleScreen() == false, 'no longer at the title screen')\n");
    runUntilFinished(engine, 20);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void typeTextDispatchesTextForEachTarget() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.typeText('hello world') == true, 'no target types into the open field')\n"
                + "assert(minecheck.client.typeText('hi', 'chat') == true, 'chat target types')\n"
                + "assert(minecheck.client.typeText('give @s minecraft:stone 1', 'command') == true, 'command target types')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(
        java.util.List.of("hello world@", "hi@chat", "give @s minecraft:stone 1@command"),
        client.typed);
    // The chat screen is opened once — for the chat target — and the already-open screen is reused
    // for the command target (which is where the leading '/' comes from).
    assertEquals(java.util.List.of("chat"), client.openedChats);
  }

  @Test
  void typeTextOpensTheChatOnTheClientThreadThenTypes() throws Exception {
    FakeClient client = new FakeClient();
    client.deferClientThread = true;
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.typeText('hello', 'chat') == true, 'typed once the chat is up')\n");

    // The script asks for the chat first; the typing itself is queued on the client thread.
    engine.tick();
    assertFalse(engine.isFinished());
    assertEquals(java.util.List.of("chat"), client.openedChats);
    assertTrue(client.typed.isEmpty(), "nothing is typed before the chat screen is up");

    // Drive engine ticks and client-thread drains like the loader's tick loop does.
    int guard = 0;
    while (!engine.isFinished() && guard++ < 20) {
      engine.tick();
      client.runClientTasks();
    }
    assertTrue(engine.isFinished(), "script finished");
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("hello@chat"), client.typed);
    assertEquals(1, client.runOnClientThreadCalls, "only the typing was dispatched to the client");
    assertTrue(client.clientTasks.isEmpty(), "the client ran everything it was handed");
  }

  @Test
  void typeTextReturnsFalseWithoutTextInput() throws Exception {
    FakeClient client = new FakeClient();
    client.typeTextResult = false;
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.typeText('nowhere to go') == false, 'no text input -> false')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("nowhere to go@"), client.typed);
  }

  @Test
  void reloadResourcesWaitsForTheReloadToSettle() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.reloadResources() == true, 'reload finished')\n");
    engine.tick(); // request issued, first unsettled poll yields
    assertFalse(engine.isFinished());
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(1, client.resourceReloads, "the reload was requested once");
  }

  @Test
  void reloadResourcesTimesOutWhenTheReloadNeverSettles() throws Exception {
    FakeClient client = new FakeClient();
    client.reloadPendingTicks = Integer.MAX_VALUE;
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            new ConfigData("", null, "exit", 2),
            "assert(minecheck.client.reloadResources() == false, 'timeout -> false')\n",
            clock);
    // The fake reports unsettled until its counter runs out; without a settle the script must time
    // out at the 2s default rather than hang.
    engine.tick();
    clock.addAndGet(5000);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(1, client.resourceReloads);
  }

  @Test
  void clickSlotOptionsDelegateToTheConcreteClickSlotAction() throws Exception {
    FakeClient client = new FakeClient();
    client.openScreenId = "chest";
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.clickSlot(2, 0, { action = 'quick_move' }),\n"
                + "  'quick_move click should reach the platform clickSlot')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("2:0:quick_move"), client.slotClicks);
  }

  @Test
  void clickGuiWithoutScreenReturnsFalse() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.clickGui(4, 4) == false, 'no screen -> false')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void runCommandOnIntegratedClientReturnsCapturedResult() throws Exception {
    FakeClient client = new FakeClient();
    client.integratedServer = true;
    client.capturedCommandResult =
        new net.minecheck.platform.api.CommandResult(
            false,
            0,
            "unknown command",
            java.util.List.of(new net.minecheck.platform.api.CommandLine("bad", "chat")));
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local r = minecheck.client.runCommand('nope', { capture = true })\n"
                + "assert(not r.success, 'failed command must report failure')\n"
                + "assert(r.error == 'unknown command', 'error missing: ' .. tostring(r.error))\n"
                + "assert(#r.lines == 1 and r.lines[1].text == 'bad', 'captured lines missing')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("nope"), client.capturedClientCommands);
  }

  @Test
  void runCommandOnClientSendsPlayerCommand() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local r = minecheck.client.runCommand('fill ~ ~ ~1 ~8 ~ ~8 minecraft:iron_block')\n"
                + "assert(r.success, 'client runCommand should succeed')\n"
                + "assert(r.result == 0, 'client result count is 0: ' .. tostring(r.result))\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(
        java.util.List.of("fill ~ ~ ~1 ~8 ~ ~8 minecraft:iron_block"), client.clientCommands);
  }

  @Test
  void isIntegratedServerReportsWhetherTheClientHostsTheWorld() throws Exception {
    FakeClient hosted = new FakeClient();
    hosted.integratedServer = true;
    ScriptEngine local =
        engine(
            hosted,
            ConfigData.defaults(),
            "assert(minecheck.client.isIntegratedServer(), 'a client hosting its own world says so')\n");
    runUntilFinished(local, 10);
    assertTrue(local.isFinished());
    assertFalse(local.isFailed());

    FakeClient remote = new FakeClient();
    ScriptEngine joined =
        engine(
            remote,
            ConfigData.defaults(),
            "assert(not minecheck.client.isIntegratedServer(), 'a client on a remote server says no')\n");
    runUntilFinished(joined, 10);
    assertTrue(joined.isFinished());
    assertFalse(joined.isFailed());

    FakeServer server = new FakeServer();
    ScriptEngine dedicated =
        serverEngine(
            server,
            ConfigData.defaults(),
            "assert(not minecheck.client.isIntegratedServer(), 'a dedicated server runs no integrated one')\n",
            new java.util.concurrent.atomic.AtomicLong(0));
    runUntilFinished(dedicated, 10);
    assertTrue(dedicated.isFinished());
    assertFalse(dedicated.isFailed());
  }

  @Test
  void guiActionsRequireClient() throws Exception {
    FakeServer server = new FakeServer();
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local ok, err = pcall(function() minecheck.client.openScreen('beacon', { x = 0, y = 1, z = 0 }) end)\n"
                + "assert(not ok, 'openScreen on server should fail')\n"
                + "assert(err:find('client%-only') ~= nil, 'error should mention client-only: ' .. tostring(err))\n"
                + "local ok2, err2 = pcall(function() minecheck.client.getSlot(0) end)\n"
                + "assert(not ok2 and err2:find('client%-only') ~= nil)\n"
                + "local ok3, err3 = pcall(function() minecheck.client.isScreenOpen() end)\n"
                + "assert(not ok3 and err3:find('client%-only') ~= nil)\n"
                + "local ok4, err4 = pcall(function() minecheck.client.clickGui(1, 1) end)\n"
                + "assert(not ok4 and err4:find('client%-only') ~= nil)\n"
                + "local ok5, err5 = pcall(function() minecheck.client.moveItem(36, 0) end)\n"
                + "assert(not ok5 and err5:find('client%-only') ~= nil)\n"
                + "local ok6, err6 = pcall(function() minecheck.client.typeText('hi', 'chat') end)\n"
                + "assert(not ok6 and err6:find('client%-only') ~= nil)\n"
                + "local ok7, err7 = pcall(function() minecheck.client.getBlock({ x = 0, y = 64, z = 0 }) end)\n"
                + "assert(not ok7 and err7:find('client%-only') ~= nil)\n"
                + "local ok8, err8 = pcall(function() minecheck.client.recipeViewer() end)\n"
                + "assert(not ok8 and err8:find('client%-only') ~= nil)\n"
                + "local ok9, err9 = pcall(function() minecheck.client.getRecipeSlots('minecraft:stick') end)\n"
                + "assert(not ok9 and err9:find('client%-only') ~= nil)\n"
                + "local ok10, err10 = pcall(function() minecheck.client.fillFromRecipe('minecraft:stick') end)\n"
                + "assert(not ok10 and err10:find('client%-only') ~= nil)\n"
                + "local ok11, err11 = pcall(function() minecheck.client.reloadResources() end)\n"
                + "assert(not ok11 and err11:find('client%-only') ~= nil)\n"
                + "local ok12, err12 = pcall(function() minecheck.client.isInWorld() end)\n"
                + "assert(not ok12 and err12:find('client%-only') ~= nil)\n"
                + "local ok13, err13 = pcall(function() minecheck.client.isOnTitleScreen() end)\n"
                + "assert(not ok13 and err13:find('client%-only') ~= nil)\n",
            new AtomicLong(0));
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void spawnActionsRequireServer() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok, err = pcall(function() minecheck.server.spawnEntity('minecraft:cow', { x = 0, y = 64, z = 0 }) end)\n"
                + "assert(not ok, 'spawnEntity on client should fail')\n"
                + "assert(err:find('server%-only') ~= nil, 'error should mention server-only: ' .. tostring(err))\n"
                + "local ok2, err2 = pcall(function() minecheck.server.spawnBlock('minecraft:stone', { x = 0, y = 64, z = 0 }) end)\n"
                + "assert(not ok2, 'spawnBlock on client should fail')\n"
                + "assert(err2:find('server%-only') ~= nil)\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void serverScriptFailureWithExitModeStopsServer() throws Exception {
    FakeServer server = new FakeServer();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(), // failMode=exit
            "error('boom')\n",
            clock);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertTrue(engine.isFailed());
    assertEquals(
        java.util.List.of("stop"),
        server.commands,
        "failMode=exit on the server should stop the server via console command");
  }

  @Test
  void expectRecordsResultAndReturnsBoolean() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local a = minecheck.expect(true, 'first')\n"
                + "local b = minecheck.expect(false, 'second')\n"
                + "assert(a and not b, 'expect should return the bool')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertFalse(client.quit);
  }

  @Test
  void failActionStopsScriptWithMessage() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.expect(false, 'never happened')\n"
                + "if not ok then minecheck.fail('the world did not load') end\n"
                + "minecheck.log('should not reach here')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertTrue(engine.isFailed());
    assertEquals("the world did not load", engine.failureMessage());
  }

  @Test
  void disconnectReturnsToTitleScreen() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.joinLocalWorld('test')\n"
                + "assert(ok)\n"
                + "local d = minecheck.client.disconnect()\n"
                + "assert(d, 'disconnect failed')\n"
                + "assert(minecheck.client.isOnTitleScreen(), 'disconnect returns to the title screen')\n"
                + "assert(not minecheck.client.isInWorld(), 'disconnect leaves the world')\n"
                + "assert(minecheck.config() ~= nil)\n");
    runUntilFinished(engine, 50);
    assertTrue(engine.isFinished(), "coordinator disconnect should finish");
    assertFalse(engine.isFailed());
    assertTrue(client.left, "disconnect should leave the current world");
    assertTrue(client.isOnTitleScreen(), "disconnect should end at the title screen");
  }

  @Test
  void configExposesEveryFieldToTheScript() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            new ConfigData("phase.lua", "coordinator.lua", "continue", 90),
            "local c = minecheck.config()\n"
                + "assert(c.script == 'phase.lua', 'script: ' .. tostring(c.script))\n"
                + "assert(c.coordinator == 'coordinator.lua', 'coordinator: ' .. tostring(c.coordinator))\n"
                + "assert(c.failMode == 'continue', 'failMode: ' .. tostring(c.failMode))\n"
                + "assert(c.defaultTimeout == 90, 'timeout: ' .. tostring(c.defaultTimeout))\n"
                + "assert(type(c.defaultTimeout) == 'number', 'the timeout is a number, not a string')\n",
            new AtomicLong());
    runUntilFinished(engine, 10);

    assertFalse(engine.isFailed(), String.valueOf(engine.failureMessage()));
  }

  /**
   * The shape of an unset config, which the docs used to describe wrongly: {@code script} is an
   * <b>empty string</b>, never {@code nil} — even when a coordinator is the entry — so a script
   * must test {@code == ""}, and only {@code coordinator} reads as nil.
   */
  @Test
  void configReportsAnAbsentCoordinatorAsNilAndAnUnsetScriptAsAnEmptyString() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local c = minecheck.config()\n"
                + "assert(c.coordinator == nil, 'an absent coordinator reads as nil')\n"
                + "assert(c.script ~= nil, 'script is never nil')\n"
                + "assert(type(c.script) == 'string', 'script is a string')\n"
                + "assert(c.script == '', 'an unset script is empty, got: ' .. tostring(c.script))\n"
                + "assert(c.failMode == 'exit')\n"
                + "assert(c.defaultTimeout == 30)\n",
            new AtomicLong());
    runUntilFinished(engine, 10);

    assertFalse(engine.isFailed(), String.valueOf(engine.failureMessage()));
  }

  @Test
  void theConfigViewIsAReadOnlySnapshot() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            new ConfigData("phase.lua", null, "exit", 90),
            "local first = minecheck.config()\n"
                + "first.script = 'hacked.lua'\n"
                + "first.defaultTimeout = 9999\n"
                + "local second = minecheck.config()\n"
                + "assert(second.script == 'phase.lua', 'the config is unchanged: ' .. tostring(second.script))\n"
                + "assert(second.defaultTimeout == 90, 'and so is the timeout: ' .. tostring(second.defaultTimeout))\n"
                + "assert(first ~= second, 'each call returns its own table')\n",
            new AtomicLong());
    runUntilFinished(engine, 10);

    assertFalse(engine.isFailed(), String.valueOf(engine.failureMessage()));
  }

  /** No side guard: a dedicated server script reads the config too. */
  @Test
  void configIsReadableOnADedicatedServer() throws Exception {
    FakeServer server = new FakeServer();
    ScriptEngine engine =
        serverEngine(
            server,
            new ConfigData("", null, "exit", 45),
            "local c = minecheck.config()\n"
                + "assert(c.defaultTimeout == 45, 'timeout: ' .. tostring(c.defaultTimeout))\n"
                + "assert(c.coordinator == nil)\n",
            new AtomicLong());
    runUntilFinished(engine, 10);

    assertFalse(engine.isFailed(), String.valueOf(engine.failureMessage()));
  }

  @Test
  void coordinatorRunsMultiplePhasesInOneSession() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local phase = 0\n"
                + "local p1 = minecheck.client.createWorld({ name = 'w1' })\n"
                + "assert(p1)\n"
                + "local d1 = minecheck.client.disconnect()\n"
                + "assert(d1)\n"
                + "local p2 = minecheck.client.joinLocalWorld('w1', 30)\n"
                + "assert(p2)\n"
                + "local d2 = minecheck.client.disconnect()\n"
                + "assert(d2)\n"
                + "local p3 = minecheck.client.joinServer('localhost:25565', 30)\n"
                + "assert(p3)\n"
                + "minecheck.client.quit()\n");
    runUntilFinished(engine, 120);
    assertTrue(engine.isFinished(), "coordinator should finish");
    assertFalse(engine.isFailed());
    assertEquals("w1", client.joinedWorld);
    assertEquals("localhost:25565", client.joinedServer);
    assertTrue(client.quit, "coordinator should quit only at the very end");
  }

  @Test
  void runResultJsonIsWrittenWithExpects() throws Exception {
    FakeClient client = new FakeClient();
    Path resultFile = tempDir.resolve("run-result.json");
    Path scriptFile = tempDir.resolve("result-script.lua");
    Files.writeString(
        scriptFile,
        "minecheck.expect(true, 'one')\n"
            + "minecheck.expect(false, 'two')\n"
            + "local ok = minecheck.expect(true, 'three')\n"
            + "if not ok then minecheck.fail('never') end\n");
    ScriptEngine engine =
        new ScriptEngine(
            clientServices(client),
            ConfigData.defaults(),
            scriptFile,
            resultFile,
            System::currentTimeMillis);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());

    RunResult result = new Gson().fromJson(Files.readString(resultFile), RunResult.class);
    assertEquals("result-script.lua", result.script());
    assertTrue(result.finished());
    assertFalse(result.failed());
    assertEquals(3, result.total());
    assertEquals(2, result.passed());
  }

  /**
   * The answer to "what does an expect record look like when the value is an int64 or a byte
   * string?": the condition's truthiness becomes {@code ok} and the value itself is never in the
   * record. Both are always truthy — an int64 is a table, and a bytes payload is a Lua string,
   * which only {@code nil}/{@code false} are not — exactly the documented {"nil/false = fail,
   * anything else = pass"}. So such a check records a pass, and the report reveals nothing about
   * the value: a script that wants the value in the report must put it in the label.
   */
  @Test
  void expectTurnsAnInt64OrAByteStringConditionIntoOk() throws Exception {
    FakeClient client = new FakeClient();
    Path resultFile = tempDir.resolve("expect-condition-result.json");
    Path scriptFile = tempDir.resolve("expect-condition-script.lua");
    Files.writeString(
        scriptFile,
        "minecheck.expect(minecheck.int64('0'), 'int64 zero is truthy')\n"
            + "minecheck.expect(minecheck.int64('72623859790382856'), 'int64 big is truthy')\n"
            + "minecheck.expect('', 'the empty string is truthy')\n"
            + "minecheck.expect(minecheck.bytes('\\255\\128'), 'high bytes are truthy')\n"
            + "minecheck.expect(nil, 'only nil fails')\n"
            + "minecheck.expect(false, 'only false fails')\n");
    ScriptEngine engine =
        new ScriptEngine(
            clientServices(client),
            ConfigData.defaults(),
            scriptFile,
            resultFile,
            System::currentTimeMillis);
    runUntilFinished(engine, 30);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed(), String.valueOf(engine.failureMessage()));

    RunResult result = new Gson().fromJson(Files.readString(resultFile), RunResult.class);
    assertEquals(
        List.of(
            new ExpectRecord("int64 zero is truthy", true),
            new ExpectRecord("int64 big is truthy", true),
            new ExpectRecord("the empty string is truthy", true),
            new ExpectRecord("high bytes are truthy", true),
            new ExpectRecord("only nil fails", false),
            new ExpectRecord("only false fails", false)),
        result.expects());
  }

  /**
   * An int64 (or any table) as the <em>name</em> used to abort the whole script: LuaJ's {@code
   * optjstring} raises for a table, and the docs promise "never aborts the script". It now falls
   * back to the numbered default with a warning, so the run keeps every recorded outcome.
   */
  @Test
  void expectWithAnInt64OrBytesAsTheNameNumbersTheCheckInsteadOfAborting() throws Exception {
    FakeClient client = new FakeClient();
    Path resultFile = tempDir.resolve("expect-name-result.json");
    Path scriptFile = tempDir.resolve("expect-name-script.lua");
    Files.writeString(
        scriptFile,
        "minecheck.expect(true, 'first')\n"
            + "minecheck.expect(true, minecheck.int64('5'))\n"
            + "minecheck.expect(true, minecheck.bytes('\\1\\2'))\n"
            + "minecheck.expect(true, {})\n"
            + "minecheck.expect(false, 'still running after all of those')\n");
    ScriptEngine engine =
        new ScriptEngine(
            clientServices(client),
            ConfigData.defaults(),
            scriptFile,
            resultFile,
            System::currentTimeMillis);
    runUntilFinished(engine, 30);
    assertTrue(engine.isFinished(), "the script must not abort on a non-string name");
    assertFalse(engine.isFailed(), String.valueOf(engine.failureMessage()));

    RunResult result = new Gson().fromJson(Files.readString(resultFile), RunResult.class);
    assertEquals(
        List.of(
            new ExpectRecord("first", true),
            new ExpectRecord("expect #2", true),
            new ExpectRecord("expect #3", true),
            new ExpectRecord("expect #4", true),
            new ExpectRecord("still running after all of those", false)),
        result.expects(),
        "a non-text name is numbered, and the run keeps recording after it");
  }

  /** The documented default for an omitted name, which used to be the constant "expect". */
  @Test
  void unnamedExpectsAreNumberedSequentiallyInTheRunResult() throws Exception {
    FakeClient client = new FakeClient();
    Path resultFile = tempDir.resolve("expect-numbered-result.json");
    Path scriptFile = tempDir.resolve("expect-numbered-script.lua");
    Files.writeString(
        scriptFile,
        "minecheck.expect(true)\n"
            + "minecheck.expect(false)\n"
            + "minecheck.expect(true, 'named')\n"
            + "minecheck.expect(true)\n");
    ScriptEngine engine =
        new ScriptEngine(
            clientServices(client),
            ConfigData.defaults(),
            scriptFile,
            resultFile,
            System::currentTimeMillis);
    runUntilFinished(engine, 30);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());

    RunResult result = new Gson().fromJson(Files.readString(resultFile), RunResult.class);
    assertEquals(
        List.of(
            new ExpectRecord("expect #1", true),
            new ExpectRecord("expect #2", false),
            new ExpectRecord("named", true),
            new ExpectRecord("expect #4", true)),
        result.expects());
  }

  /**
   * {@code check} is {@code expect} plus the fail-fast ending: the observation is recorded, the run
   * fails with the check's own label, and nothing after it runs.
   */
  @Test
  void checkRecordsTheObservationAndStopsTheRunOnAFailure() throws Exception {
    FakeClient client = new FakeClient();
    Path resultFile = tempDir.resolve("check-result.json");
    Path scriptFile = tempDir.resolve("check-script.lua");
    Files.writeString(
        scriptFile,
        "minecheck.check(true, 'one')\n"
            + "local ok = minecheck.check(false, 'the thing worked')\n"
            + "minecheck.expect(true, 'never reached')\n");
    ScriptEngine engine =
        new ScriptEngine(
            clientServices(client),
            ConfigData.defaults(),
            scriptFile,
            resultFile,
            System::currentTimeMillis);

    runUntilFinished(engine, 10);

    assertTrue(engine.isFinished());
    assertTrue(engine.isFailed());
    assertEquals("the thing worked", engine.failureMessage());
    RunResult result = new Gson().fromJson(Files.readString(resultFile), RunResult.class);
    assertEquals(
        List.of(new ExpectRecord("one", true), new ExpectRecord("the thing worked", false)),
        result.expects(),
        "the failing check is recorded, and the script stopped there");
  }

  @Test
  void checkAndCheckEqShareTheExpectNumbering() throws Exception {
    FakeClient client = new FakeClient();
    Path resultFile = tempDir.resolve("check-numbered-result.json");
    Path scriptFile = tempDir.resolve("check-numbered-script.lua");
    Files.writeString(
        scriptFile,
        "minecheck.expect(true)\n" + "minecheck.check(true)\n" + "minecheck.checkEq(2 + 2, 4)\n");
    ScriptEngine engine =
        new ScriptEngine(
            clientServices(client),
            ConfigData.defaults(),
            scriptFile,
            resultFile,
            System::currentTimeMillis);

    runUntilFinished(engine, 10);

    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed(), engine.failureMessage());
    RunResult result = new Gson().fromJson(Files.readString(resultFile), RunResult.class);
    assertEquals(
        List.of(
            new ExpectRecord("expect #1", true),
            new ExpectRecord("check #2", true),
            new ExpectRecord("checkEq #3", true)),
        result.expects());
  }

  @Test
  void checkEqNamesBothValuesInTheFailure() throws Exception {
    ScriptEngine engine =
        engine(
            new FakeClient(),
            ConfigData.defaults(),
            "minecheck.checkEq(4, 3, 'slots filled')\n"
                + "minecheck.expect(true, 'never reached')\n");

    runUntilFinished(engine, 10);

    assertTrue(engine.isFinished());
    assertTrue(engine.isFailed());
    assertEquals("slots filled: expected 3, got 4", engine.failureMessage());
  }

  @Test
  void aPhaseNamesTheChecksRecordedInsideIt() throws Exception {
    Path resultFile = tempDir.resolve("phase-result.json");
    Path scriptFile = tempDir.resolve("phase-script.lua");
    Files.writeString(
        scriptFile,
        "minecheck.phase{ name = 'tunnels', expectedSeconds = 30, timeout = 30, body = function()\n"
            + "  minecheck.expect(true, 'inside')\n"
            + "end }\n"
            + "minecheck.expect(true, 'outside')\n");
    ScriptEngine engine =
        new ScriptEngine(
            clientServices(new FakeClient()),
            ConfigData.defaults(),
            scriptFile,
            resultFile,
            System::currentTimeMillis);

    runUntilFinished(engine, 10);

    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed(), engine.failureMessage());
    RunResult result = new Gson().fromJson(Files.readString(resultFile), RunResult.class);
    assertEquals(
        List.of(new ExpectRecord("inside", true, "tunnels"), new ExpectRecord("outside", true)),
        result.expects());
  }

  @Test
  void aPhaseThatOverrunsItsBudgetFailsTheRunWithItsName() throws Exception {
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            new FakeClient(),
            ConfigData.defaults(),
            "minecheck.phase{ name = 'slow transfer', expectedSeconds = 1, timeout = 1, body = function()\n"
                + "  while true do minecheck.wait() end\n"
                + "end }\n",
            clock);

    engine.tick(); // starts the phase; its body parks at a waiting action
    assertFalse(engine.isFinished());
    clock.addAndGet(2000); // past the phase's one-second budget
    engine.tick();

    assertTrue(engine.isFinished());
    assertTrue(engine.isFailed());
    assertEquals("slow transfer: exceeded 1s", engine.failureMessage());
  }

  @Test
  void withDeadlineReportsUnderTheEnclosingPhasesName() throws Exception {
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            new FakeClient(),
            ConfigData.defaults(),
            "minecheck.phase{ name = 'outer', expectedSeconds = 300, timeout = 300, body = function()\n"
                + "  minecheck.withDeadline(1, function()\n"
                + "    while true do minecheck.wait() end\n"
                + "  end)\n"
                + "end }\n",
            clock);

    engine.tick();
    clock.addAndGet(2000);
    engine.tick();

    assertTrue(engine.isFinished());
    assertEquals("outer: exceeded 1s", engine.failureMessage());
  }

  @Test
  void worldTimeAndWeatherReadAndWriteTheClientsWorld() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.getWorldTime() == 6000, 'the time it started at')\n"
                + "assert(minecheck.client.setWorldTime(18000), 'the client owns its world')\n"
                + "assert(minecheck.client.getWorldTime() == 18000, 'time set')\n"
                + "assert(minecheck.client.getWeather() == 'clear', 'clear to begin with')\n"
                + "assert(minecheck.client.setWeather('rain'), 'weather set')\n"
                + "assert(minecheck.client.getWeather() == 'rain', 'rain afterwards')\n"
                + "assert(minecheck.client.setWeather('THUNDER'), 'weather names are case-insensitive')\n"
                + "assert(minecheck.client.getWeather() == 'thunder')\n");

    runUntilFinished(engine, 10);

    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed(), engine.failureMessage());
  }

  @Test
  void aClientOnSomebodyElsesServerDoesNotOwnTheWorldsClocks() throws Exception {
    FakeClient client = new FakeClient();
    client.ownsWorld = false;
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(not minecheck.client.setWorldTime(18000), 'the clock belongs to the other process')\n"
                + "assert(not minecheck.client.setWeather('rain'), 'and so does the weather')\n");

    runUntilFinished(engine, 10);

    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed(), engine.failureMessage());
  }

  @Test
  void setWeatherRejectsANameItDoesNotKnow() throws Exception {
    ScriptEngine engine =
        engine(
            new FakeClient(),
            ConfigData.defaults(),
            "local ok, err = pcall(function() minecheck.client.setWeather('snow') end)\n"
                + "assert(not ok, 'an unknown weather must raise')\n"
                + "assert(string.find(err, 'snow', 1, true), err)\n");

    runUntilFinished(engine, 10);

    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed(), engine.failureMessage());
  }

  @Test
  void worldTimeAndWeatherWorkOnADedicatedServerToo() throws Exception {
    FakeServer server = new FakeServer();
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "assert(minecheck.client.getWorldTime() == 6000)\n"
                + "assert(minecheck.client.setWorldTime(1000))\n"
                + "assert(minecheck.client.getWorldTime() == 1000)\n"
                + "assert(minecheck.client.getWeather() == 'clear')\n"
                + "assert(minecheck.client.setWeather('thunder'))\n"
                + "assert(minecheck.client.getWeather() == 'thunder')\n",
            new AtomicLong(0));

    runUntilFinished(engine, 10);

    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed(), engine.failureMessage());
  }

  /**
   * The tick clock's opt-in, from the script rather than from a config key a build staged: the same
   * contract, granted for the rest of the run and handed back with it.
   */
  @Test
  void ownTickClockOptsInFromTheScriptAndCanBeWithdrawnAgain() throws Exception {
    TickClock clock = TickClock.get();
    clock.bind("test");
    clock.countTick(); // a live clock, as a running integrated server has
    clock.setScriptOwnership(false);
    try {
      ScriptEngine engine =
          engine(
              new FakeClient(),
              // ownTickClock is false in the config: the script is the only thing opting in.
              ConfigData.defaults(),
              "assert(minecheck.ownTickClock(), 'the script opted in')\n"
                  + "minecheck.pauseTicks()\n"
                  + "assert(minecheck.ownTickClock(false) == false, 'the grant is withdrawn')\n"
                  + "local ok, err = pcall(function() minecheck.pauseTicks() end)\n"
                  + "assert(not ok, 'the clock is no longer owned here')\n"
                  + "assert(string.find(err, 'ownTickClock', 1, true), err)\n");

      runUntilFinished(engine, 10);

      assertTrue(engine.isFinished());
      assertFalse(engine.isFailed(), engine.failureMessage());
      assertFalse(clock.scriptOwned(), "the engine hands the grant back with the run");
    } finally {
      clock.resume();
      clock.setScriptOwnership(false);
    }
  }

  /** A name is free text: a byte string, quotes, a backslash, a newline — the file stays valid. */
  @Test
  void aNameThatIsOpaqueTextStillProducesValidJson() throws Exception {
    FakeClient client = new FakeClient();
    Path resultFile = tempDir.resolve("expect-gnarly-name-result.json");
    Path scriptFile = tempDir.resolve("expect-gnarly-name-script.lua");
    Files.writeString(
        scriptFile,
        "minecheck.expect(true, 'a \\255\\128 a \\\"q\\\" \\\\ and \\n newline and é')\n");
    ScriptEngine engine =
        new ScriptEngine(
            clientServices(client),
            ConfigData.defaults(),
            scriptFile,
            resultFile,
            System::currentTimeMillis);
    runUntilFinished(engine, 30);
    assertTrue(engine.isFinished(), "a gnarly name must not break the run");
    assertFalse(engine.isFailed(), String.valueOf(engine.failureMessage()));

    // The plugin parses this exact file with its own Gson; invalid JSON would fail here.
    JsonObject json = JsonParser.parseString(Files.readString(resultFile)).getAsJsonObject();
    assertFalse(json.getAsJsonArray("expects").isEmpty());
  }

  // ------------------------------------------------------------ input actions

  @Test
  void pressTapsKeyDownAndUp() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local r = minecheck.client.press('key.jump')\n"
                + "assert(r.pressed, 'press should succeed')\n"
                + "assert(r.held == nil, 'tap returns no held key')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("key.jump"), client.keyDowns);
    assertEquals(java.util.List.of("key.jump"), client.keyUps, "tap should release after pressing");
  }

  @Test
  void pressWithHoldReleasesAfterTimeout() throws Exception {
    FakeClient client = new FakeClient();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local r = minecheck.client.press('key.jump', 2)\n"
                + "assert(r.pressed)\n"
                + "assert(not r.held, 'hold timeout should report held=false')\n"
                + "assert(r.released == 'timeout', 'hold should release on timeout')\n",
            clock);
    engine.tick(); // script starts, press pressed down, begins holding
    assertFalse(engine.isFinished());
    assertEquals(java.util.List.of("key.jump"), client.keyDowns);
    assertTrue(client.keyUps.isEmpty(), "key should still be held");
    clock.addAndGet(5000); // way past the 2s hold
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("key.jump"), client.keyUps, "key should be released after hold");
  }

  @Test
  void aHoldNeverReleasesInTheSameClientTickItWasPressedIn() throws Exception {
    FakeClient client = new FakeClient();
    AtomicLong clock = new AtomicLong(0);
    // The predicate is already true, so without the guaranteed tick the release would be dispatched
    // in the same client tick as the press — and the game would never sample the key down.
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local r = minecheck.client.press('key.jump', function() return true end)\n"
                + "assert(r.released == 'cond', 'released on cond')\n",
            clock);

    engine.tick();
    assertEquals(java.util.List.of("key.jump"), client.keyDowns);
    assertTrue(
        client.keyUps.isEmpty(),
        "a hold must not release in the same client tick it was pressed in");
    runUntilFinished(engine, 5);
    assertEquals(java.util.List.of("key.jump"), client.keyUps);
    assertFalse(engine.isFailed());
  }

  @Test
  void pressWithUntilReleasesWhenConditionTrue() throws Exception {
    FakeClient client = new FakeClient();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local n = 0\n"
                + "local r = minecheck.client.press('key.jump', nil, function() n = n + 1; return n >= 3 end)\n"
                + "assert(r.pressed)\n"
                + "assert(r.held, 'condition should report held=true')\n"
                + "assert(r.released == 'cond', 'condition release should report cond')\n",
            clock);
    engine.tick(); // script starts, presses, polls condition (false) and yields
    assertFalse(engine.isFinished());
    assertEquals(java.util.List.of("key.jump"), client.keyDowns);
    assertTrue(client.keyUps.isEmpty(), "key held while condition is false");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("key.jump"), client.keyUps, "key released when condition fired");
  }

  @Test
  void pressWithUntilTimesOutWithDefaultTimeout() throws Exception {
    FakeClient client = new FakeClient();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            new ConfigData("", null, "exit", 3),
            "local r = minecheck.client.press('key.jump', nil, function() return false end)\n"
                + "assert(r.pressed)\n"
                + "assert(not r.held, 'timeout should report held=false')\n"
                + "assert(r.released == 'timeout')\n",
            clock);
    engine.tick();
    assertFalse(engine.isFinished());
    clock.addAndGet(10000); // past the 3s default timeout
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("key.jump"), client.keyUps, "key released on timeout");
  }

  @Test
  void pressUnresolvedKeyReturnsPressedFalse() throws Exception {
    FakeClient client = new FakeClient();
    client.unresolvedKeys.add("key.nonexistent");
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local r = minecheck.client.press('key.nonexistent')\n"
                + "assert(not r.pressed, 'unresolved key should report pressed=false')\n"
                + "assert(not r.held)\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertTrue(client.keyDowns.isEmpty(), "unresolved key should not press anything");
    assertTrue(client.keyUps.isEmpty(), "unresolved key should not release anything");
  }

  @Test
  void pressCombinationPressesAllKeysTogether() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local r = minecheck.client.pressCombination({ 'key.sneak', 'key.jump' })\n"
                + "assert(r.pressed)\n"
                + "assert(r.held == nil)\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("key.sneak", "key.jump"), client.keyDowns);
    assertEquals(java.util.List.of("key.sneak", "key.jump"), client.keyUps);
  }

  @Test
  void pressCombinationFailsAtomicallyOnUnresolvedKey() throws Exception {
    FakeClient client = new FakeClient();
    // The unresolved key comes SECOND on purpose: with it first, nothing is pressed and the test
    // passes without ever exercising the rollback (which is exactly how the leak hid before).
    client.unresolvedKeys.add("key.jump");
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local r = minecheck.client.pressCombination({ 'key.sneak', 'key.jump' })\n"
                + "assert(not r.pressed, 'combination with unresolved key should fail')\n"
                + "assert(r.held == false, 'a failed combination holds nothing')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(
        java.util.List.of("key.sneak"), client.keyDowns, "the key before the failure is pressed");
    assertEquals(
        java.util.List.of("key.sneak"), client.keyUps, "and released again - nothing stays held");
  }

  @Test
  void mousePressesAndReleasesButton() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local r = minecheck.client.mouse(0)\n"
                + "assert(r.pressed)\n"
                + "assert(r.held == nil)\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of(0), client.mouseDowns);
    assertEquals(java.util.List.of(0), client.mouseUps);
  }

  @Test
  void mouseHoldUntilReleasesOnCondition() throws Exception {
    FakeClient client = new FakeClient();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local n = 0\n"
                + "local r = minecheck.client.mouse(1, nil, function() n = n + 1; return n >= 3 end)\n"
                + "assert(r.pressed)\n"
                + "assert(r.held)\n"
                + "assert(r.released == 'cond')\n",
            clock);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of(1), client.mouseDowns);
    assertEquals(java.util.List.of(1), client.mouseUps);
  }

  // ------------------------------------------------------------ player / look / target

  @Test
  void getPlayerReturnsNamePosAndDimension() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local p = minecheck.client.getPlayer()\n"
                + "assert(p ~= nil, 'player should exist')\n"
                + "assert(p.name == 'Dev')\n"
                + "assert(p.pos.x == 8.5 and p.pos.y == 65.0 and p.pos.z == 8.5)\n"
                + "assert(p.dimension == 'minecraft:overworld')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void getPlayerReturnsNilWhenNotInWorld() throws Exception {
    FakeClient client = new FakeClient();
    client.inWorld = false;
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local p = minecheck.client.getPlayer()\n"
                + "assert(p == nil, 'no player outside a world')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void lookSetsPitchAndYaw() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.look(90, 0)\n" + "assert(ok)\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(1, client.looks.size());
    assertEquals(90.0f, client.looks.get(0)[0]);
    assertEquals(0.0f, client.looks.get(0)[1]);
  }

  @Test
  void lookAtAimsAtPosition() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.lookAt(8, 64, 8)\n" + "assert(ok)\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(1, client.lookAts.size());
    assertEquals(8.0, client.lookAts.get(0)[0]);
    assertEquals(64.0, client.lookAts.get(0)[1]);
    assertEquals(8.0, client.lookAts.get(0)[2]);
  }

  @Test
  void getTargetBlockRaycastsFromPlayer() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local p = minecheck.client.getPlayer()\n"
                + "local t = minecheck.client.getTargetBlock(p)\n"
                + "assert(t ~= nil, 'should hit the block below')\n"
                + "assert(t.x == 8 and t.y == 64 and t.z == 8)\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void getTargetBlockReturnsNilForUnknownEntity() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local t = minecheck.client.getTargetBlock({ name = 'Stranger' })\n"
                + "assert(t == nil, 'unknown entity should miss')\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void keyPressTapsKey() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.keyPress('key.jump')\n" + "assert(ok)\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of("key.jump"), client.keyDowns);
    assertEquals(java.util.List.of("key.jump"), client.keyUps);
  }

  @Test
  void mousePressTapsButton() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local ok = minecheck.client.mousePress(2)\n" + "assert(ok)\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(java.util.List.of(2), client.mouseDowns);
    assertEquals(java.util.List.of(2), client.mouseUps);
  }

  @Test
  void scrollDispatchesDeltaYAndOptionalDeltaX() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.scroll(1.5))\n"
                + "assert(minecheck.client.scroll(-2, 0.5))\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(2, client.scrolls.size());
    assertEquals(1.5, client.scrolls.get(0)[0]);
    assertEquals(0.0, client.scrolls.get(0)[1]);
    assertEquals(-2.0, client.scrolls.get(1)[0]);
    assertEquals(0.5, client.scrolls.get(1)[1]);
  }

  @Test
  void scrollReportsUnsupportedPlatform() throws Exception {
    FakeClient client = new FakeClient();
    client.scrollSupported = false;
    ScriptEngine engine =
        engine(client, ConfigData.defaults(), "assert(minecheck.client.scroll(1) == false)\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void moveMouseDispatchesGuiCoordinatesOnClientThread() throws Exception {
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.client.moveMouse(120, 80))\n"
                + "assert(minecheck.client.moveMouse(4.5, 2.25))\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(2, client.runOnClientThreadCalls);
    assertEquals(2, client.mouseMoves.size());
    assertEquals(120.0, client.mouseMoves.get(0)[0]);
    assertEquals(80.0, client.mouseMoves.get(0)[1]);
    assertEquals(4.5, client.mouseMoves.get(1)[0]);
    assertEquals(2.25, client.mouseMoves.get(1)[1]);
  }

  @Test
  void moveMouseReportsUnsupportedPlatform() throws Exception {
    FakeClient client = new FakeClient();
    client.moveMouseSupported = false;
    ScriptEngine engine =
        engine(
            client, ConfigData.defaults(), "assert(minecheck.client.moveMouse(10, 20) == false)\n");
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void syntheticInputStateTracksAndClearsHeldKeys() {
    try {
      net.minecheck.platform.api.SyntheticInputState.recordKey(341, 1);
      net.minecheck.platform.api.SyntheticInputState.recordMouse(0, 1);
      assertTrue(net.minecheck.platform.api.SyntheticInputState.isKeyDown(341));
      assertTrue(net.minecheck.platform.api.SyntheticInputState.isMouseDown(0));
      net.minecheck.platform.api.SyntheticInputState.recordKey(341, 0);
      net.minecheck.platform.api.SyntheticInputState.recordMouse(0, 0);
      assertFalse(net.minecheck.platform.api.SyntheticInputState.isKeyDown(341));
      assertFalse(net.minecheck.platform.api.SyntheticInputState.isMouseDown(0));
      net.minecheck.platform.api.SyntheticInputState.keyDown(340);
      net.minecheck.platform.api.SyntheticInputState.clear();
      assertFalse(net.minecheck.platform.api.SyntheticInputState.isKeyDown(340));
    } finally {
      net.minecheck.platform.api.SyntheticInputState.clear();
    }
  }

  @Test
  void inputActionsRequireClient() throws Exception {
    FakeServer server = new FakeServer();
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "local ok, err = pcall(function() minecheck.client.press('key.jump') end)\n"
                + "assert(not ok, 'press on server should fail')\n"
                + "assert(err:find('client%-only') ~= nil, 'error should mention client-only: ' .. tostring(err))\n",
            new AtomicLong(0));
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  // ------------------------------------------------------------ plugin extension points

  /** A plugin whose {@code register} body is supplied inline. */
  private record InlinePlugin(String id, java.util.function.Consumer<MinecheckRegistry> body)
      implements MinecheckPlugin {

    @Override
    public void register(MinecheckRegistry registry) {
      body.accept(registry);
    }
  }

  @Test
  void pluginActionReceivesArgumentsAndReturnsValues() throws Exception {
    PluginRegistry plugins = new PluginRegistry(false);
    assertTrue(
        plugins.register(
            new InlinePlugin(
                "mymod",
                r -> {
                  r.action(
                      "echo",
                      call ->
                          PluginStep.done(
                              call.requireString(1) + ":" + (int) call.requireNumber(2)));
                  r.action(
                      "point",
                      call ->
                          PluginStep.done(
                              new double[] {call.optNumber(1, 0), call.optNumber(2, 0)}));
                  r.action("nothing", call -> PluginStep.done());
                  r.action(
                      "record",
                      call ->
                          PluginStep.done(
                              java.util.Map.of(
                                  "name", call.optString(1, "?"),
                                  "flag", call.optBool(2, false))));
                })));
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.echo('hi', 7) == 'hi:7', 'string and number arguments')\n"
                + "local p = minecheck.point(3, -4)\n"
                + "assert(p[1] == 3 and p[2] == -4, 'an array result becomes a Lua array')\n"
                + "assert(minecheck.nothing() == nil, 'no result is nil')\n"
                + "local rec = minecheck.record('ana', true)\n"
                + "assert(rec.name == 'ana' and rec.flag == true, 'a map result becomes a Lua table')\n"
                + "assert(minecheck.ext.mymod.echo('x', 1) == 'x:1', 'the namespaced index works')\n",
            plugins,
            new AtomicLong(0));
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void pluginActionIsReinvokedEachTickUntilItFinishes() throws Exception {
    PluginRegistry plugins = new PluginRegistry(false);
    java.util.concurrent.atomic.AtomicInteger steps =
        new java.util.concurrent.atomic.AtomicInteger();
    assertTrue(
        plugins.register(
            new InlinePlugin(
                "ticker",
                r ->
                    r.action(
                        "slow",
                        call ->
                            steps.incrementAndGet() < 3
                                ? PluginStep.waiting()
                                : PluginStep.done("after " + steps.get() + " ticks")))));
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "local v = minecheck.slow()\n"
                + "assert(v == 'after 3 ticks', 'got ' .. tostring(v))\n",
            plugins,
            new AtomicLong(0));
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(3, steps.get(), "one step per tick");
  }

  @Test
  void pluginWaitConditionYieldsUntilThePluginReportsReady() throws Exception {
    PluginRegistry plugins = new PluginRegistry(false);
    java.util.concurrent.atomic.AtomicInteger polls =
        new java.util.concurrent.atomic.AtomicInteger();
    assertTrue(
        plugins.register(
            new InlinePlugin(
                "waiter", r -> r.waitCondition("ready", call -> polls.incrementAndGet() >= 3))));
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.ready(), 'the condition eventually holds')\n",
            plugins,
            new AtomicLong(0));
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(3, polls.get(), "polled once per tick until satisfied");
  }

  @Test
  void pluginWaitConditionReturnsFalseAfterTheDefaultTimeout() throws Exception {
    PluginRegistry plugins = new PluginRegistry(false);
    assertTrue(
        plugins.register(new InlinePlugin("waiter", r -> r.waitCondition("never", call -> false))));
    FakeClient client = new FakeClient();
    AtomicLong clock = new AtomicLong(0);
    ScriptEngine engine =
        engine(
            client,
            new ConfigData("", null, "exit", 1),
            "assert(minecheck.never() == false, 'a wait that never holds times out')\n",
            plugins,
            clock);
    for (int i = 0; i < 5 && !engine.isFinished(); i++) {
      clock.addAndGet(600); // two 600 ms ticks exhaust the 1 s budget
      engine.tick();
    }
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void pluginCallConvertsTablesAndRejectsWrongArgumentTypes() throws Exception {
    PluginRegistry plugins = new PluginRegistry(false);
    assertTrue(
        plugins.register(
            new InlinePlugin(
                "args",
                r -> {
                  r.action("firstName", call -> PluginStep.done(call.tableArg(1).get("name")));
                  r.action("firstItem", call -> PluginStep.done(call.arg(1)));
                  r.action("needsNumber", call -> PluginStep.done(call.requireNumber(1)));
                })));
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.firstName({ name = 'ana', extra = 1 }) == 'ana', 'a named table becomes a map')\n"
                + "local it = minecheck.firstItem({ 10, 20 })\n"
                + "assert(it[1] == 10 and it[2] == 20, 'an array table arrives as a list')\n"
                + "local ok, err = pcall(function() minecheck.needsNumber({}) end)\n"
                + "assert(not ok, 'a table where a number belongs must raise')\n"
                + "assert(tostring(err):find('number') ~= nil, 'the error names the expected type: ' .. tostring(err))\n",
            plugins,
            new AtomicLong(0));
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed(), engine.failureMessage());
  }

  @Test
  void pluginNameCollidingWithABuiltinIsSkippedRatherThanShadowingIt() throws Exception {
    PluginRegistry plugins = new PluginRegistry(false);
    java.util.concurrent.atomic.AtomicInteger hijackCalls =
        new java.util.concurrent.atomic.AtomicInteger();
    assertTrue(
        plugins.register(
            new InlinePlugin(
                "shadow",
                r -> {
                  r.action(
                      "log",
                      call -> {
                        hijackCalls.incrementAndGet();
                        return PluginStep.done("hijacked");
                      });
                  r.action("own", call -> PluginStep.done("ok"));
                })));
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.log('still the built-in') == nil, 'the built-in was not shadowed')\n"
                + "assert(minecheck.own() == 'ok', 'the non-colliding action still registers')\n",
            plugins,
            new AtomicLong(0));
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
    assertEquals(0, hijackCalls.get(), "the colliding action must never run");
  }

  @Test
  void aSideAwarePluginRegistersOnlyItsServerBranchOnADedicatedServer() throws Exception {
    PluginRegistry plugins = new PluginRegistry(true);
    assertTrue(
        plugins.register(
            new InlinePlugin(
                "sided",
                r -> {
                  if (r.dedicatedServer()) {
                    r.action("sided_probe", call -> PluginStep.done("server"));
                  } else {
                    r.action("sided_probe", call -> PluginStep.done("client"));
                  }
                })));
    FakeServer server = new FakeServer();
    ScriptEngine engine =
        serverEngine(
            server,
            ConfigData.defaults(),
            "assert(minecheck.sided_probe() == 'server', 'the server branch registered')\n",
            plugins);
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed(), engine.failureMessage());
  }

  @Test
  void pluginsDiscoveredThroughServiceLoaderAreCallableFromLua() throws Exception {
    PluginRegistry plugins = new PluginRegistry(false);
    for (MinecheckPlugin plugin : PluginRegistry.discover()) {
      plugins.register(plugin);
    }
    FakeClient client = new FakeClient();
    ScriptEngine engine =
        engine(
            client,
            ConfigData.defaults(),
            "assert(minecheck.discovered_add(2, 3) == 5, 'a discovered plugin action runs')\n",
            plugins,
            new AtomicLong(0));
    runUntilFinished(engine, 10);
    assertTrue(engine.isFinished());
    assertFalse(engine.isFailed());
  }

  @Test
  void selectingTestsKeepsThePlanOrderAndLeavesSetupAlone() throws Exception {
    String previous = System.getProperty("minecheck.tests");
    System.setProperty("minecheck.tests", "third, first");
    try {
      ScriptEngine engine = engine(new FakeClient(), ConfigData.defaults(), "");
      TestSpec setup = new TestSpec("setup", "setup.lua", true, false, false, null);
      TestSpec first = new TestSpec("first", "first.lua", false, false, false, "arena");
      TestSpec second = new TestSpec("second", "second.lua", false, false, false, "arena");
      TestSpec third = new TestSpec("third", "third.lua", false, false, false, "arena");

      engine.setPlan(
          new TestPlan(java.util.List.of(setup), java.util.List.of(first, second, third)));

      assertEquals(
          java.util.List.of("setup"), engine.plan().setups().stream().map(TestSpec::name).toList());
      assertEquals(
          java.util.List.of("first", "third"),
          engine.plan().tests().stream().map(TestSpec::name).toList());
    } finally {
      if (previous == null) {
        System.clearProperty("minecheck.tests");
      } else {
        System.setProperty("minecheck.tests", previous);
      }
    }
  }

  @Test
  void anUnknownSelectedTestIsRefusedWithTheKnownNames() throws Exception {
    String previous = System.getProperty("minecheck.tests");
    System.setProperty("minecheck.tests", "missing");
    try {
      ScriptEngine engine = engine(new FakeClient(), ConfigData.defaults(), "");
      IllegalArgumentException error =
          assertThrows(
              IllegalArgumentException.class,
              () ->
                  engine.setPlan(
                      new TestPlan(
                          java.util.List.of(),
                          java.util.List.of(
                              new TestSpec("first", "first.lua", false, false, false, null)))));
      assertTrue(error.getMessage().contains("missing"));
      assertTrue(error.getMessage().contains("first"));
    } finally {
      if (previous == null) {
        System.clearProperty("minecheck.tests");
      } else {
        System.setProperty("minecheck.tests", previous);
      }
    }
  }
}
