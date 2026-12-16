package net.minecheck.loader.legacyfabric;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecheck.common.config.GameWindowPolicy;
import net.minecheck.common.screenshot.Digests;
import net.minecheck.common.screenshot.ScreenshotProfile;
import net.minecheck.platform.api.BlockInfo;
import net.minecheck.platform.api.BlockPosition;
import net.minecheck.platform.api.CameraPlatform;
import net.minecheck.platform.api.ClientPlatform;
import net.minecheck.platform.api.CreateWorldOptions;
import net.minecheck.platform.api.EntityInfo;
import net.minecheck.platform.api.InjectedInput;
import net.minecheck.platform.api.PlayerInfo;
import net.minecheck.platform.api.ScreenshotRequest;
import net.minecheck.platform.api.SlotInfo;
import net.minecheck.platform.api.ViewWindow;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.level.LevelGeneratorType;
import net.minecraft.world.level.LevelInfo;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
//? if 1.4.7 {
import net.minecheck.platform.api.ClientPlatformBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ingame.SurvivalInventoryScreen;
import net.minecraft.client.network.ClientLoopbackPlayNetworkHandler;
import net.minecraft.entity.player.ControllablePlayerEntity;
import net.minecraft.network.Connection;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
//?}
//? if 1.7.10 {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.screen.ingame.SurvivalInventoryScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.util.Window;
import net.minecraft.entity.player.ControllablePlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
//?}
//? if 1.8 {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.util.Window;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
//?}
//? if 1.8.8 || 1.8.9 {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.util.Window;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
//?}
//? if 1.9.4 {
import net.minecraft.block.Blocks;
import net.minecraft.block.StructureBlock;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.util.Window;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.Structure;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
//?}
//? if 1.10.2 || 1.11.2 {
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.util.Window;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
//?}
//? if 1.12.2 {
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StructureBlock;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.util.Window;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.Structure;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.ItemAction;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
//?}
/**
 * The client-side half of the Legacy Fabric platform.
 *
 * <p>It is a port of the Forge 1.12.2 platform onto this line's names, with two differences the
 * loader forces: there is no client-setup event and no key-binding registry, so the camera's toggle
 * is polled rather than registered, and there is no event bus, so the input and sound hooks are
 * mixins. Every user-visible behaviour — world entry, input, commands, screens, slots, captures —
 * is the same, which is what the shared suites check.
 */
  /** Client ticks between frames pushed to the view window (~10 fps at 20 ticks a second). */
  /**
   * How long a scripted rotation stays authoritative.
   *
   * <p>A teleport is answered by the server with the rotation it holds, which is the old one when
   * the script turned after sending the command, so the client's own fields can be put back a tick
   * later. Two seconds covers that round trip, and a script that looks and then raycasts in the
   * same breath reads what it asked for.
   */
  /** The rotation a script last asked for, and the ticks it remains authoritative. */
  /** Set once this line's pause-on-focus-loss has been turned off for the run. */
  /** Set once the window handling has been settled (or the config said not to). */
  /** Set by {@link #leaveWorld()} and applied by the client tick. */
  /** The options a {@code createWorld} call asked for, applied once the server exists. */
  /** Ticks still to elapse before a reload is reported settled; negative when none is pending. */
  /** Frames the client has finished drawing, counted by the loader's frame hook. */
  /** The frame at which the pending capture cleared the chat, in {@link #DRAWN_FRAMES} terms. */
  /** GL_RENDERER of the client, recorded in profile.json so renderer drift is diagnosable. */
  /**
   * Encode/write thread for captures: the GL readback stays on the render thread, but the crop, the
   * PNG encode and the file write do not.
   */
  /** The running client, or {@code null} before one exists. */
  /** Records that the client finished drawing a frame. */
  /** The thread the client ticks and draws on, learned from the tick and frame hooks. */
  /**
   * Marks the calling thread as the client's.
   *
   * <p>Needed because this line has no {@code isOnThread} and the client is not itself a thread to
   * compare against. The tick hook is the reliable caller: the frame hook only fires once the
   * renderer is up, and a leave or quit before the first frame would otherwise never apply.
   */
  /** Key bindings are a client concern; the entrypoint calls this on the first client tick. */
  /** Turns off this line's pause-on-focus-loss, which a headless run would otherwise trip. */
  /** Reports the one window difference this line has: LWJGL 2 cannot hide a window. */
  /** Work handed over from the engine's thread, run by the client tick. */
  /**
   * Runs the work queued by {@link #onClientThread}, on the client thread.
   *
   * <p>Called at the head of the client tick, which is the one place the render thread's GL context
   * is current: world creation, connection screens and command dispatch all touch it.
   */
  /** Applies a scripted rotation and keeps it authoritative for the next few ticks. */
      // This line has no public task queue; the client tick is where the render thread's context
      // is current, so work from any other thread waits for it there.
  /**
   * Runs {@code action} on the client thread and waits for its answer.
   *
   * <p>Screen state is written by the client thread and read by the script thread, and the fields
   * are not volatile, so a direct read can see a screen that is not there yet (or one that has just
   * been closed) and answer zero slots. Waiting for the tick that owns the state makes the answer
   * the one a player looking at the screen would get.
   */
    // A latch rather than a future: on Java 7 JvmDowngrader rewrites `CompletableFuture` to a stub
    // that only carries the static factories, so `new CompletableFuture<>()` does not survive the
    // downgrade.
  // ------------------------------------------------------------ resource reload
  /** Runs this line's resource reload, which is private in 604. */
  // ------------------------------------------------------------ world entry
  /**
   * The worlds under the game's own {@code saves/}, which is where {@code joinLocalWorld} looks for
   * a world and where a script creates them.
   */
  // ------------------------------------------------------------ checkpoints
  /** The integrated server's overworld, or null before a world is hosted. */
  /**
   * Hands {@code action} to the server thread, where the hosted world lives.
   *
   * <p>A checkpoint capture or restore reads and writes world state the server thread owns: chunks,
   * block updates, entities, and in the same tick the player the server moves. Done from the client
   * thread it races that tick - a restore lands in the world while its block updates are dropped,
   * and the distance manager can be mid-move of the player's section. These servers have no
   * executor to hop with, so this reuses the hand-off the server platform already has.
   */
  /**
   * The lists 1.4.7 reads through its first element without checking: a tag that carries none is
   * read as an empty list, which throws before the player is restored.
   */
  /**
   * The player's NBT as text that reads back exactly: 1.4.7 answers {@code toString} with a tag
   * count, not SNBT, so the tag's own bytes are hex-encoded here.
   */
      // The fixture reads the block back by id, so a helper that could not build its tile says
      // what the world holds at that spot.
    // The world this run owns, not the copy the client is sent: a restore writes the server's
    // clock and is read back in the same phase, while the client's copy arrives on its next sync.
    // The world this run owns is set directly: this line's `time set` is answered by a command
    // manager that keeps its own copy, so the world a checkpoint reads back never saw it.
  /**
   * Queues a command on the integrated server this client hosts, and reports whether there was one
   * to queue it on. A client playing on somebody else's server owns neither the time nor the
   * weather, so it answers false rather than pretending the change happened.
   */
    // Deliberately not a scheduled task: the teardown queues a client task and waits for it, so a
    // leave that ran inside that queue waited for itself. The tick hook applies it instead.
  /** Applies a pending {@link #leaveWorld()} from the client tick, outside the task queue. */
    // A held clock parks the server thread, and the teardown waits for that thread to finish — so
    // the clock is released first. Left held, the leave deadlocked the client in the integrated
    // server's own shutdown, which is the one state a script cannot wait its way out of.
    // Only for a server this client does not own. On an integrated world the disconnect below
    // stops the server itself; calling stop directly from this thread waits on a task the same
    // thread has to drain.
    // What vanilla's own "Save and Quit to Title" does: it drops the world and stops an integrated
    // server through the client's own connection path.
  /** Set by {@link #quit()} and applied from the client tick. */
    // Applied from the tick, like a leave: the teardown queues a client task and waits for it, so a
    // quit that ran inside that queue waited for itself.
  /**
   * Applies a pending {@link #quit()} from the client tick.
   *
   * <p>Dropping the world is what makes the integrated server write it. Clearing the client's
   * running flag on its own left the save to a shutdown the process outran: the staged world held
   * region files with no marker chunk in them, so the handoff server generated a world of its own
   * and never saw the block the client had placed.
   */
    // A held clock parks the server thread, and the save runs there.
          // Written here rather than left to the shutdown save: that pass only takes the chunks it
          // happens to unload, and the chunk a script just wrote stays loaded, so the marker was
          // never on disk to hand over.
      // Vanilla's own "Save and Quit to Title": dropping the world through the client's connection
      // path is what makes the integrated server write its chunks before it stops.
      // The chunks were written above, so there is nothing left to wait for: on this line the
      // integrated server ticks on the client thread itself, and waiting here for it to stop would
      // wait for the thread that is doing the waiting.
  /**
   * Drains this line's threaded chunk writes after the world has been saved.
   *
   * <p>Its chunk storage only queues a write ({@code save()} on it does nothing) and a save thread
   * drains the queue a chunk at a time. Quitting stops that thread, so a chunk a script just wrote
   * stayed queued and the save handed to another process had no trace of it.
   */
                // One queued chunk per call, until the queue is empty.
    // Standing, too: this line puts the player a couple of blocks above the surface while the
    // client starts the integrated world, and a script that read its position before the fall had
    // finished saw a height no block under it agreed with. `onGround` is the settled state every
    // later line reaches before its world is called ready.
  /** The play handler's connection, found by type: the field name is mapping-dependent. */
  // ------------------------------------------------------------ input
    // This line has no hotbar key bindings: the client reads the number keys straight from the
    // keyboard event, so the press the API promises is the slot change itself.
    // The inventory is opened by `wasPressed()` on this line, and a down/up pair synthesized in
    // one tick is consumed before the vanilla tick reads it. The API promises the player's
    // inventory, so it is opened directly instead of betting on the press being observed.
              // The same key closes an open container: this line's client closes it from its own
              // key handling rather than the screen's, so the close belongs here as well. The
              // screen
              // may not be the one opened below — a creative player's inventory opens as the
              // creative screen — and every container answers the inventory key the same way.
                    // A real press reaches the open screen, not the world bindings: this line
                    // closes a container from the screen's own key handler.
                      // The screen handled the key and closed itself.
                    // Escape and the inventory key close a screen from the client's own key
                    // handling on this line, not from the screen's: without this a container that
                    // ignored the key stayed up, and every press meant for the world was spent as
                    // a slot click instead.
                    // Enter on the chat screen is the same story, and the submission has to be
                    // made here too: the screen keeps the field, but sending it is the client's
                    // job, so closing without it dropped the command the script had just typed.
                        // A typed command goes through the same rewrite as a scripted one: `@s` and
                        // `/fill` are not syntax this line has, wherever the command came from.
  /**
   * Resolves a script key name: a binding id ({@code key.jump}) through the client's bindings, or a
   * key name ({@code F3}) through LWJGL.
   */
  /** The hotbar slot a {@code key.hotbar.N} press selects, or {@code -1} for any other key. */
      // LWJGL calls the key RETURN, so a script's "enter" would otherwise resolve to nothing.
  /** The key code of the client's own inventory binding, or {@code -1} when it cannot be read. */
  /** Every binding the options object holds, whether a single field or an array of them. */
          // A field this module cannot read is simply not a candidate.
  // ------------------------------------------------------------ player and look
          // The feet, from the bounding box: this line's y field sits an eye height above them (see
          // LegacyEntitySpace).
  /**
   * The player's dimension as a registry-style id.
   *
   * <p>Read from the entity's dimension number rather than from the dimension object: this line's
   * {@code Dimension} carries no name of its own, while the number is what the whole 1.12.2 world
   * model is keyed by.
   */
      // Unreadable: fall through to the overworld, which is where every suite runs.
          // This line's own mouse-over is refreshed by the frame loop, and a script asks right
          // after
          // it turned the player — before the next frame — so the pick is made here, from the look
          // the player has now, at the reach vanilla gives the crosshair.
  /** The unit vector a player is looking along; this line has no accessor for it. */
    // The same rule as getBlock: the world this run owns is the one a restore spawns into.
      // Scoreboard tags are server-side data on this line: the set is empty client-side, which is
      // a faithful copy of what the client actually knows.
  /** The 1.13-style id of a client-side entity, from this line's CamelCase type name. */
  // ------------------------------------------------------------ commands and use
    // `@s` and `/fill` are 1.8 syntax, so a command that uses either becomes the commands this
    // line has — possibly more than one — before it goes anywhere.
    // This line's integrated server ticks on the client thread, so the command runs there: the
    // newer lines' `submit` has no equivalent here, and the world is only safe to touch on that
    // thread.
  /** One command on the integrated server, through the shim first. */
        // This line's `/kill` takes a player's name, so a selector is answered from the world.
    // This line has one hand and an int side: the held stack and the side the hit reports are what
    // the item's use-on-block callback takes.
  // ------------------------------------------------------------ GUI
    // A press alone leaves the button down: this line runs a button's action on release, so the
    // screen is given the whole click the way a real one arrives.
  /** Every button the screen holds, read out of its own fields by element type. */
          // A field this module cannot read is simply not a candidate.
  /** A button's displayed text, whichever accessor this mapping has. */
      // Fall through to the field.
        // This line's buttons keep their label in a plain String field (`message`), while the
        // newer lines hold a Text; both are read, and only the label-looking names are trusted so
        // an unrelated string field cannot answer as the label.
          // A field this module cannot read is simply not a candidate.
  /** An int field a mapping may keep private (a widget's own size, for one). */
        // The field lives further up, or this mapping does not have it.
  /** A boolean field a mapping may keep private (a widget's visibility, for one). */
        // The field lives further up, or this mapping does not have it.
    // A widget whose visibility cannot be read is treated as visible, which is the answer that
    // keeps typing into it possible.
  /** A text's plain content, whichever accessor this mapping has. */
        // Try the next accessor.
      // Screens that own their text editing have no field — the sign editor is one — so the
      // characters are dispatched at the screen instead.
  /** The screen's focused text field, or its first visible one when none is focused. */
          // A field this module cannot read is simply not a candidate.
  /** Invokes a protected {@link Screen} hook, answering whether it reported success. */
  /**
   * The click mode as this line numbers it: 1.7.10's slot click takes the mode as an int and has no
   * {@code ItemAction} enum, and the numbers are the wire values the protocol has always used.
   */
    // Matched by class name: the class names differ per mapping, and the id space is shared with
    // the other lines, so the portable form is a name match.
    // A container screen is put on screen before the server's slot sync reaches it, so the first
    // read of a just-opened screen is an empty list. A container always has slots, so an empty one
    // is a screen that is still arriving and is waited for here rather than reported as empty.
              // This line's stack has a count field and no emptiness test, and an empty slot holds
              // null.
              // Its registry answers a name string here, not an identifier.
  // ------------------------------------------------------------ world reads
    // A run that owns a world is read from that world: a restore writes it directly and the
    // client's copy arrives later, so a script asking what is there would race it.
    // No block states here: the block, placed with its metadata, is what the newer lines' state
    // resolves to, and the id a script reads is the block's own.
      // This line writes a block entity's NBT into a compound and answers nothing.
  /**
   * The hosted world's own view of the block, read on the server thread — see {@link
   * net.minecheck.platform.api.ClientPlatform#getServerBlock}.
   */
  /**
   * The hosted world's view of the block in {@code dimension}, or in the overworld when it is
   * {@code null} - see {@link
   * net.minecheck.platform.api.ClientPlatform#getServerBlock(BlockPosition, String)}. The client's
   * own copy only holds the dimension the player is in, so a read of any other one has an answer
   * only through the server this client hosts.
   */
    // This line's top position of a column is already the first air block above the surface — the
    // height a player standing there stands at — so it is returned as it is, matching the server
    // platform and the newer lines' MOTION_BLOCKING read.
    // This line has no column-top query: the column is scanned down from the build limit and the
    // first block that is not air is the surface, whose height is one above it.
  // ------------------------------------------------------------ clock and render
      // Remote server: no authoritative value in this process.
  /** Applies the rules and difficulty a {@code createWorld} call asked for. */
    // No insomnia rule to set: 1.12.2 has no such game rule (it arrives in 1.15).
        // 1.7.10 predates spectator mode; adventure is the closest mode it has — no flight and no
        // ability to place blocks, which is what a spectator fixture relies on.
  /** Set once the pinned tick tracker is installed, or once installation has been given up on. */
  // ------------------------------------------------------------ captures
  /**
   * Reads the main framebuffer into ARGB pixels, top row first.
   *
   * <p>This line has no {@code RenderTarget}/{@code NativeImage} pair to delegate to, so the
   * readback is done here: bind the framebuffer, {@code glReadPixels} the RGBA bytes, then repack
   * them (GL's origin is the bottom-left).
   */
    // 1.4.7 draws straight to the default framebuffer: there is no render target to bind, so the
    // readback is of framebuffer 0 at the window's size.
  /** One attempt at a capture, on the client thread. */
      // Vanilla's auto scale: the largest factor whose GUI still fits a 320x240 layout.
  /** Crops, downscales and digests the capture in memory — off the client thread. */
  /** Encodes a frame captured in memory and writes it — off the client thread. */
  /** Crops, downscales, PNG-encodes and writes the capture — all off the client thread. */
  /** Encodes packed ARGB pixels as a PNG and reports the file through {@code request}. */
  /**
   * Translates a GLFW key code (what {@link ViewWindow} hands over) into the LWJGL 2 key name
   * {@link Keyboard} indexes by.
   */
//? if 1.4.7 {
public final class LegacyFabricClientPlatform extends ClientPlatformBase {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int VIEW_WINDOW_TICK_INTERVAL = 2;

  private static final int SCRIPTED_LOOK_TICKS = 40;

  private static volatile float scriptedPitch;

  private static volatile float scriptedYaw;

  private static volatile int scriptedLookTicks;

  private final LegacyFabricCameraPlatform cameraPlatform;
  private final Path configDir;

  private boolean unfocusedPlayAllowed;

  private boolean windowSettled;

  private volatile boolean leaveRequested;

  private volatile CreateWorldOptions pendingWorldOptions;

  private volatile int reloadTicksRemaining = -1;

  private volatile boolean vanillaCameraRestored;

  private volatile ViewWindow viewWindow;

  private int viewWindowTicks;

  private static final java.util.concurrent.atomic.AtomicLong DRAWN_FRAMES =
      new java.util.concurrent.atomic.AtomicLong();

  private long chatClearedAtFrame;

  private static volatile String screenshotRenderer;

  private static final java.util.concurrent.ExecutorService SCREENSHOT_WRITER =
      java.util.concurrent.Executors.newSingleThreadExecutor(
          r -> {
            Thread t = new Thread(r, "Minecheck-screenshot");
            t.setDaemon(true);
            return t;
          });

  LegacyFabricClientPlatform(Path configDir) {
    this.configDir = configDir;
    this.cameraPlatform = new LegacyFabricCameraPlatform(configDir);
  }

  public static Minecraft client() {
    return Minecraft.getMinecraft();
  }

  private static Minecraft mc() {
    return Minecraft.getMinecraft();
  }

  public static void notifyFrameDrawn() {
    markClientThread();
    DRAWN_FRAMES.incrementAndGet();
  }

  private static volatile Thread clientThread;

  static void markClientThread() {
    clientThread = Thread.currentThread();
  }

  private static boolean isClientThread() {
    return clientThread == Thread.currentThread();
  }

  @Override
  public CameraPlatform camera() {
    return cameraPlatform;
  }

  void installCameraBindings() {
    cameraPlatform.registerBindings();
  }

  void allowUnfocusedPlay() {
    if (unfocusedPlayAllowed) {
      return;
    }
    mc().options.pauseOnLostFocus = false;
    unfocusedPlayAllowed = true;
  }

  void hideWindowIfConfigured() {
    if (windowSettled) {
      return;
    }
    windowSettled = true;
    if (!GameWindowPolicy.hide(configDir)) {
      return;
    }
    LOG.warning(
        "Minecheck: hideGameWindow is on, but 1.7.10's LWJGL 2 has no hidden window — the game"
            + " window stays mapped (pause-on-focus-loss is still off)");
  }

  private static final java.util.Queue<Runnable> CLIENT_TASKS =
      new java.util.concurrent.ConcurrentLinkedQueue<>();

  static void drainClientTasks() {
    Runnable task;
    while ((task = CLIENT_TASKS.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.log(Level.WARNING, "Minecheck: a queued client action failed", e);
      }
    }
    if (scriptedLookTicks > 0) {
      Minecraft client = mc();
      if (client != null && client.playerEntity != null) {
        client.playerEntity.pitch = scriptedPitch;
        client.playerEntity.yaw = scriptedYaw;
      }
      scriptedLookTicks--;
    }
  }

  private static void applyScriptedLook(ControllablePlayerEntity player, float pitch, float yaw) {
    scriptedPitch = pitch;
    scriptedYaw = yaw;
    scriptedLookTicks = SCRIPTED_LOOK_TICKS;
    if (player != null) {
      player.pitch = pitch;
      player.yaw = yaw;
    }
  }

  private static void onClientThread(Runnable r) {
    Minecraft client = mc();
    if (client == null) {
      return;
    }
    if (isClientThread()) {
      r.run();
    } else {
      CLIENT_TASKS.add(r);
    }
  }

  private static <T> T onClientThreadAndWait(java.util.function.Supplier<T> action) {
    Minecraft client = mc();
    if (client == null) {
      return null;
    }
    if (isClientThread()) {
      return action.get();
    }
    Object[] value = new Object[1];
    Throwable[] failure = new Throwable[1];
    java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
    CLIENT_TASKS.add(
        () -> {
          try {
            value[0] = action.get();
          } catch (Throwable t) {
            failure[0] = t;
          } finally {
            done.countDown();
          }
        });
    try {
      if (!done.await(10, java.util.concurrent.TimeUnit.SECONDS)) {
        throw new IllegalStateException("the client did not reach the screen read in time");
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("interrupted while waiting for the client", e);
    }
    Throwable cause = failure[0];
    if (cause != null) {
      if (cause instanceof RuntimeException) {
        throw (RuntimeException) cause;
      }
      if (cause instanceof Error) {
        throw (Error) cause;
      }
      throw new IllegalStateException(cause);
    }
    @SuppressWarnings("unchecked")
    T result = (T) value[0];
    return result;
  }

  @Override
  public void runOnClientThread(Runnable action) {
    onClientThread(action);
  }


  private static void forceResourceReload() {
    try {
      Method reload = Minecraft.class.getDeclaredMethod("forceReload");
      reload.setAccessible(true);
      reload.invoke(mc());
    } catch (ReflectiveOperationException e) {
      LOG.log(Level.WARNING, "Minecheck: could not reload resources", e);
    }
  }

  @Override
  public void reloadResources() {
    onClientThread(
        () -> {
          forceResourceReload();
          reloadTicksRemaining = 2;
        });
  }

  @Override
  public boolean isResourceReloadSettled() {
    return reloadTicksRemaining <= 0;
  }


  @Override
  public net.minecheck.platform.api.WorldStorage worlds() {
    return new net.minecheck.common.world.SavesWorldStorage(
        mc().runDirectory.toPath().resolve("saves"));
  }


  private static net.minecraft.server.world.ServerWorld checkpointWorld() {
    IntegratedServer server = Minecraft.getMinecraft().getServer();
    if (server == null || server.worlds.length == 0) {
      return null;
    }
    return server.worlds[0];
  }

  @Override
  public Path worldDirectory() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return null;
    }
    java.io.File levelDat = level.getSaveHandler().getDataFile("level.dat");
    java.io.File dir = levelDat == null ? null : levelDat.getParentFile();
    return dir == null ? null : dir.toPath();
  }

  private <T> T onServerThread(java.util.function.Supplier<T> action) {
    LegacyFabricServerPlatform platform = LegacyFabricServerPlatform.current();
    if (platform == null || mc().getServer() == null) {
      return action.get();
    }
    return platform.onServerThread(action);
  }

  @Override
  public String playerNbt() {
    return onServerThread(() -> playerNbtNow());
  }

  private String playerNbtNow() {
    ServerPlayerEntity player = serverPlayer();
    if (player == null) {
      return null;
    }
    NbtCompound tag = new NbtCompound();
    player.saveToNbt(tag);
    return encodeNbt(tag);
  }

  private static NbtCompound completeTag(NbtCompound tag, ServerPlayerEntity player) {
    if (!tag.contains("Pos")) {
      net.minecraft.nbt.NbtList pos = new net.minecraft.nbt.NbtList();
      pos.addItem(new net.minecraft.nbt.NbtDouble("", player.x));
      pos.addItem(new net.minecraft.nbt.NbtDouble("", player.y));
      pos.addItem(new net.minecraft.nbt.NbtDouble("", player.z));
      tag.put("Pos", pos);
    }
    if (!tag.contains("Motion")) {
      net.minecraft.nbt.NbtList motion = new net.minecraft.nbt.NbtList();
      motion.addItem(new net.minecraft.nbt.NbtDouble("", 0.0));
      motion.addItem(new net.minecraft.nbt.NbtDouble("", 0.0));
      motion.addItem(new net.minecraft.nbt.NbtDouble("", 0.0));
      tag.put("Motion", motion);
    }
    if (!tag.contains("Rotation")) {
      net.minecraft.nbt.NbtList rotation = new net.minecraft.nbt.NbtList();
      rotation.addItem(new net.minecraft.nbt.NbtFloat("", player.yaw));
      rotation.addItem(new net.minecraft.nbt.NbtFloat("", player.pitch));
      tag.put("Rotation", rotation);
    }
    return tag;
  }

  private static String encodeNbt(NbtCompound tag) {
    try {
      java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
      net.minecraft.nbt.NbtIo.writeCompressed(tag, bytes);
      StringBuilder text = new StringBuilder("nbt:");
      for (byte b : bytes.toByteArray()) {
        text.append(Character.forDigit((b >> 4) & 0xF, 16));
        text.append(Character.forDigit(b & 0xF, 16));
      }
      return text.toString();
    } catch (Exception e) {
      throw new IllegalStateException("could not read the player's NBT", e);
    }
  }

  private static NbtCompound decodeNbt(String text) {
    byte[] bytes = new byte[(text.length() - 4) / 2];
    for (int i = 0; i < bytes.length; i++) {
      int at = 4 + i * 2;
      bytes[i] =
          (byte)
              ((Character.digit(text.charAt(at), 16) << 4)
                  | Character.digit(text.charAt(at + 1), 16));
    }
    return net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(bytes));
  }

  @Override
  public boolean restorePlayerNbt(String snbt) {
    return onServerThread(() -> restorePlayerNbtNow(snbt));
  }

  private boolean restorePlayerNbtNow(String snbt) {
    ServerPlayerEntity player = serverPlayer();
    if (player == null || snbt == null) {
      return false;
    }
    try {
      NbtCompound tag =
          snbt.startsWith("nbt:")
              ? decodeNbt(snbt)
              : net.minecheck.loader.legacyfabric.structure.LegacySnbt.parse(snbt);
      player.fromNbt(completeTag(tag, player));
      net.minecraft.nbt.NbtList pos = tag.getList("Pos");
      if (pos.size() == 3) {
        player.updatePosition(
            ((net.minecraft.nbt.NbtDouble) pos.getItem(0)).value,
            ((net.minecraft.nbt.NbtDouble) pos.getItem(1)).value,
            ((net.minecraft.nbt.NbtDouble) pos.getItem(2)).value);
      }
      return true;
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not restore player NBT: " + e, e);
      return false;
    }
  }

  private static ServerPlayerEntity serverPlayer() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    Minecraft client = Minecraft.getMinecraft();
    if (level == null || client.playerEntity == null) {
      return null;
    }
    return level.getServer().getPlayerManager().getPlayer(client.playerEntity.username);
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return java.util.Collections.emptyMap();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<String, String>();
    net.minecraft.world.GameRuleManager rules = level.getGameRules();
    for (String rule : rules.method_4670()) {
      out.put(rule, rules.getString(rule));
    }
    return out;
  }

  @Override
  public boolean setGameRule(String name, String value) {
    return integratedCommand("gamerule " + name + " " + value);
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    return onServerThread(() -> captureStructureNow(x, y, z, sizeX, sizeY, sizeZ, ignoreEntities));
  }

  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return null;
    }
    NbtCompound tag =
        net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.capture(
            level, x, y, z, sizeX, sizeY, sizeZ, ignoreEntities);
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    return onServerThread(() -> placeStructureNow(x, y, z, structure));
  }

  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null || structure == null) {
      return false;
    }
    try {
      NbtCompound tag =
          net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      return net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.place(
          level, x, y, z, tag);
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  @Override
  public boolean configureStructureBlock(
      int x,
      int y,
      int z,
      String name,
      int sizeX,
      int sizeY,
      int sizeZ,
      int offsetX,
      boolean ignoreEntities,
      String mode,
      boolean showBoundingBox) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    level.method_3673(
        x, y, z, net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.BLOCK_ID, 3);
    net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
        net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(level, x, y, z);
    if (tile == null) {
      LOG.warning(
          "Minecheck: no structure block entity at "
              + x
              + ","
              + y
              + ","
              + z
              + " — the world holds block id "
              + level.getBlock(x, y, z));
      return false;
    }
    tile.configure(name, sizeX, sizeY, sizeZ, offsetX, ignoreEntities, mode, showBoundingBox);
    LOG.info(
        "Minecheck: the structure block helper is at "
            + x
            + ","
            + y
            + ","
            + z
            + " and reads "
            + net.minecheck.loader.legacyfabric.LegacyFabricNames.blockId(
                net.minecraft.block.Block.BLOCKS[level.getBlock(x, y, z)]));
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
        net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(level, x, y, z);
    return tile != null && tile.save();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
        net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(level, x, y, z);
    return tile != null && tile.load();
  }

  @Override
  public Long worldTime() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level != null) {
      return level.getTimeOfDay();
    }
    Minecraft client = mc();
    return client.world == null ? null : client.world.getTimeOfDay();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      LOG.warning("Minecheck: no owned world to set the time of day in");
      return integratedCommand("time set " + ticks);
    }
    level.setTimeOfDay(ticks);
    LOG.info("Minecheck: the world time is set to " + ticks + " and reads " + level.getTimeOfDay());
    return true;
  }

  @Override
  public String weather() {
    Minecraft client = mc();
    if (client.world == null) {
      return null;
    }
    if (client.world.isThundering()) {
      return "thunder";
    }
    return client.world.isRaining() ? "rain" : "clear";
  }

  @Override
  public boolean setWeather(String weather) {
    return integratedCommand("weather " + weather);
  }

  private boolean integratedCommand(String command) {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    ((net.minecraft.server.command.CommandRegistry) server.getCommandManager())
        .executeCommand(server, command);
    return true;
  }

  @Override
  public void joinLocalWorld(String worldName) {
    File save = new File(new File(mc().runDirectory, "saves"), worldName + "/level.dat");
    if (!save.isFile()) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () ->
            mc().method_2935(
                    worldName,
                    worldName,
                    new LevelInfo(
                        0L, GameMode.SURVIVAL, false, false, LevelGeneratorType.DEFAULT)));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    LevelInfo info =
        new LevelInfo(
            options.seed(),
            gameMode(options.gamemode()),
            options.structures(),
            false,
            LevelGeneratorType.FLAT);
    info.setGeneratorOptions(LegacyFlatWorldSettings.declaration());
    if (options.allowCheats()) {
      info.enableCommands();
    }
    pendingWorldOptions = options;
    onClientThread(() -> mc().method_2935(options.name(), options.name(), info));
  }

  @Override
  public void joinServer(String address) {
    String host = address;
    int port = 25565;
    int colon = address.lastIndexOf(':');
    if (colon > 0 && address.indexOf(']') < colon) {
      host = address.substring(0, colon);
      try {
        port = Integer.parseInt(address.substring(colon + 1));
      } catch (NumberFormatException e) {
        throw new IllegalArgumentException("invalid server port in: " + address, e);
      }
    }
    String finalHost = host;
    int finalPort = port;
    onClientThread(
        () -> {
          Minecraft client = mc();
          client.openScreen(new ConnectScreen(client, finalHost, finalPort));
          LOG.info(String.format("joinServer: ConnectScreen(%s:%s)", finalHost, finalPort));
        });
  }

  @Override
  public void leaveWorld() {
    leaveRequested = true;
  }

  void applyPendingLeave() {
    if (!leaveRequested) {
      return;
    }
    Minecraft client = mc();
    if (!isClientThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    leaveRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    client.connect(null);
    client.openScreen(new TitleScreen());
  }

  private volatile boolean quitRequested;

  @Override
  public void quit() {
    quitRequested = true;
  }

  void applyPendingQuit() {
    if (!quitRequested) {
      return;
    }
    Minecraft client = mc();
    if (!isClientThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    quitRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null && client.isIntegratedServerRunning()) {
      net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
      if (server != null) {
        for (net.minecraft.server.world.ServerWorld world : server.worlds) {
          if (world == null) {
            continue;
          }
          world.getChunkProvider().saveChunks(true, null);
        }
        drainChunkWrites(client, server);
      }
      client.connect(null);
      client.openScreen(new TitleScreen());
    }
    client.scheduleStop();
  }

  private static void drainChunkWrites(
      Minecraft client, net.minecraft.server.MinecraftServer server) {
    for (net.minecraft.server.world.ServerWorld world : server.worlds) {
      if (world == null) {
        continue;
      }
      try {
        for (Class<?> type = world.getChunkProvider().getClass();
            type != null;
            type = type.getSuperclass()) {
          for (Field field : type.getDeclaredFields()) {
            if (!net.minecraft.world.chunk.ChunkStorage.class.isAssignableFrom(field.getType())) {
              continue;
            }
            field.setAccessible(true);
            Object storage = field.get(world.getChunkProvider());
            if (storage instanceof net.minecraft.world.chunk.ThreadedAnvilChunkStorage) {
              net.minecraft.world.chunk.ThreadedAnvilChunkStorage threaded =
                  (net.minecraft.world.chunk.ThreadedAnvilChunkStorage) storage;
              while (threaded.saveNextChunk()) {
              }
            }
          }
        }
      } catch (IllegalAccessException | RuntimeException e) {
        LOG.warning("Minecheck: could not drain the chunk writes: " + e);
      }
    }
  }

  @Override
  public boolean isInWorld() {
    return mc().playerEntity != null && mc().world != null;
  }

  @Override
  public boolean isWorldReady() {
    ControllablePlayerEntity player = mc().playerEntity;
    return player != null && mc().currentScreen == null && player.onGround;
  }

  @Override
  public boolean isOnTitleScreen() {
    return mc().currentScreen instanceof TitleScreen;
  }

  @Override
  public boolean isConnecting() {
    return mc().currentScreen instanceof ConnectScreen;
  }

  @Override
  public boolean isLoggingIn() {
    Minecraft client = mc();
    if (client.playerEntity != null) {
      return false;
    }
    ClientLoopbackPlayNetworkHandler handler = client.method_2960();
    if (handler == null) {
      return false;
    }
    return handler != null;
  }

  private static Connection connectionOf(ClientLoopbackPlayNetworkHandler handler) {
    for (Class<?> type = handler.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (Connection.class.isAssignableFrom(field.getType())) {
          try {
            field.setAccessible(true);
            return (Connection) field.get(handler);
          } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
          }
        }
      }
    }
    return null;
  }

  @Override
  public boolean isConnectFailed() {
    return mc().currentScreen instanceof DisconnectedScreen;
  }

  @Override
  public boolean isBootComplete() {
    return true;
  }

  @Override
  public float worldLoadProgress() {
    return -1f;
  }

  @Override
  public boolean isWorldGenSettled() {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      LOG.warning("worldGenSettled: not in a local/integrated world; treating as settled");
      return true;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      LOG.warning("worldGenSettled: no overworld loaded; treating as settled");
      return true;
    }
    BlockPos spawn = overworld.getWorldSpawnPos();
    return overworld.getChunkProvider().chunkExists(spawn.x >> 4, spawn.z >> 4);
  }


  @Override
  public boolean keyDown(String key) {
    int hotbar = hotbarSlotIndex(key);
    if (hotbar >= 0) {
      onClientThread(
          () -> {
            ControllablePlayerEntity player = mc().playerEntity;
            if (player != null) {
              player.inventory.selectedSlot = hotbar;
            }
          });
      return true;
    }
    int code = resolveKey(key);
    if (code == Keyboard.KEY_NONE) {
      return false;
    }
    if ("key.inventory".equals(key) && mc().playerEntity != null) {
      onClientThread(
          () -> {
            ControllablePlayerEntity player = mc().playerEntity;
            if (player == null) {
              return;
            }
            if (mc().currentScreen instanceof HandledScreen) {
              mc().openScreen(null);
            } else {
              mc().openScreen(new SurvivalInventoryScreen(player));
            }
          });
      return true;
    }
    onClientThread(
        () ->
            InjectedInput.run(
                () -> {
                  Screen screen = mc().currentScreen;
                  if (screen != null) {
                    invokeScreen(
                        screen, "keyPressed", new Class<?>[] {char.class, int.class}, 0, code);
                    if (mc().currentScreen != screen) {
                      return;
                    }
                    if (code == Keyboard.KEY_ESCAPE || code == inventoryKeyCode()) {
                      mc().openScreen(null);
                      return;
                    }
                    if (code == Keyboard.KEY_RETURN && screen instanceof ChatScreen) {
                      TextFieldWidget field = findTextField(screen);
                      String text = field == null ? "" : field.getText();
                      if (!text.isEmpty()
                          && mc().playerEntity != null
                          && mc().method_2960() != null) {
                        ControllablePlayerEntity player = mc().playerEntity;
                        for (String line :
                            text.startsWith("/")
                                ? LegacyCommandShim.expandForLegacy(
                                    text.substring(1),
                                    player.username,
                                    player.x,
                                    LegacyEntitySpace.feetY(player),
                                    player.z)
                                : java.util.Collections.singletonList(text)) {
                          mc().method_2960()
                              .sendPacket(
                                  new ChatMessageS2CPacket(line.equals(text) ? line : "/" + line));
                        }
                      }
                      mc().openScreen(null);
                    }
                    return;
                  }
                  pressKeyCode(code, true);
                }));
    return true;
  }

  @Override
  public void keyUp(String key) {
    int code = resolveKey(key);
    if (code != Keyboard.KEY_NONE) {
      onClientThread(() -> InjectedInput.run(() -> pressKeyCode(code, false)));
    }
  }

  private static void pressKeyCode(int code, boolean down) {
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  private static void pressMouseCode(int button, boolean down) {
    int code = -100 + button;
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  @Override
  public boolean mouseDown(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, true)));
    return true;
  }

  @Override
  public void mouseUp(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, false)));
  }

  private static int hotbarSlotIndex(String key) {
    String prefix = "key.hotbar.";
    if (!key.startsWith(prefix)) {
      return -1;
    }
    try {
      int number = Integer.parseInt(key.substring(prefix.length()));
      return number >= 1 && number <= 9 ? number - 1 : -1;
    } catch (NumberFormatException e) {
      return -1;
    }
  }

  private static int resolveKey(String key) {
    if (key.startsWith("key.")) {
      for (KeyBinding binding : keyBindings(mc().options)) {
        if (key.equals(binding.translationKey)) {
          return binding.code;
        }
      }
      LOG.warning(String.format("keyDown: unknown binding '%s'", key));
      return Keyboard.KEY_NONE;
    }
    int code = Keyboard.getKeyIndex(key.toUpperCase(Locale.ROOT));
    if (code == Keyboard.KEY_NONE && key.equalsIgnoreCase("enter")) {
      code = Keyboard.KEY_RETURN;
    }
    if (code == Keyboard.KEY_NONE) {
      LOG.warning(String.format("keyDown: unresolvable key name '%s'", key));
    }
    return code;
  }

  private static int inventoryKeyCode() {
    for (KeyBinding binding : keyBindings(mc().options)) {
      if ("key.inventory".equals(binding.translationKey)) {
        return binding.code;
      }
    }
    return -1;
  }

  private static List<KeyBinding> keyBindings(Object options) {
    List<KeyBinding> out = new ArrayList<>();
    for (Class<?> type = options.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        try {
          field.setAccessible(true);
          Object value = field.get(options);
          if (value instanceof KeyBinding) {
            out.add((KeyBinding) value);
          } else if (value instanceof KeyBinding[]) {
            for (KeyBinding binding : (KeyBinding[]) value) {
              if (binding != null) {
                out.add(binding);
              }
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }


  @Override
  public PlayerInfo getPlayer() {
    return onClientThreadAndWait(
        () -> {
          Minecraft client = mc();
          ControllablePlayerEntity player = client.playerEntity;
          if (player == null || client.world == null) {
            return null;
          }
          return new PlayerInfo(
              player.username,
              player.x,
              LegacyEntitySpace.feetY(player),
              player.z,
              dimensionName(player));
        });
  }

  private static String dimensionName(ControllablePlayerEntity player) {
    int id = 0;
    try {
      Field field = Entity.class.getDeclaredField("dimension");
      field.setAccessible(true);
      id = field.getInt(player);
    } catch (ReflectiveOperationException | RuntimeException e) {
    }
    switch (id) {
      case -1:
        return "minecraft:the_nether";
      case 1:
        return "minecraft:the_end";
      case 0:
        return "minecraft:overworld";
      default:
        return "minecraft:dimension_" + id;
    }
  }

  @Override
  public void setLook(float pitch, float yaw) {
    scriptedPitch = pitch;
    scriptedYaw = yaw;
    scriptedLookTicks = SCRIPTED_LOOK_TICKS;
    onClientThread(() -> applyScriptedLook(mc().playerEntity, pitch, yaw));
  }

  @Override
  public void lookAt(double x, double y, double z) {
    onClientThread(
        () -> {
          ControllablePlayerEntity player = mc().playerEntity;
          if (player == null) {
            return;
          }
          double dx = x - player.x;
          double dy = y - LegacyEntitySpace.eyeY(player);
          double dz = z - player.z;
          double horizontal = Math.sqrt(dx * dx + dz * dz);
          float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
          float pitch = (float) -(Math.atan2(dy, horizontal) * 180.0 / Math.PI);
          applyScriptedLook(player, pitch, yaw);
        });
  }

  @Override
  public BlockPosition getTargetBlock(String entityName) {
    Minecraft client = mc();
    if (client.playerEntity == null
        || client.world == null
        || !client.playerEntity.username.equals(entityName)) {
      return null;
    }
    return getCrosshairBlock();
  }

  @Override
  public BlockPosition getCrosshairBlock() {
    return onClientThreadAndWait(
        () -> {
          Minecraft client = mc();
          if (client.world == null || client.playerEntity == null) {
            return null;
          }
          ControllablePlayerEntity player = client.playerEntity;
          Vec3d start = Vec3d.fromXYZ(player.x, LegacyEntitySpace.eyeY(player), player.z);
          Vec3d direction = directionOf(player);
          Vec3d end = start.offset(direction.x * 5.0, direction.y * 5.0, direction.z * 5.0);
          BlockHitResult hit = client.world.rayTrace(start, end);
          if (hit == null || hit.hitResult != HitResultType.TILE) {
            return null;
          }
          return new BlockPosition(hit.x, hit.y, hit.z);
        });
  }

  private static Vec3d directionOf(ControllablePlayerEntity player) {
    float pitchDegrees = scriptedLookTicks > 0 ? scriptedPitch : player.pitch;
    float yawDegrees = scriptedLookTicks > 0 ? scriptedYaw : player.yaw;
    float pitch = (float) Math.toRadians(pitchDegrees);
    float yaw = (float) Math.toRadians(yawDegrees);
    return Vec3d.fromXYZ(
        -Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
  }

  @Override
  public List<EntityInfo> findNearbyEntities(String type) {
    Minecraft client = mc();
    net.minecraft.world.World level = checkpointWorld();
    if (level == null) {
      level = client.world;
    }
    if (level == null) {
      return java.util.Collections.emptyList();
    }
    String typeId = type == null ? null : type.toLowerCase(Locale.ROOT);
    List<EntityInfo> out = new ArrayList<>();
    for (Object candidate : level.loadedEntities) {
      Entity entity = (Entity) candidate;
      String actual = entityTypeId(entity);
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.id,
              actual == null ? "" : actual.toString(),
              entity.x,
              entity.y,
              entity.z,
              new java.util.HashSet<>(LegacyCommandShim.tagsOf(entity))));
    }
    return java.util.Collections.unmodifiableList(out);
  }

  private static String entityTypeId(Entity entity) {
    String legacy = EntityType.getEntityName(entity);
    return legacy == null ? "minecraft:player" : LegacyFabricNbt.modernEntityId(legacy);
  }


  @Override
  public void runCommand(String command) {
    Minecraft client = mc();
    ControllablePlayerEntity player = client.playerEntity;
    if (player == null || client.method_2960() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    List<String> lines =
        LegacyCommandShim.expandForLegacy(
            LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command),
            player.username,
            player.x,
            LegacyEntitySpace.feetY(player),
            player.z);
    IntegratedServer server = client.getServer();
    ServerPlayerEntity self =
        server == null ? null : server.getPlayerManager().getPlayer(player.username);
    if (self == null) {
      for (String line : lines) {
        client.method_2960().sendPacket(new ChatMessageS2CPacket("/" + line));
      }
      return;
    }
    onClientThread(
        () -> {
          for (String line : lines) {
            runIntegratedCommand(server, self, line);
          }
        });
  }

  private static void runIntegratedCommand(
      net.minecraft.server.MinecraftServer server, ServerPlayerEntity self, String cmd) {
    net.minecraft.server.world.ServerWorld world = server.getWorld(0);
    Integer rule = LegacyCommandShim.gameruleValue(world, cmd);
    Integer entity = rule == null ? LegacyCommandShim.executeIfEntity(world, cmd) : null;
    Integer data =
        rule == null && entity == null ? LegacyCommandShim.dataGetEntity(world, cmd) : null;
    Integer tagged =
        rule == null && entity == null && data == null
            ? LegacyCommandShim.tagCommand(world, cmd)
            : null;
    Integer conditional =
        rule == null && entity == null && data == null && tagged == null
            ? LegacyCommandShim.executeIfBlock(world, cmd)
            : null;
    Integer placed =
        rule == null && entity == null && data == null && tagged == null && conditional == null
            ? LegacyCommandShim.setBlock(world, cmd)
            : null;
    if (rule == null
        && entity == null
        && data == null
        && tagged == null
        && conditional == null
        && placed == null
        && LegacyCommandShim.killCommand(world, cmd) == null) {
      ((net.minecraft.server.command.CommandRegistry) server.getCommandManager())
          .executeCommand(self, cmd);
    }
  }

  @Override
  public void useItemOnTarget() {
    Minecraft client = mc();
    if (client.playerEntity == null || client.interactionManager == null || client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockHitResult hit = client.result;
    if (hit == null || hit.hitResult != HitResultType.TILE) {
      return;
    }
    client.interactionManager.method_1229(
        client.playerEntity,
        client.world,
        client.playerEntity.getMainHandStack(),
        hit.x,
        hit.y,
        hit.z,
        hit.side,
        hit.pos);
  }

  @Override
  public boolean openSignEditor(BlockPosition pos) {
    Minecraft client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockEntity blockEntity = client.world.getBlockEntity(pos.x(), pos.y(), pos.z());
    if (!(blockEntity instanceof SignBlockEntity)) {
      return false;
    }
    onClientThread(() -> client.openScreen(new SignEditScreen((SignBlockEntity) blockEntity)));
    return true;
  }


  @Override
  public boolean clickGui(int button, double x, double y) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    return invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        (int) x,
        (int) y,
        button);
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    List<ButtonWidget> byLabel = new ArrayList<>();
    List<ButtonWidget> byClass = new ArrayList<>();
    for (ButtonWidget widget : buttons(screen)) {
      String label = labelOf(widget).trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains(wanted)) {
        byClass.add(widget);
      }
    }
    List<ButtonWidget> matches = byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    ButtonWidget target = matches.get(at);
    int clickX = target.x + intField(target, "width") / 2;
    int clickY = target.y + intField(target, "height") / 2;
    invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    invokeScreen(
        screen,
        "mouseReleased",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    return true;
  }

  private static List<ButtonWidget> buttons(Screen screen) {
    List<ButtonWidget> out = new ArrayList<>();
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!List.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof List)) {
            continue;
          }
          for (Object element : (List<?>) value) {
            if (element instanceof ButtonWidget) {
              out.add((ButtonWidget) element);
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }

  private static String labelOf(ButtonWidget widget) {
    try {
      Method message = ButtonWidget.class.getMethod("getMessage");
      Object value = message.invoke(widget);
      String text = textOf(value);
      if (text != null) {
        return text;
      }
    } catch (ReflectiveOperationException | RuntimeException ignored) {
    }
    for (Class<?> type = widget.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        boolean isText = String.class.isAssignableFrom(field.getType());
        boolean isLabelString =
            field.getType() == String.class
                && (field.getName().equals("message") || field.getName().equals("label"));
        if (!isText && !isLabelString) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(widget);
          if (value instanceof String) {
            return (String) value;
          }
          String text = textOf(value);
          if (text != null) {
            return text;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return "";
  }

  private static int intField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return 0;
  }

  private static boolean booleanField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getBoolean(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return true;
  }

  private static String textOf(Object value) {
    if (value == null) {
      return null;
    }
    for (String name : new String[] {"getString", "asString", "getText", "asFormattedString"}) {
      try {
        Method method = value.getClass().getMethod(name);
        Object text = method.invoke(value);
        if (text instanceof String) {
          return (String) text;
        }
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return null;
  }

  @Override
  public boolean typeText(String text, String target) {
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    if ((kind.equals("chat") || kind.equals("command"))
        && !(mc().currentScreen instanceof ChatScreen)) {
      mc().openScreen(new ChatScreen(kind.equals("command") ? "/" : ""));
    }
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        typed |=
            invokeScreen(
                screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
      }
      return typed;
    }
    if (!field.isFocused()) {
      field.setFocused(true);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      dispatched |=
          invokeScreen(
              screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
    }
    return dispatched;
  }

  private static TextFieldWidget findTextField(Screen screen) {
    TextFieldWidget first = null;
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!TextFieldWidget.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof TextFieldWidget)) {
            continue;
          }
          TextFieldWidget box = (TextFieldWidget) value;
          if (!booleanField(box, "visible")) {
            continue;
          }
          if (box.isFocused()) {
            return box;
          }
          if (first == null) {
            first = box;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return first;
  }

  private static boolean invokeScreen(
      Screen screen, String name, Class<?>[] parameterTypes, Object... args) {
    try {
      Method method = Screen.class.getDeclaredMethod(name, parameterTypes);
      method.setAccessible(true);
      Object result = method.invoke(screen, args);
      return !(result instanceof Boolean) || (Boolean) result;
    } catch (ReflectiveOperationException | RuntimeException e) {
      return false;
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    Minecraft client = mc();
    if (!(client.currentScreen instanceof HandledScreen)) {
      return false;
    }
    HandledScreen screen = (HandledScreen) client.currentScreen;
    client.interactionManager.clickSlot(
        screen.screenHandler.syncId, slot, button, itemAction(actionType), client.playerEntity);
    return true;
  }

  private static int itemAction(String type) {
    switch (type == null ? "" : type.toLowerCase(Locale.ROOT)) {
      case "quick_move":
        return 1;
      case "swap":
        return 2;
      case "clone":
        return 3;
      case "throw":
        return 4;
      case "quick_craft":
        return 5;
      case "pickup_all":
        return 6;
      default:
        return 0;
    }
  }

  @Override
  public void openChat(String mode) {
    boolean command = mode != null && mode.equalsIgnoreCase("command");
    onClientThread(() -> mc().openScreen(new ChatScreen(command ? "/" : "")));
  }

  @Override
  public boolean isScreenOpen(String screenId) {
    return Boolean.TRUE.equals(onClientThreadAndWait(() -> isScreenOpenNow(screenId)));
  }

  private static boolean isScreenOpenNow(String screenId) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    if (screenId == null || screenId.isEmpty()) {
      return screen instanceof HandledScreen;
    }
    String name = screen.getClass().getSimpleName().toLowerCase(Locale.ROOT);
    switch (screenId) {
      case "inventory":
        return name.contains("inventoryscreen");
      case "chat":
        return screen instanceof ChatScreen;
      case "beacon":
        return name.contains("beacon");
      case "sign":
        return name.contains("signedit");
      case "chest":
        return name.contains("chest");
      case "crafting":
        return name.contains("crafting");
      case "furnace":
        return name.contains("furnace");
      default:
        return false;
    }
  }

  private static HandledScreen openScreenNow(String screenId) {
    Screen screen = mc().currentScreen;
    if (!(screen instanceof HandledScreen)) {
      throw new IllegalStateException("no container screen is open");
    }
    return (HandledScreen) screen;
  }

  @Override
  public int slotCount(String screenId) {
    for (int attempt = 0; attempt < 40; attempt++) {
      Integer count =
          onClientThreadAndWait(
              () -> {
                try {
                  return openScreenNow(screenId).screenHandler.slots.size();
                } catch (IllegalStateException e) {
                  return 0;
                }
              });
      if (count != null && count > 0) {
        return count;
      }
      try {
        Thread.sleep(25L);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        break;
      }
    }
    return 0;
  }

  @Override
  public SlotInfo getSlot(int index, String screenId) {
    SlotInfo info =
        onClientThreadAndWait(
            () -> {
              List<Slot> slots = openScreenNow(screenId).screenHandler.slots;
              if (index < 0 || index >= slots.size()) {
                throw new IllegalStateException(
                    "slot index " + index + " out of range (0.." + (slots.size() - 1) + ")");
              }
              ItemStack stack = slots.get(index).getStack();
              if (stack == null || stack.count <= 0) {
                return new SlotInfo(true, null, 0, null);
              }
              String itemId = LegacyFabricNames.itemId(stack);
              NbtCompound nbt = stack.getNbt();
              return new SlotInfo(
                  false,
                  LegacyFabricNbt.modernId(itemId == null ? "" : itemId),
                  stack.count,
                  nbt == null ? null : LegacyFabricNbt.toMap(nbt));
            });
    if (info == null) {
      throw new IllegalStateException("the client is not available");
    }
    return info;
  }


  @Override
  public BlockInfo getBlock(BlockPosition pos) {
    Minecraft client = mc();
    net.minecraft.world.World level = checkpointWorld();
    if (level == null) {
      level = client.world;
    }
    if (level == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
    if (!level.getChunkProvider().chunkExists(pos.x() >> 4, pos.z() >> 4)) {
      return null;
    }
    int blockIdRaw = level.getBlock(blockPos.x, blockPos.y, blockPos.z);
    Block block =
        blockIdRaw >= 0 && blockIdRaw < Block.BLOCKS.length ? Block.BLOCKS[blockIdRaw] : null;
    BlockEntity blockEntity = level.getBlockEntity(blockPos.x, blockPos.y, blockPos.z);
    String blockId = LegacyFabricNames.blockId(block);
    NbtCompound blockEntityTag = new NbtCompound();
    if (blockEntity != null) {
      blockEntity.toNbt(blockEntityTag);
    }
    return new BlockInfo(
        LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId),
        blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntityTag));
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }


  @Override
  public Integer groundHeight(int x, int z) {
    Minecraft client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    if (!isChunkLoaded(x >> 4, z >> 4)) {
      return null;
    }
    for (int y = client.world.getEffectiveHeight() - 1; y >= 0; y--) {
      if (!client.world.isAir(x, y, z)) {
        return y + 1;
      }
    }
    return 0;
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    Minecraft client = mc();
    return client.world != null && client.world.getChunkProvider().chunkExists(chunkX, chunkZ);
  }


  @Override
  public void pinClientClock() {
    Minecraft client = mc();
    applyPendingWorldSettings(client);
    ClientWorld level = client.world;
    if (level == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getTimeOfDay();
    level.setTimeOfDay(serverTime);
  }

  private void applyPendingWorldSettings(Minecraft client) {
    CreateWorldOptions options = pendingWorldOptions;
    if (options == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    pendingWorldOptions = null;
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld != null) {
      if (!options.mobSpawning()) {
        overworld.getGameRules().setGameRule("doMobSpawning", "false");
      }
      if (!options.daylightCycle()) {
        overworld.getGameRules().setGameRule("doDaylightCycle", "false");
      }
      if (!options.weatherCycle()) {
        overworld.getGameRules().setGameRule("doWeatherCycle", "false");
      }
    }
    int difficulty = difficulty(options.difficulty());
    for (net.minecraft.server.world.ServerWorld world : server.worlds) {
      if (world != null) {
        world.difficulty = difficulty;
      }
    }
  }

  private static GameMode gameMode(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "survival":
        return GameMode.SURVIVAL;
      case "adventure":
        return GameMode.ADVENTURE;
      case "spectator":
        return GameMode.ADVENTURE;
      default:
        return GameMode.CREATIVE;
    }
  }

  private static int difficulty(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "peaceful":
        return 0;
      case "easy":
        return 1;
      case "hard":
        return 3;
      default:
        return 2;
    }
  }

  private static volatile boolean renderTickDeltaPinned;

  private static volatile boolean renderTickDeltaUnavailable;

  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored || renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    try {
      for (Field field : Minecraft.class.getDeclaredFields()) {
        if (!field.getType().getSimpleName().equals("ClientTickTracker")) {
          continue;
        }
        field.setAccessible(true);
        Object tracker = field.get(mc());
        for (Field inner : tracker.getClass().getDeclaredFields()) {
          if (inner.getType() != float.class) {
            continue;
          }
          inner.setAccessible(true);
          inner.setFloat(tracker, 1.0f);
          renderTickDeltaPinned = true;
          LOG.info("Minecheck: pinned the render tick delta to 1");
          return;
        }
      }
      renderTickDeltaUnavailable = true;
      LOG.warning("Minecheck: no render tick tracker — captures keep the vanilla partial tick");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  @Override
  public void setVanillaCameraRestored(boolean restored) {
    vanillaCameraRestored = restored;
    if (restored) {
      LOG.warning(
          "Minecheck: restoreVanillaCamera is on — the camera/render path is left untouched and"
              + " every capture fails: "
              + ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
    }
  }

  @Override
  public void setViewWindow(ViewWindow window) {
    viewWindow = window;
  }

  @Override
  public void pumpViewWindow() {
    if (reloadTicksRemaining > 0) {
      reloadTicksRemaining--;
    }
    ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    try {
      int width = Display.getWidth();
      int height = Display.getHeight();
      if (width <= 0 || height <= 0) {
        return;
      }
      window.offerFrame(readFramebuffer(), width, height);
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read a frame for the view window", e);
      window.close();
      viewWindow = null;
    }
  }

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    String name = glfwKeyName(glfwKey);
    if (name == null) {
      return;
    }
    int code = Keyboard.getKeyIndex(name);
    if (code == Keyboard.KEY_NONE) {
      return;
    }
    onClientThread(() -> pressKeyCode(code, down));
  }


  private static int[] readFramebuffer() {
    int width = Display.getWidth();
    int height = Display.getHeight();
    ByteBuffer buffer = org.lwjgl.BufferUtils.createByteBuffer(width * height * 4);
    int previous = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
    GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, 0);
    try {
      GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
      GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
    } finally {
      GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, previous);
    }
    int[] argb = new int[width * height];
    for (int row = 0; row < height; row++) {
      int from = (height - 1 - row) * width * 4; // GL's origin is the bottom-left
      int to = row * width;
      for (int column = 0; column < width; column++) {
        int pixel = from + column * 4;
        argb[to + column] =
            (buffer.get(pixel + 3) & 0xFF) << 24
                | (buffer.get(pixel) & 0xFF) << 16
                | (buffer.get(pixel + 1) & 0xFF) << 8
                | (buffer.get(pixel + 2) & 0xFF);
      }
    }
    return argb;
  }

  @Override
  public void requestScreenshot(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, true));
  }

  @Override
  public void requestFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, false));
  }

  @Override
  public void writeFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    request.running();
    encodeFrame(
        request,
        new File(mc().runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath());
  }

  private void captureScreenshot(ScreenshotRequest request, boolean write) {
    Minecraft client = mc();
    boolean clearChat = !request.chatVisible() && client.world != null;
    if (clearChat && !request.prepared()) {
      client.inGameHud.getChatHud().clear();
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    int frameWidth = Display.getWidth();
    int frameHeight = Display.getHeight();
    if (frameWidth <= 0 || frameHeight <= 0) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    if (frameWidth != request.frameWidth() || frameHeight != request.frameHeight()) {
      try {
        Display.setDisplayMode(new DisplayMode(request.frameWidth(), request.frameHeight()));
      } catch (org.lwjgl.LWJGLException e) {
        request.fail("could not resize the client window: " + e.getMessage());
        return;
      }
      request.retry(
          "the client window is "
              + frameWidth
              + "x"
              + frameHeight
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int guiScale = client.options.guiScale;
    if (guiScale == 0) {
      guiScale = 1;
      while (guiScale < 4
          && client.width / (guiScale + 1) >= 320
          && client.height / (guiScale + 1) >= 240) {
        guiScale++;
      }
    }
    int x = 0;
    int y = 0;
    int cropWidth = frameWidth;
    int cropHeight = frameHeight;
    if (request.hasRegion()) {
      long unit = request.unit().equals(ScreenshotRequest.UNIT_GUI) ? guiScale : 1;
      long left = (long) request.x() * unit;
      long top = (long) request.y() * unit;
      long right = left + (long) request.width() * unit;
      long bottom = top + (long) request.height() * unit;
      long fromX = Math.max(0, left);
      long fromY = Math.max(0, top);
      long toX = Math.min(frameWidth, right);
      long toY = Math.min(frameHeight, bottom);
      if (toX <= fromX || toY <= fromY) {
        request.fail(
            "region "
                + request.width()
                + "x"
                + request.height()
                + " at ("
                + request.x()
                + ", "
                + request.y()
                + ") "
                + request.unit()
                + " has no overlap with the "
                + frameWidth
                + "x"
                + frameHeight
                + " frame");
        return;
      }
      x = (int) fromX;
      y = (int) fromY;
      cropWidth = (int) (toX - fromX);
      cropHeight = (int) (toY - fromY);
    }

    int[] frame;
    try {
      frame = readFramebuffer();
    } catch (RuntimeException e) {
      request.fail("framebuffer read failed: " + e.getMessage());
      return;
    }
    if (screenshotRenderer == null) {
      screenshotRenderer = GL11.glGetString(GL11.GL_RENDERER);
    }
    request.running();
    if (!write) {
      readFrame(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale);
      return;
    }
    Path targetPath =
        new File(client.runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale, targetPath);
  }

  private static void readFrame(
      ScreenshotRequest request,
      int[] source,
      int sourceWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * sourceWidth + sx];
              }
            }
            request.succeedFrame(outWidth, outHeight, pixels, Digests.sha256(pixels), guiScale);
          } catch (RuntimeException e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void encodeFrame(ScreenshotRequest request, Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            writePng(
                request,
                request.pixels(),
                request.outWidth(),
                request.outHeight(),
                target,
                request.guiScale());
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writeScreenshot(
      ScreenshotRequest request,
      int[] source,
      int frameWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale,
      Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * frameWidth + sx];
              }
            }
            writePng(request, pixels, outWidth, outHeight, target, guiScale);
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writePng(
      ScreenshotRequest request, int[] pixels, int width, int height, Path target, int guiScale)
      throws java.io.IOException {
    java.awt.image.BufferedImage image =
        new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    image.setRGB(0, 0, width, height, pixels, 0, width);
    Path directory = target.getParent();
    java.nio.file.Files.createDirectories(directory);
    Path tmp = directory.resolve(target.getFileName() + ".part");
    javax.imageio.ImageIO.write(image, "png", tmp.toFile());
    java.nio.file.Files.move(tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    byte[] bytes = java.nio.file.Files.readAllBytes(target);
    ScreenshotProfile.write(
        directory,
        request.frameWidth(),
        request.frameHeight(),
        request.guiScale(),
        request.scale(),
        request.chatVisible(),
        screenshotRenderer);
    request.succeed(target, width, height, bytes.length, Digests.sha256(bytes));
  }

  private static String glfwKeyName(int key) {
    if (key >= 'A' && key <= 'Z') {
      return String.valueOf((char) key);
    }
    if (key >= '0' && key <= '9') {
      return String.valueOf((char) key);
    }
    if (key >= 290 && key <= 301) {
      return "F" + (key - 289);
    }
    switch (key) {
      case 32:
        return "SPACE";
      case 256:
        return "ESCAPE";
      case 257:
        return "RETURN";
      case 258:
        return "TAB";
      case 259:
        return "BACK";
      case 261:
        return "DELETE";
      case 262:
        return "RIGHT";
      case 263:
        return "LEFT";
      case 264:
        return "DOWN";
      case 265:
        return "UP";
      case 340:
        return "LSHIFT";
      case 344:
        return "RSHIFT";
      case 341:
        return "LCONTROL";
      case 345:
        return "RCONTROL";
      default:
        return null;
    }
  }

  @Override
  public boolean isIntegratedServer() {
    return mc().isIntegratedServerRunning();
  }

}
//?}
//? if 1.7.10 {
public final class LegacyFabricClientPlatform implements ClientPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int VIEW_WINDOW_TICK_INTERVAL = 2;

  private final LegacyFabricCameraPlatform cameraPlatform;
  private final Path configDir;

  private boolean unfocusedPlayAllowed;

  private boolean windowSettled;

  private volatile boolean leaveRequested;

  private volatile CreateWorldOptions pendingWorldOptions;

  private volatile int reloadTicksRemaining = -1;

  private volatile boolean vanillaCameraRestored;

  private volatile ViewWindow viewWindow;

  private int viewWindowTicks;

  private static final java.util.concurrent.atomic.AtomicLong DRAWN_FRAMES =
      new java.util.concurrent.atomic.AtomicLong();

  private long chatClearedAtFrame;

  private static volatile String screenshotRenderer;

  private static final java.util.concurrent.ExecutorService SCREENSHOT_WRITER =
      java.util.concurrent.Executors.newSingleThreadExecutor(
          r -> {
            Thread t = new Thread(r, "Minecheck-screenshot");
            t.setDaemon(true);
            return t;
          });

  LegacyFabricClientPlatform(Path configDir) {
    this.configDir = configDir;
    this.cameraPlatform = new LegacyFabricCameraPlatform(configDir);
  }

  public static MinecraftClient client() {
    return MinecraftClient.getInstance();
  }

  private static MinecraftClient mc() {
    return MinecraftClient.getInstance();
  }

  public static void notifyFrameDrawn() {
    markClientThread();
    DRAWN_FRAMES.incrementAndGet();
  }

  private static volatile Thread clientThread;

  static void markClientThread() {
    clientThread = Thread.currentThread();
  }

  private static boolean isClientThread() {
    return clientThread == Thread.currentThread();
  }

  @Override
  public CameraPlatform camera() {
    return cameraPlatform;
  }

  void installCameraBindings() {
    cameraPlatform.registerBindings();
  }

  void allowUnfocusedPlay() {
    if (unfocusedPlayAllowed) {
      return;
    }
    mc().options.pauseOnLostFocus = false;
    unfocusedPlayAllowed = true;
  }

  void hideWindowIfConfigured() {
    if (windowSettled) {
      return;
    }
    windowSettled = true;
    if (!GameWindowPolicy.hide(configDir)) {
      return;
    }
    LOG.warning(
        "Minecheck: hideGameWindow is on, but 1.7.10's LWJGL 2 has no hidden window — the game"
            + " window stays mapped (pause-on-focus-loss is still off)");
  }

  private static void onClientThread(Runnable r) {
    MinecraftClient client = mc();
    if (client == null) {
      return;
    }
    if (isClientThread()) {
      r.run();
    } else {
      client.execute(
          () -> {
            r.run();
            return null;
          });
    }
  }

  @Override
  public void runOnClientThread(Runnable action) {
    onClientThread(action);
  }


  @Override
  public void reloadResources() {
    onClientThread(
        () -> {
          mc().reloadResources();
          reloadTicksRemaining = 2;
        });
  }

  @Override
  public boolean isResourceReloadSettled() {
    return reloadTicksRemaining <= 0;
  }


  @Override
  public net.minecheck.platform.api.WorldStorage worlds() {
    return new net.minecheck.common.world.SavesWorldStorage(
        mc().runDirectory.toPath().resolve("saves"));
  }


  private static net.minecraft.server.world.ServerWorld checkpointWorld() {
    IntegratedServer server = net.minecraft.client.MinecraftClient.getInstance().getServer();
    return server == null ? null : server.getWorld(0);
  }

  @Override
  public Path worldDirectory() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    return level == null ? null : level.getSaveHandler().getWorldFolder().toPath();
  }

  private <T> T onServerThread(java.util.function.Supplier<T> action) {
    LegacyFabricServerPlatform platform = LegacyFabricServerPlatform.current();
    if (platform == null || mc().getServer() == null) {
      return action.get();
    }
    return platform.onServerThread(action);
  }

  @Override
  public String playerNbt() {
    return onServerThread(() -> playerNbtNow());
  }

  private String playerNbtNow() {
    net.minecraft.client.MinecraftClient client =
        net.minecraft.client.MinecraftClient.getInstance();
    IntegratedServer server = client.getServer();
    if (server == null || client.field_3805 == null) {
      return null;
    }
    net.minecraft.entity.player.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(client.field_3805.getGameProfile().getName());
    if (player == null) {
      return null;
    }
    NbtCompound tag = new NbtCompound();
    player.saveSelfToNbt(tag);
    stripVolatile(tag);
    return tag.toString();
  }

  @Override
  public boolean restorePlayerNbt(String snbt) {
    return onServerThread(() -> restorePlayerNbtNow(snbt));
  }

  private boolean restorePlayerNbtNow(String snbt) {
    net.minecraft.client.MinecraftClient client =
        net.minecraft.client.MinecraftClient.getInstance();
    IntegratedServer server = client.getServer();
    if (server == null || client.field_3805 == null || snbt == null) {
      return false;
    }
    net.minecraft.entity.player.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(client.field_3805.getGameProfile().getName());
    if (player == null) {
      return false;
    }
    try {
      NbtCompound tag = (NbtCompound) net.minecraft.nbt.StringNbtReader.method_7377(snbt);
      player.fromNbt(tag);
      net.minecraft.nbt.NbtList pos = tag.getList("Pos", 6);
      if (pos.size() == 3) {
        player.networkHandler.requestTeleport(
            pos.getDouble(0), pos.getDouble(1), pos.getDouble(2), player.yaw, player.pitch);
      }
      return true;
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return java.util.Collections.emptyMap();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<String, String>();
    NbtCompound rules = level.getGameRules().getNbt();
    for (Object rawKey : rules.getKeys()) {
      out.put((String) rawKey, rules.getString((String) rawKey));
    }
    return out;
  }

  @Override
  public boolean setGameRule(String name, String value) {
    return integratedCommand("gamerule " + name + " " + value);
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    return onServerThread(() -> captureStructureNow(x, y, z, sizeX, sizeY, sizeZ, ignoreEntities));
  }

  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return null;
    }
    NbtCompound tag =
        net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.capture(
            level, x, y, z, sizeX, sizeY, sizeZ, ignoreEntities);
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    return onServerThread(() -> placeStructureNow(x, y, z, structure));
  }

  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null || structure == null) {
      return false;
    }
    try {
      NbtCompound tag =
          net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      return net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.place(
          level, x, y, z, tag);
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  @Override
  public boolean configureStructureBlock(
      int x,
      int y,
      int z,
      String name,
      int sizeX,
      int sizeY,
      int sizeZ,
      int offsetX,
      boolean ignoreEntities,
      String mode,
      boolean showBoundingBox) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    level.setBlock(
        x, y, z, net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.BLOCK, 0, 3);
    net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
        net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(level, x, y, z);
    if (tile == null) {
      return false;
    }
    tile.configure(name, sizeX, sizeY, sizeZ, offsetX, ignoreEntities, mode, showBoundingBox);
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
        net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(level, x, y, z);
    return tile != null && tile.save();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
        net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(level, x, y, z);
    return tile != null && tile.load();
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      new java.util.HashSet<String>(
          java.util.Arrays.asList(
              "Air",
              "Motion",
              "XpSeed",
              "foodTickTimer",
              "foodExhaustionLevel",
              "HurtTime",
              "HurtByTimestamp",
              "DeathTime",
              "FallDistance",
              "Fire",
              "OnGround",
              "PortalCooldown",
              "Score",
              "warning_level",
              "ticks_since_last_warning",
              "last_warning"));

  private static void stripVolatile(NbtCompound tag) {
    for (Object rawKey : new java.util.ArrayList<Object>(tag.getKeys())) {
      String key = (String) rawKey;
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof NbtCompound) {
        stripVolatile((NbtCompound) value);
      } else if (value instanceof net.minecraft.nbt.NbtList) {
        net.minecraft.nbt.NbtList list = (net.minecraft.nbt.NbtList) value;
        for (int i = 0; i < list.size(); i++) {
          stripVolatile(list.getCompound(i));
        }
      }
    }
  }

  @Override
  public Long worldTime() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level != null) {
      return level.getTimeOfDay();
    }
    MinecraftClient client = mc();
    return client.world == null ? null : client.world.getTimeOfDay();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    return integratedCommand("time set " + ticks);
  }

  @Override
  public String weather() {
    MinecraftClient client = mc();
    if (client.world == null) {
      return null;
    }
    if (client.world.isThundering()) {
      return "thunder";
    }
    return client.world.isRaining() ? "rain" : "clear";
  }

  @Override
  public boolean setWeather(String weather) {
    return integratedCommand("weather " + weather);
  }

  private boolean integratedCommand(String command) {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    server.getCommandManager().execute(server, command);
    return true;
  }

  @Override
  public void joinLocalWorld(String worldName) {
    File save = new File(new File(mc().runDirectory, "saves"), worldName + "/level.dat");
    if (!save.isFile()) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () ->
            mc().startIntegratedServer(
                    worldName,
                    worldName,
                    new LevelInfo(
                        0L, GameMode.SURVIVAL, false, false, LevelGeneratorType.DEFAULT)));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    LevelInfo info =
        new LevelInfo(
            options.seed(),
            gameMode(options.gamemode()),
            options.structures(),
            false,
            LevelGeneratorType.FLAT);
    info.setGeneratorOptions(LegacyFlatWorldSettings.declaration());
    if (options.allowCheats()) {
      info.enableCommands();
    }
    pendingWorldOptions = options;
    onClientThread(() -> mc().startIntegratedServer(options.name(), options.name(), info));
  }

  @Override
  public void joinServer(String address) {
    String host = address;
    int port = 25565;
    int colon = address.lastIndexOf(':');
    if (colon > 0 && address.indexOf(']') < colon) {
      host = address.substring(0, colon);
      try {
        port = Integer.parseInt(address.substring(colon + 1));
      } catch (NumberFormatException e) {
        throw new IllegalArgumentException("invalid server port in: " + address, e);
      }
    }
    String finalHost = host;
    int finalPort = port;
    onClientThread(
        () -> {
          MinecraftClient client = mc();
          client.setScreen(new ConnectScreen(client.currentScreen, client, finalHost, finalPort));
          LOG.info(String.format("joinServer: ConnectScreen(%s:%s)", finalHost, finalPort));
        });
  }

  @Override
  public void leaveWorld() {
    leaveRequested = true;
  }

  void applyPendingLeave() {
    if (!leaveRequested) {
      return;
    }
    MinecraftClient client = mc();
    if (!isClientThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    leaveRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null
        && !client.isIntegratedServerRunning()
        && client.getNetworkHandler() != null) {
      client.getNetworkHandler().clearWorld();
    }
    client.connect(null);
    client.setScreen(new TitleScreen());
  }

  private volatile boolean quitRequested;

  @Override
  public void quit() {
    quitRequested = true;
  }

  void applyPendingQuit() {
    if (!quitRequested) {
      return;
    }
    MinecraftClient client = mc();
    if (!isClientThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    quitRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null && client.isIntegratedServerRunning()) {
      net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
      if (server != null) {
        for (net.minecraft.server.world.ServerWorld world : server.worlds) {
          if (world == null) {
            continue;
          }
          world.getChunkProvider().saveChunks(true, null);
          world.getChunkProvider().flushChunks();
        }
      }
      client.connect(null);
      client.setScreen(new TitleScreen());
    }
    client.scheduleStop();
  }

  @Override
  public boolean isInWorld() {
    return mc().field_3805 != null && mc().world != null;
  }

  @Override
  public boolean isWorldReady() {
    ControllablePlayerEntity player = mc().field_3805;
    return player != null && mc().currentScreen == null && player.onGround;
  }

  @Override
  public boolean isOnTitleScreen() {
    return mc().currentScreen instanceof TitleScreen;
  }

  @Override
  public boolean isConnecting() {
    return mc().currentScreen instanceof ConnectScreen;
  }

  @Override
  public boolean isLoggingIn() {
    MinecraftClient client = mc();
    if (client.field_3805 != null) {
      return false;
    }
    ClientPlayNetworkHandler handler = client.getNetworkHandler();
    if (handler == null) {
      return false;
    }
    ClientConnection connection = connectionOf(handler);
    return connection != null && connection.isOpen();
  }

  private static ClientConnection connectionOf(ClientPlayNetworkHandler handler) {
    for (Class<?> type = handler.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (ClientConnection.class.isAssignableFrom(field.getType())) {
          try {
            field.setAccessible(true);
            return (ClientConnection) field.get(handler);
          } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
          }
        }
      }
    }
    return null;
  }

  @Override
  public boolean isConnectFailed() {
    return mc().currentScreen instanceof DisconnectedScreen;
  }

  @Override
  public boolean isBootComplete() {
    return true;
  }

  @Override
  public float worldLoadProgress() {
    return -1f;
  }

  @Override
  public boolean isWorldGenSettled() {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      LOG.warning("worldGenSettled: not in a local/integrated world; treating as settled");
      return true;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      LOG.warning("worldGenSettled: no overworld loaded; treating as settled");
      return true;
    }
    BlockPos spawn = overworld.getWorldSpawnPos();
    return overworld.getChunkProvider().chunkExists(spawn.x >> 4, spawn.z >> 4);
  }


  @Override
  public boolean keyDown(String key) {
    int code = resolveKey(key);
    if (code == Keyboard.KEY_NONE) {
      return false;
    }
    onClientThread(
        () ->
            InjectedInput.run(
                () -> {
                  Screen screen = mc().currentScreen;
                  if (screen != null) {
                    invokeScreen(
                        screen, "keyPressed", new Class<?>[] {char.class, int.class}, 0, code);
                    if (mc().currentScreen != screen) {
                      return;
                    }
                    if (code == Keyboard.KEY_ESCAPE || code == inventoryKeyCode()) {
                      mc().setScreen(null);
                      return;
                    }
                    if (code == Keyboard.KEY_RETURN && screen instanceof ChatScreen) {
                      TextFieldWidget field = findTextField(screen);
                      String text = field == null ? "" : field.getText();
                      if (!text.isEmpty()
                          && mc().field_3805 != null
                          && mc().getNetworkHandler() != null) {
                        ControllablePlayerEntity player = mc().field_3805;
                        for (String line :
                            text.startsWith("/")
                                ? LegacyCommandShim.expandForLegacy(
                                    text.substring(1),
                                    player.getGameProfile().getName(),
                                    player.x,
                                    LegacyEntitySpace.feetY(player),
                                    player.z)
                                : java.util.Collections.singletonList(text)) {
                          mc().getNetworkHandler()
                              .sendPacket(
                                  new ChatMessageC2SPacket(line.equals(text) ? line : "/" + line));
                        }
                      }
                      mc().setScreen(null);
                    }
                    return;
                  }
                  if (code == inventoryKeyCode() && mc().field_3805 != null) {
                    mc().setScreen(new SurvivalInventoryScreen(mc().field_3805));
                    return;
                  }
                  pressKeyCode(code, true);
                }));
    return true;
  }

  @Override
  public void keyUp(String key) {
    int code = resolveKey(key);
    if (code != Keyboard.KEY_NONE) {
      onClientThread(() -> InjectedInput.run(() -> pressKeyCode(code, false)));
    }
  }

  private static void pressKeyCode(int code, boolean down) {
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  private static void pressMouseCode(int button, boolean down) {
    int code = -100 + button;
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  @Override
  public boolean mouseDown(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, true)));
    return true;
  }

  @Override
  public void mouseUp(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, false)));
  }

  private static int resolveKey(String key) {
    if (key.startsWith("key.")) {
      for (KeyBinding binding : keyBindings(mc().options)) {
        if (key.equals(binding.getTranslationKey())) {
          return binding.getCode();
        }
      }
      LOG.warning(String.format("keyDown: unknown binding '%s'", key));
      return Keyboard.KEY_NONE;
    }
    int code = Keyboard.getKeyIndex(key.toUpperCase(Locale.ROOT));
    if (code == Keyboard.KEY_NONE && key.equalsIgnoreCase("enter")) {
      code = Keyboard.KEY_RETURN;
    }
    if (code == Keyboard.KEY_NONE) {
      LOG.warning(String.format("keyDown: unresolvable key name '%s'", key));
    }
    return code;
  }

  private static int inventoryKeyCode() {
    for (KeyBinding binding : keyBindings(mc().options)) {
      if ("key.inventory".equals(binding.getTranslationKey())) {
        return binding.getCode();
      }
    }
    return -1;
  }

  private static List<KeyBinding> keyBindings(Object options) {
    List<KeyBinding> out = new ArrayList<>();
    for (Class<?> type = options.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        try {
          field.setAccessible(true);
          Object value = field.get(options);
          if (value instanceof KeyBinding) {
            out.add((KeyBinding) value);
          } else if (value instanceof KeyBinding[]) {
            for (KeyBinding binding : (KeyBinding[]) value) {
              if (binding != null) {
                out.add(binding);
              }
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }


  @Override
  public PlayerInfo getPlayer() {
    MinecraftClient client = mc();
    ControllablePlayerEntity player = client.field_3805;
    if (player == null || client.world == null) {
      return null;
    }
    return new PlayerInfo(
        player.getGameProfile().getName(),
        player.x,
        LegacyEntitySpace.feetY(player),
        player.z,
        dimensionName(player));
  }

  private static String dimensionName(ControllablePlayerEntity player) {
    int id = 0;
    try {
      Field field = Entity.class.getDeclaredField("dimension");
      field.setAccessible(true);
      id = field.getInt(player);
    } catch (ReflectiveOperationException | RuntimeException e) {
    }
    switch (id) {
      case -1:
        return "minecraft:the_nether";
      case 1:
        return "minecraft:the_end";
      case 0:
        return "minecraft:overworld";
      default:
        return "minecraft:dimension_" + id;
    }
  }

  @Override
  public void setLook(float pitch, float yaw) {
    onClientThread(
        () -> {
          ControllablePlayerEntity player = mc().field_3805;
          if (player != null) {
            player.pitch = pitch;
            player.yaw = yaw;
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    onClientThread(
        () -> {
          ControllablePlayerEntity player = mc().field_3805;
          if (player == null) {
            return;
          }
          double dx = x - player.x;
          double dy = y - LegacyEntitySpace.eyeY(player);
          double dz = z - player.z;
          double horizontal = Math.sqrt(dx * dx + dz * dz);
          player.yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
          player.pitch = (float) -(Math.atan2(dy, horizontal) * 180.0 / Math.PI);
        });
  }

  @Override
  public BlockPosition getTargetBlock(String entityName) {
    MinecraftClient client = mc();
    if (client.field_3805 == null
        || client.world == null
        || !client.field_3805.getGameProfile().getName().equals(entityName)) {
      return null;
    }
    return getCrosshairBlock();
  }

  @Override
  public BlockPosition getCrosshairBlock() {
    MinecraftClient client = mc();
    if (client.world == null || client.field_3805 == null) {
      return null;
    }
    ControllablePlayerEntity player = client.field_3805;
    Vec3d start = Vec3d.of(player.x, LegacyEntitySpace.eyeY(player), player.z);
    Vec3d direction = directionOf(player);
    Vec3d end = start.add(direction.x * 5.0, direction.y * 5.0, direction.z * 5.0);
    BlockHitResult hit = client.world.rayTrace(start, end);
    if (hit == null || hit.hitResult != HitResultType.BLOCK) {
      return null;
    }
    return new BlockPosition(hit.x, hit.y, hit.z);
  }

  private static Vec3d directionOf(ControllablePlayerEntity player) {
    float pitch = (float) Math.toRadians(player.pitch);
    float yaw = (float) Math.toRadians(player.yaw);
    return Vec3d.of(
        -Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
  }

  @Override
  public List<EntityInfo> findNearbyEntities(String type) {
    MinecraftClient client = mc();
    net.minecraft.world.World level = checkpointWorld();
    if (level == null) {
      level = client.world;
    }
    if (level == null) {
      return java.util.Collections.emptyList();
    }
    Identifier typeId = type == null ? null : new Identifier(type.toLowerCase(Locale.ROOT));
    List<EntityInfo> out = new ArrayList<>();
    for (Object candidate : level.loadedEntities) {
      Entity entity = (Entity) candidate;
      Identifier actual = entityTypeId(entity);
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.getEntityId(),
              actual == null ? "" : actual.toString(),
              entity.x,
              entity.y,
              entity.z,
              new java.util.HashSet<>(LegacyCommandShim.tagsOf(entity))));
    }
    return java.util.Collections.unmodifiableList(out);
  }

  private static Identifier entityTypeId(Entity entity) {
    String legacy = EntityType.getEntityName(entity);
    return legacy == null
        ? new Identifier("minecraft", "player")
        : new Identifier(LegacyFabricNbt.modernEntityId(legacy));
  }


  @Override
  public void runCommand(String command) {
    MinecraftClient client = mc();
    ControllablePlayerEntity player = client.field_3805;
    if (player == null || client.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    List<String> lines =
        LegacyCommandShim.expandForLegacy(
            LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command),
            player.getGameProfile().getName(),
            player.x,
            LegacyEntitySpace.feetY(player),
            player.z);
    IntegratedServer server = client.getServer();
    ServerPlayerEntity self =
        server == null
            ? null
            : server.getPlayerManager().getPlayer(player.getGameProfile().getName());
    if (self == null) {
      for (String line : lines) {
        client.getNetworkHandler().sendPacket(new ChatMessageC2SPacket("/" + line));
      }
      return;
    }
    onClientThread(
        () -> {
          for (String line : lines) {
            runIntegratedCommand(server, self, line);
          }
        });
  }

  private static void runIntegratedCommand(
      net.minecraft.server.MinecraftServer server, ServerPlayerEntity self, String cmd) {
    net.minecraft.server.world.ServerWorld world = server.getWorld(0);
    Integer rule = LegacyCommandShim.gameruleValue(world, cmd);
    Integer entity = rule == null ? LegacyCommandShim.executeIfEntity(world, cmd) : null;
    Integer data =
        rule == null && entity == null ? LegacyCommandShim.dataGetEntity(world, cmd) : null;
    Integer tagged =
        rule == null && entity == null && data == null
            ? LegacyCommandShim.tagCommand(world, cmd)
            : null;
    Integer conditional =
        rule == null && entity == null && data == null && tagged == null
            ? LegacyCommandShim.executeIfBlock(world, cmd)
            : null;
    if (rule == null && entity == null && data == null && tagged == null && conditional == null) {
      if (LegacyCommandShim.killCommand(world, cmd) != null) {
        return;
      }
      server.getCommandManager().execute(self, cmd);
    }
  }

  @Override
  public void useItemOnTarget() {
    MinecraftClient client = mc();
    if (client.field_3805 == null || client.interactionManager == null || client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockHitResult hit = client.result;
    if (hit == null || hit.hitResult != HitResultType.BLOCK) {
      return;
    }
    client.interactionManager.method_1229(
        client.field_3805,
        client.world,
        client.field_3805.getStackInHand(),
        hit.x,
        hit.y,
        hit.z,
        hit.side,
        hit.pos);
  }

  @Override
  public boolean openSignEditor(BlockPosition pos) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockEntity blockEntity = client.world.getBlockEntity(pos.x(), pos.y(), pos.z());
    if (!(blockEntity instanceof SignBlockEntity)) {
      return false;
    }
    onClientThread(() -> client.setScreen(new SignEditScreen((SignBlockEntity) blockEntity)));
    return true;
  }


  @Override
  public boolean clickGui(int button, double x, double y) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    return invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        (int) x,
        (int) y,
        button);
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    List<ButtonWidget> byLabel = new ArrayList<>();
    List<ButtonWidget> byClass = new ArrayList<>();
    for (ButtonWidget widget : buttons(screen)) {
      String label = labelOf(widget).trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains(wanted)) {
        byClass.add(widget);
      }
    }
    List<ButtonWidget> matches = byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    ButtonWidget target = matches.get(at);
    int clickX = target.x + intField(target, "width") / 2;
    int clickY = target.y + intField(target, "height") / 2;
    invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    invokeScreen(
        screen,
        "mouseReleased",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    return true;
  }

  private static List<ButtonWidget> buttons(Screen screen) {
    List<ButtonWidget> out = new ArrayList<>();
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!List.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof List)) {
            continue;
          }
          for (Object element : (List<?>) value) {
            if (element instanceof ButtonWidget) {
              out.add((ButtonWidget) element);
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }

  private static String labelOf(ButtonWidget widget) {
    try {
      Method message = ButtonWidget.class.getMethod("getMessage");
      Object value = message.invoke(widget);
      String text = textOf(value);
      if (text != null) {
        return text;
      }
    } catch (ReflectiveOperationException | RuntimeException ignored) {
    }
    for (Class<?> type = widget.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        boolean isText = Text.class.isAssignableFrom(field.getType());
        boolean isLabelString =
            field.getType() == String.class
                && (field.getName().equals("message") || field.getName().equals("label"));
        if (!isText && !isLabelString) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(widget);
          if (value instanceof String) {
            return (String) value;
          }
          String text = textOf(value);
          if (text != null) {
            return text;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return "";
  }

  private static int intField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return 0;
  }

  private static boolean booleanField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getBoolean(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return true;
  }

  private static String textOf(Object value) {
    if (value == null) {
      return null;
    }
    for (String name : new String[] {"getString", "asString", "getText", "asFormattedString"}) {
      try {
        Method method = value.getClass().getMethod(name);
        Object text = method.invoke(value);
        if (text instanceof String) {
          return (String) text;
        }
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return null;
  }

  @Override
  public boolean typeText(String text, String target) {
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    if ((kind.equals("chat") || kind.equals("command"))
        && !(mc().currentScreen instanceof ChatScreen)) {
      mc().setScreen(new ChatScreen(kind.equals("command") ? "/" : ""));
    }
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        typed |=
            invokeScreen(
                screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
      }
      return typed;
    }
    if (!field.isFocused()) {
      field.setFocused(true);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      dispatched |=
          invokeScreen(
              screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
    }
    return dispatched;
  }

  private static TextFieldWidget findTextField(Screen screen) {
    TextFieldWidget first = null;
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!TextFieldWidget.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof TextFieldWidget)) {
            continue;
          }
          TextFieldWidget box = (TextFieldWidget) value;
          if (!booleanField(box, "visible")) {
            continue;
          }
          if (box.isFocused()) {
            return box;
          }
          if (first == null) {
            first = box;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return first;
  }

  private static boolean invokeScreen(
      Screen screen, String name, Class<?>[] parameterTypes, Object... args) {
    try {
      Method method = Screen.class.getDeclaredMethod(name, parameterTypes);
      method.setAccessible(true);
      Object result = method.invoke(screen, args);
      return !(result instanceof Boolean) || (Boolean) result;
    } catch (ReflectiveOperationException | RuntimeException e) {
      return false;
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient client = mc();
    if (!(client.currentScreen instanceof HandledScreen)) {
      return false;
    }
    HandledScreen screen = (HandledScreen) client.currentScreen;
    client.interactionManager.clickSlot(
        screen.screenHandler.syncId, slot, button, itemAction(actionType), client.field_3805);
    return true;
  }

  private static int itemAction(String type) {
    switch (type == null ? "" : type.toLowerCase(Locale.ROOT)) {
      case "quick_move":
        return 1;
      case "swap":
        return 2;
      case "clone":
        return 3;
      case "throw":
        return 4;
      case "quick_craft":
        return 5;
      case "pickup_all":
        return 6;
      default:
        return 0;
    }
  }

  @Override
  public void openChat(String mode) {
    boolean command = mode != null && mode.equalsIgnoreCase("command");
    onClientThread(() -> mc().setScreen(new ChatScreen(command ? "/" : "")));
  }

  @Override
  public boolean isScreenOpen(String screenId) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    if (screenId == null || screenId.isEmpty()) {
      return screen instanceof HandledScreen;
    }
    String name = screen.getClass().getSimpleName().toLowerCase(Locale.ROOT);
    switch (screenId) {
      case "inventory":
        return name.contains("inventoryscreen");
      case "chat":
        return screen instanceof ChatScreen;
      case "beacon":
        return name.contains("beacon");
      case "sign":
        return name.contains("signedit");
      case "chest":
        return name.contains("chest");
      case "crafting":
        return name.contains("crafting");
      case "furnace":
        return name.contains("furnace");
      default:
        return false;
    }
  }

  private static HandledScreen openScreen(String screenId) {
    Screen screen = mc().currentScreen;
    if (!(screen instanceof HandledScreen)) {
      throw new IllegalStateException("no container screen is open");
    }
    return (HandledScreen) screen;
  }

  @Override
  public int slotCount(String screenId) {
    try {
      return openScreen(screenId).screenHandler.slots.size();
    } catch (IllegalStateException e) {
      return 0;
    }
  }

  @Override
  public SlotInfo getSlot(int index, String screenId) {
    List<Slot> slots = openScreen(screenId).screenHandler.slots;
    if (index < 0 || index >= slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (slots.size() - 1) + ")");
    }
    ItemStack stack = slots.get(index).getStack();
    if (stack == null || stack.count <= 0) {
      return new SlotInfo(true, null, 0, null);
    }
    String itemId = Item.REGISTRY.getId(stack.getItem());
    NbtCompound nbt = stack.getNbt();
    return new SlotInfo(
        false,
        LegacyFabricNbt.modernId(itemId == null ? "" : itemId),
        stack.count,
        nbt == null ? null : LegacyFabricNbt.toMap(nbt));
  }


  @Override
  public BlockInfo getBlock(BlockPosition pos) {
    MinecraftClient client = mc();
    net.minecraft.world.World level = checkpointWorld();
    if (level == null) {
      level = client.world;
    }
    if (level == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
    if (!level.getChunkProvider().chunkExists(pos.x() >> 4, pos.z() >> 4)) {
      return null;
    }
    Block block = level.getBlock(blockPos.x, blockPos.y, blockPos.z);
    BlockEntity blockEntity = level.getBlockEntity(blockPos.x, blockPos.y, blockPos.z);
    String blockId = Block.REGISTRY.getId(block);
    NbtCompound blockEntityTag = new NbtCompound();
    if (blockEntity != null) {
      blockEntity.toNbt(blockEntityTag);
    }
    return new BlockInfo(
        LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId),
        blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntityTag));
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }


  @Override
  public Integer groundHeight(int x, int z) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    if (!isChunkLoaded(x >> 4, z >> 4)) {
      return null;
    }
    for (int y = client.world.getEffectiveHeight() - 1; y >= 0; y--) {
      if (!client.world.isAir(x, y, z)) {
        return y + 1;
      }
    }
    return 0;
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftClient client = mc();
    return client.world != null && client.world.getChunkProvider().chunkExists(chunkX, chunkZ);
  }


  @Override
  public void pinClientClock() {
    MinecraftClient client = mc();
    applyPendingWorldSettings(client);
    ClientWorld level = client.world;
    if (level == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getTimeOfDay();
    level.setTimeOfDay(serverTime);
  }

  private void applyPendingWorldSettings(MinecraftClient client) {
    CreateWorldOptions options = pendingWorldOptions;
    if (options == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    pendingWorldOptions = null;
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld != null) {
      if (!options.mobSpawning()) {
        overworld.getGameRules().setGameRule("doMobSpawning", "false");
      }
      if (!options.daylightCycle()) {
        overworld.getGameRules().setGameRule("doDaylightCycle", "false");
      }
      if (!options.weatherCycle()) {
        overworld.getGameRules().setGameRule("doWeatherCycle", "false");
      }
    }
    server.setDifficulty(difficulty(options.difficulty()));
  }

  private static GameMode gameMode(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "survival":
        return GameMode.SURVIVAL;
      case "adventure":
        return GameMode.ADVENTURE;
      case "spectator":
        return GameMode.ADVENTURE;
      default:
        return GameMode.CREATIVE;
    }
  }

  private static Difficulty difficulty(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "peaceful":
        return Difficulty.PEACEFUL;
      case "easy":
        return Difficulty.EASY;
      case "hard":
        return Difficulty.HARD;
      default:
        return Difficulty.NORMAL;
    }
  }

  private static volatile boolean renderTickDeltaPinned;

  private static volatile boolean renderTickDeltaUnavailable;

  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored || renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    try {
      for (Field field : MinecraftClient.class.getDeclaredFields()) {
        if (!field.getType().getSimpleName().equals("ClientTickTracker")) {
          continue;
        }
        field.setAccessible(true);
        Object tracker = field.get(mc());
        for (Field inner : tracker.getClass().getDeclaredFields()) {
          if (inner.getType() != float.class) {
            continue;
          }
          inner.setAccessible(true);
          inner.setFloat(tracker, 1.0f);
          renderTickDeltaPinned = true;
          LOG.info("Minecheck: pinned the render tick delta to 1");
          return;
        }
      }
      renderTickDeltaUnavailable = true;
      LOG.warning("Minecheck: no render tick tracker — captures keep the vanilla partial tick");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  @Override
  public void setVanillaCameraRestored(boolean restored) {
    vanillaCameraRestored = restored;
    if (restored) {
      LOG.warning(
          "Minecheck: restoreVanillaCamera is on — the camera/render path is left untouched and"
              + " every capture fails: "
              + ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
    }
  }

  @Override
  public void setViewWindow(ViewWindow window) {
    viewWindow = window;
  }

  @Override
  public void pumpViewWindow() {
    if (reloadTicksRemaining > 0) {
      reloadTicksRemaining--;
    }
    ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    try {
      Framebuffer framebuffer = mc().getFramebuffer();
      int width = framebuffer.textureWidth;
      int height = framebuffer.textureHeight;
      if (width <= 0 || height <= 0) {
        return;
      }
      window.offerFrame(readFramebuffer(), width, height);
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read a frame for the view window", e);
      window.close();
      viewWindow = null;
    }
  }

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    String name = glfwKeyName(glfwKey);
    if (name == null) {
      return;
    }
    int code = Keyboard.getKeyIndex(name);
    if (code == Keyboard.KEY_NONE) {
      return;
    }
    onClientThread(() -> pressKeyCode(code, down));
  }


  private static int[] readFramebuffer() {
    Framebuffer framebuffer = mc().getFramebuffer();
    int width = framebuffer.textureWidth;
    int height = framebuffer.textureHeight;
    ByteBuffer buffer = org.lwjgl.BufferUtils.createByteBuffer(width * height * 4);
    int previous = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
    GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer.fbo);
    try {
      GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
      GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
    } finally {
      GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, previous);
    }
    int[] argb = new int[width * height];
    for (int row = 0; row < height; row++) {
      int from = (height - 1 - row) * width * 4; // GL's origin is the bottom-left
      int to = row * width;
      for (int column = 0; column < width; column++) {
        int pixel = from + column * 4;
        argb[to + column] =
            (buffer.get(pixel + 3) & 0xFF) << 24
                | (buffer.get(pixel) & 0xFF) << 16
                | (buffer.get(pixel + 1) & 0xFF) << 8
                | (buffer.get(pixel + 2) & 0xFF);
      }
    }
    return argb;
  }

  @Override
  public void requestScreenshot(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, true));
  }

  @Override
  public void requestFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, false));
  }

  @Override
  public void writeFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    request.running();
    encodeFrame(
        request,
        new File(mc().runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath());
  }

  private void captureScreenshot(ScreenshotRequest request, boolean write) {
    MinecraftClient client = mc();
    boolean clearChat = !request.chatVisible() && client.world != null;
    if (clearChat && !request.prepared()) {
      client.inGameHud.getChatHud().clear();
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    Framebuffer framebuffer = client.getFramebuffer();
    int frameWidth = framebuffer.textureWidth;
    int frameHeight = framebuffer.textureHeight;
    if (frameWidth <= 0 || frameHeight <= 0) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    if (frameWidth != request.frameWidth() || frameHeight != request.frameHeight()) {
      try {
        Display.setDisplayMode(new DisplayMode(request.frameWidth(), request.frameHeight()));
      } catch (org.lwjgl.LWJGLException e) {
        request.fail("could not resize the client window: " + e.getMessage());
        return;
      }
      request.retry(
          "the client window is "
              + frameWidth
              + "x"
              + frameHeight
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int guiScale = new Window(client, Display.getWidth(), Display.getHeight()).getScaleFactor();
    int x = 0;
    int y = 0;
    int cropWidth = frameWidth;
    int cropHeight = frameHeight;
    if (request.hasRegion()) {
      long unit = request.unit().equals(ScreenshotRequest.UNIT_GUI) ? guiScale : 1;
      long left = (long) request.x() * unit;
      long top = (long) request.y() * unit;
      long right = left + (long) request.width() * unit;
      long bottom = top + (long) request.height() * unit;
      long fromX = Math.max(0, left);
      long fromY = Math.max(0, top);
      long toX = Math.min(frameWidth, right);
      long toY = Math.min(frameHeight, bottom);
      if (toX <= fromX || toY <= fromY) {
        request.fail(
            "region "
                + request.width()
                + "x"
                + request.height()
                + " at ("
                + request.x()
                + ", "
                + request.y()
                + ") "
                + request.unit()
                + " has no overlap with the "
                + frameWidth
                + "x"
                + frameHeight
                + " frame");
        return;
      }
      x = (int) fromX;
      y = (int) fromY;
      cropWidth = (int) (toX - fromX);
      cropHeight = (int) (toY - fromY);
    }

    int[] frame;
    try {
      frame = readFramebuffer();
    } catch (RuntimeException e) {
      request.fail("framebuffer read failed: " + e.getMessage());
      return;
    }
    if (screenshotRenderer == null) {
      screenshotRenderer = GL11.glGetString(GL11.GL_RENDERER);
    }
    request.running();
    if (!write) {
      readFrame(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale);
      return;
    }
    Path targetPath =
        new File(client.runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale, targetPath);
  }

  private static void readFrame(
      ScreenshotRequest request,
      int[] source,
      int sourceWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * sourceWidth + sx];
              }
            }
            request.succeedFrame(outWidth, outHeight, pixels, Digests.sha256(pixels), guiScale);
          } catch (RuntimeException e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void encodeFrame(ScreenshotRequest request, Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            writePng(
                request,
                request.pixels(),
                request.outWidth(),
                request.outHeight(),
                target,
                request.guiScale());
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writeScreenshot(
      ScreenshotRequest request,
      int[] source,
      int frameWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale,
      Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * frameWidth + sx];
              }
            }
            writePng(request, pixels, outWidth, outHeight, target, guiScale);
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writePng(
      ScreenshotRequest request, int[] pixels, int width, int height, Path target, int guiScale)
      throws java.io.IOException {
    java.awt.image.BufferedImage image =
        new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    image.setRGB(0, 0, width, height, pixels, 0, width);
    Path directory = target.getParent();
    java.nio.file.Files.createDirectories(directory);
    Path tmp = directory.resolve(target.getFileName() + ".part");
    javax.imageio.ImageIO.write(image, "png", tmp.toFile());
    java.nio.file.Files.move(tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    byte[] bytes = java.nio.file.Files.readAllBytes(target);
    ScreenshotProfile.write(
        directory,
        request.frameWidth(),
        request.frameHeight(),
        request.guiScale(),
        request.scale(),
        request.chatVisible(),
        screenshotRenderer);
    request.succeed(target, width, height, bytes.length, Digests.sha256(bytes));
  }

  private static String glfwKeyName(int key) {
    if (key >= 'A' && key <= 'Z') {
      return String.valueOf((char) key);
    }
    if (key >= '0' && key <= '9') {
      return String.valueOf((char) key);
    }
    if (key >= 290 && key <= 301) {
      return "F" + (key - 289);
    }
    switch (key) {
      case 32:
        return "SPACE";
      case 256:
        return "ESCAPE";
      case 257:
        return "RETURN";
      case 258:
        return "TAB";
      case 259:
        return "BACK";
      case 261:
        return "DELETE";
      case 262:
        return "RIGHT";
      case 263:
        return "LEFT";
      case 264:
        return "DOWN";
      case 265:
        return "UP";
      case 340:
        return "LSHIFT";
      case 344:
        return "RSHIFT";
      case 341:
        return "LCONTROL";
      case 345:
        return "RCONTROL";
      default:
        return null;
    }
  }

  @Override
  public boolean isIntegratedServer() {
    return mc().isIntegratedServerRunning();
  }

}
//?}
//? if 1.8 {
public final class LegacyFabricClientPlatform implements ClientPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int VIEW_WINDOW_TICK_INTERVAL = 2;

  private final LegacyFabricCameraPlatform cameraPlatform;
  private final Path configDir;

  private boolean unfocusedPlayAllowed;

  private boolean windowSettled;

  private volatile boolean leaveRequested;

  private volatile CreateWorldOptions pendingWorldOptions;

  private volatile int reloadTicksRemaining = -1;

  private volatile boolean vanillaCameraRestored;

  private volatile ViewWindow viewWindow;

  private int viewWindowTicks;

  private static final java.util.concurrent.atomic.AtomicLong DRAWN_FRAMES =
      new java.util.concurrent.atomic.AtomicLong();

  private long chatClearedAtFrame;

  private static volatile String screenshotRenderer;

  private static final java.util.concurrent.ExecutorService SCREENSHOT_WRITER =
      java.util.concurrent.Executors.newSingleThreadExecutor(
          r -> {
            Thread t = new Thread(r, "Minecheck-screenshot");
            t.setDaemon(true);
            return t;
          });

  LegacyFabricClientPlatform(Path configDir) {
    this.configDir = configDir;
    this.cameraPlatform = new LegacyFabricCameraPlatform(configDir);
  }

  public static MinecraftClient client() {
    return MinecraftClient.getInstance();
  }

  private static MinecraftClient mc() {
    return MinecraftClient.getInstance();
  }

  public static void notifyFrameDrawn() {
    markClientThread();
    DRAWN_FRAMES.incrementAndGet();
  }

  private static volatile Thread clientThread;

  static void markClientThread() {
    clientThread = Thread.currentThread();
  }

  private static boolean isClientThread() {
    return clientThread == Thread.currentThread();
  }

  @Override
  public CameraPlatform camera() {
    return cameraPlatform;
  }

  void installCameraBindings() {
    cameraPlatform.registerBindings();
  }

  void allowUnfocusedPlay() {
    if (unfocusedPlayAllowed) {
      return;
    }
    mc().options.pauseOnLostFocus = false;
    unfocusedPlayAllowed = true;
  }

  void hideWindowIfConfigured() {
    if (windowSettled) {
      return;
    }
    windowSettled = true;
    if (!GameWindowPolicy.hide(configDir)) {
      return;
    }
    LOG.warning(
        "Minecheck: hideGameWindow is on, but this line's LWJGL 2 has no hidden window — the game"
            + " window stays mapped (pause-on-focus-loss is still off)");
  }

  private static void onClientThread(Runnable r) {
    MinecraftClient client = mc();
    if (client == null) {
      return;
    }
    if (isClientThread()) {
      r.run();
    } else {
      client.execute(
          () -> {
            r.run();
            return null;
          });
    }
  }

  @Override
  public void runOnClientThread(Runnable action) {
    onClientThread(action);
  }


  @Override
  public void reloadResources() {
    onClientThread(
        () -> {
          mc().reloadResources();
          reloadTicksRemaining = 2;
        });
  }

  @Override
  public boolean isResourceReloadSettled() {
    return reloadTicksRemaining <= 0;
  }


  @Override
  public net.minecheck.platform.api.WorldStorage worlds() {
    return new net.minecheck.common.world.SavesWorldStorage(
        mc().runDirectory.toPath().resolve("saves"));
  }


  private static net.minecraft.server.world.ServerWorld checkpointWorld() {
    IntegratedServer server = mc().getServer();
    return server == null ? null : server.getWorld(0);
  }

  @Override
  public Path worldDirectory() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    return level == null ? null : level.getSaveHandler().getWorldFolder().toPath();
  }

  private <T> T onServerThread(java.util.function.Supplier<T> action) {
    LegacyFabricServerPlatform platform = LegacyFabricServerPlatform.current();
    if (platform == null || mc().getServer() == null) {
      return action.get();
    }
    return platform.onServerThread(action);
  }

  @Override
  public String playerNbt() {
    return onServerThread(() -> playerNbtNow());
  }

  private String playerNbtNow() {
    MinecraftClient client = mc();
    IntegratedServer server = client.getServer();
    if (server == null || client.player == null) {
      return null;
    }
    net.minecraft.entity.player.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(client.player.getUuid());
    if (player == null) {
      return null;
    }
    NbtCompound tag = new NbtCompound();
    player.saveSelfToNbt(tag);
    stripVolatile(tag);
    return tag.toString();
  }

  @Override
  public boolean restorePlayerNbt(String snbt) {
    return onServerThread(() -> restorePlayerNbtNow(snbt));
  }

  private boolean restorePlayerNbtNow(String snbt) {
    MinecraftClient client = mc();
    IntegratedServer server = client.getServer();
    if (server == null || client.player == null || snbt == null) {
      return false;
    }
    net.minecraft.entity.player.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(client.player.getUuid());
    if (player == null) {
      return false;
    }
    try {
      NbtCompound tag = net.minecraft.nbt.StringNbtReader.parse(snbt);
      player.fromNbt(tag);
      net.minecraft.nbt.NbtList pos = tag.getList("Pos", 6);
      if (pos.size() == 3) {
        player.networkHandler.requestTeleport(
            pos.getDouble(0), pos.getDouble(1), pos.getDouble(2), player.yaw, player.pitch);
      }
      return true;
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return java.util.Collections.emptyMap();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<String, String>();
    NbtCompound rules = level.getGameRules().getNbt();
    for (Object rawKey : rules.getKeys()) {
      out.put((String) rawKey, rules.getString((String) rawKey));
    }
    return out;
  }

  @Override
  public boolean setGameRule(String name, String value) {
    return integratedCommand("gamerule " + name + " " + value);
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    return onServerThread(() -> captureStructureNow(x, y, z, sizeX, sizeY, sizeZ, ignoreEntities));
  }

  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return null;
    }
    NbtCompound tag =
        net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.capture(
            level,
            new net.minecraft.util.math.BlockPos(x, y, z),
            sizeX,
            sizeY,
            sizeZ,
            ignoreEntities);
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    return onServerThread(() -> placeStructureNow(x, y, z, structure));
  }

  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null || structure == null) {
      return false;
    }
    try {
      NbtCompound tag =
          net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      return net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.place(
          level, new net.minecraft.util.math.BlockPos(x, y, z), tag);
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  @Override
  public boolean configureStructureBlock(
      int x,
      int y,
      int z,
      String name,
      int sizeX,
      int sizeY,
      int sizeZ,
      int offsetX,
      boolean ignoreEntities,
      String mode,
      boolean showBoundingBox) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    level.setBlockState(
        pos,
        net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.BLOCK
            .getDefaultState(),
        3);
    if (level.getBlockEntity(pos) == null) {
      level.setBlockEntity(
          pos, new net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity());
    }
    net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
        net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(level, pos);
    if (tile == null) {
      return false;
    }
    tile.configure(name, sizeX, sizeY, sizeZ, offsetX, ignoreEntities, mode, showBoundingBox);
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
        net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(
            level, new net.minecraft.util.math.BlockPos(x, y, z));
    return tile != null && tile.save();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
        net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(
            level, new net.minecraft.util.math.BlockPos(x, y, z));
    return tile != null && tile.load();
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      new java.util.HashSet<String>(
          java.util.Arrays.asList(
              "Air",
              "Motion",
              "XpSeed",
              "foodTickTimer",
              "foodExhaustionLevel",
              "HurtTime",
              "HurtByTimestamp",
              "DeathTime",
              "FallDistance",
              "Fire",
              "OnGround",
              "PortalCooldown",
              "Score",
              "warning_level",
              "ticks_since_last_warning",
              "last_warning"));

  private static void stripVolatile(NbtCompound tag) {
    for (Object rawKey : new java.util.ArrayList<Object>(tag.getKeys())) {
      String key = (String) rawKey;
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof NbtCompound) {
        stripVolatile((NbtCompound) value);
      } else if (value instanceof net.minecraft.nbt.NbtList) {
        net.minecraft.nbt.NbtList list = (net.minecraft.nbt.NbtList) value;
        for (int i = 0; i < list.size(); i++) {
          stripVolatile(list.getCompound(i));
        }
      }
    }
  }

  @Override
  public Long worldTime() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level != null) {
      return level.getTimeOfDay();
    }
    MinecraftClient client = mc();
    return client.world == null ? null : client.world.getTimeOfDay();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    return integratedCommand("time set " + ticks);
  }

  @Override
  public String weather() {
    net.minecraft.world.World level = checkpointWorld();
    if (level == null) {
      MinecraftClient client = mc();
      level = client.world;
    }
    if (level == null) {
      return null;
    }
    net.minecraft.world.level.LevelProperties props = level.getLevelProperties();
    if (props.isThundering()) {
      return "thunder";
    }
    return props.isRaining() ? "rain" : "clear";
  }

  @Override
  public boolean setWeather(String weather) {
    boolean queued = integratedCommand("weather " + weather + " 1000000");
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (queued && level != null) {
      net.minecraft.world.level.LevelProperties props = level.getLevelProperties();
      boolean wet = "rain".equals(weather) || "thunder".equals(weather);
      props.setRaining(wet);
      props.setRainTime(1000000);
      props.setThundering("thunder".equals(weather));
      props.setThunderTime(1000000);
    }
    return queued;
  }

  private boolean integratedCommand(String command) {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    if (server.isOnThread()) {
      server.getCommandManager().execute(server, command);
      return true;
    }
    java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
    server.submit(
        () -> {
          try {
            server.getCommandManager().execute(server, command);
          } finally {
            done.countDown();
          }
        });
    try {
      if (!done.await(10, java.util.concurrent.TimeUnit.SECONDS)) {
        return false;
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return false;
    }
    return true;
  }

  @Override
  public void joinLocalWorld(String worldName) {
    File save = new File(new File(mc().runDirectory, "saves"), worldName + "/level.dat");
    if (!save.isFile()) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () ->
            mc().startIntegratedServer(
                    worldName,
                    worldName,
                    new LevelInfo(
                        0L, GameMode.SURVIVAL, false, false, LevelGeneratorType.DEFAULT)));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    LevelInfo info =
        new LevelInfo(
            options.seed(),
            gameMode(options.gamemode()),
            options.structures(),
            false,
            LevelGeneratorType.FLAT);
    info.setGeneratorOptions(LegacyFlatWorldSettings.declaration());
    if (options.allowCheats()) {
      info.enableCommands();
    }
    pendingWorldOptions = options;
    onClientThread(() -> mc().startIntegratedServer(options.name(), options.name(), info));
  }

  @Override
  public void joinServer(String address) {
    String host = address;
    int port = 25565;
    int colon = address.lastIndexOf(':');
    if (colon > 0 && address.indexOf(']') < colon) {
      host = address.substring(0, colon);
      try {
        port = Integer.parseInt(address.substring(colon + 1));
      } catch (NumberFormatException e) {
        throw new IllegalArgumentException("invalid server port in: " + address, e);
      }
    }
    String finalHost = host;
    int finalPort = port;
    onClientThread(
        () -> {
          MinecraftClient client = mc();
          client.setScreen(new ConnectScreen(client.currentScreen, client, finalHost, finalPort));
          LOG.info(String.format("joinServer: ConnectScreen(%s:%s)", finalHost, finalPort));
        });
  }

  @Override
  public void leaveWorld() {
    leaveRequested = true;
  }

  void applyPendingLeave() {
    if (!leaveRequested) {
      return;
    }
    MinecraftClient client = mc();
    if (!isClientThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    leaveRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null
        && !client.isIntegratedServerRunning()
        && client.getNetworkHandler() != null) {
      client.getNetworkHandler().clearWorld();
    }
    client.connect(null);
    client.setScreen(new TitleScreen());
  }

  private volatile boolean quitRequested;

  @Override
  public void quit() {
    quitRequested = true;
  }

  void applyPendingQuit() {
    if (!quitRequested) {
      return;
    }
    MinecraftClient client = mc();
    if (!isClientThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    quitRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null && client.isIntegratedServerRunning()) {
      net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
      if (server != null) {
        for (net.minecraft.server.world.ServerWorld world : server.worlds) {
          if (world == null) {
            continue;
          }
          world.getChunkProvider().saveChunks(true, null);
          world.getChunkProvider().flushChunks();
        }
      }
      client.connect(null);
      client.setScreen(new TitleScreen());
    }
    client.scheduleStop();
  }

  @Override
  public boolean isInWorld() {
    return mc().player != null && mc().world != null;
  }

  @Override
  public boolean isWorldReady() {
    ClientPlayerEntity player = mc().player;
    return player != null && mc().currentScreen == null && player.onGround;
  }

  @Override
  public boolean isOnTitleScreen() {
    return mc().currentScreen instanceof TitleScreen;
  }

  @Override
  public boolean isConnecting() {
    return mc().currentScreen instanceof ConnectScreen;
  }

  @Override
  public boolean isLoggingIn() {
    MinecraftClient client = mc();
    if (client.player != null) {
      return false;
    }
    ClientPlayNetworkHandler handler = client.getNetworkHandler();
    if (handler == null) {
      return false;
    }
    ClientConnection connection = connectionOf(handler);
    return connection != null && connection.isOpen();
  }

  private static ClientConnection connectionOf(ClientPlayNetworkHandler handler) {
    for (Class<?> type = handler.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (ClientConnection.class.isAssignableFrom(field.getType())) {
          try {
            field.setAccessible(true);
            return (ClientConnection) field.get(handler);
          } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
          }
        }
      }
    }
    return null;
  }

  @Override
  public boolean isConnectFailed() {
    return mc().currentScreen instanceof DisconnectedScreen;
  }

  @Override
  public boolean isBootComplete() {
    return true;
  }

  @Override
  public float worldLoadProgress() {
    return -1f;
  }

  @Override
  public boolean isWorldGenSettled() {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      LOG.warning("worldGenSettled: not in a local/integrated world; treating as settled");
      return true;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      LOG.warning("worldGenSettled: no overworld loaded; treating as settled");
      return true;
    }
    BlockPos spawn = overworld.getSpawnPos();
    return overworld.getChunkProvider().chunkExists(spawn.getX() >> 4, spawn.getZ() >> 4);
  }


  @Override
  public boolean keyDown(String key) {
    int code = resolveKey(key);
    if (code == Keyboard.KEY_NONE) {
      return false;
    }
    onClientThread(
        () ->
            InjectedInput.run(
                () -> {
                  Screen screen = mc().currentScreen;
                  if (screen != null) {
                    invokeScreen(
                        screen, "keyPressed", new Class<?>[] {char.class, int.class}, 0, code);
                    if (mc().currentScreen != screen) {
                      return;
                    }
                    if (code == Keyboard.KEY_ESCAPE || code == inventoryKeyCode()) {
                      mc().setScreen(null);
                      return;
                    }
                    if (code == Keyboard.KEY_RETURN && screen instanceof ChatScreen) {
                      TextFieldWidget field = findTextField(screen);
                      String text = field == null ? "" : field.getText();
                      if (!text.isEmpty()
                          && mc().player != null
                          && mc().getNetworkHandler() != null) {
                        ClientPlayerEntity player = mc().player;
                        for (String line :
                            text.startsWith("/")
                                ? LegacyCommandShim.expandForLegacy(
                                    text.substring(1),
                                    player.getGameProfile().getName(),
                                    player.x,
                                    LegacyEntitySpace.feetY(player),
                                    player.z)
                                : java.util.Collections.singletonList(text)) {
                          mc().getNetworkHandler()
                              .sendPacket(
                                  new ChatMessageC2SPacket(line.equals(text) ? line : "/" + line));
                        }
                      }
                      mc().setScreen(null);
                    }
                    return;
                  }
                  pressKeyCode(code, true);
                }));
    return true;
  }

  @Override
  public void keyUp(String key) {
    int code = resolveKey(key);
    if (code != Keyboard.KEY_NONE) {
      onClientThread(() -> InjectedInput.run(() -> pressKeyCode(code, false)));
    }
  }

  private static void pressKeyCode(int code, boolean down) {
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  private static void pressMouseCode(int button, boolean down) {
    int code = -100 + button;
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  @Override
  public boolean mouseDown(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, true)));
    return true;
  }

  @Override
  public void mouseUp(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, false)));
  }

  private static int resolveKey(String key) {
    if (key.startsWith("key.")) {
      for (KeyBinding binding : keyBindings(mc().options)) {
        if (key.equals(binding.getTranslationKey())) {
          return binding.getCode();
        }
      }
      LOG.warning(String.format("keyDown: unknown binding '%s'", key));
      return Keyboard.KEY_NONE;
    }
    int code = Keyboard.getKeyIndex(key.toUpperCase(Locale.ROOT));
    if (code == Keyboard.KEY_NONE && key.equalsIgnoreCase("enter")) {
      code = Keyboard.KEY_RETURN;
    }
    if (code == Keyboard.KEY_NONE) {
      LOG.warning(String.format("keyDown: unresolvable key name '%s'", key));
    }
    return code;
  }

  private static int inventoryKeyCode() {
    for (KeyBinding binding : keyBindings(mc().options)) {
      if ("key.inventory".equals(binding.getTranslationKey())) {
        return binding.getCode();
      }
    }
    return -1;
  }

  private static List<KeyBinding> keyBindings(Object options) {
    List<KeyBinding> out = new ArrayList<>();
    for (Class<?> type = options.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        try {
          field.setAccessible(true);
          Object value = field.get(options);
          if (value instanceof KeyBinding) {
            out.add((KeyBinding) value);
          } else if (value instanceof KeyBinding[]) {
            for (KeyBinding binding : (KeyBinding[]) value) {
              if (binding != null) {
                out.add(binding);
              }
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }


  @Override
  public PlayerInfo getPlayer() {
    MinecraftClient client = mc();
    ClientPlayerEntity player = client.player;
    if (player == null || client.world == null) {
      return null;
    }
    return new PlayerInfo(
        player.getGameProfile().getName(),
        player.x,
        LegacyEntitySpace.feetY(player),
        player.z,
        dimensionName(player));
  }

  private static String dimensionName(ClientPlayerEntity player) {
    int id = 0;
    try {
      Field field = Entity.class.getDeclaredField("dimension");
      field.setAccessible(true);
      id = field.getInt(player);
    } catch (ReflectiveOperationException | RuntimeException e) {
    }
    switch (id) {
      case -1:
        return "minecraft:the_nether";
      case 1:
        return "minecraft:the_end";
      case 0:
        return "minecraft:overworld";
      default:
        return "minecraft:dimension_" + id;
    }
  }

  @Override
  public void setLook(float pitch, float yaw) {
    onClientThread(
        () -> {
          ClientPlayerEntity player = mc().player;
          if (player != null) {
            player.pitch = pitch;
            player.yaw = yaw;
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    onClientThread(
        () -> {
          ClientPlayerEntity player = mc().player;
          if (player == null) {
            return;
          }
          double dx = x - player.x;
          double dy = y - LegacyEntitySpace.eyeY(player);
          double dz = z - player.z;
          double horizontal = Math.sqrt(dx * dx + dz * dz);
          player.yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
          player.pitch = (float) -(Math.atan2(dy, horizontal) * 180.0 / Math.PI);
        });
  }

  @Override
  public BlockPosition getTargetBlock(String entityName) {
    MinecraftClient client = mc();
    if (client.player == null
        || client.world == null
        || !client.player.getGameProfile().getName().equals(entityName)) {
      return null;
    }
    return getCrosshairBlock();
  }

  @Override
  public BlockPosition getCrosshairBlock() {
    MinecraftClient client = mc();
    if (client.world == null || client.player == null) {
      return null;
    }
    ClientPlayerEntity player = client.player;
    Vec3d start = new Vec3d(player.x, LegacyEntitySpace.eyeY(player), player.z);
    Vec3d direction = directionOf(player);
    Vec3d end = start.add(direction.x * 5.0, direction.y * 5.0, direction.z * 5.0);
    BlockHitResult hit = client.world.rayTrace(start, end);
    if (hit == null || hit.hitResult != HitResultType.BLOCK) {
      return null;
    }
    return new BlockPosition(
        hit.getBlockPos().getX(), hit.getBlockPos().getY(), hit.getBlockPos().getZ());
  }

  private static Vec3d directionOf(ClientPlayerEntity player) {
    float pitch = (float) Math.toRadians(player.pitch);
    float yaw = (float) Math.toRadians(player.yaw);
    return new Vec3d(
        -Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
  }

  @Override
  public List<EntityInfo> findNearbyEntities(String type) {
    MinecraftClient client = mc();
    net.minecraft.world.World level = checkpointWorld();
    if (level == null) {
      level = client.world;
    }
    if (level == null) {
      return java.util.Collections.emptyList();
    }
    Identifier typeId = type == null ? null : new Identifier(type.toLowerCase(Locale.ROOT));
    List<EntityInfo> out = new ArrayList<>();
    for (Object candidate : level.loadedEntities) {
      Entity entity = (Entity) candidate;
      Identifier actual = entityTypeId(entity);
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.getEntityId(),
              actual == null ? "" : actual.toString(),
              entity.x,
              entity.y,
              entity.z,
              new java.util.HashSet<>(LegacyCommandShim.tagsOf(entity))));
    }
    return java.util.Collections.unmodifiableList(out);
  }

  private static Identifier entityTypeId(Entity entity) {
    String legacy = EntityType.getEntityName(entity);
    return legacy == null
        ? new Identifier("minecraft", "player")
        : new Identifier(LegacyFabricNbt.modernEntityId(legacy));
  }


  @Override
  public void runCommand(String command) {
    MinecraftClient client = mc();
    ClientPlayerEntity player = client.player;
    if (player == null || client.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    List<String> lines =
        LegacyCommandShim.expandForLegacy(
            LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command),
            player.getGameProfile().getName(),
            player.x,
            LegacyEntitySpace.feetY(player),
            player.z);
    IntegratedServer server = client.getServer();
    ServerPlayerEntity self =
        server == null
            ? null
            : server.getPlayerManager().getPlayer(player.getGameProfile().getName());
    if (self == null) {
      for (String line : lines) {
        client.getNetworkHandler().sendPacket(new ChatMessageC2SPacket("/" + line));
      }
      return;
    }
    onClientThread(
        () -> {
          for (String line : lines) {
            runIntegratedCommand(server, self, line);
          }
        });
  }

  private static void runIntegratedCommand(
      net.minecraft.server.MinecraftServer server, ServerPlayerEntity self, String cmd) {
    net.minecraft.server.world.ServerWorld world = server.getWorld(0);
    Integer rule = LegacyCommandShim.gameruleValue(world, cmd);
    Integer entity = rule == null ? LegacyCommandShim.executeIfEntity(world, cmd) : null;
    Integer data =
        rule == null && entity == null ? LegacyCommandShim.dataGetEntity(world, cmd) : null;
    Integer tagged =
        rule == null && entity == null && data == null
            ? LegacyCommandShim.tagCommand(world, cmd)
            : null;
    Integer conditional =
        rule == null && entity == null && data == null && tagged == null
            ? LegacyCommandShim.executeIfBlock(world, cmd)
            : null;
    if (rule == null && entity == null && data == null && tagged == null && conditional == null) {
      server.getCommandManager().execute(self, cmd);
    }
  }

  @Override
  public void useItemOnTarget() {
    MinecraftClient client = mc();
    if (client.player == null || client.interactionManager == null || client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    ClientPlayerEntity player = client.player;
    Vec3d start = new Vec3d(player.x, LegacyEntitySpace.eyeY(player), player.z);
    Vec3d direction = directionOf(player);
    Vec3d end = start.add(direction.x * 5.0, direction.y * 5.0, direction.z * 5.0);
    BlockHitResult hit = client.world.rayTrace(start, end);
    if (hit == null || hit.hitResult != HitResultType.BLOCK) {
      return;
    }
    client.interactionManager.onRightClick(
        player, client.world, player.getStackInHand(), hit.getBlockPos(), hit.direction, hit.pos);
  }

  @Override
  public boolean openSignEditor(BlockPosition pos) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockEntity blockEntity =
        client.world.getBlockEntity(
            new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()));
    if (!(blockEntity instanceof SignBlockEntity)) {
      return false;
    }
    onClientThread(() -> client.setScreen(new SignEditScreen((SignBlockEntity) blockEntity)));
    return true;
  }


  @Override
  public boolean clickGui(int button, double x, double y) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    return invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        (int) x,
        (int) y,
        button);
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    List<ButtonWidget> byLabel = new ArrayList<>();
    List<ButtonWidget> byClass = new ArrayList<>();
    for (ButtonWidget widget : buttons(screen)) {
      String label = labelOf(widget).trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains(wanted)) {
        byClass.add(widget);
      }
    }
    List<ButtonWidget> matches = byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    ButtonWidget target = matches.get(at);
    int clickX = target.x + intField(target, "width") / 2;
    int clickY = target.y + intField(target, "height") / 2;
    invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    invokeScreen(
        screen,
        "mouseReleased",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    return true;
  }

  private static List<ButtonWidget> buttons(Screen screen) {
    List<ButtonWidget> out = new ArrayList<>();
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!List.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof List)) {
            continue;
          }
          for (Object element : (List<?>) value) {
            if (element instanceof ButtonWidget) {
              out.add((ButtonWidget) element);
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }

  private static String labelOf(ButtonWidget widget) {
    try {
      Method message = ButtonWidget.class.getMethod("getMessage");
      Object value = message.invoke(widget);
      String text = textOf(value);
      if (text != null) {
        return text;
      }
    } catch (ReflectiveOperationException | RuntimeException ignored) {
    }
    for (Class<?> type = widget.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        boolean isText = Text.class.isAssignableFrom(field.getType());
        boolean isLabelString =
            field.getType() == String.class
                && (field.getName().equals("message") || field.getName().equals("label"));
        if (!isText && !isLabelString) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(widget);
          if (value instanceof String) {
            return (String) value;
          }
          String text = textOf(value);
          if (text != null) {
            return text;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return "";
  }

  private static int intField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return 0;
  }

  private static boolean booleanField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getBoolean(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return true;
  }

  private static String textOf(Object value) {
    if (value == null) {
      return null;
    }
    for (String name : new String[] {"getString", "asString", "getText", "asFormattedString"}) {
      try {
        Method method = value.getClass().getMethod(name);
        Object text = method.invoke(value);
        if (text instanceof String) {
          return (String) text;
        }
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return null;
  }

  @Override
  public boolean typeText(String text, String target) {
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    if ((kind.equals("chat") || kind.equals("command"))
        && !(mc().currentScreen instanceof ChatScreen)) {
      mc().setScreen(new ChatScreen(kind.equals("command") ? "/" : ""));
    }
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        typed |=
            invokeScreen(
                screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
      }
      return typed;
    }
    if (!field.isFocused()) {
      field.setFocused(true);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      dispatched |=
          invokeScreen(
              screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
    }
    return dispatched;
  }

  private static TextFieldWidget findTextField(Screen screen) {
    TextFieldWidget first = null;
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!TextFieldWidget.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof TextFieldWidget)) {
            continue;
          }
          TextFieldWidget box = (TextFieldWidget) value;
          if (!booleanField(box, "visible")) {
            continue;
          }
          if (box.isFocused()) {
            return box;
          }
          if (first == null) {
            first = box;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return first;
  }

  private static boolean invokeScreen(
      Screen screen, String name, Class<?>[] parameterTypes, Object... args) {
    try {
      Method method = Screen.class.getDeclaredMethod(name, parameterTypes);
      method.setAccessible(true);
      Object result = method.invoke(screen, args);
      return !(result instanceof Boolean) || (Boolean) result;
    } catch (ReflectiveOperationException | RuntimeException e) {
      return false;
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient client = mc();
    if (!(client.currentScreen instanceof HandledScreen)) {
      return false;
    }
    HandledScreen screen = (HandledScreen) client.currentScreen;
    client.interactionManager.clickSlot(
        screen.screenHandler.syncId, slot, button, itemAction(actionType), client.player);
    return true;
  }

  private static int itemAction(String type) {
    switch (type == null ? "" : type.toLowerCase(Locale.ROOT)) {
      case "quick_move":
        return 1;
      case "swap":
        return 2;
      case "clone":
        return 3;
      case "throw":
        return 4;
      case "quick_craft":
        return 5;
      case "pickup_all":
        return 6;
      default:
        return 0;
    }
  }

  @Override
  public void openChat(String mode) {
    boolean command = mode != null && mode.equalsIgnoreCase("command");
    onClientThread(() -> mc().setScreen(new ChatScreen(command ? "/" : "")));
  }

  @Override
  public boolean isScreenOpen(String screenId) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    if (screenId == null || screenId.isEmpty()) {
      return screen instanceof HandledScreen;
    }
    String name = screen.getClass().getSimpleName().toLowerCase(Locale.ROOT);
    switch (screenId) {
      case "inventory":
        return name.contains("inventoryscreen");
      case "chat":
        return screen instanceof ChatScreen;
      case "beacon":
        return name.contains("beacon");
      case "sign":
        return name.contains("signedit");
      case "chest":
        return name.contains("chest");
      case "crafting":
        return name.contains("crafting");
      case "furnace":
        return name.contains("furnace");
      default:
        return false;
    }
  }

  private static HandledScreen openScreen(String screenId) {
    Screen screen = mc().currentScreen;
    if (!(screen instanceof HandledScreen)) {
      throw new IllegalStateException("no container screen is open");
    }
    return (HandledScreen) screen;
  }

  @Override
  public int slotCount(String screenId) {
    try {
      return openScreen(screenId).screenHandler.slots.size();
    } catch (IllegalStateException e) {
      return 0;
    }
  }

  @Override
  public SlotInfo getSlot(int index, String screenId) {
    List<Slot> slots = openScreen(screenId).screenHandler.slots;
    if (index < 0 || index >= slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (slots.size() - 1) + ")");
    }
    ItemStack stack = slots.get(index).getStack();
    if (stack == null || stack.count <= 0) {
      return new SlotInfo(true, null, 0, null);
    }
    Object rawItemId = Item.REGISTRY.getIdentifier(stack.getItem());
    String itemId = rawItemId == null ? null : rawItemId.toString();
    NbtCompound nbt = stack.getNbt();
    return new SlotInfo(
        false,
        LegacyFabricNbt.modernId(itemId == null ? "" : itemId),
        stack.count,
        nbt == null ? null : LegacyFabricNbt.toMap(nbt));
  }


  @Override
  public BlockInfo getBlock(BlockPosition pos) {
    MinecraftClient client = mc();
    net.minecraft.world.World level = checkpointWorld();
    if (level == null) {
      level = client.world;
    }
    if (level == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
    if (!level.getChunkProvider().chunkExists(pos.x() >> 4, pos.z() >> 4)) {
      return null;
    }
    Block block = level.getBlockState(blockPos).getBlock();
    BlockEntity blockEntity = level.getBlockEntity(blockPos);
    Object rawBlockId = Block.REGISTRY.getIdentifier(block);
    String blockId = rawBlockId == null ? null : rawBlockId.toString();
    NbtCompound blockEntityTag = new NbtCompound();
    if (blockEntity != null) {
      blockEntity.toNbt(blockEntityTag);
    }
    return new BlockInfo(
        LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId),
        blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntityTag));
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }


  @Override
  public Integer groundHeight(int x, int z) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    if (!isChunkLoaded(x >> 4, z >> 4)) {
      return null;
    }
    for (int y = client.world.getEffectiveHeight() - 1; y >= 0; y--) {
      if (!client.world.isAir(new net.minecraft.util.math.BlockPos(x, y, z))) {
        return y + 1;
      }
    }
    return 0;
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftClient client = mc();
    return client.world != null && client.world.getChunkProvider().chunkExists(chunkX, chunkZ);
  }


  @Override
  public void pinClientClock() {
    MinecraftClient client = mc();
    applyPendingWorldSettings(client);
    ClientWorld level = client.world;
    if (level == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    if (server.worlds == null || server.worlds.length == 0) {
      return;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getTimeOfDay();
    level.setTimeOfDay(serverTime);
  }

  private void applyPendingWorldSettings(MinecraftClient client) {
    CreateWorldOptions options = pendingWorldOptions;
    if (options == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    if (server.worlds == null || server.worlds.length == 0) {
      return;
    }
    pendingWorldOptions = null;
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld != null) {
      if (!options.mobSpawning()) {
        overworld.getGameRules().setGameRule("doMobSpawning", "false");
      }
      if (!options.daylightCycle()) {
        overworld.getGameRules().setGameRule("doDaylightCycle", "false");
      }
      if (!options.weatherCycle()) {
        overworld.getGameRules().setGameRule("doWeatherCycle", "false");
      }
    }
    server.setDifficulty(difficulty(options.difficulty()));
  }

  private static GameMode gameMode(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "survival":
        return GameMode.SURVIVAL;
      case "adventure":
        return GameMode.ADVENTURE;
      case "spectator":
        return GameMode.ADVENTURE;
      default:
        return GameMode.CREATIVE;
    }
  }

  private static Difficulty difficulty(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "peaceful":
        return Difficulty.PEACEFUL;
      case "easy":
        return Difficulty.EASY;
      case "hard":
        return Difficulty.HARD;
      default:
        return Difficulty.NORMAL;
    }
  }

  private static volatile boolean renderTickDeltaPinned;

  private static volatile boolean renderTickDeltaUnavailable;

  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored || renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    try {
      for (Field field : MinecraftClient.class.getDeclaredFields()) {
        if (!field.getType().getSimpleName().equals("ClientTickTracker")) {
          continue;
        }
        field.setAccessible(true);
        Object tracker = field.get(mc());
        for (Field inner : tracker.getClass().getDeclaredFields()) {
          if (inner.getType() != float.class) {
            continue;
          }
          inner.setAccessible(true);
          inner.setFloat(tracker, 1.0f);
          renderTickDeltaPinned = true;
          LOG.info("Minecheck: pinned the render tick delta to 1");
          return;
        }
      }
      renderTickDeltaUnavailable = true;
      LOG.warning("Minecheck: no render tick tracker — captures keep the vanilla partial tick");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  @Override
  public void setVanillaCameraRestored(boolean restored) {
    vanillaCameraRestored = restored;
    if (restored) {
      LOG.warning(
          "Minecheck: restoreVanillaCamera is on — the camera/render path is left untouched and"
              + " every capture fails: "
              + ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
    }
  }

  @Override
  public void setViewWindow(ViewWindow window) {
    viewWindow = window;
  }

  @Override
  public void pumpViewWindow() {
    if (reloadTicksRemaining > 0) {
      reloadTicksRemaining--;
    }
    ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    try {
      Framebuffer framebuffer = mc().getFramebuffer();
      int width = framebuffer.textureWidth;
      int height = framebuffer.textureHeight;
      if (width <= 0 || height <= 0) {
        return;
      }
      window.offerFrame(readFramebuffer(), width, height);
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read a frame for the view window", e);
      window.close();
      viewWindow = null;
    }
  }

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    String name = glfwKeyName(glfwKey);
    if (name == null) {
      return;
    }
    int code = Keyboard.getKeyIndex(name);
    if (code == Keyboard.KEY_NONE) {
      return;
    }
    onClientThread(() -> pressKeyCode(code, down));
  }


  private static int[] readFramebuffer() {
    Framebuffer framebuffer = mc().getFramebuffer();
    int width = framebuffer.textureWidth;
    int height = framebuffer.textureHeight;
    ByteBuffer buffer = org.lwjgl.BufferUtils.createByteBuffer(width * height * 4);
    int previous = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
    GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer.fbo);
    try {
      GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
      GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
    } finally {
      GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, previous);
    }
    int[] argb = new int[width * height];
    for (int row = 0; row < height; row++) {
      int from = (height - 1 - row) * width * 4; // GL's origin is the bottom-left
      int to = row * width;
      for (int column = 0; column < width; column++) {
        int pixel = from + column * 4;
        argb[to + column] =
            (buffer.get(pixel + 3) & 0xFF) << 24
                | (buffer.get(pixel) & 0xFF) << 16
                | (buffer.get(pixel + 1) & 0xFF) << 8
                | (buffer.get(pixel + 2) & 0xFF);
      }
    }
    return argb;
  }

  @Override
  public void requestScreenshot(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, true));
  }

  @Override
  public void requestFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, false));
  }

  @Override
  public void writeFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    request.running();
    encodeFrame(
        request,
        new File(mc().runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath());
  }

  private void captureScreenshot(ScreenshotRequest request, boolean write) {
    MinecraftClient client = mc();
    boolean clearChat = !request.chatVisible() && client.world != null;
    if (clearChat && !request.prepared()) {
      client.inGameHud.getChatHud().clear();
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    Framebuffer framebuffer = client.getFramebuffer();
    int frameWidth = framebuffer.textureWidth;
    int frameHeight = framebuffer.textureHeight;
    if (frameWidth <= 0 || frameHeight <= 0) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    if (frameWidth != request.frameWidth() || frameHeight != request.frameHeight()) {
      try {
        Display.setDisplayMode(new DisplayMode(request.frameWidth(), request.frameHeight()));
      } catch (org.lwjgl.LWJGLException e) {
        request.fail("could not resize the client window: " + e.getMessage());
        return;
      }
      request.retry(
          "the client window is "
              + frameWidth
              + "x"
              + frameHeight
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int guiScale = new Window(client, Display.getWidth(), Display.getHeight()).getScaleFactor();
    int x = 0;
    int y = 0;
    int cropWidth = frameWidth;
    int cropHeight = frameHeight;
    if (request.hasRegion()) {
      long unit = request.unit().equals(ScreenshotRequest.UNIT_GUI) ? guiScale : 1;
      long left = (long) request.x() * unit;
      long top = (long) request.y() * unit;
      long right = left + (long) request.width() * unit;
      long bottom = top + (long) request.height() * unit;
      long fromX = Math.max(0, left);
      long fromY = Math.max(0, top);
      long toX = Math.min(frameWidth, right);
      long toY = Math.min(frameHeight, bottom);
      if (toX <= fromX || toY <= fromY) {
        request.fail(
            "region "
                + request.width()
                + "x"
                + request.height()
                + " at ("
                + request.x()
                + ", "
                + request.y()
                + ") "
                + request.unit()
                + " has no overlap with the "
                + frameWidth
                + "x"
                + frameHeight
                + " frame");
        return;
      }
      x = (int) fromX;
      y = (int) fromY;
      cropWidth = (int) (toX - fromX);
      cropHeight = (int) (toY - fromY);
    }

    int[] frame;
    try {
      frame = readFramebuffer();
    } catch (RuntimeException e) {
      request.fail("framebuffer read failed: " + e.getMessage());
      return;
    }
    if (screenshotRenderer == null) {
      screenshotRenderer = GL11.glGetString(GL11.GL_RENDERER);
    }
    request.running();
    if (!write) {
      readFrame(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale);
      return;
    }
    Path targetPath =
        new File(client.runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale, targetPath);
  }

  private static void readFrame(
      ScreenshotRequest request,
      int[] source,
      int sourceWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * sourceWidth + sx];
              }
            }
            request.succeedFrame(outWidth, outHeight, pixels, Digests.sha256(pixels), guiScale);
          } catch (RuntimeException e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void encodeFrame(ScreenshotRequest request, Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            writePng(
                request,
                request.pixels(),
                request.outWidth(),
                request.outHeight(),
                target,
                request.guiScale());
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writeScreenshot(
      ScreenshotRequest request,
      int[] source,
      int frameWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale,
      Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * frameWidth + sx];
              }
            }
            writePng(request, pixels, outWidth, outHeight, target, guiScale);
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writePng(
      ScreenshotRequest request, int[] pixels, int width, int height, Path target, int guiScale)
      throws java.io.IOException {
    java.awt.image.BufferedImage image =
        new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    image.setRGB(0, 0, width, height, pixels, 0, width);
    Path directory = target.getParent();
    java.nio.file.Files.createDirectories(directory);
    Path tmp = directory.resolve(target.getFileName() + ".part");
    javax.imageio.ImageIO.write(image, "png", tmp.toFile());
    java.nio.file.Files.move(tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    byte[] bytes = java.nio.file.Files.readAllBytes(target);
    ScreenshotProfile.write(
        directory,
        request.frameWidth(),
        request.frameHeight(),
        request.guiScale(),
        request.scale(),
        request.chatVisible(),
        screenshotRenderer);
    request.succeed(target, width, height, bytes.length, Digests.sha256(bytes));
  }

  private static String glfwKeyName(int key) {
    if (key >= 'A' && key <= 'Z') {
      return String.valueOf((char) key);
    }
    if (key >= '0' && key <= '9') {
      return String.valueOf((char) key);
    }
    if (key >= 290 && key <= 301) {
      return "F" + (key - 289);
    }
    switch (key) {
      case 32:
        return "SPACE";
      case 256:
        return "ESCAPE";
      case 257:
        return "RETURN";
      case 258:
        return "TAB";
      case 259:
        return "BACK";
      case 261:
        return "DELETE";
      case 262:
        return "RIGHT";
      case 263:
        return "LEFT";
      case 264:
        return "DOWN";
      case 265:
        return "UP";
      case 340:
        return "LSHIFT";
      case 344:
        return "RSHIFT";
      case 341:
        return "LCONTROL";
      case 345:
        return "RCONTROL";
      default:
        return null;
    }
  }

  @Override
  public boolean isIntegratedServer() {
    return mc().isIntegratedServerRunning();
  }

}
//?}
//? if 1.8.8 || 1.8.9 {
public final class LegacyFabricClientPlatform implements ClientPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int VIEW_WINDOW_TICK_INTERVAL = 2;

  private final LegacyFabricCameraPlatform cameraPlatform;
  private final Path configDir;

  private boolean unfocusedPlayAllowed;

  private boolean windowSettled;

  private volatile boolean leaveRequested;

  private volatile CreateWorldOptions pendingWorldOptions;

  private volatile int reloadTicksRemaining = -1;

  private volatile boolean vanillaCameraRestored;

  private volatile ViewWindow viewWindow;

  private int viewWindowTicks;

  private static final java.util.concurrent.atomic.AtomicLong DRAWN_FRAMES =
      new java.util.concurrent.atomic.AtomicLong();

  private long chatClearedAtFrame;

  private static volatile String screenshotRenderer;

  private static final java.util.concurrent.ExecutorService SCREENSHOT_WRITER =
      java.util.concurrent.Executors.newSingleThreadExecutor(
          r -> {
            Thread t = new Thread(r, "Minecheck-screenshot");
            t.setDaemon(true);
            return t;
          });

  LegacyFabricClientPlatform(Path configDir) {
    this.configDir = configDir;
    this.cameraPlatform = new LegacyFabricCameraPlatform(configDir);
  }

  public static MinecraftClient client() {
    return MinecraftClient.getInstance();
  }

  private static MinecraftClient mc() {
    return MinecraftClient.getInstance();
  }

  public static void notifyFrameDrawn() {
    markClientThread();
    DRAWN_FRAMES.incrementAndGet();
  }

  private static volatile Thread clientThread;

  static void markClientThread() {
    clientThread = Thread.currentThread();
  }

  private static boolean isClientThread() {
    return clientThread == Thread.currentThread();
  }

  @Override
  public CameraPlatform camera() {
    return cameraPlatform;
  }

  void installCameraBindings() {
    cameraPlatform.registerBindings();
  }

  void allowUnfocusedPlay() {
    if (unfocusedPlayAllowed) {
      return;
    }
    mc().options.pauseOnLostFocus = false;
    unfocusedPlayAllowed = true;
  }

  void hideWindowIfConfigured() {
    if (windowSettled) {
      return;
    }
    windowSettled = true;
    if (!GameWindowPolicy.hide(configDir)) {
      return;
    }
    LOG.warning(
        "Minecheck: hideGameWindow is on, but this line's LWJGL 2 has no hidden window — the game"
            + " window stays mapped (pause-on-focus-loss is still off)");
  }

  private static void onClientThread(Runnable r) {
    MinecraftClient client = mc();
    if (client == null) {
      return;
    }
    if (isClientThread()) {
      r.run();
    } else {
      client.execute(
          () -> {
            r.run();
            return null;
          });
    }
  }

  @Override
  public void runOnClientThread(Runnable action) {
    onClientThread(action);
  }


  @Override
  public void reloadResources() {
    onClientThread(
        () -> {
          mc().reloadResources();
          reloadTicksRemaining = 2;
        });
  }

  @Override
  public boolean isResourceReloadSettled() {
    return reloadTicksRemaining <= 0;
  }


  @Override
  public net.minecheck.platform.api.WorldStorage worlds() {
    return new net.minecheck.common.world.SavesWorldStorage(
        mc().runDirectory.toPath().resolve("saves"));
  }


  private static net.minecraft.server.world.ServerWorld checkpointWorld() {
    IntegratedServer server = mc().getServer();
    return server == null ? null : server.getWorld(0);
  }

  @Override
  public Path worldDirectory() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    return level == null ? null : level.getSaveHandler().getWorldFolder().toPath();
  }

  private <T> T onServerThread(java.util.function.Supplier<T> action) {
    LegacyFabricServerPlatform platform = LegacyFabricServerPlatform.current();
    if (platform == null || mc().getServer() == null) {
      return action.get();
    }
    return platform.onServerThread(action);
  }

  @Override
  public String playerNbt() {
    return onServerThread(() -> playerNbtNow());
  }

  private String playerNbtNow() {
    MinecraftClient client = mc();
    IntegratedServer server = client.getServer();
    if (server == null || client.player == null) {
      return null;
    }
    net.minecraft.entity.player.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(client.player.getUuid());
    if (player == null) {
      return null;
    }
    NbtCompound tag = new NbtCompound();
    player.saveSelfToNbt(tag);
    stripVolatile(tag);
    return tag.toString();
  }

  @Override
  public boolean restorePlayerNbt(String snbt) {
    return onServerThread(() -> restorePlayerNbtNow(snbt));
  }

  private boolean restorePlayerNbtNow(String snbt) {
    MinecraftClient client = mc();
    IntegratedServer server = client.getServer();
    if (server == null || client.player == null || snbt == null) {
      return false;
    }
    net.minecraft.entity.player.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(client.player.getUuid());
    if (player == null) {
      return false;
    }
    try {
      NbtCompound tag = net.minecraft.nbt.StringNbtReader.parse(snbt);
      player.fromNbt(tag);
      net.minecraft.nbt.NbtList pos = tag.getList("Pos", 6);
      if (pos.size() == 3) {
        player.networkHandler.requestTeleport(
            pos.getDouble(0), pos.getDouble(1), pos.getDouble(2), player.yaw, player.pitch);
      }
      return true;
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return java.util.Collections.emptyMap();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<String, String>();
    NbtCompound rules = level.getGameRules().getNbt();
    for (Object rawKey : rules.getKeys()) {
      out.put((String) rawKey, rules.getString((String) rawKey));
    }
    return out;
  }

  @Override
  public boolean setGameRule(String name, String value) {
    return integratedCommand("gamerule " + name + " " + value);
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    return onServerThread(() -> captureStructureNow(x, y, z, sizeX, sizeY, sizeZ, ignoreEntities));
  }

  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return null;
    }
    NbtCompound tag =
        net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.capture(
            level,
            new net.minecraft.util.math.BlockPos(x, y, z),
            sizeX,
            sizeY,
            sizeZ,
            ignoreEntities);
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    return onServerThread(() -> placeStructureNow(x, y, z, structure));
  }

  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null || structure == null) {
      return false;
    }
    try {
      NbtCompound tag =
          net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      return net.minecheck.loader.legacyfabric.structure.LegacyStructureNbt.place(
          level, new net.minecraft.util.math.BlockPos(x, y, z), tag);
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  @Override
  public boolean configureStructureBlock(
      int x,
      int y,
      int z,
      String name,
      int sizeX,
      int sizeY,
      int sizeZ,
      int offsetX,
      boolean ignoreEntities,
      String mode,
      boolean showBoundingBox) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    level.setBlockState(
        pos,
        net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.BLOCK
            .getDefaultState(),
        3);
    if (level.getBlockEntity(pos) == null) {
      level.setBlockEntity(
          pos, new net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity());
    }
    net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
        net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(level, pos);
    if (tile == null) {
      return false;
    }
    tile.configure(name, sizeX, sizeY, sizeZ, offsetX, ignoreEntities, mode, showBoundingBox);
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
        net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(
            level, new net.minecraft.util.math.BlockPos(x, y, z));
    return tile != null && tile.save();
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecheck.loader.legacyfabric.structure.LegacyStructureBlockEntity tile =
        net.minecheck.loader.legacyfabric.structure.MinecheckStructureCompat.at(
            level, new net.minecraft.util.math.BlockPos(x, y, z));
    return tile != null && tile.load();
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      new java.util.HashSet<String>(
          java.util.Arrays.asList(
              "Air",
              "Motion",
              "XpSeed",
              "foodTickTimer",
              "foodExhaustionLevel",
              "HurtTime",
              "HurtByTimestamp",
              "DeathTime",
              "FallDistance",
              "Fire",
              "OnGround",
              "PortalCooldown",
              "Score",
              "warning_level",
              "ticks_since_last_warning",
              "last_warning"));

  private static void stripVolatile(NbtCompound tag) {
    for (Object rawKey : new java.util.ArrayList<Object>(tag.getKeys())) {
      String key = (String) rawKey;
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof NbtCompound) {
        stripVolatile((NbtCompound) value);
      } else if (value instanceof net.minecraft.nbt.NbtList) {
        net.minecraft.nbt.NbtList list = (net.minecraft.nbt.NbtList) value;
        for (int i = 0; i < list.size(); i++) {
          stripVolatile(list.getCompound(i));
        }
      }
    }
  }

  @Override
  public Long worldTime() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level != null) {
      return level.getTimeOfDay();
    }
    MinecraftClient client = mc();
    return client.world == null ? null : client.world.getTimeOfDay();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    return integratedCommand("time set " + ticks);
  }

  @Override
  public String weather() {
    net.minecraft.world.World level = checkpointWorld();
    if (level == null) {
      MinecraftClient client = mc();
      level = client.world;
    }
    if (level == null) {
      return null;
    }
    net.minecraft.world.level.LevelProperties props = level.getLevelProperties();
    if (props.isThundering()) {
      return "thunder";
    }
    return props.isRaining() ? "rain" : "clear";
  }

  @Override
  public boolean setWeather(String weather) {
    boolean queued = integratedCommand("weather " + weather + " 1000000");
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (queued && level != null) {
      net.minecraft.world.level.LevelProperties props = level.getLevelProperties();
      boolean wet = "rain".equals(weather) || "thunder".equals(weather);
      props.setRaining(wet);
      props.setRainTime(1000000);
      props.setThundering("thunder".equals(weather));
      props.setThunderTime(1000000);
    }
    return queued;
  }

  private boolean integratedCommand(String command) {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    if (server.isOnThread()) {
      server.getCommandManager().execute(server, command);
      return true;
    }
    java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
    server.submit(
        () -> {
          try {
            server.getCommandManager().execute(server, command);
          } finally {
            done.countDown();
          }
        });
    try {
      if (!done.await(10, java.util.concurrent.TimeUnit.SECONDS)) {
        return false;
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return false;
    }
    return true;
  }

  @Override
  public void joinLocalWorld(String worldName) {
    File save = new File(new File(mc().runDirectory, "saves"), worldName + "/level.dat");
    if (!save.isFile()) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () ->
            mc().startIntegratedServer(
                    worldName,
                    worldName,
                    new LevelInfo(
                        0L,
                        LevelInfo.GameMode.SURVIVAL,
                        false,
                        false,
                        LevelGeneratorType.DEFAULT)));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    LevelInfo info =
        new LevelInfo(
            options.seed(),
            gameMode(options.gamemode()),
            options.structures(),
            false,
            LevelGeneratorType.FLAT);
    info.setGeneratorOptions(LegacyFlatWorldSettings.declaration());
    if (options.allowCheats()) {
      info.enableCommands();
    }
    pendingWorldOptions = options;
    onClientThread(() -> mc().startIntegratedServer(options.name(), options.name(), info));
  }

  @Override
  public void joinServer(String address) {
    String host = address;
    int port = 25565;
    int colon = address.lastIndexOf(':');
    if (colon > 0 && address.indexOf(']') < colon) {
      host = address.substring(0, colon);
      try {
        port = Integer.parseInt(address.substring(colon + 1));
      } catch (NumberFormatException e) {
        throw new IllegalArgumentException("invalid server port in: " + address, e);
      }
    }
    String finalHost = host;
    int finalPort = port;
    onClientThread(
        () -> {
          MinecraftClient client = mc();
          client.setScreen(new ConnectScreen(client.currentScreen, client, finalHost, finalPort));
          LOG.info(String.format("joinServer: ConnectScreen(%s:%s)", finalHost, finalPort));
        });
  }

  @Override
  public void leaveWorld() {
    leaveRequested = true;
  }

  void applyPendingLeave() {
    if (!leaveRequested) {
      return;
    }
    MinecraftClient client = mc();
    if (!isClientThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    leaveRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null
        && !client.isIntegratedServerRunning()
        && client.getNetworkHandler() != null) {
      client.getNetworkHandler().clearWorld();
    }
    client.connect(null);
    client.setScreen(new TitleScreen());
  }

  private volatile boolean quitRequested;

  @Override
  public void quit() {
    quitRequested = true;
  }

  void applyPendingQuit() {
    if (!quitRequested) {
      return;
    }
    MinecraftClient client = mc();
    if (!isClientThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    quitRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null && client.isIntegratedServerRunning()) {
      net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
      if (server != null) {
        for (net.minecraft.server.world.ServerWorld world : server.worlds) {
          if (world == null) {
            continue;
          }
          world.getChunkProvider().saveChunks(true, null);
          world.getChunkProvider().flushChunks();
        }
      }
      client.connect(null);
      client.setScreen(new TitleScreen());
    }
    client.scheduleStop();
  }

  @Override
  public boolean isInWorld() {
    return mc().player != null && mc().world != null;
  }

  @Override
  public boolean isWorldReady() {
    ClientPlayerEntity player = mc().player;
    return player != null && mc().currentScreen == null && player.onGround;
  }

  @Override
  public boolean isOnTitleScreen() {
    return mc().currentScreen instanceof TitleScreen;
  }

  @Override
  public boolean isConnecting() {
    return mc().currentScreen instanceof ConnectScreen;
  }

  @Override
  public boolean isLoggingIn() {
    MinecraftClient client = mc();
    if (client.player != null) {
      return false;
    }
    ClientPlayNetworkHandler handler = client.getNetworkHandler();
    if (handler == null) {
      return false;
    }
    ClientConnection connection = connectionOf(handler);
    return connection != null && connection.isOpen();
  }

  private static ClientConnection connectionOf(ClientPlayNetworkHandler handler) {
    for (Class<?> type = handler.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (ClientConnection.class.isAssignableFrom(field.getType())) {
          try {
            field.setAccessible(true);
            return (ClientConnection) field.get(handler);
          } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
          }
        }
      }
    }
    return null;
  }

  @Override
  public boolean isConnectFailed() {
    return mc().currentScreen instanceof DisconnectedScreen;
  }

  @Override
  public boolean isBootComplete() {
    return true;
  }

  @Override
  public float worldLoadProgress() {
    return -1f;
  }

  @Override
  public boolean isWorldGenSettled() {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      LOG.warning("worldGenSettled: not in a local/integrated world; treating as settled");
      return true;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      LOG.warning("worldGenSettled: no overworld loaded; treating as settled");
      return true;
    }
    BlockPos spawn = overworld.getSpawnPos();
    return overworld.getChunkProvider().chunkExists(spawn.getX() >> 4, spawn.getZ() >> 4);
  }


  @Override
  public boolean keyDown(String key) {
    int code = resolveKey(key);
    if (code == Keyboard.KEY_NONE) {
      return false;
    }
    onClientThread(
        () ->
            InjectedInput.run(
                () -> {
                  Screen screen = mc().currentScreen;
                  if (screen != null) {
                    invokeScreen(
                        screen, "keyPressed", new Class<?>[] {char.class, int.class}, 0, code);
                    if (mc().currentScreen != screen) {
                      return;
                    }
                    if (code == Keyboard.KEY_ESCAPE || code == inventoryKeyCode()) {
                      mc().setScreen(null);
                      return;
                    }
                    if (code == Keyboard.KEY_RETURN && screen instanceof ChatScreen) {
                      TextFieldWidget field = findTextField(screen);
                      String text = field == null ? "" : field.getText();
                      if (!text.isEmpty()
                          && mc().player != null
                          && mc().getNetworkHandler() != null) {
                        ClientPlayerEntity player = mc().player;
                        for (String line :
                            text.startsWith("/")
                                ? LegacyCommandShim.expandForLegacy(
                                    text.substring(1),
                                    player.getGameProfile().getName(),
                                    player.x,
                                    LegacyEntitySpace.feetY(player),
                                    player.z)
                                : java.util.Collections.singletonList(text)) {
                          mc().getNetworkHandler()
                              .sendPacket(
                                  new ChatMessageC2SPacket(line.equals(text) ? line : "/" + line));
                        }
                      }
                      mc().setScreen(null);
                    }
                    return;
                  }
                  pressKeyCode(code, true);
                }));
    return true;
  }

  @Override
  public void keyUp(String key) {
    int code = resolveKey(key);
    if (code != Keyboard.KEY_NONE) {
      onClientThread(() -> InjectedInput.run(() -> pressKeyCode(code, false)));
    }
  }

  private static void pressKeyCode(int code, boolean down) {
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  private static void pressMouseCode(int button, boolean down) {
    int code = -100 + button;
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  @Override
  public boolean mouseDown(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, true)));
    return true;
  }

  @Override
  public void mouseUp(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, false)));
  }

  private static int resolveKey(String key) {
    if (key.startsWith("key.")) {
      for (KeyBinding binding : keyBindings(mc().options)) {
        if (key.equals(binding.getTranslationKey())) {
          return binding.getCode();
        }
      }
      LOG.warning(String.format("keyDown: unknown binding '%s'", key));
      return Keyboard.KEY_NONE;
    }
    int code = Keyboard.getKeyIndex(key.toUpperCase(Locale.ROOT));
    if (code == Keyboard.KEY_NONE && key.equalsIgnoreCase("enter")) {
      code = Keyboard.KEY_RETURN;
    }
    if (code == Keyboard.KEY_NONE) {
      LOG.warning(String.format("keyDown: unresolvable key name '%s'", key));
    }
    return code;
  }

  private static int inventoryKeyCode() {
    for (KeyBinding binding : keyBindings(mc().options)) {
      if ("key.inventory".equals(binding.getTranslationKey())) {
        return binding.getCode();
      }
    }
    return -1;
  }

  private static List<KeyBinding> keyBindings(Object options) {
    List<KeyBinding> out = new ArrayList<>();
    for (Class<?> type = options.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        try {
          field.setAccessible(true);
          Object value = field.get(options);
          if (value instanceof KeyBinding) {
            out.add((KeyBinding) value);
          } else if (value instanceof KeyBinding[]) {
            for (KeyBinding binding : (KeyBinding[]) value) {
              if (binding != null) {
                out.add(binding);
              }
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }


  @Override
  public PlayerInfo getPlayer() {
    MinecraftClient client = mc();
    ClientPlayerEntity player = client.player;
    if (player == null || client.world == null) {
      return null;
    }
    return new PlayerInfo(
        player.getGameProfile().getName(),
        player.x,
        LegacyEntitySpace.feetY(player),
        player.z,
        dimensionName(player));
  }

  private static String dimensionName(ClientPlayerEntity player) {
    int id = 0;
    try {
      Field field = Entity.class.getDeclaredField("dimension");
      field.setAccessible(true);
      id = field.getInt(player);
    } catch (ReflectiveOperationException | RuntimeException e) {
    }
    switch (id) {
      case -1:
        return "minecraft:the_nether";
      case 1:
        return "minecraft:the_end";
      case 0:
        return "minecraft:overworld";
      default:
        return "minecraft:dimension_" + id;
    }
  }

  @Override
  public void setLook(float pitch, float yaw) {
    onClientThread(
        () -> {
          ClientPlayerEntity player = mc().player;
          if (player != null) {
            player.pitch = pitch;
            player.yaw = yaw;
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    onClientThread(
        () -> {
          ClientPlayerEntity player = mc().player;
          if (player == null) {
            return;
          }
          double dx = x - player.x;
          double dy = y - LegacyEntitySpace.eyeY(player);
          double dz = z - player.z;
          double horizontal = Math.sqrt(dx * dx + dz * dz);
          player.yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
          player.pitch = (float) -(Math.atan2(dy, horizontal) * 180.0 / Math.PI);
        });
  }

  @Override
  public BlockPosition getTargetBlock(String entityName) {
    MinecraftClient client = mc();
    if (client.player == null
        || client.world == null
        || !client.player.getGameProfile().getName().equals(entityName)) {
      return null;
    }
    return getCrosshairBlock();
  }

  @Override
  public BlockPosition getCrosshairBlock() {
    MinecraftClient client = mc();
    if (client.world == null || client.player == null) {
      return null;
    }
    ClientPlayerEntity player = client.player;
    Vec3d start = new Vec3d(player.x, LegacyEntitySpace.eyeY(player), player.z);
    Vec3d direction = directionOf(player);
    Vec3d end = start.add(direction.x * 5.0, direction.y * 5.0, direction.z * 5.0);
    BlockHitResult hit = client.world.rayTrace(start, end);
    if (hit == null || hit.type != BlockHitResult.Type.BLOCK) {
      return null;
    }
    return new BlockPosition(
        hit.getBlockPos().getX(), hit.getBlockPos().getY(), hit.getBlockPos().getZ());
  }

  private static Vec3d directionOf(ClientPlayerEntity player) {
    float pitch = (float) Math.toRadians(player.pitch);
    float yaw = (float) Math.toRadians(player.yaw);
    return new Vec3d(
        -Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
  }

  @Override
  public List<EntityInfo> findNearbyEntities(String type) {
    MinecraftClient client = mc();
    net.minecraft.world.World level = checkpointWorld();
    if (level == null) {
      level = client.world;
    }
    if (level == null) {
      return java.util.Collections.emptyList();
    }
    Identifier typeId = type == null ? null : new Identifier(type.toLowerCase(Locale.ROOT));
    List<EntityInfo> out = new ArrayList<>();
    for (Object candidate : level.loadedEntities) {
      Entity entity = (Entity) candidate;
      Identifier actual = entityTypeId(entity);
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.getEntityId(),
              actual == null ? "" : actual.toString(),
              entity.x,
              entity.y,
              entity.z,
              new java.util.HashSet<>(LegacyCommandShim.tagsOf(entity))));
    }
    return java.util.Collections.unmodifiableList(out);
  }

  private static Identifier entityTypeId(Entity entity) {
    String legacy = EntityType.getEntityName(entity);
    return legacy == null
        ? new Identifier("minecraft", "player")
        : new Identifier(LegacyFabricNbt.modernEntityId(legacy));
  }


  @Override
  public void runCommand(String command) {
    MinecraftClient client = mc();
    ClientPlayerEntity player = client.player;
    if (player == null || client.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    List<String> lines =
        LegacyCommandShim.expandForLegacy(
            LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command),
            player.getGameProfile().getName(),
            player.x,
            LegacyEntitySpace.feetY(player),
            player.z);
    IntegratedServer server = client.getServer();
    ServerPlayerEntity self =
        server == null
            ? null
            : server.getPlayerManager().getPlayer(player.getGameProfile().getName());
    if (self == null) {
      for (String line : lines) {
        client.getNetworkHandler().sendPacket(new ChatMessageC2SPacket("/" + line));
      }
      return;
    }
    onClientThread(
        () -> {
          for (String line : lines) {
            runIntegratedCommand(server, self, line);
          }
        });
  }

  private static void runIntegratedCommand(
      net.minecraft.server.MinecraftServer server, ServerPlayerEntity self, String cmd) {
    net.minecraft.server.world.ServerWorld world = server.getWorld(0);
    Integer rule = LegacyCommandShim.gameruleValue(world, cmd);
    Integer entity = rule == null ? LegacyCommandShim.executeIfEntity(world, cmd) : null;
    Integer data =
        rule == null && entity == null ? LegacyCommandShim.dataGetEntity(world, cmd) : null;
    Integer tagged =
        rule == null && entity == null && data == null
            ? LegacyCommandShim.tagCommand(world, cmd)
            : null;
    Integer conditional =
        rule == null && entity == null && data == null && tagged == null
            ? LegacyCommandShim.executeIfBlock(world, cmd)
            : null;
    if (rule == null && entity == null && data == null && tagged == null && conditional == null) {
      server.getCommandManager().execute(self, cmd);
    }
  }

  @Override
  public void useItemOnTarget() {
    MinecraftClient client = mc();
    if (client.player == null || client.interactionManager == null || client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    ClientPlayerEntity player = client.player;
    Vec3d start = new Vec3d(player.x, LegacyEntitySpace.eyeY(player), player.z);
    Vec3d direction = directionOf(player);
    Vec3d end = start.add(direction.x * 5.0, direction.y * 5.0, direction.z * 5.0);
    BlockHitResult hit = client.world.rayTrace(start, end);
    if (hit == null || hit.type != BlockHitResult.Type.BLOCK) {
      return;
    }
    client.interactionManager.onRightClick(
        player, client.world, player.getStackInHand(), hit.getBlockPos(), hit.direction, hit.pos);
  }

  @Override
  public boolean openSignEditor(BlockPosition pos) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockEntity blockEntity =
        client.world.getBlockEntity(
            new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()));
    if (!(blockEntity instanceof SignBlockEntity)) {
      return false;
    }
    onClientThread(() -> client.setScreen(new SignEditScreen((SignBlockEntity) blockEntity)));
    return true;
  }


  @Override
  public boolean clickGui(int button, double x, double y) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    return invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        (int) x,
        (int) y,
        button);
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    List<ButtonWidget> byLabel = new ArrayList<>();
    List<ButtonWidget> byClass = new ArrayList<>();
    for (ButtonWidget widget : buttons(screen)) {
      String label = labelOf(widget).trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains(wanted)) {
        byClass.add(widget);
      }
    }
    List<ButtonWidget> matches = byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    ButtonWidget target = matches.get(at);
    int clickX = target.x + intField(target, "width") / 2;
    int clickY = target.y + intField(target, "height") / 2;
    invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    invokeScreen(
        screen,
        "mouseReleased",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    return true;
  }

  private static List<ButtonWidget> buttons(Screen screen) {
    List<ButtonWidget> out = new ArrayList<>();
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!List.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof List)) {
            continue;
          }
          for (Object element : (List<?>) value) {
            if (element instanceof ButtonWidget) {
              out.add((ButtonWidget) element);
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }

  private static String labelOf(ButtonWidget widget) {
    try {
      Method message = ButtonWidget.class.getMethod("getMessage");
      Object value = message.invoke(widget);
      String text = textOf(value);
      if (text != null) {
        return text;
      }
    } catch (ReflectiveOperationException | RuntimeException ignored) {
    }
    for (Class<?> type = widget.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        boolean isText = Text.class.isAssignableFrom(field.getType());
        boolean isLabelString =
            field.getType() == String.class
                && (field.getName().equals("message") || field.getName().equals("label"));
        if (!isText && !isLabelString) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(widget);
          if (value instanceof String) {
            return (String) value;
          }
          String text = textOf(value);
          if (text != null) {
            return text;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return "";
  }

  private static int intField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return 0;
  }

  private static boolean booleanField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getBoolean(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return true;
  }

  private static String textOf(Object value) {
    if (value == null) {
      return null;
    }
    for (String name : new String[] {"getString", "asString", "getText", "asFormattedString"}) {
      try {
        Method method = value.getClass().getMethod(name);
        Object text = method.invoke(value);
        if (text instanceof String) {
          return (String) text;
        }
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return null;
  }

  @Override
  public boolean typeText(String text, String target) {
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    if ((kind.equals("chat") || kind.equals("command"))
        && !(mc().currentScreen instanceof ChatScreen)) {
      mc().setScreen(new ChatScreen(kind.equals("command") ? "/" : ""));
    }
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        typed |=
            invokeScreen(
                screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
      }
      return typed;
    }
    if (!field.isFocused()) {
      field.setFocused(true);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      dispatched |=
          invokeScreen(
              screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
    }
    return dispatched;
  }

  private static TextFieldWidget findTextField(Screen screen) {
    TextFieldWidget first = null;
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!TextFieldWidget.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof TextFieldWidget)) {
            continue;
          }
          TextFieldWidget box = (TextFieldWidget) value;
          if (!booleanField(box, "visible")) {
            continue;
          }
          if (box.isFocused()) {
            return box;
          }
          if (first == null) {
            first = box;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return first;
  }

  private static boolean invokeScreen(
      Screen screen, String name, Class<?>[] parameterTypes, Object... args) {
    try {
      Method method = Screen.class.getDeclaredMethod(name, parameterTypes);
      method.setAccessible(true);
      Object result = method.invoke(screen, args);
      return !(result instanceof Boolean) || (Boolean) result;
    } catch (ReflectiveOperationException | RuntimeException e) {
      return false;
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient client = mc();
    if (!(client.currentScreen instanceof HandledScreen)) {
      return false;
    }
    HandledScreen screen = (HandledScreen) client.currentScreen;
    client.interactionManager.clickSlot(
        screen.screenHandler.syncId, slot, button, itemAction(actionType), client.player);
    return true;
  }

  private static int itemAction(String type) {
    switch (type == null ? "" : type.toLowerCase(Locale.ROOT)) {
      case "quick_move":
        return 1;
      case "swap":
        return 2;
      case "clone":
        return 3;
      case "throw":
        return 4;
      case "quick_craft":
        return 5;
      case "pickup_all":
        return 6;
      default:
        return 0;
    }
  }

  @Override
  public void openChat(String mode) {
    boolean command = mode != null && mode.equalsIgnoreCase("command");
    onClientThread(() -> mc().setScreen(new ChatScreen(command ? "/" : "")));
  }

  @Override
  public boolean isScreenOpen(String screenId) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    if (screenId == null || screenId.isEmpty()) {
      return screen instanceof HandledScreen;
    }
    String name = screen.getClass().getSimpleName().toLowerCase(Locale.ROOT);
    switch (screenId) {
      case "inventory":
        return name.contains("inventoryscreen");
      case "chat":
        return screen instanceof ChatScreen;
      case "beacon":
        return name.contains("beacon");
      case "sign":
        return name.contains("signedit");
      case "chest":
        return name.contains("chest");
      case "crafting":
        return name.contains("crafting");
      case "furnace":
        return name.contains("furnace");
      default:
        return false;
    }
  }

  private static HandledScreen openScreen(String screenId) {
    Screen screen = mc().currentScreen;
    if (!(screen instanceof HandledScreen)) {
      throw new IllegalStateException("no container screen is open");
    }
    return (HandledScreen) screen;
  }

  @Override
  public int slotCount(String screenId) {
    try {
      return openScreen(screenId).screenHandler.slots.size();
    } catch (IllegalStateException e) {
      return 0;
    }
  }

  @Override
  public SlotInfo getSlot(int index, String screenId) {
    List<Slot> slots = openScreen(screenId).screenHandler.slots;
    if (index < 0 || index >= slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (slots.size() - 1) + ")");
    }
    ItemStack stack = slots.get(index).getStack();
    if (stack == null || stack.count <= 0) {
      return new SlotInfo(true, null, 0, null);
    }
    Object rawItemId = Item.REGISTRY.getIdentifier(stack.getItem());
    String itemId = rawItemId == null ? null : rawItemId.toString();
    NbtCompound nbt = stack.getNbt();
    return new SlotInfo(
        false,
        LegacyFabricNbt.modernId(itemId == null ? "" : itemId),
        stack.count,
        nbt == null ? null : LegacyFabricNbt.toMap(nbt));
  }


  @Override
  public BlockInfo getBlock(BlockPosition pos) {
    MinecraftClient client = mc();
    net.minecraft.world.World level = checkpointWorld();
    if (level == null) {
      level = client.world;
    }
    if (level == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
    if (!level.getChunkProvider().chunkExists(pos.x() >> 4, pos.z() >> 4)) {
      return null;
    }
    Block block = level.getBlockState(blockPos).getBlock();
    BlockEntity blockEntity = level.getBlockEntity(blockPos);
    Object rawBlockId = Block.REGISTRY.getIdentifier(block);
    String blockId = rawBlockId == null ? null : rawBlockId.toString();
    NbtCompound blockEntityTag = new NbtCompound();
    if (blockEntity != null) {
      blockEntity.toNbt(blockEntityTag);
    }
    return new BlockInfo(
        LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId),
        blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntityTag));
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }


  @Override
  public Integer groundHeight(int x, int z) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    if (!isChunkLoaded(x >> 4, z >> 4)) {
      return null;
    }
    for (int y = client.world.getEffectiveHeight() - 1; y >= 0; y--) {
      if (!client.world.isAir(new net.minecraft.util.math.BlockPos(x, y, z))) {
        return y + 1;
      }
    }
    return 0;
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftClient client = mc();
    return client.world != null && client.world.getChunkProvider().chunkExists(chunkX, chunkZ);
  }


  @Override
  public void pinClientClock() {
    MinecraftClient client = mc();
    applyPendingWorldSettings(client);
    ClientWorld level = client.world;
    if (level == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    if (server.worlds == null || server.worlds.length == 0) {
      return;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getTimeOfDay();
    level.setTimeOfDay(serverTime);
  }

  private void applyPendingWorldSettings(MinecraftClient client) {
    CreateWorldOptions options = pendingWorldOptions;
    if (options == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    if (server.worlds == null || server.worlds.length == 0) {
      return;
    }
    pendingWorldOptions = null;
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld != null) {
      if (!options.mobSpawning()) {
        overworld.getGameRules().setGameRule("doMobSpawning", "false");
      }
      if (!options.daylightCycle()) {
        overworld.getGameRules().setGameRule("doDaylightCycle", "false");
      }
      if (!options.weatherCycle()) {
        overworld.getGameRules().setGameRule("doWeatherCycle", "false");
      }
    }
    server.setDifficulty(difficulty(options.difficulty()));
  }

  private static LevelInfo.GameMode gameMode(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "survival":
        return LevelInfo.GameMode.SURVIVAL;
      case "adventure":
        return LevelInfo.GameMode.ADVENTURE;
      case "spectator":
        return LevelInfo.GameMode.ADVENTURE;
      default:
        return LevelInfo.GameMode.CREATIVE;
    }
  }

  private static Difficulty difficulty(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "peaceful":
        return Difficulty.PEACEFUL;
      case "easy":
        return Difficulty.EASY;
      case "hard":
        return Difficulty.HARD;
      default:
        return Difficulty.NORMAL;
    }
  }

  private static volatile boolean renderTickDeltaPinned;

  private static volatile boolean renderTickDeltaUnavailable;

  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored || renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    try {
      for (Field field : MinecraftClient.class.getDeclaredFields()) {
        if (!field.getType().getSimpleName().equals("ClientTickTracker")) {
          continue;
        }
        field.setAccessible(true);
        Object tracker = field.get(mc());
        for (Field inner : tracker.getClass().getDeclaredFields()) {
          if (inner.getType() != float.class) {
            continue;
          }
          inner.setAccessible(true);
          inner.setFloat(tracker, 1.0f);
          renderTickDeltaPinned = true;
          LOG.info("Minecheck: pinned the render tick delta to 1");
          return;
        }
      }
      renderTickDeltaUnavailable = true;
      LOG.warning("Minecheck: no render tick tracker — captures keep the vanilla partial tick");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  @Override
  public void setVanillaCameraRestored(boolean restored) {
    vanillaCameraRestored = restored;
    if (restored) {
      LOG.warning(
          "Minecheck: restoreVanillaCamera is on — the camera/render path is left untouched and"
              + " every capture fails: "
              + ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
    }
  }

  @Override
  public void setViewWindow(ViewWindow window) {
    viewWindow = window;
  }

  @Override
  public void pumpViewWindow() {
    if (reloadTicksRemaining > 0) {
      reloadTicksRemaining--;
    }
    ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    try {
      Framebuffer framebuffer = mc().getFramebuffer();
      int width = framebuffer.textureWidth;
      int height = framebuffer.textureHeight;
      if (width <= 0 || height <= 0) {
        return;
      }
      window.offerFrame(readFramebuffer(), width, height);
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read a frame for the view window", e);
      window.close();
      viewWindow = null;
    }
  }

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    String name = glfwKeyName(glfwKey);
    if (name == null) {
      return;
    }
    int code = Keyboard.getKeyIndex(name);
    if (code == Keyboard.KEY_NONE) {
      return;
    }
    onClientThread(() -> pressKeyCode(code, down));
  }


  private static int[] readFramebuffer() {
    Framebuffer framebuffer = mc().getFramebuffer();
    int width = framebuffer.textureWidth;
    int height = framebuffer.textureHeight;
    ByteBuffer buffer = org.lwjgl.BufferUtils.createByteBuffer(width * height * 4);
    int previous = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
    GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer.fbo);
    try {
      GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
      GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
    } finally {
      GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, previous);
    }
    int[] argb = new int[width * height];
    for (int row = 0; row < height; row++) {
      int from = (height - 1 - row) * width * 4; // GL's origin is the bottom-left
      int to = row * width;
      for (int column = 0; column < width; column++) {
        int pixel = from + column * 4;
        argb[to + column] =
            (buffer.get(pixel + 3) & 0xFF) << 24
                | (buffer.get(pixel) & 0xFF) << 16
                | (buffer.get(pixel + 1) & 0xFF) << 8
                | (buffer.get(pixel + 2) & 0xFF);
      }
    }
    return argb;
  }

  @Override
  public void requestScreenshot(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, true));
  }

  @Override
  public void requestFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, false));
  }

  @Override
  public void writeFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    request.running();
    encodeFrame(
        request,
        new File(mc().runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath());
  }

  private void captureScreenshot(ScreenshotRequest request, boolean write) {
    MinecraftClient client = mc();
    boolean clearChat = !request.chatVisible() && client.world != null;
    if (clearChat && !request.prepared()) {
      client.inGameHud.getChatHud().clear();
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    Framebuffer framebuffer = client.getFramebuffer();
    int frameWidth = framebuffer.textureWidth;
    int frameHeight = framebuffer.textureHeight;
    if (frameWidth <= 0 || frameHeight <= 0) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    if (frameWidth != request.frameWidth() || frameHeight != request.frameHeight()) {
      try {
        Display.setDisplayMode(new DisplayMode(request.frameWidth(), request.frameHeight()));
      } catch (org.lwjgl.LWJGLException e) {
        request.fail("could not resize the client window: " + e.getMessage());
        return;
      }
      request.retry(
          "the client window is "
              + frameWidth
              + "x"
              + frameHeight
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int guiScale = new Window(client).getScaleFactor();
    int x = 0;
    int y = 0;
    int cropWidth = frameWidth;
    int cropHeight = frameHeight;
    if (request.hasRegion()) {
      long unit = request.unit().equals(ScreenshotRequest.UNIT_GUI) ? guiScale : 1;
      long left = (long) request.x() * unit;
      long top = (long) request.y() * unit;
      long right = left + (long) request.width() * unit;
      long bottom = top + (long) request.height() * unit;
      long fromX = Math.max(0, left);
      long fromY = Math.max(0, top);
      long toX = Math.min(frameWidth, right);
      long toY = Math.min(frameHeight, bottom);
      if (toX <= fromX || toY <= fromY) {
        request.fail(
            "region "
                + request.width()
                + "x"
                + request.height()
                + " at ("
                + request.x()
                + ", "
                + request.y()
                + ") "
                + request.unit()
                + " has no overlap with the "
                + frameWidth
                + "x"
                + frameHeight
                + " frame");
        return;
      }
      x = (int) fromX;
      y = (int) fromY;
      cropWidth = (int) (toX - fromX);
      cropHeight = (int) (toY - fromY);
    }

    int[] frame;
    try {
      frame = readFramebuffer();
    } catch (RuntimeException e) {
      request.fail("framebuffer read failed: " + e.getMessage());
      return;
    }
    if (screenshotRenderer == null) {
      screenshotRenderer = GL11.glGetString(GL11.GL_RENDERER);
    }
    request.running();
    if (!write) {
      readFrame(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale);
      return;
    }
    Path targetPath =
        new File(client.runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale, targetPath);
  }

  private static void readFrame(
      ScreenshotRequest request,
      int[] source,
      int sourceWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * sourceWidth + sx];
              }
            }
            request.succeedFrame(outWidth, outHeight, pixels, Digests.sha256(pixels), guiScale);
          } catch (RuntimeException e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void encodeFrame(ScreenshotRequest request, Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            writePng(
                request,
                request.pixels(),
                request.outWidth(),
                request.outHeight(),
                target,
                request.guiScale());
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writeScreenshot(
      ScreenshotRequest request,
      int[] source,
      int frameWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale,
      Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * frameWidth + sx];
              }
            }
            writePng(request, pixels, outWidth, outHeight, target, guiScale);
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writePng(
      ScreenshotRequest request, int[] pixels, int width, int height, Path target, int guiScale)
      throws java.io.IOException {
    java.awt.image.BufferedImage image =
        new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    image.setRGB(0, 0, width, height, pixels, 0, width);
    Path directory = target.getParent();
    java.nio.file.Files.createDirectories(directory);
    Path tmp = directory.resolve(target.getFileName() + ".part");
    javax.imageio.ImageIO.write(image, "png", tmp.toFile());
    java.nio.file.Files.move(tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    byte[] bytes = java.nio.file.Files.readAllBytes(target);
    ScreenshotProfile.write(
        directory,
        request.frameWidth(),
        request.frameHeight(),
        request.guiScale(),
        request.scale(),
        request.chatVisible(),
        screenshotRenderer);
    request.succeed(target, width, height, bytes.length, Digests.sha256(bytes));
  }

  private static String glfwKeyName(int key) {
    if (key >= 'A' && key <= 'Z') {
      return String.valueOf((char) key);
    }
    if (key >= '0' && key <= '9') {
      return String.valueOf((char) key);
    }
    if (key >= 290 && key <= 301) {
      return "F" + (key - 289);
    }
    switch (key) {
      case 32:
        return "SPACE";
      case 256:
        return "ESCAPE";
      case 257:
        return "RETURN";
      case 258:
        return "TAB";
      case 259:
        return "BACK";
      case 261:
        return "DELETE";
      case 262:
        return "RIGHT";
      case 263:
        return "LEFT";
      case 264:
        return "DOWN";
      case 265:
        return "UP";
      case 340:
        return "LSHIFT";
      case 344:
        return "RSHIFT";
      case 341:
        return "LCONTROL";
      case 345:
        return "RCONTROL";
      default:
        return null;
    }
  }

  @Override
  public boolean isIntegratedServer() {
    return mc().isIntegratedServerRunning();
  }

}
//?}
//? if 1.9.4 {
public final class LegacyFabricClientPlatform implements ClientPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int VIEW_WINDOW_TICK_INTERVAL = 2;

  private final LegacyFabricCameraPlatform cameraPlatform;
  private final Path configDir;

  private boolean unfocusedPlayAllowed;

  private boolean windowSettled;

  private volatile boolean leaveRequested;

  private volatile CreateWorldOptions pendingWorldOptions;

  private volatile int reloadTicksRemaining = -1;

  private volatile boolean vanillaCameraRestored;

  private volatile ViewWindow viewWindow;

  private int viewWindowTicks;

  private static final java.util.concurrent.atomic.AtomicLong DRAWN_FRAMES =
      new java.util.concurrent.atomic.AtomicLong();

  private long chatClearedAtFrame;

  private static volatile String screenshotRenderer;

  private static final java.util.concurrent.ExecutorService SCREENSHOT_WRITER =
      java.util.concurrent.Executors.newSingleThreadExecutor(
          r -> {
            Thread t = new Thread(r, "Minecheck-screenshot");
            t.setDaemon(true);
            return t;
          });

  LegacyFabricClientPlatform(Path configDir) {
    this.configDir = configDir;
    this.cameraPlatform = new LegacyFabricCameraPlatform(configDir);
  }

  public static MinecraftClient client() {
    return MinecraftClient.getInstance();
  }

  private static MinecraftClient mc() {
    return MinecraftClient.getInstance();
  }

  public static void notifyFrameDrawn() {
    markClientThread();
    DRAWN_FRAMES.incrementAndGet();
  }

  private static volatile Thread clientThread;

  static void markClientThread() {
    clientThread = Thread.currentThread();
  }

  private static boolean isClientThread() {
    return clientThread == Thread.currentThread();
  }

  @Override
  public CameraPlatform camera() {
    return cameraPlatform;
  }

  void installCameraBindings() {
    cameraPlatform.registerBindings();
  }

  void allowUnfocusedPlay() {
    if (unfocusedPlayAllowed) {
      return;
    }
    mc().options.pauseOnLostFocus = false;
    unfocusedPlayAllowed = true;
  }

  void hideWindowIfConfigured() {
    if (windowSettled) {
      return;
    }
    windowSettled = true;
    if (!GameWindowPolicy.hide(configDir)) {
      return;
    }
    LOG.warning(
        "Minecheck: hideGameWindow is on, but this line's LWJGL 2 has no hidden window — the game"
            + " window stays mapped (pause-on-focus-loss is still off)");
  }

  private static void onClientThread(Runnable r) {
    MinecraftClient client = mc();
    if (client == null) {
      return;
    }
    if (isClientThread()) {
      r.run();
    } else {
      client.execute(
          () -> {
            r.run();
            return null;
          });
    }
  }

  @Override
  public void runOnClientThread(Runnable action) {
    onClientThread(action);
  }


  @Override
  public void reloadResources() {
    onClientThread(
        () -> {
          mc().reloadResources();
          reloadTicksRemaining = 2;
        });
  }

  @Override
  public boolean isResourceReloadSettled() {
    return reloadTicksRemaining <= 0;
  }


  @Override
  public net.minecheck.platform.api.WorldStorage worlds() {
    return new net.minecheck.common.world.SavesWorldStorage(
        mc().runDirectory.toPath().resolve("saves"));
  }

  @Override
  public Long worldTime() {
    ServerWorld level = integratedWorld();
    if (level != null) {
      return level.getTimeOfDay();
    }
    MinecraftClient client = mc();
    return client.world == null ? null : client.world.getTimeOfDay();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    return integratedCommand("time set " + ticks);
  }

  @Override
  public String weather() {
    MinecraftClient client = mc();
    if (client.world == null) {
      return null;
    }
    if (client.world.isThundering()) {
      return "thunder";
    }
    return client.world.isRaining() ? "rain" : "clear";
  }

  @Override
  public boolean setWeather(String weather) {
    return integratedCommand("weather " + weather);
  }

  private boolean integratedCommand(String command) {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    server.submit(() -> server.getCommandManager().execute(server, command));
    return true;
  }

  @Override
  public void joinLocalWorld(String worldName) {
    File save = new File(new File(mc().runDirectory, "saves"), worldName + "/level.dat");
    if (!save.isFile()) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () ->
            mc().startIntegratedServer(
                    worldName,
                    worldName,
                    new LevelInfo(
                        0L,
                        LevelInfo.GameMode.SURVIVAL,
                        false,
                        false,
                        LevelGeneratorType.DEFAULT)));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    LevelInfo info =
        new LevelInfo(
            options.seed(),
            gameMode(options.gamemode()),
            options.structures(),
            false,
            LevelGeneratorType.FLAT);
    info.setGeneratorOptions(LegacyFlatWorldSettings.declaration());
    if (options.allowCheats()) {
      info.enableCommands();
    }
    pendingWorldOptions = options;
    onClientThread(() -> mc().startIntegratedServer(options.name(), options.name(), info));
  }

  @Override
  public void joinServer(String address) {
    String host = address;
    int port = 25565;
    int colon = address.lastIndexOf(':');
    if (colon > 0 && address.indexOf(']') < colon) {
      host = address.substring(0, colon);
      try {
        port = Integer.parseInt(address.substring(colon + 1));
      } catch (NumberFormatException e) {
        throw new IllegalArgumentException("invalid server port in: " + address, e);
      }
    }
    String finalHost = host;
    int finalPort = port;
    onClientThread(
        () -> {
          MinecraftClient client = mc();
          client.setScreen(new ConnectScreen(client.currentScreen, client, finalHost, finalPort));
          LOG.info(String.format("joinServer: ConnectScreen(%s:%s)", finalHost, finalPort));
        });
  }

  @Override
  public void leaveWorld() {
    leaveRequested = true;
  }

  void applyPendingLeave() {
    if (!leaveRequested) {
      return;
    }
    MinecraftClient client = mc();
    if (!isClientThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    leaveRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null
        && !client.isIntegratedServerRunning()
        && client.getNetworkHandler() != null) {
      client.getNetworkHandler().clearWorld();
    }
    client.connect(null);
    client.setScreen(new TitleScreen());
  }

  private volatile boolean quitRequested;

  @Override
  public void quit() {
    quitRequested = true;
  }

  void applyPendingQuit() {
    if (!quitRequested) {
      return;
    }
    MinecraftClient client = mc();
    if (!isClientThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    quitRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null && client.isIntegratedServerRunning()) {
      net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
      if (server != null) {
        for (net.minecraft.server.world.ServerWorld world : server.worlds) {
          if (world == null) {
            continue;
          }
          world.getChunkProvider().saveAllChunks(true);
          world.getChunkProvider().flushChunks();
        }
      }
      client.connect(null);
      client.setScreen(new TitleScreen());
    }
    client.scheduleStop();
  }

  @Override
  public boolean isInWorld() {
    return mc().player != null && mc().world != null;
  }

  @Override
  public boolean isWorldReady() {
    ClientPlayerEntity player = mc().player;
    return player != null && mc().currentScreen == null && player.onGround;
  }

  @Override
  public boolean isOnTitleScreen() {
    return mc().currentScreen instanceof TitleScreen;
  }

  @Override
  public boolean isConnecting() {
    return mc().currentScreen instanceof ConnectScreen;
  }

  @Override
  public boolean isLoggingIn() {
    MinecraftClient client = mc();
    if (client.player != null) {
      return false;
    }
    ClientPlayNetworkHandler handler = client.getNetworkHandler();
    if (handler == null) {
      return false;
    }
    ClientConnection connection = connectionOf(handler);
    return connection != null && connection.isOpen();
  }

  private static ClientConnection connectionOf(ClientPlayNetworkHandler handler) {
    for (Class<?> type = handler.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (ClientConnection.class.isAssignableFrom(field.getType())) {
          try {
            field.setAccessible(true);
            return (ClientConnection) field.get(handler);
          } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
          }
        }
      }
    }
    return null;
  }

  @Override
  public boolean isConnectFailed() {
    return mc().currentScreen instanceof DisconnectedScreen;
  }

  @Override
  public boolean isBootComplete() {
    return true;
  }

  @Override
  public float worldLoadProgress() {
    return -1f;
  }

  @Override
  public boolean isWorldGenSettled() {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      LOG.warning("worldGenSettled: not in a local/integrated world; treating as settled");
      return true;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      LOG.warning("worldGenSettled: no overworld loaded; treating as settled");
      return true;
    }
    BlockPos spawn = overworld.getSpawnPos();
    return overworld.getChunkProvider().getLoadedChunk(spawn.getX() >> 4, spawn.getZ() >> 4)
        != null;
  }


  @Override
  public boolean keyDown(String key) {
    int code = resolveKey(key);
    if (code == Keyboard.KEY_NONE) {
      return false;
    }
    onClientThread(
        () ->
            InjectedInput.run(
                () -> {
                  Screen screen = mc().currentScreen;
                  if (screen != null) {
                    invokeScreen(
                        screen, "keyPressed", new Class<?>[] {char.class, int.class}, 0, code);
                    if (mc().currentScreen != screen) {
                      return;
                    }
                    if (code == Keyboard.KEY_ESCAPE || code == inventoryKeyCode()) {
                      mc().setScreen(null);
                      return;
                    }
                    if (code == Keyboard.KEY_RETURN && screen instanceof ChatScreen) {
                      TextFieldWidget field = findTextField(screen);
                      String text = field == null ? "" : field.getText();
                      if (!text.isEmpty()
                          && mc().player != null
                          && mc().getNetworkHandler() != null) {
                        ClientPlayerEntity player = mc().player;
                        for (String line :
                            text.startsWith("/")
                                ? LegacyCommandShim.expandForLegacy(
                                    text.substring(1),
                                    player.getGameProfile().getName(),
                                    player.x,
                                    LegacyEntitySpace.feetY(player),
                                    player.z)
                                : java.util.Collections.singletonList(text)) {
                          mc().getNetworkHandler()
                              .sendPacket(
                                  new ChatMessageC2SPacket(line.equals(text) ? line : "/" + line));
                        }
                      }
                      mc().setScreen(null);
                    }
                    return;
                  }
                  pressKeyCode(code, true);
                }));
    return true;
  }

  @Override
  public void keyUp(String key) {
    int code = resolveKey(key);
    if (code != Keyboard.KEY_NONE) {
      onClientThread(() -> InjectedInput.run(() -> pressKeyCode(code, false)));
    }
  }

  private static void pressKeyCode(int code, boolean down) {
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  private static void pressMouseCode(int button, boolean down) {
    int code = -100 + button;
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  @Override
  public boolean mouseDown(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, true)));
    return true;
  }

  @Override
  public void mouseUp(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, false)));
  }

  private static int resolveKey(String key) {
    if (key.startsWith("key.")) {
      for (KeyBinding binding : keyBindings(mc().options)) {
        if (key.equals(binding.getTranslationKey())) {
          return binding.getCode();
        }
      }
      LOG.warning(String.format("keyDown: unknown binding '%s'", key));
      return Keyboard.KEY_NONE;
    }
    int code = Keyboard.getKeyIndex(key.toUpperCase(Locale.ROOT));
    if (code == Keyboard.KEY_NONE && key.equalsIgnoreCase("enter")) {
      code = Keyboard.KEY_RETURN;
    }
    if (code == Keyboard.KEY_NONE) {
      LOG.warning(String.format("keyDown: unresolvable key name '%s'", key));
    }
    return code;
  }

  private static int inventoryKeyCode() {
    for (KeyBinding binding : keyBindings(mc().options)) {
      if ("key.inventory".equals(binding.getTranslationKey())) {
        return binding.getCode();
      }
    }
    return -1;
  }

  private static List<KeyBinding> keyBindings(Object options) {
    List<KeyBinding> out = new ArrayList<>();
    for (Class<?> type = options.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        try {
          field.setAccessible(true);
          Object value = field.get(options);
          if (value instanceof KeyBinding) {
            out.add((KeyBinding) value);
          } else if (value instanceof KeyBinding[]) {
            for (KeyBinding binding : (KeyBinding[]) value) {
              if (binding != null) {
                out.add(binding);
              }
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }


  @Override
  public PlayerInfo getPlayer() {
    MinecraftClient client = mc();
    ClientPlayerEntity player = client.player;
    if (player == null || client.world == null) {
      return null;
    }
    return new PlayerInfo(
        player.getGameProfile().getName(),
        player.x,
        LegacyEntitySpace.feetY(player),
        player.z,
        dimensionName(player));
  }

  private static String dimensionName(ClientPlayerEntity player) {
    int id = 0;
    try {
      Field field = Entity.class.getDeclaredField("dimension");
      field.setAccessible(true);
      id = field.getInt(player);
    } catch (ReflectiveOperationException | RuntimeException e) {
    }
    switch (id) {
      case -1:
        return "minecraft:the_nether";
      case 1:
        return "minecraft:the_end";
      case 0:
        return "minecraft:overworld";
      default:
        return "minecraft:dimension_" + id;
    }
  }


  private ServerWorld integratedWorld() {
    MinecraftServer server = mc().getServer();
    return server == null ? null : server.getWorld(0);
  }

  @Override
  public Path worldDirectory() {
    ServerWorld world = integratedWorld();
    return world == null ? null : world.getSaveHandler().getWorldFolder().toPath();
  }

  private <T> T onServerThread(java.util.function.Supplier<T> action) {
    LegacyFabricServerPlatform platform = LegacyFabricServerPlatform.current();
    if (platform == null || mc().getServer() == null) {
      return action.get();
    }
    return platform.onServerThread(action);
  }

  @Override
  public String playerNbt() {
    return onServerThread(() -> playerNbtNow());
  }

  private String playerNbtNow() {
    MinecraftClient client = mc();
    MinecraftServer server = client.getServer();
    if (server == null || client.player == null) {
      return null;
    }
    ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(client.player.getGameProfile().getName());
    if (player == null) {
      return null;
    }
    NbtCompound tag = player.toNbt(new NbtCompound());
    stripVolatile(tag);
    return tag.toString();
  }

  @Override
  public boolean restorePlayerNbt(String snbt) {
    return onServerThread(() -> restorePlayerNbtNow(snbt));
  }

  private boolean restorePlayerNbtNow(String snbt) {
    MinecraftClient client = mc();
    MinecraftServer server = client.getServer();
    if (server == null || client.player == null || snbt == null) {
      return false;
    }
    ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(client.player.getGameProfile().getName());
    if (player == null) {
      return false;
    }
    try {
      NbtCompound tag = StringNbtReader.parse(snbt);
      player.fromNbt(tag);
      NbtList pos = tag.getList("Pos", 6);
      if (pos.size() == 3) {
        player.refreshPositionAfterTeleport(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2));
      }
      return true;
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      java.util.Set.of(
          "Air",
          "Motion",
          "XpSeed",
          "foodTickTimer",
          "foodExhaustionLevel",
          "HurtTime",
          "HurtByTimestamp",
          "DeathTime",
          "FallDistance",
          "Fire",
          "OnGround",
          "PortalCooldown",
          "Score",
          "LastDeathLocation",
          "enteredNetherPosition",
          "warning_level",
          "ticks_since_last_warning",
          "last_warning");

  private static void stripVolatile(NbtCompound tag) {
    for (String key : new java.util.ArrayList<>(tag.getKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof NbtCompound) {
        stripVolatile((NbtCompound) value);
      } else if (value instanceof NbtList) {
        NbtList list = (NbtList) value;
        for (int i = 0; i < list.size(); i++) {
          NbtCompound child = list.getCompound(i);
          if (child != null) {
            stripVolatile(child);
          }
        }
      }
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    ServerWorld world = integratedWorld();
    if (world == null) {
      return java.util.Map.of();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    NbtCompound rules = world.getGameRules().getNbt();
    for (String key : rules.getKeys()) {
      out.put(key, rules.getString(key));
    }
    return out;
  }

  @Override
  public boolean setGameRule(String name, String value) {
    ServerWorld world = integratedWorld();
    if (world == null) {
      return false;
    }
    world.getGameRules().setGameRule(name, value);
    return true;
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    return onServerThread(() -> captureStructureNow(x, y, z, sizeX, sizeY, sizeZ, ignoreEntities));
  }

  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    ServerWorld world = integratedWorld();
    if (world == null) {
      return null;
    }
    Structure structure = new Structure();
    structure.saveFromWorld(
        world,
        new BlockPos(x, y, z),
        new BlockPos(sizeX, sizeY, sizeZ),
        !ignoreEntities,
        Blocks.AIR);
    NbtCompound tag = structure.method_11891(new NbtCompound());
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      NbtIo.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (java.io.IOException e) {
      LOG.log(Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    return onServerThread(() -> placeStructureNow(x, y, z, structure));
  }

  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    ServerWorld world = integratedWorld();
    if (world == null || structure == null) {
      return false;
    }
    try {
      NbtCompound tag = NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      Structure template = new Structure();
      template.method_11897(tag);
      template.method_11882(world, new BlockPos(x, y, z), new StructurePlacementData());
      return true;
    } catch (java.io.IOException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  @Override
  public boolean configureStructureBlock(
      int x,
      int y,
      int z,
      String name,
      int sizeX,
      int sizeY,
      int sizeZ,
      int offsetX,
      boolean ignoreEntities,
      String mode,
      boolean showBoundingBox) {
    ServerWorld world = integratedWorld();
    if (world == null) {
      return false;
    }
    BlockPos pos = new BlockPos(x, y, z);
    StructureBlockEntity.class_2739 structureMode = StructureBlockEntity.class_2739.valueOf(mode);
    world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
    world.setBlockState(
        pos,
        Blocks.STRUCTURE_BLOCK.getDefaultState().with(StructureBlock.field_12799, structureMode),
        3);
    BlockEntity tile = world.getBlockEntity(pos);
    if (!(tile instanceof StructureBlockEntity)) {
      return false;
    }
    StructureBlockEntity structure = (StructureBlockEntity) tile;
    structure.method_11673(name);
    structure.method_11677(new BlockPos(offsetX, 0, 0));
    structure.method_11679(new BlockPos(sizeX, sizeY, sizeZ));
    structure.method_11675(ignoreEntities);
    structure.method_11669(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    return false;
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    return false;
  }

  @Override
  public void setLook(float pitch, float yaw) {
    onClientThread(
        () -> {
          ClientPlayerEntity player = mc().player;
          if (player != null) {
            player.pitch = pitch;
            player.yaw = yaw;
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    onClientThread(
        () -> {
          ClientPlayerEntity player = mc().player;
          if (player == null) {
            return;
          }
          double dx = x - player.x;
          double dy = y - LegacyEntitySpace.eyeY(player);
          double dz = z - player.z;
          double horizontal = Math.sqrt(dx * dx + dz * dz);
          player.yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
          player.pitch = (float) -(Math.atan2(dy, horizontal) * 180.0 / Math.PI);
        });
  }

  @Override
  public BlockPosition getTargetBlock(String entityName) {
    MinecraftClient client = mc();
    if (client.player == null
        || client.world == null
        || !client.player.getGameProfile().getName().equals(entityName)) {
      return null;
    }
    return getCrosshairBlock();
  }

  @Override
  public BlockPosition getCrosshairBlock() {
    MinecraftClient client = mc();
    if (client.world == null || client.player == null) {
      return null;
    }
    ClientPlayerEntity player = client.player;
    Vec3d start = new Vec3d(player.x, LegacyEntitySpace.eyeY(player), player.z);
    Vec3d direction = directionOf(player);
    Vec3d end = start.add(direction.x * 5.0, direction.y * 5.0, direction.z * 5.0);
    BlockHitResult hit = client.world.rayTrace(start, end);
    if (hit == null || hit.type != BlockHitResult.Type.BLOCK) {
      return null;
    }
    return new BlockPosition(
        hit.getBlockPos().getX(), hit.getBlockPos().getY(), hit.getBlockPos().getZ());
  }

  private static Vec3d directionOf(ClientPlayerEntity player) {
    float pitch = (float) Math.toRadians(player.pitch);
    float yaw = (float) Math.toRadians(player.yaw);
    return new Vec3d(
        -Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
  }

  @Override
  public List<EntityInfo> findNearbyEntities(String type) {
    MinecraftClient client = mc();
    net.minecraft.world.World level = integratedWorld();
    if (level == null) {
      level = client.world;
    }
    if (level == null) {
      return java.util.Collections.emptyList();
    }
    Identifier typeId = type == null ? null : new Identifier(type.toLowerCase(Locale.ROOT));
    List<EntityInfo> out = new ArrayList<>();
    for (Object candidate : level.loadedEntities) {
      Entity entity = (Entity) candidate;
      Identifier actual = entityTypeId(entity);
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.getEntityId(),
              actual == null ? "" : actual.toString(),
              entity.x,
              entity.y,
              entity.z,
              new java.util.HashSet<>(LegacyCommandShim.tagsOf(entity))));
    }
    return java.util.Collections.unmodifiableList(out);
  }

  private static Identifier entityTypeId(Entity entity) {
    String legacy = EntityType.getEntityName(entity);
    return legacy == null
        ? new Identifier("minecraft", "player")
        : new Identifier(LegacyFabricNbt.modernEntityId(legacy));
  }


  @Override
  public void runCommand(String command) {
    MinecraftClient client = mc();
    ClientPlayerEntity player = client.player;
    if (player == null || client.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    List<String> lines =
        LegacyCommandShim.expandForLegacy(
            LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command),
            player.getGameProfile().getName(),
            player.x,
            LegacyEntitySpace.feetY(player),
            player.z);
    IntegratedServer server = client.getServer();
    ServerPlayerEntity self =
        server == null
            ? null
            : server.getPlayerManager().getPlayer(player.getGameProfile().getName());
    if (self == null) {
      for (String line : lines) {
        client.getNetworkHandler().sendPacket(new ChatMessageC2SPacket("/" + line));
      }
      return;
    }
    onClientThread(
        () -> {
          for (String line : lines) {
            runIntegratedCommand(server, self, line);
          }
        });
  }

  private static void runIntegratedCommand(
      net.minecraft.server.MinecraftServer server, ServerPlayerEntity self, String cmd) {
    net.minecraft.server.world.ServerWorld world = server.getWorld(0);
    Integer rule = LegacyCommandShim.gameruleValue(world, cmd);
    Integer entity = rule == null ? LegacyCommandShim.executeIfEntity(world, cmd) : null;
    Integer data =
        rule == null && entity == null ? LegacyCommandShim.dataGetEntity(world, cmd) : null;
    Integer tagged =
        rule == null && entity == null && data == null
            ? LegacyCommandShim.tagCommand(world, cmd)
            : null;
    Integer conditional =
        rule == null && entity == null && data == null && tagged == null
            ? LegacyCommandShim.executeIfBlock(world, cmd)
            : null;
    if (rule == null && entity == null && data == null && tagged == null && conditional == null) {
      server.getCommandManager().execute(self, cmd);
    }
  }

  @Override
  public void useItemOnTarget() {
    MinecraftClient client = mc();
    if (client.player == null || client.interactionManager == null || client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    ClientPlayerEntity player = client.player;
    Vec3d start = new Vec3d(player.x, LegacyEntitySpace.eyeY(player), player.z);
    Vec3d direction = directionOf(player);
    Vec3d end = start.add(direction.x * 5.0, direction.y * 5.0, direction.z * 5.0);
    BlockHitResult hit = client.world.rayTrace(start, end);
    if (hit == null || hit.type != BlockHitResult.Type.BLOCK) {
      return;
    }
    client.interactionManager.method_12232(
        player,
        client.world,
        player.getStackInHand(net.minecraft.util.Hand.MAIN_HAND),
        hit.getBlockPos(),
        hit.direction,
        hit.pos,
        net.minecraft.util.Hand.MAIN_HAND);
  }

  @Override
  public boolean openSignEditor(BlockPosition pos) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockEntity blockEntity =
        client.world.getBlockEntity(
            new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()));
    if (!(blockEntity instanceof SignBlockEntity)) {
      return false;
    }
    onClientThread(() -> client.setScreen(new SignEditScreen((SignBlockEntity) blockEntity)));
    return true;
  }


  @Override
  public boolean clickGui(int button, double x, double y) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    return invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        (int) x,
        (int) y,
        button);
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    List<ButtonWidget> byLabel = new ArrayList<>();
    List<ButtonWidget> byClass = new ArrayList<>();
    for (ButtonWidget widget : buttons(screen)) {
      String label = labelOf(widget).trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains(wanted)) {
        byClass.add(widget);
      }
    }
    List<ButtonWidget> matches = byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    ButtonWidget target = matches.get(at);
    int clickX = target.x + intField(target, "width") / 2;
    int clickY = target.y + intField(target, "height") / 2;
    invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    invokeScreen(
        screen,
        "mouseReleased",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    return true;
  }

  private static List<ButtonWidget> buttons(Screen screen) {
    List<ButtonWidget> out = new ArrayList<>();
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!List.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof List)) {
            continue;
          }
          for (Object element : (List<?>) value) {
            if (element instanceof ButtonWidget) {
              out.add((ButtonWidget) element);
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }

  private static String labelOf(ButtonWidget widget) {
    try {
      Method message = ButtonWidget.class.getMethod("getMessage");
      Object value = message.invoke(widget);
      String text = textOf(value);
      if (text != null) {
        return text;
      }
    } catch (ReflectiveOperationException | RuntimeException ignored) {
    }
    for (Class<?> type = widget.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        boolean isText = Text.class.isAssignableFrom(field.getType());
        boolean isLabelString =
            field.getType() == String.class
                && (field.getName().equals("message") || field.getName().equals("label"));
        if (!isText && !isLabelString) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(widget);
          if (value instanceof String) {
            return (String) value;
          }
          String text = textOf(value);
          if (text != null) {
            return text;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return "";
  }

  private static int intField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return 0;
  }

  private static boolean booleanField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getBoolean(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return true;
  }

  private static String textOf(Object value) {
    if (value == null) {
      return null;
    }
    for (String name : new String[] {"getString", "asString", "getText", "asFormattedString"}) {
      try {
        Method method = value.getClass().getMethod(name);
        Object text = method.invoke(value);
        if (text instanceof String) {
          return (String) text;
        }
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return null;
  }

  @Override
  public boolean typeText(String text, String target) {
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    if ((kind.equals("chat") || kind.equals("command"))
        && !(mc().currentScreen instanceof ChatScreen)) {
      mc().setScreen(new ChatScreen(kind.equals("command") ? "/" : ""));
    }
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        typed |=
            invokeScreen(
                screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
      }
      return typed;
    }
    if (!field.isFocused()) {
      field.setFocused(true);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      dispatched |=
          invokeScreen(
              screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
    }
    return dispatched;
  }

  private static TextFieldWidget findTextField(Screen screen) {
    TextFieldWidget first = null;
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!TextFieldWidget.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof TextFieldWidget)) {
            continue;
          }
          TextFieldWidget box = (TextFieldWidget) value;
          if (!booleanField(box, "visible")) {
            continue;
          }
          if (box.isFocused()) {
            return box;
          }
          if (first == null) {
            first = box;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return first;
  }

  private static boolean invokeScreen(
      Screen screen, String name, Class<?>[] parameterTypes, Object... args) {
    try {
      Method method = Screen.class.getDeclaredMethod(name, parameterTypes);
      method.setAccessible(true);
      Object result = method.invoke(screen, args);
      return !(result instanceof Boolean) || (Boolean) result;
    } catch (ReflectiveOperationException | RuntimeException e) {
      return false;
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient client = mc();
    if (!(client.currentScreen instanceof HandledScreen)) {
      return false;
    }
    HandledScreen screen = (HandledScreen) client.currentScreen;
    client.interactionManager.method_1224(
        screen.screenHandler.syncId, slot, button, itemAction(actionType), client.player);
    return true;
  }

  private static net.minecraft.util.ItemAction itemAction(String type) {
    switch (type == null ? "" : type.toLowerCase(Locale.ROOT)) {
      case "quick_move":
        return net.minecraft.util.ItemAction.QUICK_MOVE;
      case "swap":
        return net.minecraft.util.ItemAction.SWAP;
      case "clone":
        return net.minecraft.util.ItemAction.CLONE;
      case "throw":
        return net.minecraft.util.ItemAction.THROW;
      case "quick_craft":
        return net.minecraft.util.ItemAction.QUICK_CRAFT;
      case "pickup_all":
        return net.minecraft.util.ItemAction.PICKUP_ALL;
      default:
        return net.minecraft.util.ItemAction.PICKUP;
    }
  }

  @Override
  public void openChat(String mode) {
    boolean command = mode != null && mode.equalsIgnoreCase("command");
    onClientThread(() -> mc().setScreen(new ChatScreen(command ? "/" : "")));
  }

  @Override
  public boolean isScreenOpen(String screenId) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    if (screenId == null || screenId.isEmpty()) {
      return screen instanceof HandledScreen;
    }
    String name = screen.getClass().getSimpleName().toLowerCase(Locale.ROOT);
    switch (screenId) {
      case "inventory":
        return name.contains("inventoryscreen");
      case "chat":
        return screen instanceof ChatScreen;
      case "beacon":
        return name.contains("beacon");
      case "sign":
        return name.contains("signedit");
      case "chest":
        return name.contains("chest");
      case "crafting":
        return name.contains("crafting");
      case "furnace":
        return name.contains("furnace");
      default:
        return false;
    }
  }

  private static HandledScreen openScreen(String screenId) {
    Screen screen = mc().currentScreen;
    if (!(screen instanceof HandledScreen)) {
      throw new IllegalStateException("no container screen is open");
    }
    return (HandledScreen) screen;
  }

  @Override
  public int slotCount(String screenId) {
    try {
      return openScreen(screenId).screenHandler.slots.size();
    } catch (IllegalStateException e) {
      return 0;
    }
  }

  @Override
  public SlotInfo getSlot(int index, String screenId) {
    List<Slot> slots = openScreen(screenId).screenHandler.slots;
    if (index < 0 || index >= slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (slots.size() - 1) + ")");
    }
    ItemStack stack = slots.get(index).getStack();
    if (stack == null || stack.count <= 0) {
      return new SlotInfo(true, null, 0, null);
    }
    Object rawItemId = Item.REGISTRY.getIdentifier(stack.getItem());
    String itemId = rawItemId == null ? null : rawItemId.toString();
    NbtCompound nbt = stack.getNbt();
    return new SlotInfo(
        false,
        LegacyFabricNbt.modernId(itemId == null ? "" : itemId),
        stack.count,
        nbt == null ? null : LegacyFabricNbt.toMap(nbt));
  }


  @Override
  public BlockInfo getBlock(BlockPosition pos) {
    MinecraftClient client = mc();
    net.minecraft.world.World level = integratedWorld();
    if (level == null) {
      level = client.world;
    }
    if (level == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
    if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
      return null;
    }
    Block block = level.getBlockState(blockPos).getBlock();
    BlockEntity blockEntity = level.getBlockEntity(blockPos);
    Object rawBlockId = Block.REGISTRY.getIdentifier(block);
    String blockId = rawBlockId == null ? null : rawBlockId.toString();
    NbtCompound blockEntityTag = new NbtCompound();
    if (blockEntity != null) {
      blockEntity.toNbt(blockEntityTag);
    }
    return new BlockInfo(
        LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId),
        blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntityTag));
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }


  @Override
  public Integer groundHeight(int x, int z) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    if (!isChunkLoaded(x >> 4, z >> 4)) {
      return null;
    }
    for (int y = client.world.getEffectiveHeight() - 1; y >= 0; y--) {
      if (!client.world.isAir(new net.minecraft.util.math.BlockPos(x, y, z))) {
        return y + 1;
      }
    }
    return 0;
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftClient client = mc();
    return client.world != null
        && client.world.getChunkProvider().getLoadedChunk(chunkX, chunkZ) != null;
  }


  @Override
  public void pinClientClock() {
    MinecraftClient client = mc();
    applyPendingWorldSettings(client);
    ClientWorld level = client.world;
    if (level == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    if (server.worlds == null || server.worlds.length == 0) {
      return;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getTimeOfDay();
    level.setTimeOfDay(serverTime);
  }

  private void applyPendingWorldSettings(MinecraftClient client) {
    CreateWorldOptions options = pendingWorldOptions;
    if (options == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    if (server.worlds == null || server.worlds.length == 0) {
      return;
    }
    pendingWorldOptions = null;
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld != null) {
      if (!options.mobSpawning()) {
        overworld.getGameRules().setGameRule("doMobSpawning", "false");
      }
      if (!options.daylightCycle()) {
        overworld.getGameRules().setGameRule("doDaylightCycle", "false");
      }
      if (!options.weatherCycle()) {
        overworld.getGameRules().setGameRule("doWeatherCycle", "false");
      }
    }
    server.setDifficulty(difficulty(options.difficulty()));
  }

  private static LevelInfo.GameMode gameMode(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "survival":
        return LevelInfo.GameMode.SURVIVAL;
      case "adventure":
        return LevelInfo.GameMode.ADVENTURE;
      case "spectator":
        return LevelInfo.GameMode.ADVENTURE;
      default:
        return LevelInfo.GameMode.CREATIVE;
    }
  }

  private static Difficulty difficulty(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "peaceful":
        return Difficulty.PEACEFUL;
      case "easy":
        return Difficulty.EASY;
      case "hard":
        return Difficulty.HARD;
      default:
        return Difficulty.NORMAL;
    }
  }

  private static volatile boolean renderTickDeltaPinned;

  private static volatile boolean renderTickDeltaUnavailable;

  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored || renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    try {
      for (Field field : MinecraftClient.class.getDeclaredFields()) {
        if (!field.getType().getSimpleName().equals("ClientTickTracker")) {
          continue;
        }
        field.setAccessible(true);
        Object tracker = field.get(mc());
        for (Field inner : tracker.getClass().getDeclaredFields()) {
          if (inner.getType() != float.class) {
            continue;
          }
          inner.setAccessible(true);
          inner.setFloat(tracker, 1.0f);
          renderTickDeltaPinned = true;
          LOG.info("Minecheck: pinned the render tick delta to 1");
          return;
        }
      }
      renderTickDeltaUnavailable = true;
      LOG.warning("Minecheck: no render tick tracker — captures keep the vanilla partial tick");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  @Override
  public void setVanillaCameraRestored(boolean restored) {
    vanillaCameraRestored = restored;
    if (restored) {
      LOG.warning(
          "Minecheck: restoreVanillaCamera is on — the camera/render path is left untouched and"
              + " every capture fails: "
              + ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
    }
  }

  @Override
  public void setViewWindow(ViewWindow window) {
    viewWindow = window;
  }

  @Override
  public void pumpViewWindow() {
    if (reloadTicksRemaining > 0) {
      reloadTicksRemaining--;
    }
    ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    try {
      Framebuffer framebuffer = mc().getFramebuffer();
      int width = framebuffer.textureWidth;
      int height = framebuffer.textureHeight;
      if (width <= 0 || height <= 0) {
        return;
      }
      window.offerFrame(readFramebuffer(), width, height);
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read a frame for the view window", e);
      window.close();
      viewWindow = null;
    }
  }

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    String name = glfwKeyName(glfwKey);
    if (name == null) {
      return;
    }
    int code = Keyboard.getKeyIndex(name);
    if (code == Keyboard.KEY_NONE) {
      return;
    }
    onClientThread(() -> pressKeyCode(code, down));
  }


  private static int[] readFramebuffer() {
    Framebuffer framebuffer = mc().getFramebuffer();
    int width = framebuffer.textureWidth;
    int height = framebuffer.textureHeight;
    ByteBuffer buffer = org.lwjgl.BufferUtils.createByteBuffer(width * height * 4);
    int previous = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
    GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer.fbo);
    try {
      GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
      GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
    } finally {
      GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, previous);
    }
    int[] argb = new int[width * height];
    for (int row = 0; row < height; row++) {
      int from = (height - 1 - row) * width * 4; // GL's origin is the bottom-left
      int to = row * width;
      for (int column = 0; column < width; column++) {
        int pixel = from + column * 4;
        argb[to + column] =
            (buffer.get(pixel + 3) & 0xFF) << 24
                | (buffer.get(pixel) & 0xFF) << 16
                | (buffer.get(pixel + 1) & 0xFF) << 8
                | (buffer.get(pixel + 2) & 0xFF);
      }
    }
    return argb;
  }

  @Override
  public void requestScreenshot(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, true));
  }

  @Override
  public void requestFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, false));
  }

  @Override
  public void writeFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    request.running();
    encodeFrame(
        request,
        new File(mc().runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath());
  }

  private void captureScreenshot(ScreenshotRequest request, boolean write) {
    MinecraftClient client = mc();
    boolean clearChat = !request.chatVisible() && client.world != null;
    if (clearChat && !request.prepared()) {
      client.inGameHud.getChatHud().clear();
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    Framebuffer framebuffer = client.getFramebuffer();
    int frameWidth = framebuffer.textureWidth;
    int frameHeight = framebuffer.textureHeight;
    if (frameWidth <= 0 || frameHeight <= 0) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    if (frameWidth != request.frameWidth() || frameHeight != request.frameHeight()) {
      try {
        Display.setDisplayMode(new DisplayMode(request.frameWidth(), request.frameHeight()));
      } catch (org.lwjgl.LWJGLException e) {
        request.fail("could not resize the client window: " + e.getMessage());
        return;
      }
      request.retry(
          "the client window is "
              + frameWidth
              + "x"
              + frameHeight
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int guiScale = new Window(client).getScaleFactor();
    int x = 0;
    int y = 0;
    int cropWidth = frameWidth;
    int cropHeight = frameHeight;
    if (request.hasRegion()) {
      long unit = request.unit().equals(ScreenshotRequest.UNIT_GUI) ? guiScale : 1;
      long left = (long) request.x() * unit;
      long top = (long) request.y() * unit;
      long right = left + (long) request.width() * unit;
      long bottom = top + (long) request.height() * unit;
      long fromX = Math.max(0, left);
      long fromY = Math.max(0, top);
      long toX = Math.min(frameWidth, right);
      long toY = Math.min(frameHeight, bottom);
      if (toX <= fromX || toY <= fromY) {
        request.fail(
            "region "
                + request.width()
                + "x"
                + request.height()
                + " at ("
                + request.x()
                + ", "
                + request.y()
                + ") "
                + request.unit()
                + " has no overlap with the "
                + frameWidth
                + "x"
                + frameHeight
                + " frame");
        return;
      }
      x = (int) fromX;
      y = (int) fromY;
      cropWidth = (int) (toX - fromX);
      cropHeight = (int) (toY - fromY);
    }

    int[] frame;
    try {
      frame = readFramebuffer();
    } catch (RuntimeException e) {
      request.fail("framebuffer read failed: " + e.getMessage());
      return;
    }
    if (screenshotRenderer == null) {
      screenshotRenderer = GL11.glGetString(GL11.GL_RENDERER);
    }
    request.running();
    if (!write) {
      readFrame(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale);
      return;
    }
    Path targetPath =
        new File(client.runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale, targetPath);
  }

  private static void readFrame(
      ScreenshotRequest request,
      int[] source,
      int sourceWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * sourceWidth + sx];
              }
            }
            request.succeedFrame(outWidth, outHeight, pixels, Digests.sha256(pixels), guiScale);
          } catch (RuntimeException e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void encodeFrame(ScreenshotRequest request, Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            writePng(
                request,
                request.pixels(),
                request.outWidth(),
                request.outHeight(),
                target,
                request.guiScale());
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writeScreenshot(
      ScreenshotRequest request,
      int[] source,
      int frameWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale,
      Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * frameWidth + sx];
              }
            }
            writePng(request, pixels, outWidth, outHeight, target, guiScale);
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writePng(
      ScreenshotRequest request, int[] pixels, int width, int height, Path target, int guiScale)
      throws java.io.IOException {
    java.awt.image.BufferedImage image =
        new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    image.setRGB(0, 0, width, height, pixels, 0, width);
    Path directory = target.getParent();
    java.nio.file.Files.createDirectories(directory);
    Path tmp = directory.resolve(target.getFileName() + ".part");
    javax.imageio.ImageIO.write(image, "png", tmp.toFile());
    java.nio.file.Files.move(tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    byte[] bytes = java.nio.file.Files.readAllBytes(target);
    ScreenshotProfile.write(
        directory,
        request.frameWidth(),
        request.frameHeight(),
        request.guiScale(),
        request.scale(),
        request.chatVisible(),
        screenshotRenderer);
    request.succeed(target, width, height, bytes.length, Digests.sha256(bytes));
  }

  private static String glfwKeyName(int key) {
    if (key >= 'A' && key <= 'Z') {
      return String.valueOf((char) key);
    }
    if (key >= '0' && key <= '9') {
      return String.valueOf((char) key);
    }
    if (key >= 290 && key <= 301) {
      return "F" + (key - 289);
    }
    switch (key) {
      case 32:
        return "SPACE";
      case 256:
        return "ESCAPE";
      case 257:
        return "RETURN";
      case 258:
        return "TAB";
      case 259:
        return "BACK";
      case 261:
        return "DELETE";
      case 262:
        return "RIGHT";
      case 263:
        return "LEFT";
      case 264:
        return "DOWN";
      case 265:
        return "UP";
      case 340:
        return "LSHIFT";
      case 344:
        return "RSHIFT";
      case 341:
        return "LCONTROL";
      case 345:
        return "RCONTROL";
      default:
        return null;
    }
  }

  @Override
  public boolean isIntegratedServer() {
    return mc().isIntegratedServerRunning();
  }

}
//?}
//? if 1.10.2 {
public final class LegacyFabricClientPlatform implements ClientPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int VIEW_WINDOW_TICK_INTERVAL = 2;

  private final LegacyFabricCameraPlatform cameraPlatform;
  private final Path configDir;

  private boolean unfocusedPlayAllowed;

  private boolean windowSettled;

  private volatile boolean leaveRequested;

  private volatile CreateWorldOptions pendingWorldOptions;

  private volatile int reloadTicksRemaining = -1;

  private volatile boolean vanillaCameraRestored;

  private volatile ViewWindow viewWindow;

  private int viewWindowTicks;

  private static final java.util.concurrent.atomic.AtomicLong DRAWN_FRAMES =
      new java.util.concurrent.atomic.AtomicLong();

  private long chatClearedAtFrame;

  private static volatile String screenshotRenderer;

  private static final java.util.concurrent.ExecutorService SCREENSHOT_WRITER =
      java.util.concurrent.Executors.newSingleThreadExecutor(
          r -> {
            Thread t = new Thread(r, "Minecheck-screenshot");
            t.setDaemon(true);
            return t;
          });

  LegacyFabricClientPlatform(Path configDir) {
    this.configDir = configDir;
    this.cameraPlatform = new LegacyFabricCameraPlatform(configDir);
  }

  public static MinecraftClient client() {
    return MinecraftClient.getInstance();
  }

  private static MinecraftClient mc() {
    return MinecraftClient.getInstance();
  }

  public static void notifyFrameDrawn() {
    markClientThread();
    DRAWN_FRAMES.incrementAndGet();
  }

  private static volatile Thread clientThread;

  static void markClientThread() {
    clientThread = Thread.currentThread();
  }

  private static boolean isClientThread() {
    return clientThread == Thread.currentThread();
  }

  @Override
  public CameraPlatform camera() {
    return cameraPlatform;
  }

  void installCameraBindings() {
    cameraPlatform.registerBindings();
  }

  void allowUnfocusedPlay() {
    if (unfocusedPlayAllowed) {
      return;
    }
    mc().options.pauseOnLostFocus = false;
    unfocusedPlayAllowed = true;
  }

  void hideWindowIfConfigured() {
    if (windowSettled) {
      return;
    }
    windowSettled = true;
    if (!GameWindowPolicy.hide(configDir)) {
      return;
    }
    LOG.warning(
        "Minecheck: hideGameWindow is on, but this line's LWJGL 2 has no hidden window — the game"
            + " window stays mapped (pause-on-focus-loss is still off)");
  }

  private static void onClientThread(Runnable r) {
    MinecraftClient client = mc();
    if (client == null) {
      return;
    }
    if (isClientThread()) {
      r.run();
    } else {
      client.execute(
          () -> {
            r.run();
            return null;
          });
    }
  }

  @Override
  public void runOnClientThread(Runnable action) {
    onClientThread(action);
  }


  @Override
  public void reloadResources() {
    onClientThread(
        () -> {
          mc().reloadResources();
          reloadTicksRemaining = 2;
        });
  }

  @Override
  public boolean isResourceReloadSettled() {
    return reloadTicksRemaining <= 0;
  }


  @Override
  public net.minecheck.platform.api.WorldStorage worlds() {
    return new net.minecheck.common.world.SavesWorldStorage(
        mc().runDirectory.toPath().resolve("saves"));
  }

  @Override
  public Long worldTime() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level != null) {
      return level.getTimeOfDay();
    }
    MinecraftClient client = mc();
    return client.world == null ? null : client.world.getTimeOfDay();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    return integratedCommand("time set " + ticks);
  }

  @Override
  public String weather() {
    MinecraftClient client = mc();
    if (client.world == null) {
      return null;
    }
    if (client.world.isThundering()) {
      return "thunder";
    }
    return client.world.isRaining() ? "rain" : "clear";
  }

  @Override
  public boolean setWeather(String weather) {
    return integratedCommand("weather " + weather);
  }

  private boolean integratedCommand(String command) {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    server.submit(() -> server.getCommandManager().execute(server, command));
    return true;
  }


  private static net.minecraft.server.world.ServerWorld checkpointWorld() {
    IntegratedServer server = mc().getServer();
    return server == null ? null : server.getWorld(0);
  }

  @Override
  public Path worldDirectory() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    return level == null ? null : level.getSaveHandler().getWorldFolder().toPath();
  }

  private <T> T onServerThread(java.util.function.Supplier<T> action) {
    LegacyFabricServerPlatform platform = LegacyFabricServerPlatform.current();
    if (platform == null || mc().getServer() == null) {
      return action.get();
    }
    return platform.onServerThread(action);
  }

  @Override
  public String playerNbt() {
    return onServerThread(() -> playerNbtNow());
  }

  private String playerNbtNow() {
    MinecraftClient client = mc();
    IntegratedServer server = client.getServer();
    if (server == null || client.player == null) {
      return null;
    }
    ServerPlayerEntity player = server.getPlayerManager().getPlayer(client.player.getUuid());
    if (player == null) {
      return null;
    }
    NbtCompound tag = new NbtCompound();
    player.saveSelfToNbt(tag);
    stripVolatile(tag);
    return tag.toString();
  }

  @Override
  public boolean restorePlayerNbt(String snbt) {
    return onServerThread(() -> restorePlayerNbtNow(snbt));
  }

  private boolean restorePlayerNbtNow(String snbt) {
    MinecraftClient client = mc();
    IntegratedServer server = client.getServer();
    if (server == null || client.player == null || snbt == null) {
      return false;
    }
    ServerPlayerEntity player = server.getPlayerManager().getPlayer(client.player.getUuid());
    if (player == null) {
      return false;
    }
    try {
      NbtCompound tag = net.minecraft.nbt.StringNbtReader.parse(snbt);
      player.fromNbt(tag);
      net.minecraft.nbt.NbtList pos = tag.getList("Pos", 6);
      if (pos.size() == 3) {
        player.networkHandler.requestTeleport(
            pos.getDouble(0), pos.getDouble(1), pos.getDouble(2), player.yaw, player.pitch);
      }
      return true;
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return java.util.Collections.emptyMap();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<String, String>();
    NbtCompound rules = level.getGameRules().getNbt();
    for (String key : rules.getKeys()) {
      out.put(key, rules.getString(key));
    }
    return out;
  }

  @Override
  public boolean setGameRule(String name, String value) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    level.getGameRules().setGameRule(name, value);
    return true;
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    return onServerThread(() -> captureStructureNow(x, y, z, sizeX, sizeY, sizeZ, ignoreEntities));
  }

  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return null;
    }
    net.minecraft.structure.Structure structure = new net.minecraft.structure.Structure();
    structure.saveFromWorld(
        level,
        new net.minecraft.util.math.BlockPos(x, y, z),
        new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ),
        !ignoreEntities,
        net.minecraft.block.Blocks.AIR);
    NbtCompound tag = structure.method_11891(new NbtCompound());
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (java.io.IOException e) {
      LOG.log(Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    return onServerThread(() -> placeStructureNow(x, y, z, structure));
  }

  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null || structure == null) {
      return false;
    }
    try {
      NbtCompound tag =
          net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      net.minecraft.structure.Structure template = new net.minecraft.structure.Structure();
      template.method_11897(tag);
      template.method_11882(
          level,
          new net.minecraft.util.math.BlockPos(x, y, z),
          new net.minecraft.structure.StructurePlacementData());
      return true;
    } catch (java.io.IOException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  @Override
  public boolean configureStructureBlock(
      int x,
      int y,
      int z,
      String name,
      int sizeX,
      int sizeY,
      int sizeZ,
      int offsetX,
      boolean ignoreEntities,
      String mode,
      boolean showBoundingBox) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    net.minecraft.block.entity.StructureBlockEntity.class_2739 structureMode =
        net.minecraft.block.entity.StructureBlockEntity.class_2739.valueOf(mode);
    level.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
    level.setBlockState(
        pos,
        net.minecraft.block.Blocks.STRUCTURE_BLOCK
            .getDefaultState()
            .with(net.minecraft.block.StructureBlock.field_12799, structureMode),
        3);
    net.minecraft.block.entity.BlockEntity tile = level.getBlockEntity(pos);
    if (!(tile instanceof net.minecraft.block.entity.StructureBlockEntity)) {
      return false;
    }
    net.minecraft.block.entity.StructureBlockEntity structure =
        (net.minecraft.block.entity.StructureBlockEntity) tile;
    structure.method_11673(name);
    structure.method_11677(new net.minecraft.util.math.BlockPos(offsetX, 0, 0));
    structure.method_11679(new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ));
    structure.method_11675(ignoreEntities);
    structure.method_13349(showBoundingBox);
    structure.method_11669(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecraft.block.entity.BlockEntity tile =
        level.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    if (!(tile instanceof net.minecraft.block.entity.StructureBlockEntity)) {
      return false;
    }
    ((net.minecraft.block.entity.StructureBlockEntity) tile).method_13332();
    return true;
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecraft.block.entity.BlockEntity tile =
        level.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return tile instanceof net.minecraft.block.entity.StructureBlockEntity
        && ((net.minecraft.block.entity.StructureBlockEntity) tile).method_13333();
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      new java.util.HashSet<String>(
          java.util.Arrays.asList(
              "Air",
              "Motion",
              "XpSeed",
              "foodTickTimer",
              "foodExhaustionLevel",
              "HurtTime",
              "HurtByTimestamp",
              "DeathTime",
              "FallDistance",
              "Fire",
              "OnGround",
              "PortalCooldown",
              "Score",
              "warning_level",
              "ticks_since_last_warning",
              "last_warning"));

  private static void stripVolatile(NbtCompound tag) {
    for (String key : new java.util.ArrayList<String>(tag.getKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof NbtCompound) {
        stripVolatile((NbtCompound) value);
      } else if (value instanceof net.minecraft.nbt.NbtList) {
        net.minecraft.nbt.NbtList list = (net.minecraft.nbt.NbtList) value;
        for (int i = 0; i < list.size(); i++) {
          stripVolatile(list.getCompound(i));
        }
      }
    }
  }

  @Override
  public void joinLocalWorld(String worldName) {
    File save = new File(new File(mc().runDirectory, "saves"), worldName + "/level.dat");
    if (!save.isFile()) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () ->
            mc().startIntegratedServer(
                    worldName,
                    worldName,
                    new LevelInfo(
                        0L, GameMode.SURVIVAL, false, false, LevelGeneratorType.DEFAULT)));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    LevelInfo info =
        new LevelInfo(
            options.seed(),
            gameMode(options.gamemode()),
            options.structures(),
            false,
            LevelGeneratorType.FLAT);
    info.setGeneratorOptions(LegacyFlatWorldSettings.declaration());
    if (options.allowCheats()) {
      info.enableCommands();
    }
    pendingWorldOptions = options;
    onClientThread(() -> mc().startIntegratedServer(options.name(), options.name(), info));
  }

  @Override
  public void joinServer(String address) {
    String host = address;
    int port = 25565;
    int colon = address.lastIndexOf(':');
    if (colon > 0 && address.indexOf(']') < colon) {
      host = address.substring(0, colon);
      try {
        port = Integer.parseInt(address.substring(colon + 1));
      } catch (NumberFormatException e) {
        throw new IllegalArgumentException("invalid server port in: " + address, e);
      }
    }
    String finalHost = host;
    int finalPort = port;
    onClientThread(
        () -> {
          MinecraftClient client = mc();
          client.setScreen(new ConnectScreen(client.currentScreen, client, finalHost, finalPort));
          LOG.info(String.format("joinServer: ConnectScreen(%s:%s)", finalHost, finalPort));
        });
  }

  @Override
  public void leaveWorld() {
    leaveRequested = true;
  }

  void applyPendingLeave() {
    if (!leaveRequested) {
      return;
    }
    MinecraftClient client = mc();
    if (!isClientThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    leaveRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null
        && !client.isIntegratedServerRunning()
        && client.getNetworkHandler() != null) {
      client.getNetworkHandler().clearWorld();
    }
    if (client.world != null && client.isIntegratedServerRunning()) {
      flushChunkWrites();
    }
    client.connect(null);
    client.setScreen(new TitleScreen());
  }

  private static void flushChunkWrites() {
    try {
      net.minecraft.util.FileIoThread.getInstance().waitUntilComplete();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private volatile boolean quitRequested;

  @Override
  public void quit() {
    quitRequested = true;
  }

  void applyPendingQuit() {
    if (!quitRequested) {
      return;
    }
    MinecraftClient client = mc();
    if (!isClientThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    quitRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null && client.isIntegratedServerRunning()) {
      net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
      if (server != null) {
        for (net.minecraft.server.world.ServerWorld world : server.worlds) {
          if (world == null) {
            continue;
          }
          world.getChunkProvider().saveAllChunks(true);
          world.getChunkProvider().flushChunks();
        }
      }
      flushChunkWrites();
      client.connect(null);
      client.setScreen(new TitleScreen());
    }
    client.scheduleStop();
  }

  @Override
  public boolean isInWorld() {
    return mc().player != null && mc().world != null;
  }

  @Override
  public boolean isWorldReady() {
    ClientPlayerEntity player = mc().player;
    return player != null && mc().currentScreen == null && player.onGround;
  }

  @Override
  public boolean isOnTitleScreen() {
    return mc().currentScreen instanceof TitleScreen;
  }

  @Override
  public boolean isConnecting() {
    return mc().currentScreen instanceof ConnectScreen;
  }

  @Override
  public boolean isLoggingIn() {
    MinecraftClient client = mc();
    if (client.player != null) {
      return false;
    }
    ClientPlayNetworkHandler handler = client.getNetworkHandler();
    if (handler == null) {
      return false;
    }
    ClientConnection connection = connectionOf(handler);
    return connection != null && connection.isOpen();
  }

  private static ClientConnection connectionOf(ClientPlayNetworkHandler handler) {
    for (Class<?> type = handler.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (ClientConnection.class.isAssignableFrom(field.getType())) {
          try {
            field.setAccessible(true);
            return (ClientConnection) field.get(handler);
          } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
          }
        }
      }
    }
    return null;
  }

  @Override
  public boolean isConnectFailed() {
    return mc().currentScreen instanceof DisconnectedScreen;
  }

  @Override
  public boolean isBootComplete() {
    return true;
  }

  @Override
  public float worldLoadProgress() {
    return -1f;
  }

  @Override
  public boolean isWorldGenSettled() {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      LOG.warning("worldGenSettled: not in a local/integrated world; treating as settled");
      return true;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      LOG.warning("worldGenSettled: no overworld loaded; treating as settled");
      return true;
    }
    BlockPos spawn = overworld.getSpawnPos();
    return overworld.getChunkProvider().getLoadedChunk(spawn.getX() >> 4, spawn.getZ() >> 4)
        != null;
  }


  @Override
  public boolean keyDown(String key) {
    int code = resolveKey(key);
    if (code == Keyboard.KEY_NONE) {
      return false;
    }
    onClientThread(
        () ->
            InjectedInput.run(
                () -> {
                  Screen screen = mc().currentScreen;
                  if (screen != null) {
                    invokeScreen(
                        screen, "keyPressed", new Class<?>[] {char.class, int.class}, 0, code);
                    if (mc().currentScreen != screen) {
                      return;
                    }
                    if (code == Keyboard.KEY_ESCAPE || code == inventoryKeyCode()) {
                      mc().setScreen(null);
                      return;
                    }
                    if (code == Keyboard.KEY_RETURN && screen instanceof ChatScreen) {
                      TextFieldWidget field = findTextField(screen);
                      String text = field == null ? "" : field.getText();
                      if (!text.isEmpty()
                          && mc().player != null
                          && mc().getNetworkHandler() != null) {
                        ClientPlayerEntity player = mc().player;
                        for (String line :
                            text.startsWith("/")
                                ? LegacyCommandShim.expandForLegacy(
                                    text.substring(1),
                                    player.getGameProfile().getName(),
                                    player.x,
                                    LegacyEntitySpace.feetY(player),
                                    player.z)
                                : java.util.Collections.singletonList(text)) {
                          mc().getNetworkHandler()
                              .sendPacket(
                                  new ChatMessageC2SPacket(line.equals(text) ? line : "/" + line));
                        }
                      }
                      mc().setScreen(null);
                    }
                    return;
                  }
                  pressKeyCode(code, true);
                }));
    return true;
  }

  @Override
  public void keyUp(String key) {
    int code = resolveKey(key);
    if (code != Keyboard.KEY_NONE) {
      onClientThread(() -> InjectedInput.run(() -> pressKeyCode(code, false)));
    }
  }

  private static void pressKeyCode(int code, boolean down) {
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  private static void pressMouseCode(int button, boolean down) {
    int code = -100 + button;
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  @Override
  public boolean mouseDown(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, true)));
    return true;
  }

  @Override
  public void mouseUp(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, false)));
  }

  private static int resolveKey(String key) {
    if (key.startsWith("key.")) {
      for (KeyBinding binding : keyBindings(mc().options)) {
        if (key.equals(binding.getTranslationKey())) {
          return binding.getCode();
        }
      }
      LOG.warning(String.format("keyDown: unknown binding '%s'", key));
      return Keyboard.KEY_NONE;
    }
    int code = Keyboard.getKeyIndex(key.toUpperCase(Locale.ROOT));
    if (code == Keyboard.KEY_NONE && key.equalsIgnoreCase("enter")) {
      code = Keyboard.KEY_RETURN;
    }
    if (code == Keyboard.KEY_NONE) {
      LOG.warning(String.format("keyDown: unresolvable key name '%s'", key));
    }
    return code;
  }

  private static int inventoryKeyCode() {
    for (KeyBinding binding : keyBindings(mc().options)) {
      if ("key.inventory".equals(binding.getTranslationKey())) {
        return binding.getCode();
      }
    }
    return -1;
  }

  private static List<KeyBinding> keyBindings(Object options) {
    List<KeyBinding> out = new ArrayList<>();
    for (Class<?> type = options.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        try {
          field.setAccessible(true);
          Object value = field.get(options);
          if (value instanceof KeyBinding) {
            out.add((KeyBinding) value);
          } else if (value instanceof KeyBinding[]) {
            for (KeyBinding binding : (KeyBinding[]) value) {
              if (binding != null) {
                out.add(binding);
              }
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }


  @Override
  public PlayerInfo getPlayer() {
    MinecraftClient client = mc();
    ClientPlayerEntity player = client.player;
    if (player == null || client.world == null) {
      return null;
    }
    return new PlayerInfo(
        player.getGameProfile().getName(),
        player.x,
        LegacyEntitySpace.feetY(player),
        player.z,
        dimensionName(player));
  }

  private static String dimensionName(ClientPlayerEntity player) {
    int id = 0;
    try {
      Field field = Entity.class.getDeclaredField("dimension");
      field.setAccessible(true);
      id = field.getInt(player);
    } catch (ReflectiveOperationException | RuntimeException e) {
    }
    switch (id) {
      case -1:
        return "minecraft:the_nether";
      case 1:
        return "minecraft:the_end";
      case 0:
        return "minecraft:overworld";
      default:
        return "minecraft:dimension_" + id;
    }
  }

  @Override
  public void setLook(float pitch, float yaw) {
    onClientThread(
        () -> {
          ClientPlayerEntity player = mc().player;
          if (player != null) {
            player.pitch = pitch;
            player.yaw = yaw;
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    onClientThread(
        () -> {
          ClientPlayerEntity player = mc().player;
          if (player == null) {
            return;
          }
          double dx = x - player.x;
          double dy = y - LegacyEntitySpace.eyeY(player);
          double dz = z - player.z;
          double horizontal = Math.sqrt(dx * dx + dz * dz);
          player.yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
          player.pitch = (float) -(Math.atan2(dy, horizontal) * 180.0 / Math.PI);
        });
  }

  @Override
  public BlockPosition getTargetBlock(String entityName) {
    MinecraftClient client = mc();
    if (client.player == null
        || client.world == null
        || !client.player.getGameProfile().getName().equals(entityName)) {
      return null;
    }
    return getCrosshairBlock();
  }

  @Override
  public BlockPosition getCrosshairBlock() {
    MinecraftClient client = mc();
    if (client.world == null || client.player == null) {
      return null;
    }
    ClientPlayerEntity player = client.player;
    Vec3d start = new Vec3d(player.x, LegacyEntitySpace.eyeY(player), player.z);
    Vec3d direction = directionOf(player);
    Vec3d end = start.add(direction.x * 5.0, direction.y * 5.0, direction.z * 5.0);
    BlockHitResult hit = client.world.rayTrace(start, end);
    if (hit == null || hit.type != BlockHitResult.Type.BLOCK) {
      return null;
    }
    return new BlockPosition(
        hit.getBlockPos().getX(), hit.getBlockPos().getY(), hit.getBlockPos().getZ());
  }

  private static Vec3d directionOf(ClientPlayerEntity player) {
    float pitch = (float) Math.toRadians(player.pitch);
    float yaw = (float) Math.toRadians(player.yaw);
    return new Vec3d(
        -Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
  }

  @Override
  public List<EntityInfo> findNearbyEntities(String type) {
    MinecraftClient client = mc();
    net.minecraft.world.World level = checkpointWorld();
    if (level == null) {
      level = client.world;
    }
    if (level == null) {
      return java.util.Collections.emptyList();
    }
    Identifier typeId = type == null ? null : new Identifier(type.toLowerCase(Locale.ROOT));
    List<EntityInfo> out = new ArrayList<>();
    for (Object candidate : level.loadedEntities) {
      Entity entity = (Entity) candidate;
      Identifier actual = entityTypeId(entity);
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.getEntityId(),
              actual == null ? "" : actual.toString(),
              entity.x,
              entity.y,
              entity.z,
              new java.util.HashSet<>(LegacyCommandShim.tagsOf(entity))));
    }
    return java.util.Collections.unmodifiableList(out);
  }

  private static Identifier entityTypeId(Entity entity) {
    String legacy = EntityType.getEntityName(entity);
    return legacy == null
        ? new Identifier("minecraft", "player")
        : new Identifier(LegacyFabricNbt.modernEntityId(legacy));
  }


  @Override
  public void runCommand(String command) {
    MinecraftClient client = mc();
    ClientPlayerEntity player = client.player;
    if (player == null || client.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    List<String> lines =
        LegacyCommandShim.expandForLegacy(
            LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command),
            player.getGameProfile().getName(),
            player.x,
            LegacyEntitySpace.feetY(player),
            player.z);
    IntegratedServer server = client.getServer();
    ServerPlayerEntity self =
        server == null
            ? null
            : server.getPlayerManager().getPlayer(player.getGameProfile().getName());
    if (self == null) {
      for (String line : lines) {
        client.getNetworkHandler().sendPacket(new ChatMessageC2SPacket("/" + line));
      }
      return;
    }
    onClientThread(
        () -> {
          for (String line : lines) {
            runIntegratedCommand(server, self, line);
          }
        });
  }

  private static void runIntegratedCommand(
      net.minecraft.server.MinecraftServer server, ServerPlayerEntity self, String cmd) {
    net.minecraft.server.world.ServerWorld world = server.getWorld(0);
    Integer rule = LegacyCommandShim.gameruleValue(world, cmd);
    Integer entity = rule == null ? LegacyCommandShim.executeIfEntity(world, cmd) : null;
    Integer data =
        rule == null && entity == null ? LegacyCommandShim.dataGetEntity(world, cmd) : null;
    Integer tagged =
        rule == null && entity == null && data == null
            ? LegacyCommandShim.tagCommand(world, cmd)
            : null;
    Integer conditional =
        rule == null && entity == null && data == null && tagged == null
            ? LegacyCommandShim.executeIfBlock(world, cmd)
            : null;
    if (rule == null && entity == null && data == null && tagged == null && conditional == null) {
      server.getCommandManager().execute(self, cmd);
    }
  }

  @Override
  public void useItemOnTarget() {
    MinecraftClient client = mc();
    if (client.player == null || client.interactionManager == null || client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    ClientPlayerEntity player = client.player;
    Vec3d start = new Vec3d(player.x, LegacyEntitySpace.eyeY(player), player.z);
    Vec3d direction = directionOf(player);
    Vec3d end = start.add(direction.x * 5.0, direction.y * 5.0, direction.z * 5.0);
    BlockHitResult hit = client.world.rayTrace(start, end);
    if (hit == null || hit.type != BlockHitResult.Type.BLOCK) {
      return;
    }
    client.interactionManager.method_12232(
        player,
        client.world,
        player.getStackInHand(net.minecraft.util.Hand.MAIN_HAND),
        hit.getBlockPos(),
        hit.direction,
        hit.pos,
        net.minecraft.util.Hand.MAIN_HAND);
  }

  @Override
  public boolean openSignEditor(BlockPosition pos) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockEntity blockEntity =
        client.world.getBlockEntity(
            new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()));
    if (!(blockEntity instanceof SignBlockEntity)) {
      return false;
    }
    onClientThread(() -> client.setScreen(new SignEditScreen((SignBlockEntity) blockEntity)));
    return true;
  }


  @Override
  public boolean clickGui(int button, double x, double y) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    return invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        (int) x,
        (int) y,
        button);
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    List<ButtonWidget> byLabel = new ArrayList<>();
    List<ButtonWidget> byClass = new ArrayList<>();
    for (ButtonWidget widget : buttons(screen)) {
      String label = labelOf(widget).trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains(wanted)) {
        byClass.add(widget);
      }
    }
    List<ButtonWidget> matches = byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    ButtonWidget target = matches.get(at);
    int clickX = target.x + intField(target, "width") / 2;
    int clickY = target.y + intField(target, "height") / 2;
    invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    invokeScreen(
        screen,
        "mouseReleased",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    return true;
  }

  private static List<ButtonWidget> buttons(Screen screen) {
    List<ButtonWidget> out = new ArrayList<>();
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!List.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof List)) {
            continue;
          }
          for (Object element : (List<?>) value) {
            if (element instanceof ButtonWidget) {
              out.add((ButtonWidget) element);
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }

  private static String labelOf(ButtonWidget widget) {
    try {
      Method message = ButtonWidget.class.getMethod("getMessage");
      Object value = message.invoke(widget);
      String text = textOf(value);
      if (text != null) {
        return text;
      }
    } catch (ReflectiveOperationException | RuntimeException ignored) {
    }
    for (Class<?> type = widget.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        boolean isText = Text.class.isAssignableFrom(field.getType());
        boolean isLabelString =
            field.getType() == String.class
                && (field.getName().equals("message") || field.getName().equals("label"));
        if (!isText && !isLabelString) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(widget);
          if (value instanceof String) {
            return (String) value;
          }
          String text = textOf(value);
          if (text != null) {
            return text;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return "";
  }

  private static int intField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return 0;
  }

  private static boolean booleanField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getBoolean(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return true;
  }

  private static String textOf(Object value) {
    if (value == null) {
      return null;
    }
    for (String name : new String[] {"getString", "asString", "getText", "asFormattedString"}) {
      try {
        Method method = value.getClass().getMethod(name);
        Object text = method.invoke(value);
        if (text instanceof String) {
          return (String) text;
        }
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return null;
  }

  @Override
  public boolean typeText(String text, String target) {
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    if ((kind.equals("chat") || kind.equals("command"))
        && !(mc().currentScreen instanceof ChatScreen)) {
      mc().setScreen(new ChatScreen(kind.equals("command") ? "/" : ""));
    }
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        typed |=
            invokeScreen(
                screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
      }
      return typed;
    }
    if (!field.isFocused()) {
      field.setFocused(true);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      dispatched |=
          invokeScreen(
              screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
    }
    return dispatched;
  }

  private static TextFieldWidget findTextField(Screen screen) {
    TextFieldWidget first = null;
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!TextFieldWidget.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof TextFieldWidget)) {
            continue;
          }
          TextFieldWidget box = (TextFieldWidget) value;
          if (!booleanField(box, "visible")) {
            continue;
          }
          if (box.isFocused()) {
            return box;
          }
          if (first == null) {
            first = box;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return first;
  }

  private static boolean invokeScreen(
      Screen screen, String name, Class<?>[] parameterTypes, Object... args) {
    try {
      Method method = Screen.class.getDeclaredMethod(name, parameterTypes);
      method.setAccessible(true);
      Object result = method.invoke(screen, args);
      return !(result instanceof Boolean) || (Boolean) result;
    } catch (ReflectiveOperationException | RuntimeException e) {
      return false;
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient client = mc();
    if (!(client.currentScreen instanceof HandledScreen)) {
      return false;
    }
    HandledScreen screen = (HandledScreen) client.currentScreen;
    client.interactionManager.method_1224(
        screen.screenHandler.syncId, slot, button, itemAction(actionType), client.player);
    return true;
  }

  private static net.minecraft.util.ItemAction itemAction(String type) {
    switch (type == null ? "" : type.toLowerCase(Locale.ROOT)) {
      case "quick_move":
        return net.minecraft.util.ItemAction.QUICK_MOVE;
      case "swap":
        return net.minecraft.util.ItemAction.SWAP;
      case "clone":
        return net.minecraft.util.ItemAction.CLONE;
      case "throw":
        return net.minecraft.util.ItemAction.THROW;
      case "quick_craft":
        return net.minecraft.util.ItemAction.QUICK_CRAFT;
      case "pickup_all":
        return net.minecraft.util.ItemAction.PICKUP_ALL;
      default:
        return net.minecraft.util.ItemAction.PICKUP;
    }
  }

  @Override
  public void openChat(String mode) {
    boolean command = mode != null && mode.equalsIgnoreCase("command");
    onClientThread(() -> mc().setScreen(new ChatScreen(command ? "/" : "")));
  }

  @Override
  public boolean isScreenOpen(String screenId) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    if (screenId == null || screenId.isEmpty()) {
      return screen instanceof HandledScreen;
    }
    String name = screen.getClass().getSimpleName().toLowerCase(Locale.ROOT);
    switch (screenId) {
      case "inventory":
        return name.contains("inventoryscreen");
      case "chat":
        return screen instanceof ChatScreen;
      case "beacon":
        return name.contains("beacon");
      case "sign":
        return name.contains("signedit");
      case "chest":
        return name.contains("chest");
      case "crafting":
        return name.contains("crafting");
      case "furnace":
        return name.contains("furnace");
      default:
        return false;
    }
  }

  private static HandledScreen openScreen(String screenId) {
    Screen screen = mc().currentScreen;
    if (!(screen instanceof HandledScreen)) {
      throw new IllegalStateException("no container screen is open");
    }
    return (HandledScreen) screen;
  }

  @Override
  public int slotCount(String screenId) {
    try {
      return openScreen(screenId).screenHandler.slots.size();
    } catch (IllegalStateException e) {
      return 0;
    }
  }

  @Override
  public SlotInfo getSlot(int index, String screenId) {
    List<Slot> slots = openScreen(screenId).screenHandler.slots;
    if (index < 0 || index >= slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (slots.size() - 1) + ")");
    }
    ItemStack stack = slots.get(index).getStack();
    if (stack == null || stack.count <= 0) {
      return new SlotInfo(true, null, 0, null);
    }
    Object rawItemId = Item.REGISTRY.getIdentifier(stack.getItem());
    String itemId = rawItemId == null ? null : rawItemId.toString();
    NbtCompound nbt = stack.getNbt();
    return new SlotInfo(
        false,
        LegacyFabricNbt.modernId(itemId == null ? "" : itemId),
        stack.count,
        nbt == null ? null : LegacyFabricNbt.toMap(nbt));
  }


  @Override
  public BlockInfo getBlock(BlockPosition pos) {
    MinecraftClient client = mc();
    net.minecraft.world.World level = checkpointWorld();
    if (level == null) {
      level = client.world;
    }
    if (level == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
    if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
      return null;
    }
    Block block = level.getBlockState(blockPos).getBlock();
    BlockEntity blockEntity = level.getBlockEntity(blockPos);
    Object rawBlockId = Block.REGISTRY.getIdentifier(block);
    String blockId = rawBlockId == null ? null : rawBlockId.toString();
    NbtCompound blockEntityTag = new NbtCompound();
    if (blockEntity != null) {
      blockEntity.toNbt(blockEntityTag);
    }
    return new BlockInfo(
        LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId),
        blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntityTag));
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }


  @Override
  public Integer groundHeight(int x, int z) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    if (!isChunkLoaded(x >> 4, z >> 4)) {
      return null;
    }
    for (int y = client.world.getEffectiveHeight() - 1; y >= 0; y--) {
      if (!client.world.isAir(new net.minecraft.util.math.BlockPos(x, y, z))) {
        return y + 1;
      }
    }
    return 0;
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftClient client = mc();
    return client.world != null
        && client.world.getChunkProvider().getLoadedChunk(chunkX, chunkZ) != null;
  }


  @Override
  public void pinClientClock() {
    MinecraftClient client = mc();
    applyPendingWorldSettings(client);
    ClientWorld level = client.world;
    if (level == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    if (server.worlds == null || server.worlds.length == 0) {
      return;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getTimeOfDay();
    level.setTimeOfDay(serverTime);
  }

  private void applyPendingWorldSettings(MinecraftClient client) {
    CreateWorldOptions options = pendingWorldOptions;
    if (options == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    if (server.worlds == null || server.worlds.length == 0) {
      return;
    }
    pendingWorldOptions = null;
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld != null) {
      if (!options.mobSpawning()) {
        overworld.getGameRules().setGameRule("doMobSpawning", "false");
      }
      if (!options.daylightCycle()) {
        overworld.getGameRules().setGameRule("doDaylightCycle", "false");
      }
      if (!options.weatherCycle()) {
        overworld.getGameRules().setGameRule("doWeatherCycle", "false");
      }
    }
    server.setDifficulty(difficulty(options.difficulty()));
  }

  private static GameMode gameMode(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "survival":
        return GameMode.SURVIVAL;
      case "adventure":
        return GameMode.ADVENTURE;
      case "spectator":
        return GameMode.ADVENTURE;
      default:
        return GameMode.CREATIVE;
    }
  }

  private static Difficulty difficulty(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "peaceful":
        return Difficulty.PEACEFUL;
      case "easy":
        return Difficulty.EASY;
      case "hard":
        return Difficulty.HARD;
      default:
        return Difficulty.NORMAL;
    }
  }

  private static volatile boolean renderTickDeltaPinned;

  private static volatile boolean renderTickDeltaUnavailable;

  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored || renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    try {
      for (Field field : MinecraftClient.class.getDeclaredFields()) {
        if (!field.getType().getSimpleName().equals("ClientTickTracker")) {
          continue;
        }
        field.setAccessible(true);
        Object tracker = field.get(mc());
        for (Field inner : tracker.getClass().getDeclaredFields()) {
          if (inner.getType() != float.class) {
            continue;
          }
          inner.setAccessible(true);
          inner.setFloat(tracker, 1.0f);
          renderTickDeltaPinned = true;
          LOG.info("Minecheck: pinned the render tick delta to 1");
          return;
        }
      }
      renderTickDeltaUnavailable = true;
      LOG.warning("Minecheck: no render tick tracker — captures keep the vanilla partial tick");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  @Override
  public void setVanillaCameraRestored(boolean restored) {
    vanillaCameraRestored = restored;
    if (restored) {
      LOG.warning(
          "Minecheck: restoreVanillaCamera is on — the camera/render path is left untouched and"
              + " every capture fails: "
              + ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
    }
  }

  @Override
  public void setViewWindow(ViewWindow window) {
    viewWindow = window;
  }

  @Override
  public void pumpViewWindow() {
    if (reloadTicksRemaining > 0) {
      reloadTicksRemaining--;
    }
    ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    try {
      Framebuffer framebuffer = mc().getFramebuffer();
      int width = framebuffer.textureWidth;
      int height = framebuffer.textureHeight;
      if (width <= 0 || height <= 0) {
        return;
      }
      window.offerFrame(readFramebuffer(), width, height);
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read a frame for the view window", e);
      window.close();
      viewWindow = null;
    }
  }

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    String name = glfwKeyName(glfwKey);
    if (name == null) {
      return;
    }
    int code = Keyboard.getKeyIndex(name);
    if (code == Keyboard.KEY_NONE) {
      return;
    }
    onClientThread(() -> pressKeyCode(code, down));
  }


  private static int[] readFramebuffer() {
    Framebuffer framebuffer = mc().getFramebuffer();
    int width = framebuffer.textureWidth;
    int height = framebuffer.textureHeight;
    ByteBuffer buffer = org.lwjgl.BufferUtils.createByteBuffer(width * height * 4);
    int previous = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
    GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer.fbo);
    try {
      GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
      GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
    } finally {
      GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, previous);
    }
    int[] argb = new int[width * height];
    for (int row = 0; row < height; row++) {
      int from = (height - 1 - row) * width * 4; // GL's origin is the bottom-left
      int to = row * width;
      for (int column = 0; column < width; column++) {
        int pixel = from + column * 4;
        argb[to + column] =
            (buffer.get(pixel + 3) & 0xFF) << 24
                | (buffer.get(pixel) & 0xFF) << 16
                | (buffer.get(pixel + 1) & 0xFF) << 8
                | (buffer.get(pixel + 2) & 0xFF);
      }
    }
    return argb;
  }

  @Override
  public void requestScreenshot(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, true));
  }

  @Override
  public void requestFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, false));
  }

  @Override
  public void writeFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    request.running();
    encodeFrame(
        request,
        new File(mc().runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath());
  }

  private void captureScreenshot(ScreenshotRequest request, boolean write) {
    MinecraftClient client = mc();
    boolean clearChat = !request.chatVisible() && client.world != null;
    if (clearChat && !request.prepared()) {
      client.inGameHud.getChatHud().clear();
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    Framebuffer framebuffer = client.getFramebuffer();
    int frameWidth = framebuffer.textureWidth;
    int frameHeight = framebuffer.textureHeight;
    if (frameWidth <= 0 || frameHeight <= 0) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    if (frameWidth != request.frameWidth() || frameHeight != request.frameHeight()) {
      try {
        Display.setDisplayMode(new DisplayMode(request.frameWidth(), request.frameHeight()));
      } catch (org.lwjgl.LWJGLException e) {
        request.fail("could not resize the client window: " + e.getMessage());
        return;
      }
      request.retry(
          "the client window is "
              + frameWidth
              + "x"
              + frameHeight
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int guiScale = new Window(client).getScaleFactor();
    int x = 0;
    int y = 0;
    int cropWidth = frameWidth;
    int cropHeight = frameHeight;
    if (request.hasRegion()) {
      long unit = request.unit().equals(ScreenshotRequest.UNIT_GUI) ? guiScale : 1;
      long left = (long) request.x() * unit;
      long top = (long) request.y() * unit;
      long right = left + (long) request.width() * unit;
      long bottom = top + (long) request.height() * unit;
      long fromX = Math.max(0, left);
      long fromY = Math.max(0, top);
      long toX = Math.min(frameWidth, right);
      long toY = Math.min(frameHeight, bottom);
      if (toX <= fromX || toY <= fromY) {
        request.fail(
            "region "
                + request.width()
                + "x"
                + request.height()
                + " at ("
                + request.x()
                + ", "
                + request.y()
                + ") "
                + request.unit()
                + " has no overlap with the "
                + frameWidth
                + "x"
                + frameHeight
                + " frame");
        return;
      }
      x = (int) fromX;
      y = (int) fromY;
      cropWidth = (int) (toX - fromX);
      cropHeight = (int) (toY - fromY);
    }

    int[] frame;
    try {
      frame = readFramebuffer();
    } catch (RuntimeException e) {
      request.fail("framebuffer read failed: " + e.getMessage());
      return;
    }
    if (screenshotRenderer == null) {
      screenshotRenderer = GL11.glGetString(GL11.GL_RENDERER);
    }
    request.running();
    if (!write) {
      readFrame(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale);
      return;
    }
    Path targetPath =
        new File(client.runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale, targetPath);
  }

  private static void readFrame(
      ScreenshotRequest request,
      int[] source,
      int sourceWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * sourceWidth + sx];
              }
            }
            request.succeedFrame(outWidth, outHeight, pixels, Digests.sha256(pixels), guiScale);
          } catch (RuntimeException e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void encodeFrame(ScreenshotRequest request, Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            writePng(
                request,
                request.pixels(),
                request.outWidth(),
                request.outHeight(),
                target,
                request.guiScale());
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writeScreenshot(
      ScreenshotRequest request,
      int[] source,
      int frameWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale,
      Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * frameWidth + sx];
              }
            }
            writePng(request, pixels, outWidth, outHeight, target, guiScale);
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writePng(
      ScreenshotRequest request, int[] pixels, int width, int height, Path target, int guiScale)
      throws java.io.IOException {
    java.awt.image.BufferedImage image =
        new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    image.setRGB(0, 0, width, height, pixels, 0, width);
    Path directory = target.getParent();
    java.nio.file.Files.createDirectories(directory);
    Path tmp = directory.resolve(target.getFileName() + ".part");
    javax.imageio.ImageIO.write(image, "png", tmp.toFile());
    java.nio.file.Files.move(tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    byte[] bytes = java.nio.file.Files.readAllBytes(target);
    ScreenshotProfile.write(
        directory,
        request.frameWidth(),
        request.frameHeight(),
        request.guiScale(),
        request.scale(),
        request.chatVisible(),
        screenshotRenderer);
    request.succeed(target, width, height, bytes.length, Digests.sha256(bytes));
  }

  private static String glfwKeyName(int key) {
    if (key >= 'A' && key <= 'Z') {
      return String.valueOf((char) key);
    }
    if (key >= '0' && key <= '9') {
      return String.valueOf((char) key);
    }
    if (key >= 290 && key <= 301) {
      return "F" + (key - 289);
    }
    switch (key) {
      case 32:
        return "SPACE";
      case 256:
        return "ESCAPE";
      case 257:
        return "RETURN";
      case 258:
        return "TAB";
      case 259:
        return "BACK";
      case 261:
        return "DELETE";
      case 262:
        return "RIGHT";
      case 263:
        return "LEFT";
      case 264:
        return "DOWN";
      case 265:
        return "UP";
      case 340:
        return "LSHIFT";
      case 344:
        return "RSHIFT";
      case 341:
        return "LCONTROL";
      case 345:
        return "RCONTROL";
      default:
        return null;
    }
  }

  @Override
  public boolean isIntegratedServer() {
    return mc().isIntegratedServerRunning();
  }

}
//?}
//? if 1.11.2 {
public final class LegacyFabricClientPlatform implements ClientPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int VIEW_WINDOW_TICK_INTERVAL = 2;

  private final LegacyFabricCameraPlatform cameraPlatform;
  private final Path configDir;

  private boolean unfocusedPlayAllowed;

  private boolean windowSettled;

  private volatile boolean leaveRequested;

  private volatile CreateWorldOptions pendingWorldOptions;

  private volatile int reloadTicksRemaining = -1;

  private volatile boolean vanillaCameraRestored;

  private volatile ViewWindow viewWindow;

  private int viewWindowTicks;

  private static final java.util.concurrent.atomic.AtomicLong DRAWN_FRAMES =
      new java.util.concurrent.atomic.AtomicLong();

  private long chatClearedAtFrame;

  private static volatile String screenshotRenderer;

  private static final java.util.concurrent.ExecutorService SCREENSHOT_WRITER =
      java.util.concurrent.Executors.newSingleThreadExecutor(
          r -> {
            Thread t = new Thread(r, "Minecheck-screenshot");
            t.setDaemon(true);
            return t;
          });

  LegacyFabricClientPlatform(Path configDir) {
    this.configDir = configDir;
    this.cameraPlatform = new LegacyFabricCameraPlatform(configDir);
  }

  public static MinecraftClient client() {
    return MinecraftClient.getInstance();
  }

  private static MinecraftClient mc() {
    return MinecraftClient.getInstance();
  }

  public static void notifyFrameDrawn() {
    markClientThread();
    DRAWN_FRAMES.incrementAndGet();
  }

  private static volatile Thread clientThread;

  static void markClientThread() {
    clientThread = Thread.currentThread();
  }

  private static boolean isClientThread() {
    return clientThread == Thread.currentThread();
  }

  @Override
  public CameraPlatform camera() {
    return cameraPlatform;
  }

  void installCameraBindings() {
    cameraPlatform.registerBindings();
  }

  void allowUnfocusedPlay() {
    if (unfocusedPlayAllowed) {
      return;
    }
    mc().options.pauseOnLostFocus = false;
    unfocusedPlayAllowed = true;
  }

  void hideWindowIfConfigured() {
    if (windowSettled) {
      return;
    }
    windowSettled = true;
    if (!GameWindowPolicy.hide(configDir)) {
      return;
    }
    LOG.warning(
        "Minecheck: hideGameWindow is on, but this line's LWJGL 2 has no hidden window — the game"
            + " window stays mapped (pause-on-focus-loss is still off)");
  }

  private static void onClientThread(Runnable r) {
    MinecraftClient client = mc();
    if (client == null) {
      return;
    }
    if (isClientThread()) {
      r.run();
    } else {
      client.execute(
          () -> {
            r.run();
            return null;
          });
    }
  }

  @Override
  public void runOnClientThread(Runnable action) {
    onClientThread(action);
  }


  @Override
  public void reloadResources() {
    onClientThread(
        () -> {
          mc().reloadResources();
          reloadTicksRemaining = 2;
        });
  }

  @Override
  public boolean isResourceReloadSettled() {
    return reloadTicksRemaining <= 0;
  }


  @Override
  public net.minecheck.platform.api.WorldStorage worlds() {
    return new net.minecheck.common.world.SavesWorldStorage(
        mc().runDirectory.toPath().resolve("saves"));
  }

  @Override
  public Long worldTime() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level != null) {
      return level.getTimeOfDay();
    }
    MinecraftClient client = mc();
    return client.world == null ? null : client.world.getTimeOfDay();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    return integratedCommand("time set " + ticks);
  }

  @Override
  public String weather() {
    MinecraftClient client = mc();
    if (client.world == null) {
      return null;
    }
    if (client.world.isThundering()) {
      return "thunder";
    }
    return client.world.isRaining() ? "rain" : "clear";
  }

  @Override
  public boolean setWeather(String weather) {
    return integratedCommand("weather " + weather);
  }

  private boolean integratedCommand(String command) {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    server.submit(() -> server.getCommandManager().execute(server, command));
    return true;
  }


  private static net.minecraft.server.world.ServerWorld checkpointWorld() {
    IntegratedServer server = mc().getServer();
    return server == null ? null : server.getWorld(0);
  }

  @Override
  public Path worldDirectory() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    return level == null ? null : level.getSaveHandler().getWorldFolder().toPath();
  }

  private <T> T onServerThread(java.util.function.Supplier<T> action) {
    LegacyFabricServerPlatform platform = LegacyFabricServerPlatform.current();
    if (platform == null || mc().getServer() == null) {
      return action.get();
    }
    return platform.onServerThread(action);
  }

  @Override
  public String playerNbt() {
    return onServerThread(() -> playerNbtNow());
  }

  private String playerNbtNow() {
    MinecraftClient client = mc();
    IntegratedServer server = client.getServer();
    if (server == null || client.player == null) {
      return null;
    }
    ServerPlayerEntity player = server.getPlayerManager().getPlayer(client.player.getUuid());
    if (player == null) {
      return null;
    }
    NbtCompound tag = new NbtCompound();
    player.saveSelfToNbt(tag);
    stripVolatile(tag);
    return tag.toString();
  }

  @Override
  public boolean restorePlayerNbt(String snbt) {
    return onServerThread(() -> restorePlayerNbtNow(snbt));
  }

  private boolean restorePlayerNbtNow(String snbt) {
    MinecraftClient client = mc();
    IntegratedServer server = client.getServer();
    if (server == null || client.player == null || snbt == null) {
      return false;
    }
    ServerPlayerEntity player = server.getPlayerManager().getPlayer(client.player.getUuid());
    if (player == null) {
      return false;
    }
    try {
      NbtCompound tag = net.minecraft.nbt.StringNbtReader.parse(snbt);
      player.fromNbt(tag);
      net.minecraft.nbt.NbtList pos = tag.getList("Pos", 6);
      if (pos.size() == 3) {
        player.networkHandler.requestTeleport(
            pos.getDouble(0), pos.getDouble(1), pos.getDouble(2), player.yaw, player.pitch);
      }
      return true;
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return java.util.Collections.emptyMap();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<String, String>();
    NbtCompound rules = level.getGameRules().getNbt();
    for (String key : rules.getKeys()) {
      out.put(key, rules.getString(key));
    }
    return out;
  }

  @Override
  public boolean setGameRule(String name, String value) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    level.getGameRules().setGameRule(name, value);
    return true;
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    return onServerThread(() -> captureStructureNow(x, y, z, sizeX, sizeY, sizeZ, ignoreEntities));
  }

  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return null;
    }
    net.minecraft.structure.Structure structure = new net.minecraft.structure.Structure();
    structure.saveFromWorld(
        level,
        new net.minecraft.util.math.BlockPos(x, y, z),
        new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ),
        !ignoreEntities,
        net.minecraft.block.Blocks.AIR);
    NbtCompound tag = structure.method_11891(new NbtCompound());
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      net.minecraft.nbt.NbtIo.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (java.io.IOException e) {
      LOG.log(Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    return onServerThread(() -> placeStructureNow(x, y, z, structure));
  }

  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null || structure == null) {
      return false;
    }
    try {
      NbtCompound tag =
          net.minecraft.nbt.NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      net.minecraft.structure.Structure template = new net.minecraft.structure.Structure();
      template.method_11897(tag);
      template.method_11882(
          level,
          new net.minecraft.util.math.BlockPos(x, y, z),
          new net.minecraft.structure.StructurePlacementData());
      return true;
    } catch (java.io.IOException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  @Override
  public boolean configureStructureBlock(
      int x,
      int y,
      int z,
      String name,
      int sizeX,
      int sizeY,
      int sizeZ,
      int offsetX,
      boolean ignoreEntities,
      String mode,
      boolean showBoundingBox) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, y, z);
    net.minecraft.block.entity.StructureBlockEntity.class_2739 structureMode =
        net.minecraft.block.entity.StructureBlockEntity.class_2739.valueOf(mode);
    level.setBlockState(pos, net.minecraft.block.Blocks.AIR.getDefaultState(), 3);
    level.setBlockState(
        pos,
        net.minecraft.block.Blocks.STRUCTURE_BLOCK
            .getDefaultState()
            .with(net.minecraft.block.StructureBlock.field_12799, structureMode),
        3);
    net.minecraft.block.entity.BlockEntity tile = level.getBlockEntity(pos);
    if (!(tile instanceof net.minecraft.block.entity.StructureBlockEntity)) {
      return false;
    }
    net.minecraft.block.entity.StructureBlockEntity structure =
        (net.minecraft.block.entity.StructureBlockEntity) tile;
    structure.method_11673(name);
    structure.method_11677(new net.minecraft.util.math.BlockPos(offsetX, 0, 0));
    structure.method_11679(new net.minecraft.util.math.BlockPos(sizeX, sizeY, sizeZ));
    structure.method_11675(ignoreEntities);
    structure.method_13349(showBoundingBox);
    structure.method_11669(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecraft.block.entity.BlockEntity tile =
        level.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    if (!(tile instanceof net.minecraft.block.entity.StructureBlockEntity)) {
      return false;
    }
    ((net.minecraft.block.entity.StructureBlockEntity) tile).method_13332();
    return true;
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    net.minecraft.server.world.ServerWorld level = checkpointWorld();
    if (level == null) {
      return false;
    }
    net.minecraft.block.entity.BlockEntity tile =
        level.getBlockEntity(new net.minecraft.util.math.BlockPos(x, y, z));
    return tile instanceof net.minecraft.block.entity.StructureBlockEntity
        && ((net.minecraft.block.entity.StructureBlockEntity) tile).method_13333();
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      new java.util.HashSet<String>(
          java.util.Arrays.asList(
              "Air",
              "Motion",
              "XpSeed",
              "foodTickTimer",
              "foodExhaustionLevel",
              "HurtTime",
              "HurtByTimestamp",
              "DeathTime",
              "FallDistance",
              "Fire",
              "OnGround",
              "PortalCooldown",
              "Score",
              "warning_level",
              "ticks_since_last_warning",
              "last_warning"));

  private static void stripVolatile(NbtCompound tag) {
    for (String key : new java.util.ArrayList<String>(tag.getKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof NbtCompound) {
        stripVolatile((NbtCompound) value);
      } else if (value instanceof net.minecraft.nbt.NbtList) {
        net.minecraft.nbt.NbtList list = (net.minecraft.nbt.NbtList) value;
        for (int i = 0; i < list.size(); i++) {
          stripVolatile(list.getCompound(i));
        }
      }
    }
  }

  @Override
  public void joinLocalWorld(String worldName) {
    File save = new File(new File(mc().runDirectory, "saves"), worldName + "/level.dat");
    if (!save.isFile()) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () ->
            mc().startIntegratedServer(
                    worldName,
                    worldName,
                    new LevelInfo(
                        0L, GameMode.SURVIVAL, false, false, LevelGeneratorType.DEFAULT)));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    LevelInfo info =
        new LevelInfo(
            options.seed(),
            gameMode(options.gamemode()),
            options.structures(),
            false,
            LevelGeneratorType.FLAT);
    info.setGeneratorOptions(LegacyFlatWorldSettings.declaration());
    if (options.allowCheats()) {
      info.enableCommands();
    }
    pendingWorldOptions = options;
    onClientThread(() -> mc().startIntegratedServer(options.name(), options.name(), info));
  }

  @Override
  public void joinServer(String address) {
    String host = address;
    int port = 25565;
    int colon = address.lastIndexOf(':');
    if (colon > 0 && address.indexOf(']') < colon) {
      host = address.substring(0, colon);
      try {
        port = Integer.parseInt(address.substring(colon + 1));
      } catch (NumberFormatException e) {
        throw new IllegalArgumentException("invalid server port in: " + address, e);
      }
    }
    String finalHost = host;
    int finalPort = port;
    onClientThread(
        () -> {
          MinecraftClient client = mc();
          client.setScreen(new ConnectScreen(client.currentScreen, client, finalHost, finalPort));
          LOG.info(String.format("joinServer: ConnectScreen(%s:%s)", finalHost, finalPort));
        });
  }

  @Override
  public void leaveWorld() {
    leaveRequested = true;
  }

  void applyPendingLeave() {
    if (!leaveRequested) {
      return;
    }
    MinecraftClient client = mc();
    if (!isClientThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    leaveRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null
        && !client.isIntegratedServerRunning()
        && client.getNetworkHandler() != null) {
      client.getNetworkHandler().clearWorld();
    }
    if (client.world != null && client.isIntegratedServerRunning()) {
      flushChunkWrites();
    }
    client.connect(null);
    client.setScreen(new TitleScreen());
  }

  private static void flushChunkWrites() {
    try {
      net.minecraft.util.FileIoThread.getInstance().waitUntilComplete();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private volatile boolean quitRequested;

  @Override
  public void quit() {
    quitRequested = true;
  }

  void applyPendingQuit() {
    if (!quitRequested) {
      return;
    }
    MinecraftClient client = mc();
    if (!isClientThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    quitRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null && client.isIntegratedServerRunning()) {
      net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
      if (server != null) {
        for (net.minecraft.server.world.ServerWorld world : server.worlds) {
          if (world == null) {
            continue;
          }
          world.getChunkProvider().saveAllChunks(true);
          world.getChunkProvider().flushChunks();
        }
      }
      flushChunkWrites();
      client.connect(null);
      client.setScreen(new TitleScreen());
    }
    client.scheduleStop();
  }

  @Override
  public boolean isInWorld() {
    return mc().player != null && mc().world != null;
  }

  @Override
  public boolean isWorldReady() {
    ClientPlayerEntity player = mc().player;
    return player != null && mc().currentScreen == null && player.onGround;
  }

  @Override
  public boolean isOnTitleScreen() {
    return mc().currentScreen instanceof TitleScreen;
  }

  @Override
  public boolean isConnecting() {
    return mc().currentScreen instanceof ConnectScreen;
  }

  @Override
  public boolean isLoggingIn() {
    MinecraftClient client = mc();
    if (client.player != null) {
      return false;
    }
    ClientPlayNetworkHandler handler = client.getNetworkHandler();
    if (handler == null) {
      return false;
    }
    ClientConnection connection = connectionOf(handler);
    return connection != null && connection.isOpen();
  }

  private static ClientConnection connectionOf(ClientPlayNetworkHandler handler) {
    for (Class<?> type = handler.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (ClientConnection.class.isAssignableFrom(field.getType())) {
          try {
            field.setAccessible(true);
            return (ClientConnection) field.get(handler);
          } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
          }
        }
      }
    }
    return null;
  }

  @Override
  public boolean isConnectFailed() {
    return mc().currentScreen instanceof DisconnectedScreen;
  }

  @Override
  public boolean isBootComplete() {
    return true;
  }

  @Override
  public float worldLoadProgress() {
    return -1f;
  }

  @Override
  public boolean isWorldGenSettled() {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      LOG.warning("worldGenSettled: not in a local/integrated world; treating as settled");
      return true;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      LOG.warning("worldGenSettled: no overworld loaded; treating as settled");
      return true;
    }
    BlockPos spawn = overworld.getSpawnPos();
    return overworld.getChunkProvider().getLoadedChunk(spawn.getX() >> 4, spawn.getZ() >> 4)
        != null;
  }


  @Override
  public boolean keyDown(String key) {
    int code = resolveKey(key);
    if (code == Keyboard.KEY_NONE) {
      return false;
    }
    onClientThread(
        () ->
            InjectedInput.run(
                () -> {
                  Screen screen = mc().currentScreen;
                  if (screen != null) {
                    invokeScreen(
                        screen, "keyPressed", new Class<?>[] {char.class, int.class}, 0, code);
                    if (mc().currentScreen != screen) {
                      return;
                    }
                    if (code == Keyboard.KEY_ESCAPE || code == inventoryKeyCode()) {
                      mc().setScreen(null);
                      return;
                    }
                    if (code == Keyboard.KEY_RETURN && screen instanceof ChatScreen) {
                      TextFieldWidget field = findTextField(screen);
                      String text = field == null ? "" : field.getText();
                      if (!text.isEmpty()
                          && mc().player != null
                          && mc().getNetworkHandler() != null) {
                        ClientPlayerEntity player = mc().player;
                        for (String line :
                            text.startsWith("/")
                                ? LegacyCommandShim.expandForLegacy(
                                    text.substring(1),
                                    player.getGameProfile().getName(),
                                    player.x,
                                    LegacyEntitySpace.feetY(player),
                                    player.z)
                                : java.util.Collections.singletonList(text)) {
                          mc().getNetworkHandler()
                              .sendPacket(
                                  new ChatMessageC2SPacket(line.equals(text) ? line : "/" + line));
                        }
                      }
                      mc().setScreen(null);
                    }
                    return;
                  }
                  pressKeyCode(code, true);
                }));
    return true;
  }

  @Override
  public void keyUp(String key) {
    int code = resolveKey(key);
    if (code != Keyboard.KEY_NONE) {
      onClientThread(() -> InjectedInput.run(() -> pressKeyCode(code, false)));
    }
  }

  private static void pressKeyCode(int code, boolean down) {
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  private static void pressMouseCode(int button, boolean down) {
    int code = -100 + button;
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  @Override
  public boolean mouseDown(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, true)));
    return true;
  }

  @Override
  public void mouseUp(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, false)));
  }

  private static int resolveKey(String key) {
    if (key.startsWith("key.")) {
      for (KeyBinding binding : keyBindings(mc().options)) {
        if (key.equals(binding.getTranslationKey())) {
          return binding.getCode();
        }
      }
      LOG.warning(String.format("keyDown: unknown binding '%s'", key));
      return Keyboard.KEY_NONE;
    }
    int code = Keyboard.getKeyIndex(key.toUpperCase(Locale.ROOT));
    if (code == Keyboard.KEY_NONE && key.equalsIgnoreCase("enter")) {
      code = Keyboard.KEY_RETURN;
    }
    if (code == Keyboard.KEY_NONE) {
      LOG.warning(String.format("keyDown: unresolvable key name '%s'", key));
    }
    return code;
  }

  private static int inventoryKeyCode() {
    for (KeyBinding binding : keyBindings(mc().options)) {
      if ("key.inventory".equals(binding.getTranslationKey())) {
        return binding.getCode();
      }
    }
    return -1;
  }

  private static List<KeyBinding> keyBindings(Object options) {
    List<KeyBinding> out = new ArrayList<>();
    for (Class<?> type = options.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        try {
          field.setAccessible(true);
          Object value = field.get(options);
          if (value instanceof KeyBinding) {
            out.add((KeyBinding) value);
          } else if (value instanceof KeyBinding[]) {
            for (KeyBinding binding : (KeyBinding[]) value) {
              if (binding != null) {
                out.add(binding);
              }
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }


  @Override
  public PlayerInfo getPlayer() {
    MinecraftClient client = mc();
    ClientPlayerEntity player = client.player;
    if (player == null || client.world == null) {
      return null;
    }
    return new PlayerInfo(
        player.getGameProfile().getName(),
        player.x,
        LegacyEntitySpace.feetY(player),
        player.z,
        dimensionName(player));
  }

  private static String dimensionName(ClientPlayerEntity player) {
    int id = 0;
    try {
      Field field = Entity.class.getDeclaredField("dimension");
      field.setAccessible(true);
      id = field.getInt(player);
    } catch (ReflectiveOperationException | RuntimeException e) {
    }
    switch (id) {
      case -1:
        return "minecraft:the_nether";
      case 1:
        return "minecraft:the_end";
      case 0:
        return "minecraft:overworld";
      default:
        return "minecraft:dimension_" + id;
    }
  }

  @Override
  public void setLook(float pitch, float yaw) {
    onClientThread(
        () -> {
          ClientPlayerEntity player = mc().player;
          if (player != null) {
            player.pitch = pitch;
            player.yaw = yaw;
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    onClientThread(
        () -> {
          ClientPlayerEntity player = mc().player;
          if (player == null) {
            return;
          }
          double dx = x - player.x;
          double dy = y - LegacyEntitySpace.eyeY(player);
          double dz = z - player.z;
          double horizontal = Math.sqrt(dx * dx + dz * dz);
          player.yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
          player.pitch = (float) -(Math.atan2(dy, horizontal) * 180.0 / Math.PI);
        });
  }

  @Override
  public BlockPosition getTargetBlock(String entityName) {
    MinecraftClient client = mc();
    if (client.player == null
        || client.world == null
        || !client.player.getGameProfile().getName().equals(entityName)) {
      return null;
    }
    return getCrosshairBlock();
  }

  @Override
  public BlockPosition getCrosshairBlock() {
    MinecraftClient client = mc();
    if (client.world == null || client.player == null) {
      return null;
    }
    ClientPlayerEntity player = client.player;
    Vec3d start = new Vec3d(player.x, LegacyEntitySpace.eyeY(player), player.z);
    Vec3d direction = directionOf(player);
    Vec3d end = start.add(direction.x * 5.0, direction.y * 5.0, direction.z * 5.0);
    BlockHitResult hit = client.world.rayTrace(start, end);
    if (hit == null || hit.type != BlockHitResult.Type.BLOCK) {
      return null;
    }
    return new BlockPosition(
        hit.getBlockPos().getX(), hit.getBlockPos().getY(), hit.getBlockPos().getZ());
  }

  private static Vec3d directionOf(ClientPlayerEntity player) {
    float pitch = (float) Math.toRadians(player.pitch);
    float yaw = (float) Math.toRadians(player.yaw);
    return new Vec3d(
        -Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
  }

  @Override
  public List<EntityInfo> findNearbyEntities(String type) {
    MinecraftClient client = mc();
    net.minecraft.world.World level = checkpointWorld();
    if (level == null) {
      level = client.world;
    }
    if (level == null) {
      return java.util.Collections.emptyList();
    }
    Identifier typeId = type == null ? null : new Identifier(type.toLowerCase(Locale.ROOT));
    List<EntityInfo> out = new ArrayList<>();
    for (Object candidate : level.loadedEntities) {
      Entity entity = (Entity) candidate;
      Identifier actual = entityTypeId(entity);
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.getEntityId(),
              actual == null ? "" : actual.toString(),
              entity.x,
              entity.y,
              entity.z,
              new java.util.HashSet<>(LegacyCommandShim.tagsOf(entity))));
    }
    return java.util.Collections.unmodifiableList(out);
  }

  private static Identifier entityTypeId(Entity entity) {
    String legacy = EntityType.getEntityName(entity);
    return legacy == null
        ? new Identifier("minecraft", "player")
        : new Identifier(LegacyFabricNbt.modernEntityId(legacy));
  }


  @Override
  public void runCommand(String command) {
    MinecraftClient client = mc();
    ClientPlayerEntity player = client.player;
    if (player == null || client.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    List<String> lines =
        LegacyCommandShim.expandForLegacy(
            LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command),
            player.getGameProfile().getName(),
            player.x,
            LegacyEntitySpace.feetY(player),
            player.z);
    IntegratedServer server = client.getServer();
    ServerPlayerEntity self =
        server == null
            ? null
            : server.getPlayerManager().getPlayer(player.getGameProfile().getName());
    if (self == null) {
      for (String line : lines) {
        client.getNetworkHandler().sendPacket(new ChatMessageC2SPacket("/" + line));
      }
      return;
    }
    onClientThread(
        () -> {
          for (String line : lines) {
            runIntegratedCommand(server, self, line);
          }
        });
  }

  private static void runIntegratedCommand(
      net.minecraft.server.MinecraftServer server, ServerPlayerEntity self, String cmd) {
    net.minecraft.server.world.ServerWorld world = server.getWorld(0);
    Integer rule = LegacyCommandShim.gameruleValue(world, cmd);
    Integer entity = rule == null ? LegacyCommandShim.executeIfEntity(world, cmd) : null;
    Integer data =
        rule == null && entity == null ? LegacyCommandShim.dataGetEntity(world, cmd) : null;
    Integer tagged =
        rule == null && entity == null && data == null
            ? LegacyCommandShim.tagCommand(world, cmd)
            : null;
    Integer conditional =
        rule == null && entity == null && data == null && tagged == null
            ? LegacyCommandShim.executeIfBlock(world, cmd)
            : null;
    if (rule == null && entity == null && data == null && tagged == null && conditional == null) {
      server.getCommandManager().execute(self, cmd);
    }
  }

  @Override
  public void useItemOnTarget() {
    MinecraftClient client = mc();
    if (client.player == null || client.interactionManager == null || client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    ClientPlayerEntity player = client.player;
    Vec3d start = new Vec3d(player.x, LegacyEntitySpace.eyeY(player), player.z);
    Vec3d direction = directionOf(player);
    Vec3d end = start.add(direction.x * 5.0, direction.y * 5.0, direction.z * 5.0);
    BlockHitResult hit = client.world.rayTrace(start, end);
    if (hit == null || hit.type != BlockHitResult.Type.BLOCK) {
      return;
    }
    client.interactionManager.method_13842(
        player,
        client.world,
        hit.getBlockPos(),
        hit.direction,
        hit.pos,
        net.minecraft.util.Hand.MAIN_HAND);
  }

  @Override
  public boolean openSignEditor(BlockPosition pos) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockEntity blockEntity =
        client.world.getBlockEntity(
            new net.minecraft.util.math.BlockPos(pos.x(), pos.y(), pos.z()));
    if (!(blockEntity instanceof SignBlockEntity)) {
      return false;
    }
    onClientThread(() -> client.setScreen(new SignEditScreen((SignBlockEntity) blockEntity)));
    return true;
  }


  @Override
  public boolean clickGui(int button, double x, double y) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    return invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        (int) x,
        (int) y,
        button);
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    List<ButtonWidget> byLabel = new ArrayList<>();
    List<ButtonWidget> byClass = new ArrayList<>();
    for (ButtonWidget widget : buttons(screen)) {
      String label = labelOf(widget).trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains(wanted)) {
        byClass.add(widget);
      }
    }
    List<ButtonWidget> matches = byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    ButtonWidget target = matches.get(at);
    int clickX = target.x + intField(target, "width") / 2;
    int clickY = target.y + intField(target, "height") / 2;
    invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    invokeScreen(
        screen,
        "mouseReleased",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    return true;
  }

  private static List<ButtonWidget> buttons(Screen screen) {
    List<ButtonWidget> out = new ArrayList<>();
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!List.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof List)) {
            continue;
          }
          for (Object element : (List<?>) value) {
            if (element instanceof ButtonWidget) {
              out.add((ButtonWidget) element);
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }

  private static String labelOf(ButtonWidget widget) {
    try {
      Method message = ButtonWidget.class.getMethod("getMessage");
      Object value = message.invoke(widget);
      String text = textOf(value);
      if (text != null) {
        return text;
      }
    } catch (ReflectiveOperationException | RuntimeException ignored) {
    }
    for (Class<?> type = widget.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        boolean isText = Text.class.isAssignableFrom(field.getType());
        boolean isLabelString =
            field.getType() == String.class
                && (field.getName().equals("message") || field.getName().equals("label"));
        if (!isText && !isLabelString) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(widget);
          if (value instanceof String) {
            return (String) value;
          }
          String text = textOf(value);
          if (text != null) {
            return text;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return "";
  }

  private static int intField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return 0;
  }

  private static boolean booleanField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getBoolean(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return true;
  }

  private static String textOf(Object value) {
    if (value == null) {
      return null;
    }
    for (String name : new String[] {"getString", "asString", "getText", "asFormattedString"}) {
      try {
        Method method = value.getClass().getMethod(name);
        Object text = method.invoke(value);
        if (text instanceof String) {
          return (String) text;
        }
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return null;
  }

  @Override
  public boolean typeText(String text, String target) {
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    if ((kind.equals("chat") || kind.equals("command"))
        && !(mc().currentScreen instanceof ChatScreen)) {
      mc().setScreen(new ChatScreen(kind.equals("command") ? "/" : ""));
    }
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        typed |=
            invokeScreen(
                screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
      }
      return typed;
    }
    if (!field.isFocused()) {
      field.setFocused(true);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      dispatched |=
          invokeScreen(
              screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
    }
    return dispatched;
  }

  private static TextFieldWidget findTextField(Screen screen) {
    TextFieldWidget first = null;
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!TextFieldWidget.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof TextFieldWidget)) {
            continue;
          }
          TextFieldWidget box = (TextFieldWidget) value;
          if (!booleanField(box, "visible")) {
            continue;
          }
          if (box.isFocused()) {
            return box;
          }
          if (first == null) {
            first = box;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return first;
  }

  private static boolean invokeScreen(
      Screen screen, String name, Class<?>[] parameterTypes, Object... args) {
    try {
      Method method = Screen.class.getDeclaredMethod(name, parameterTypes);
      method.setAccessible(true);
      Object result = method.invoke(screen, args);
      return !(result instanceof Boolean) || (Boolean) result;
    } catch (ReflectiveOperationException | RuntimeException e) {
      return false;
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient client = mc();
    if (!(client.currentScreen instanceof HandledScreen)) {
      return false;
    }
    HandledScreen screen = (HandledScreen) client.currentScreen;
    client.interactionManager.method_1224(
        screen.screenHandler.syncId, slot, button, itemAction(actionType), client.player);
    return true;
  }

  private static net.minecraft.util.ItemAction itemAction(String type) {
    switch (type == null ? "" : type.toLowerCase(Locale.ROOT)) {
      case "quick_move":
        return net.minecraft.util.ItemAction.QUICK_MOVE;
      case "swap":
        return net.minecraft.util.ItemAction.SWAP;
      case "clone":
        return net.minecraft.util.ItemAction.CLONE;
      case "throw":
        return net.minecraft.util.ItemAction.THROW;
      case "quick_craft":
        return net.minecraft.util.ItemAction.QUICK_CRAFT;
      case "pickup_all":
        return net.minecraft.util.ItemAction.PICKUP_ALL;
      default:
        return net.minecraft.util.ItemAction.PICKUP;
    }
  }

  @Override
  public void openChat(String mode) {
    boolean command = mode != null && mode.equalsIgnoreCase("command");
    onClientThread(() -> mc().setScreen(new ChatScreen(command ? "/" : "")));
  }

  @Override
  public boolean isScreenOpen(String screenId) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    if (screenId == null || screenId.isEmpty()) {
      return screen instanceof HandledScreen;
    }
    String name = screen.getClass().getSimpleName().toLowerCase(Locale.ROOT);
    switch (screenId) {
      case "inventory":
        return name.contains("inventoryscreen");
      case "chat":
        return screen instanceof ChatScreen;
      case "beacon":
        return name.contains("beacon");
      case "sign":
        return name.contains("signedit");
      case "chest":
        return name.contains("chest");
      case "crafting":
        return name.contains("crafting");
      case "furnace":
        return name.contains("furnace");
      default:
        return false;
    }
  }

  private static HandledScreen openScreen(String screenId) {
    Screen screen = mc().currentScreen;
    if (!(screen instanceof HandledScreen)) {
      throw new IllegalStateException("no container screen is open");
    }
    return (HandledScreen) screen;
  }

  @Override
  public int slotCount(String screenId) {
    try {
      return openScreen(screenId).screenHandler.slots.size();
    } catch (IllegalStateException e) {
      return 0;
    }
  }

  @Override
  public SlotInfo getSlot(int index, String screenId) {
    List<Slot> slots = openScreen(screenId).screenHandler.slots;
    if (index < 0 || index >= slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (slots.size() - 1) + ")");
    }
    ItemStack stack = slots.get(index).getStack();
    if (stack == null || stack.getCount() <= 0) {
      return new SlotInfo(true, null, 0, null);
    }
    Object rawItemId = Item.REGISTRY.getIdentifier(stack.getItem());
    String itemId = rawItemId == null ? null : rawItemId.toString();
    NbtCompound nbt = stack.getNbt();
    return new SlotInfo(
        false,
        LegacyFabricNbt.modernId(itemId == null ? "" : itemId),
        stack.getCount(),
        nbt == null ? null : LegacyFabricNbt.toMap(nbt));
  }


  @Override
  public BlockInfo getBlock(BlockPosition pos) {
    MinecraftClient client = mc();
    net.minecraft.world.World level = checkpointWorld();
    if (level == null) {
      level = client.world;
    }
    if (level == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
    if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
      return null;
    }
    Block block = level.getBlockState(blockPos).getBlock();
    BlockEntity blockEntity = level.getBlockEntity(blockPos);
    Object rawBlockId = Block.REGISTRY.getIdentifier(block);
    String blockId = rawBlockId == null ? null : rawBlockId.toString();
    NbtCompound blockEntityTag = new NbtCompound();
    if (blockEntity != null) {
      blockEntity.toNbt(blockEntityTag);
    }
    return new BlockInfo(
        LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId),
        blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntityTag));
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }


  @Override
  public Integer groundHeight(int x, int z) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    if (!isChunkLoaded(x >> 4, z >> 4)) {
      return null;
    }
    for (int y = client.world.getEffectiveHeight() - 1; y >= 0; y--) {
      if (!client.world.isAir(new net.minecraft.util.math.BlockPos(x, y, z))) {
        return y + 1;
      }
    }
    return 0;
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftClient client = mc();
    return client.world != null
        && client.world.getChunkProvider().getLoadedChunk(chunkX, chunkZ) != null;
  }


  @Override
  public void pinClientClock() {
    MinecraftClient client = mc();
    applyPendingWorldSettings(client);
    ClientWorld level = client.world;
    if (level == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    if (server.worlds == null || server.worlds.length == 0) {
      return;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getTimeOfDay();
    level.setTimeOfDay(serverTime);
  }

  private void applyPendingWorldSettings(MinecraftClient client) {
    CreateWorldOptions options = pendingWorldOptions;
    if (options == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    if (server.worlds == null || server.worlds.length == 0) {
      return;
    }
    pendingWorldOptions = null;
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld != null) {
      if (!options.mobSpawning()) {
        overworld.getGameRules().setGameRule("doMobSpawning", "false");
      }
      if (!options.daylightCycle()) {
        overworld.getGameRules().setGameRule("doDaylightCycle", "false");
      }
      if (!options.weatherCycle()) {
        overworld.getGameRules().setGameRule("doWeatherCycle", "false");
      }
    }
    server.setDifficulty(difficulty(options.difficulty()));
  }

  private static GameMode gameMode(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "survival":
        return GameMode.SURVIVAL;
      case "adventure":
        return GameMode.ADVENTURE;
      case "spectator":
        return GameMode.ADVENTURE;
      default:
        return GameMode.CREATIVE;
    }
  }

  private static Difficulty difficulty(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "peaceful":
        return Difficulty.PEACEFUL;
      case "easy":
        return Difficulty.EASY;
      case "hard":
        return Difficulty.HARD;
      default:
        return Difficulty.NORMAL;
    }
  }

  private static volatile boolean renderTickDeltaPinned;

  private static volatile boolean renderTickDeltaUnavailable;

  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored || renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    try {
      for (Field field : MinecraftClient.class.getDeclaredFields()) {
        if (!field.getType().getSimpleName().equals("ClientTickTracker")) {
          continue;
        }
        field.setAccessible(true);
        Object tracker = field.get(mc());
        for (Field inner : tracker.getClass().getDeclaredFields()) {
          if (inner.getType() != float.class) {
            continue;
          }
          inner.setAccessible(true);
          inner.setFloat(tracker, 1.0f);
          renderTickDeltaPinned = true;
          LOG.info("Minecheck: pinned the render tick delta to 1");
          return;
        }
      }
      renderTickDeltaUnavailable = true;
      LOG.warning("Minecheck: no render tick tracker — captures keep the vanilla partial tick");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  @Override
  public void setVanillaCameraRestored(boolean restored) {
    vanillaCameraRestored = restored;
    if (restored) {
      LOG.warning(
          "Minecheck: restoreVanillaCamera is on — the camera/render path is left untouched and"
              + " every capture fails: "
              + ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
    }
  }

  @Override
  public void setViewWindow(ViewWindow window) {
    viewWindow = window;
  }

  @Override
  public void pumpViewWindow() {
    if (reloadTicksRemaining > 0) {
      reloadTicksRemaining--;
    }
    ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    try {
      Framebuffer framebuffer = mc().getFramebuffer();
      int width = framebuffer.textureWidth;
      int height = framebuffer.textureHeight;
      if (width <= 0 || height <= 0) {
        return;
      }
      window.offerFrame(readFramebuffer(), width, height);
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read a frame for the view window", e);
      window.close();
      viewWindow = null;
    }
  }

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    String name = glfwKeyName(glfwKey);
    if (name == null) {
      return;
    }
    int code = Keyboard.getKeyIndex(name);
    if (code == Keyboard.KEY_NONE) {
      return;
    }
    onClientThread(() -> pressKeyCode(code, down));
  }


  private static int[] readFramebuffer() {
    Framebuffer framebuffer = mc().getFramebuffer();
    int width = framebuffer.textureWidth;
    int height = framebuffer.textureHeight;
    ByteBuffer buffer = org.lwjgl.BufferUtils.createByteBuffer(width * height * 4);
    int previous = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
    GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer.fbo);
    try {
      GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
      GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
    } finally {
      GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, previous);
    }
    int[] argb = new int[width * height];
    for (int row = 0; row < height; row++) {
      int from = (height - 1 - row) * width * 4; // GL's origin is the bottom-left
      int to = row * width;
      for (int column = 0; column < width; column++) {
        int pixel = from + column * 4;
        argb[to + column] =
            (buffer.get(pixel + 3) & 0xFF) << 24
                | (buffer.get(pixel) & 0xFF) << 16
                | (buffer.get(pixel + 1) & 0xFF) << 8
                | (buffer.get(pixel + 2) & 0xFF);
      }
    }
    return argb;
  }

  @Override
  public void requestScreenshot(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, true));
  }

  @Override
  public void requestFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, false));
  }

  @Override
  public void writeFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    request.running();
    encodeFrame(
        request,
        new File(mc().runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath());
  }

  private void captureScreenshot(ScreenshotRequest request, boolean write) {
    MinecraftClient client = mc();
    boolean clearChat = !request.chatVisible() && client.world != null;
    if (clearChat && !request.prepared()) {
      client.inGameHud.getChatHud().clear(true);
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    Framebuffer framebuffer = client.getFramebuffer();
    int frameWidth = framebuffer.textureWidth;
    int frameHeight = framebuffer.textureHeight;
    if (frameWidth <= 0 || frameHeight <= 0) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    if (frameWidth != request.frameWidth() || frameHeight != request.frameHeight()) {
      try {
        Display.setDisplayMode(new DisplayMode(request.frameWidth(), request.frameHeight()));
      } catch (org.lwjgl.LWJGLException e) {
        request.fail("could not resize the client window: " + e.getMessage());
        return;
      }
      request.retry(
          "the client window is "
              + frameWidth
              + "x"
              + frameHeight
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int guiScale = new Window(client).getScaleFactor();
    int x = 0;
    int y = 0;
    int cropWidth = frameWidth;
    int cropHeight = frameHeight;
    if (request.hasRegion()) {
      long unit = request.unit().equals(ScreenshotRequest.UNIT_GUI) ? guiScale : 1;
      long left = (long) request.x() * unit;
      long top = (long) request.y() * unit;
      long right = left + (long) request.width() * unit;
      long bottom = top + (long) request.height() * unit;
      long fromX = Math.max(0, left);
      long fromY = Math.max(0, top);
      long toX = Math.min(frameWidth, right);
      long toY = Math.min(frameHeight, bottom);
      if (toX <= fromX || toY <= fromY) {
        request.fail(
            "region "
                + request.width()
                + "x"
                + request.height()
                + " at ("
                + request.x()
                + ", "
                + request.y()
                + ") "
                + request.unit()
                + " has no overlap with the "
                + frameWidth
                + "x"
                + frameHeight
                + " frame");
        return;
      }
      x = (int) fromX;
      y = (int) fromY;
      cropWidth = (int) (toX - fromX);
      cropHeight = (int) (toY - fromY);
    }

    int[] frame;
    try {
      frame = readFramebuffer();
    } catch (RuntimeException e) {
      request.fail("framebuffer read failed: " + e.getMessage());
      return;
    }
    if (screenshotRenderer == null) {
      screenshotRenderer = GL11.glGetString(GL11.GL_RENDERER);
    }
    request.running();
    if (!write) {
      readFrame(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale);
      return;
    }
    Path targetPath =
        new File(client.runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale, targetPath);
  }

  private static void readFrame(
      ScreenshotRequest request,
      int[] source,
      int sourceWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * sourceWidth + sx];
              }
            }
            request.succeedFrame(outWidth, outHeight, pixels, Digests.sha256(pixels), guiScale);
          } catch (RuntimeException e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void encodeFrame(ScreenshotRequest request, Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            writePng(
                request,
                request.pixels(),
                request.outWidth(),
                request.outHeight(),
                target,
                request.guiScale());
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writeScreenshot(
      ScreenshotRequest request,
      int[] source,
      int frameWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale,
      Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * frameWidth + sx];
              }
            }
            writePng(request, pixels, outWidth, outHeight, target, guiScale);
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writePng(
      ScreenshotRequest request, int[] pixels, int width, int height, Path target, int guiScale)
      throws java.io.IOException {
    java.awt.image.BufferedImage image =
        new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    image.setRGB(0, 0, width, height, pixels, 0, width);
    Path directory = target.getParent();
    java.nio.file.Files.createDirectories(directory);
    Path tmp = directory.resolve(target.getFileName() + ".part");
    javax.imageio.ImageIO.write(image, "png", tmp.toFile());
    java.nio.file.Files.move(tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    byte[] bytes = java.nio.file.Files.readAllBytes(target);
    ScreenshotProfile.write(
        directory,
        request.frameWidth(),
        request.frameHeight(),
        request.guiScale(),
        request.scale(),
        request.chatVisible(),
        screenshotRenderer);
    request.succeed(target, width, height, bytes.length, Digests.sha256(bytes));
  }

  private static String glfwKeyName(int key) {
    if (key >= 'A' && key <= 'Z') {
      return String.valueOf((char) key);
    }
    if (key >= '0' && key <= '9') {
      return String.valueOf((char) key);
    }
    if (key >= 290 && key <= 301) {
      return "F" + (key - 289);
    }
    switch (key) {
      case 32:
        return "SPACE";
      case 256:
        return "ESCAPE";
      case 257:
        return "RETURN";
      case 258:
        return "TAB";
      case 259:
        return "BACK";
      case 261:
        return "DELETE";
      case 262:
        return "RIGHT";
      case 263:
        return "LEFT";
      case 264:
        return "DOWN";
      case 265:
        return "UP";
      case 340:
        return "LSHIFT";
      case 344:
        return "RSHIFT";
      case 341:
        return "LCONTROL";
      case 345:
        return "RCONTROL";
      default:
        return null;
    }
  }

  @Override
  public boolean isIntegratedServer() {
    return mc().isIntegratedServerRunning();
  }

}
//?}
//? if 1.12.2 {
public final class LegacyFabricClientPlatform implements ClientPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int VIEW_WINDOW_TICK_INTERVAL = 2;

  private final LegacyFabricCameraPlatform cameraPlatform;
  private final Path configDir;

  private boolean unfocusedPlayAllowed;

  private boolean windowSettled;

  private volatile boolean leaveRequested;

  private volatile CreateWorldOptions pendingWorldOptions;

  private volatile int reloadTicksRemaining = -1;

  private volatile boolean vanillaCameraRestored;

  private volatile ViewWindow viewWindow;

  private int viewWindowTicks;

  private static final java.util.concurrent.atomic.AtomicLong DRAWN_FRAMES =
      new java.util.concurrent.atomic.AtomicLong();

  private long chatClearedAtFrame;

  private static volatile String screenshotRenderer;

  private static final java.util.concurrent.ExecutorService SCREENSHOT_WRITER =
      java.util.concurrent.Executors.newSingleThreadExecutor(
          r -> {
            Thread t = new Thread(r, "Minecheck-screenshot");
            t.setDaemon(true);
            return t;
          });

  LegacyFabricClientPlatform(Path configDir) {
    this.configDir = configDir;
    this.cameraPlatform = new LegacyFabricCameraPlatform(configDir);
  }

  public static MinecraftClient client() {
    return MinecraftClient.getInstance();
  }

  private static MinecraftClient mc() {
    return MinecraftClient.getInstance();
  }

  public static void notifyFrameDrawn() {
    DRAWN_FRAMES.incrementAndGet();
  }

  @Override
  public CameraPlatform camera() {
    return cameraPlatform;
  }

  void installCameraBindings() {
    cameraPlatform.registerBindings();
  }

  void allowUnfocusedPlay() {
    if (unfocusedPlayAllowed) {
      return;
    }
    mc().options.pauseOnLostFocus = false;
    unfocusedPlayAllowed = true;
  }

  void hideWindowIfConfigured() {
    if (windowSettled) {
      return;
    }
    windowSettled = true;
    if (!GameWindowPolicy.hide(configDir)) {
      return;
    }
    LOG.warning(
        "Minecheck: hideGameWindow is on, but 1.12.2's LWJGL 2 has no hidden window — the game"
            + " window stays mapped (pause-on-focus-loss is still off)");
  }

  private static void onClientThread(Runnable r) {
    MinecraftClient client = mc();
    if (client == null) {
      return;
    }
    if (client.isOnThread()) {
      r.run();
    } else {
      client.execute(
          () -> {
            r.run();
            return null;
          });
    }
  }

  @Override
  public void runOnClientThread(Runnable action) {
    onClientThread(action);
  }


  @Override
  public void reloadResources() {
    onClientThread(
        () -> {
          mc().reloadResources();
          reloadTicksRemaining = 2;
        });
  }

  @Override
  public boolean isResourceReloadSettled() {
    return reloadTicksRemaining <= 0;
  }


  @Override
  public net.minecheck.platform.api.WorldStorage worlds() {
    return new net.minecheck.common.world.SavesWorldStorage(
        mc().runDirectory.toPath().resolve("saves"));
  }

  @Override
  public Long worldTime() {
    MinecraftClient client = mc();
    return client.world == null ? null : client.world.getTimeOfDay();
  }

  @Override
  public boolean setWorldTime(long ticks) {
    return integratedCommand("time set " + ticks);
  }

  @Override
  public String weather() {
    MinecraftClient client = mc();
    if (client.world == null) {
      return null;
    }
    if (client.world.isThundering()) {
      return "thunder";
    }
    return client.world.isRaining() ? "rain" : "clear";
  }

  @Override
  public boolean setWeather(String weather) {
    return integratedCommand("weather " + weather);
  }

  private boolean integratedCommand(String command) {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      return false;
    }
    server.submit(() -> server.getCommandManager().execute(server, command));
    return true;
  }

  @Override
  public void joinLocalWorld(String worldName) {
    File save = new File(new File(mc().runDirectory, "saves"), worldName + "/level.dat");
    if (!save.isFile()) {
      throw new IllegalArgumentException("World not found: " + worldName);
    }
    onClientThread(
        () ->
            mc().startIntegratedServer(
                    worldName,
                    worldName,
                    new LevelInfo(
                        0L, GameMode.SURVIVAL, false, false, LevelGeneratorType.DEFAULT)));
  }

  @Override
  public void createWorld(CreateWorldOptions options) {
    LevelInfo info =
        new LevelInfo(
            options.seed(),
            gameMode(options.gamemode()),
            options.structures(),
            false,
            LevelGeneratorType.FLAT);
    info.setGeneratorOptions(LegacyFlatWorldSettings.declaration());
    if (options.allowCheats()) {
      info.enableCommands();
    }
    pendingWorldOptions = options;
    onClientThread(() -> mc().startIntegratedServer(options.name(), options.name(), info));
  }

  @Override
  public void joinServer(String address) {
    String host = address;
    int port = 25565;
    int colon = address.lastIndexOf(':');
    if (colon > 0 && address.indexOf(']') < colon) {
      host = address.substring(0, colon);
      try {
        port = Integer.parseInt(address.substring(colon + 1));
      } catch (NumberFormatException e) {
        throw new IllegalArgumentException("invalid server port in: " + address, e);
      }
    }
    String finalHost = host;
    int finalPort = port;
    onClientThread(
        () -> {
          MinecraftClient client = mc();
          client.setScreen(new ConnectScreen(client.currentScreen, client, finalHost, finalPort));
          LOG.info(String.format("joinServer: ConnectScreen(%s:%s)", finalHost, finalPort));
        });
  }

  @Override
  public void leaveWorld() {
    leaveRequested = true;
  }

  void applyPendingLeave() {
    if (!leaveRequested) {
      return;
    }
    MinecraftClient client = mc();
    if (!client.isOnThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    leaveRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null
        && !client.isIntegratedServerRunning()
        && client.getNetworkHandler() != null) {
      client.getNetworkHandler().clearWorld();
    }
    client.connect(null);
    client.setScreen(new TitleScreen());
  }

  private volatile boolean quitRequested;

  @Override
  public void quit() {
    quitRequested = true;
  }

  void applyPendingQuit() {
    if (!quitRequested) {
      return;
    }
    MinecraftClient client = mc();
    if (!client.isOnThread()) {
      return; // the tick is the only place this can run; anything else retries next tick
    }
    quitRequested = false;
    net.minecheck.common.tick.TickClock.get().resume();
    if (client.world != null && client.isIntegratedServerRunning()) {
      net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
      if (server != null) {
        for (net.minecraft.server.world.ServerWorld world : server.worlds) {
          if (world == null) {
            continue;
          }
          world.getChunkProvider().saveAllChunks(true);
          world.getChunkProvider().flushChunks();
        }
      }
      client.connect(null);
      client.setScreen(new TitleScreen());
      long deadline = System.currentTimeMillis() + 30_000L;
      while (client.isIntegratedServerRunning() && System.currentTimeMillis() < deadline) {
        try {
          Thread.sleep(50L);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          break;
        }
      }
    }
    client.scheduleStop();
  }

  @Override
  public boolean isInWorld() {
    return mc().player != null && mc().world != null;
  }

  @Override
  public boolean isWorldReady() {
    return mc().player != null && mc().currentScreen == null;
  }

  @Override
  public boolean isOnTitleScreen() {
    return mc().currentScreen instanceof TitleScreen;
  }

  @Override
  public boolean isConnecting() {
    return mc().currentScreen instanceof ConnectScreen;
  }

  @Override
  public boolean isLoggingIn() {
    MinecraftClient client = mc();
    if (client.player != null) {
      return false;
    }
    ClientPlayNetworkHandler handler = client.getNetworkHandler();
    if (handler == null) {
      return false;
    }
    ClientConnection connection = connectionOf(handler);
    return connection != null && connection.isOpen();
  }

  private static ClientConnection connectionOf(ClientPlayNetworkHandler handler) {
    for (Class<?> type = handler.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (ClientConnection.class.isAssignableFrom(field.getType())) {
          try {
            field.setAccessible(true);
            return (ClientConnection) field.get(handler);
          } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
          }
        }
      }
    }
    return null;
  }

  @Override
  public boolean isConnectFailed() {
    return mc().currentScreen instanceof DisconnectedScreen;
  }

  @Override
  public boolean isBootComplete() {
    return true;
  }

  @Override
  public float worldLoadProgress() {
    return -1f;
  }

  @Override
  public boolean isWorldGenSettled() {
    IntegratedServer server = mc().getServer();
    if (server == null) {
      LOG.warning("worldGenSettled: not in a local/integrated world; treating as settled");
      return true;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      LOG.warning("worldGenSettled: no overworld loaded; treating as settled");
      return true;
    }
    BlockPos spawn = overworld.getSpawnPos();
    return overworld.getChunkProvider().isChunkGenerated(spawn.getX() >> 4, spawn.getZ() >> 4);
  }


  @Override
  public boolean keyDown(String key) {
    int code = resolveKey(key);
    if (code == Keyboard.KEY_NONE) {
      return false;
    }
    onClientThread(
        () ->
            InjectedInput.run(
                () -> {
                  Screen screen = mc().currentScreen;
                  if (screen != null) {
                    invokeScreen(
                        screen, "keyPressed", new Class<?>[] {char.class, int.class}, 0, code);
                    if (mc().currentScreen != screen) {
                      return;
                    }
                    if (code == Keyboard.KEY_ESCAPE || code == inventoryKeyCode()) {
                      mc().setScreen(null);
                      return;
                    }
                    if (code == Keyboard.KEY_RETURN && screen instanceof ChatScreen) {
                      TextFieldWidget field = findTextField(screen);
                      String text = field == null ? "" : field.getText();
                      if (!text.isEmpty()
                          && mc().player != null
                          && mc().getNetworkHandler() != null) {
                        mc().getNetworkHandler().sendPacket(new ChatMessageC2SPacket(text));
                      }
                      mc().setScreen(null);
                    }
                    return;
                  }
                  pressKeyCode(code, true);
                }));
    return true;
  }

  @Override
  public void keyUp(String key) {
    int code = resolveKey(key);
    if (code != Keyboard.KEY_NONE) {
      onClientThread(() -> InjectedInput.run(() -> pressKeyCode(code, false)));
    }
  }

  private static void pressKeyCode(int code, boolean down) {
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  private static void pressMouseCode(int button, boolean down) {
    int code = -100 + button;
    KeyBinding.setKeyPressed(code, down);
    if (down) {
      KeyBinding.onKeyPressed(code);
    }
  }

  @Override
  public boolean mouseDown(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, true)));
    return true;
  }

  @Override
  public void mouseUp(int button) {
    onClientThread(() -> InjectedInput.run(() -> pressMouseCode(button, false)));
  }

  private static int resolveKey(String key) {
    if (key.startsWith("key.")) {
      for (KeyBinding binding : keyBindings(mc().options)) {
        if (key.equals(binding.getTranslationKey())) {
          return binding.getCode();
        }
      }
      LOG.warning(String.format("keyDown: unknown binding '%s'", key));
      return Keyboard.KEY_NONE;
    }
    int code = Keyboard.getKeyIndex(key.toUpperCase(Locale.ROOT));
    if (code == Keyboard.KEY_NONE && key.equalsIgnoreCase("enter")) {
      code = Keyboard.KEY_RETURN;
    }
    if (code == Keyboard.KEY_NONE) {
      LOG.warning(String.format("keyDown: unresolvable key name '%s'", key));
    }
    return code;
  }

  private static int inventoryKeyCode() {
    for (KeyBinding binding : keyBindings(mc().options)) {
      if ("key.inventory".equals(binding.getTranslationKey())) {
        return binding.getCode();
      }
    }
    return -1;
  }

  private static List<KeyBinding> keyBindings(Object options) {
    List<KeyBinding> out = new ArrayList<>();
    for (Class<?> type = options.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        try {
          field.setAccessible(true);
          Object value = field.get(options);
          if (value instanceof KeyBinding) {
            out.add((KeyBinding) value);
          } else if (value instanceof KeyBinding[]) {
            for (KeyBinding binding : (KeyBinding[]) value) {
              if (binding != null) {
                out.add(binding);
              }
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }


  @Override
  public PlayerInfo getPlayer() {
    MinecraftClient client = mc();
    ClientPlayerEntity player = client.player;
    if (player == null || client.world == null) {
      return null;
    }
    return new PlayerInfo(
        player.getGameProfile().getName(), player.x, player.y, player.z, dimensionName(player));
  }

  private static String dimensionName(ClientPlayerEntity player) {
    int id = 0;
    try {
      Field field = Entity.class.getDeclaredField("dimension");
      field.setAccessible(true);
      id = field.getInt(player);
    } catch (ReflectiveOperationException | RuntimeException e) {
    }
    switch (id) {
      case -1:
        return "minecraft:the_nether";
      case 1:
        return "minecraft:the_end";
      case 0:
        return "minecraft:overworld";
      default:
        return "minecraft:dimension_" + id;
    }
  }


  private ServerWorld integratedWorld() {
    MinecraftServer server = mc().getServer();
    return server == null ? null : server.getWorld(0);
  }

  @Override
  public Path worldDirectory() {
    ServerWorld world = integratedWorld();
    return world == null ? null : world.getSaveHandler().getWorldFolder().toPath();
  }

  private <T> T onServerThread(java.util.function.Supplier<T> action) {
    LegacyFabricServerPlatform platform = LegacyFabricServerPlatform.current();
    if (platform == null || mc().getServer() == null) {
      return action.get();
    }
    return platform.onServerThread(action);
  }

  @Override
  public String playerNbt() {
    return onServerThread(() -> playerNbtNow());
  }

  private String playerNbtNow() {
    MinecraftClient client = mc();
    MinecraftServer server = client.getServer();
    if (server == null || client.player == null) {
      return null;
    }
    ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(client.player.getGameProfile().getName());
    if (player == null) {
      return null;
    }
    NbtCompound tag = player.toNbt(new NbtCompound());
    stripVolatile(tag);
    return tag.toString();
  }

  @Override
  public boolean restorePlayerNbt(String snbt) {
    return onServerThread(() -> restorePlayerNbtNow(snbt));
  }

  private boolean restorePlayerNbtNow(String snbt) {
    MinecraftClient client = mc();
    MinecraftServer server = client.getServer();
    if (server == null || client.player == null || snbt == null) {
      return false;
    }
    ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(client.player.getGameProfile().getName());
    if (player == null) {
      return false;
    }
    try {
      NbtCompound tag = StringNbtReader.parse(snbt);
      player.fromNbt(tag);
      NbtList pos = tag.getList("Pos", 6);
      if (pos.size() == 3) {
        player.refreshPositionAfterTeleport(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2));
      }
      return true;
    } catch (Exception e) {
      LOG.log(Level.WARNING, "Minecheck: could not restore player NBT", e);
      return false;
    }
  }

  private static final java.util.Set<String> VOLATILE_PLAYER_TAGS =
      java.util.Set.of(
          "Air",
          "Motion",
          "XpSeed",
          "foodTickTimer",
          "foodExhaustionLevel",
          "HurtTime",
          "HurtByTimestamp",
          "DeathTime",
          "FallDistance",
          "Fire",
          "OnGround",
          "PortalCooldown",
          "Score",
          "LastDeathLocation",
          "enteredNetherPosition",
          "warning_level",
          "ticks_since_last_warning",
          "last_warning");

  private static void stripVolatile(NbtCompound tag) {
    for (String key : new java.util.ArrayList<>(tag.getKeys())) {
      if (VOLATILE_PLAYER_TAGS.contains(key)) {
        tag.remove(key);
        continue;
      }
      net.minecraft.nbt.NbtElement value = tag.get(key);
      if (value instanceof NbtCompound) {
        stripVolatile((NbtCompound) value);
      } else if (value instanceof NbtList) {
        NbtList list = (NbtList) value;
        for (int i = 0; i < list.size(); i++) {
          NbtCompound child = list.getCompound(i);
          if (child != null) {
            stripVolatile(child);
          }
        }
      }
    }
  }

  @Override
  public java.util.Map<String, String> gameRules() {
    ServerWorld world = integratedWorld();
    if (world == null) {
      return java.util.Map.of();
    }
    java.util.Map<String, String> out = new java.util.LinkedHashMap<>();
    NbtCompound rules = world.getGameRules().getNbt();
    for (String key : rules.getKeys()) {
      out.put(key, rules.getString(key));
    }
    return out;
  }

  @Override
  public boolean setGameRule(String name, String value) {
    ServerWorld world = integratedWorld();
    if (world == null) {
      return false;
    }
    world.getGameRules().setGameRule(name, value);
    return true;
  }

  @Override
  public byte[] captureStructure(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    return onServerThread(() -> captureStructureNow(x, y, z, sizeX, sizeY, sizeZ, ignoreEntities));
  }

  private byte[] captureStructureNow(
      int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean ignoreEntities) {
    ServerWorld world = integratedWorld();
    if (world == null) {
      return null;
    }
    Structure structure = new Structure();
    structure.saveFromWorld(
        world,
        new BlockPos(x, y, z),
        new BlockPos(sizeX, sizeY, sizeZ),
        !ignoreEntities,
        Blocks.AIR);
    NbtCompound tag = structure.method_11891(new NbtCompound());
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
    try {
      NbtIo.writeCompressed(tag, out);
      return out.toByteArray();
    } catch (java.io.IOException e) {
      LOG.log(Level.WARNING, "Minecheck: could not write structure NBT", e);
      return null;
    }
  }

  @Override
  public boolean placeStructure(int x, int y, int z, byte[] structure) {
    return onServerThread(() -> placeStructureNow(x, y, z, structure));
  }

  private boolean placeStructureNow(int x, int y, int z, byte[] structure) {
    ServerWorld world = integratedWorld();
    if (world == null || structure == null) {
      return false;
    }
    try {
      NbtCompound tag = NbtIo.readCompressed(new java.io.ByteArrayInputStream(structure));
      Structure template = new Structure();
      template.method_11897(tag);
      template.method_11882(world, new BlockPos(x, y, z), new StructurePlacementData());
      return true;
    } catch (java.io.IOException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read structure NBT", e);
      return false;
    }
  }

  @Override
  public boolean configureStructureBlock(
      int x,
      int y,
      int z,
      String name,
      int sizeX,
      int sizeY,
      int sizeZ,
      int offsetX,
      boolean ignoreEntities,
      String mode,
      boolean showBoundingBox) {
    ServerWorld world = integratedWorld();
    if (world == null) {
      return false;
    }
    BlockPos pos = new BlockPos(x, y, z);
    StructureBlockEntity.class_2739 structureMode = StructureBlockEntity.class_2739.valueOf(mode);
    world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
    world.setBlockState(
        pos,
        Blocks.STRUCTURE_BLOCK.getDefaultState().with(StructureBlock.field_12799, structureMode),
        3);
    BlockEntity tile = world.getBlockEntity(pos);
    if (!(tile instanceof StructureBlockEntity)) {
      return false;
    }
    StructureBlockEntity structure = (StructureBlockEntity) tile;
    structure.method_11673(name);
    structure.method_11677(new BlockPos(offsetX, 0, 0));
    structure.method_11679(new BlockPos(sizeX, sizeY, sizeZ));
    structure.method_11675(ignoreEntities);
    structure.method_13349(showBoundingBox);
    structure.method_11669(structureMode);
    structure.markDirty();
    return true;
  }

  @Override
  public boolean saveStructureBlock(int x, int y, int z) {
    ServerWorld world = integratedWorld();
    if (world == null) {
      return false;
    }
    BlockEntity tile = world.getBlockEntity(new BlockPos(x, y, z));
    if (!(tile instanceof StructureBlockEntity)) {
      return false;
    }
    ((StructureBlockEntity) tile).method_13332();
    return true;
  }

  @Override
  public boolean loadStructureBlock(int x, int y, int z) {
    ServerWorld world = integratedWorld();
    if (world == null) {
      return false;
    }
    BlockEntity tile = world.getBlockEntity(new BlockPos(x, y, z));
    return tile instanceof StructureBlockEntity && ((StructureBlockEntity) tile).method_13333();
  }

  @Override
  public void setLook(float pitch, float yaw) {
    onClientThread(
        () -> {
          ClientPlayerEntity player = mc().player;
          if (player != null) {
            player.pitch = pitch;
            player.yaw = yaw;
          }
        });
  }

  @Override
  public void lookAt(double x, double y, double z) {
    onClientThread(
        () -> {
          ClientPlayerEntity player = mc().player;
          if (player == null) {
            return;
          }
          double dx = x - player.x;
          double dy = y - (player.y + player.getEyeHeight());
          double dz = z - player.z;
          double horizontal = Math.sqrt(dx * dx + dz * dz);
          player.yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0f;
          player.pitch = (float) -(Math.atan2(dy, horizontal) * 180.0 / Math.PI);
        });
  }

  @Override
  public BlockPosition getTargetBlock(String entityName) {
    MinecraftClient client = mc();
    if (client.player == null
        || client.world == null
        || !client.player.getGameProfile().getName().equals(entityName)) {
      return null;
    }
    BlockHitResult hit = client.player.rayTrace(5.0, 1.0f);
    if (hit == null || hit.type != BlockHitResult.Type.BLOCK) {
      return null;
    }
    BlockPos pos = hit.getBlockPos();
    return new BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

  @Override
  public BlockPosition getCrosshairBlock() {
    BlockHitResult hit = mc().result;
    if (hit == null || hit.type != BlockHitResult.Type.BLOCK) {
      return null;
    }
    BlockPos pos = hit.getBlockPos();
    return new BlockPosition(pos.getX(), pos.getY(), pos.getZ());
  }

  @Override
  public List<EntityInfo> findNearbyEntities(String type) {
    MinecraftClient client = mc();
    ClientWorld level = client.world;
    if (level == null) {
      return List.of();
    }
    Identifier typeId = type == null ? null : new Identifier(type.toLowerCase(Locale.ROOT));
    List<EntityInfo> out = new ArrayList<>();
    for (Entity entity : level.loadedEntities) {
      Identifier actual = EntityType.getId(entity);
      if (typeId != null && !typeId.equals(actual)) {
        continue;
      }
      out.add(
          new EntityInfo(
              entity.getEntityId(),
              actual == null ? "" : actual.toString(),
              entity.x,
              entity.y,
              entity.z,
              new java.util.HashSet<>(entity.getScoreboardTags())));
    }
    return List.copyOf(out);
  }


  @Override
  public void runCommand(String command) {
    MinecraftClient client = mc();
    if (client.player == null || client.getNetworkHandler() == null) {
      throw new IllegalStateException("not connected to a world/server");
    }
    String cmd =
        LegacyCommandShim.translate(command.startsWith("/") ? command.substring(1) : command);
    IntegratedServer server = client.getServer();
    ServerPlayerEntity self =
        server == null
            ? null
            : server.getPlayerManager().getPlayer(client.player.getGameProfile().getName());
    if (self == null) {
      client.getNetworkHandler().sendPacket(new ChatMessageC2SPacket("/" + cmd));
      return;
    }
    java.util.concurrent.CompletableFuture<Void> done =
        new java.util.concurrent.CompletableFuture<>();
    server.submit(
        () -> {
          try {
            net.minecraft.server.world.ServerWorld world = server.getWorld(0);
            Integer rule = LegacyCommandShim.gameruleValue(world, cmd);
            Integer entity = rule == null ? LegacyCommandShim.executeIfEntity(world, cmd) : null;
            Integer data =
                rule == null && entity == null ? LegacyCommandShim.dataGetEntity(world, cmd) : null;
            Integer tagged =
                rule == null && entity == null && data == null
                    ? LegacyCommandShim.tagCommand(world, cmd)
                    : null;
            Integer conditional =
                rule == null && entity == null && data == null && tagged == null
                    ? LegacyCommandShim.executeIfBlock(world, cmd)
                    : null;
            if (rule == null
                && entity == null
                && data == null
                && tagged == null
                && conditional == null) {
              server.getCommandManager().execute(self, cmd);
            }
          } finally {
            done.complete(null);
          }
        });
    try {
      done.get(30, java.util.concurrent.TimeUnit.SECONDS);
    } catch (Exception e) {
      throw new IllegalStateException("command did not run on the integrated server: " + cmd, e);
    }
  }

  @Override
  public void useItemOnTarget() {
    MinecraftClient client = mc();
    if (client.player == null || client.interactionManager == null || client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockHitResult hit = client.result;
    if (hit == null || hit.type != BlockHitResult.Type.BLOCK) {
      return;
    }
    client.interactionManager.method_13842(
        client.player, client.world, hit.getBlockPos(), hit.direction, hit.pos, Hand.MAIN_HAND);
  }

  @Override
  public boolean openSignEditor(BlockPosition pos) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockEntity blockEntity = client.world.getBlockEntity(new BlockPos(pos.x(), pos.y(), pos.z()));
    if (!(blockEntity instanceof SignBlockEntity)) {
      return false;
    }
    onClientThread(() -> client.setScreen(new SignEditScreen((SignBlockEntity) blockEntity)));
    return true;
  }


  @Override
  public boolean clickGui(int button, double x, double y) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    return invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        (int) x,
        (int) y,
        button);
  }

  @Override
  public boolean clickGuiElement(String elementId, int button, int index) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    String wanted = elementId.trim().toLowerCase(Locale.ROOT);
    if (wanted.isEmpty()) {
      return false;
    }
    List<ButtonWidget> byLabel = new ArrayList<>();
    List<ButtonWidget> byClass = new ArrayList<>();
    for (ButtonWidget widget : buttons(screen)) {
      String label = labelOf(widget).trim().toLowerCase(Locale.ROOT);
      if (label.equals(wanted)) {
        byLabel.add(widget);
      } else if (widget.getClass().getSimpleName().toLowerCase(Locale.ROOT).contains(wanted)) {
        byClass.add(widget);
      }
    }
    List<ButtonWidget> matches = byLabel.isEmpty() ? byClass : byLabel;
    int at = index <= 1 ? 0 : index - 1;
    if (at >= matches.size()) {
      return false;
    }
    ButtonWidget target = matches.get(at);
    int clickX = target.x + intField(target, "width") / 2;
    int clickY = target.y + intField(target, "height") / 2;
    invokeScreen(
        screen,
        "mouseClicked",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    invokeScreen(
        screen,
        "mouseReleased",
        new Class<?>[] {int.class, int.class, int.class},
        clickX,
        clickY,
        0);
    return true;
  }

  private static List<ButtonWidget> buttons(Screen screen) {
    List<ButtonWidget> out = new ArrayList<>();
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!List.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof List)) {
            continue;
          }
          for (Object element : (List<?>) value) {
            if (element instanceof ButtonWidget) {
              out.add((ButtonWidget) element);
            }
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return out;
  }

  private static String labelOf(ButtonWidget widget) {
    try {
      Method message = ButtonWidget.class.getMethod("getMessage");
      Object value = message.invoke(widget);
      String text = textOf(value);
      if (text != null) {
        return text;
      }
    } catch (ReflectiveOperationException | RuntimeException ignored) {
    }
    for (Class<?> type = widget.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        boolean isText = Text.class.isAssignableFrom(field.getType());
        boolean isLabelString =
            field.getType() == String.class
                && (field.getName().equals("message") || field.getName().equals("label"));
        if (!isText && !isLabelString) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(widget);
          if (value instanceof String) {
            return (String) value;
          }
          String text = textOf(value);
          if (text != null) {
            return text;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return "";
  }

  private static int intField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return 0;
  }

  private static boolean booleanField(Object holder, String name) {
    for (Class<?> type = holder.getClass(); type != null; type = type.getSuperclass()) {
      try {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.getBoolean(holder);
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return true;
  }

  private static String textOf(Object value) {
    if (value == null) {
      return null;
    }
    for (String name : new String[] {"getString", "asString", "getText", "asFormattedString"}) {
      try {
        Method method = value.getClass().getMethod(name);
        Object text = method.invoke(value);
        if (text instanceof String) {
          return (String) text;
        }
      } catch (ReflectiveOperationException | RuntimeException ignored) {
      }
    }
    return null;
  }

  @Override
  public boolean typeText(String text, String target) {
    String kind = target == null ? "" : target.toLowerCase(Locale.ROOT);
    if ((kind.equals("chat") || kind.equals("command"))
        && !(mc().currentScreen instanceof ChatScreen)) {
      mc().setScreen(new ChatScreen(kind.equals("command") ? "/" : ""));
    }
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    TextFieldWidget field = findTextField(screen);
    if (field == null) {
      boolean typed = false;
      for (int i = 0; i < text.length(); i++) {
        typed |=
            invokeScreen(
                screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
      }
      return typed;
    }
    if (!field.isFocused()) {
      field.setFocused(true);
    }
    if (kind.equals("command") && !field.getText().startsWith("/")) {
      field.setText("/" + field.getText());
    }
    boolean dispatched = false;
    for (int i = 0; i < text.length(); i++) {
      dispatched |=
          invokeScreen(
              screen, "keyPressed", new Class<?>[] {char.class, int.class}, text.charAt(i), 0);
    }
    return dispatched;
  }

  private static TextFieldWidget findTextField(Screen screen) {
    TextFieldWidget first = null;
    for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
      for (Field field : type.getDeclaredFields()) {
        if (!TextFieldWidget.class.isAssignableFrom(field.getType())) {
          continue;
        }
        try {
          field.setAccessible(true);
          Object value = field.get(screen);
          if (!(value instanceof TextFieldWidget)) {
            continue;
          }
          TextFieldWidget box = (TextFieldWidget) value;
          if (!booleanField(box, "visible")) {
            continue;
          }
          if (box.isFocused()) {
            return box;
          }
          if (first == null) {
            first = box;
          }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
      }
    }
    return first;
  }

  private static boolean invokeScreen(
      Screen screen, String name, Class<?>[] parameterTypes, Object... args) {
    try {
      Method method = Screen.class.getDeclaredMethod(name, parameterTypes);
      method.setAccessible(true);
      Object result = method.invoke(screen, args);
      return !(result instanceof Boolean) || (Boolean) result;
    } catch (ReflectiveOperationException | RuntimeException e) {
      return false;
    }
  }

  @Override
  public boolean clickSlot(int slot, int button, String actionType) {
    MinecraftClient client = mc();
    if (!(client.currentScreen instanceof HandledScreen)) {
      return false;
    }
    HandledScreen screen = (HandledScreen) client.currentScreen;
    client.interactionManager.method_1224(
        screen.screenHandler.syncId, slot, button, itemAction(actionType), client.player);
    return true;
  }

  private static ItemAction itemAction(String type) {
    switch (type == null ? "" : type.toLowerCase(Locale.ROOT)) {
      case "quick_move":
        return ItemAction.QUICK_MOVE;
      case "swap":
        return ItemAction.SWAP;
      case "clone":
        return ItemAction.CLONE;
      case "throw":
        return ItemAction.THROW;
      case "quick_craft":
        return ItemAction.QUICK_CRAFT;
      case "pickup_all":
        return ItemAction.PICKUP_ALL;
      default:
        return ItemAction.PICKUP;
    }
  }

  @Override
  public void openChat(String mode) {
    boolean command = mode != null && mode.equalsIgnoreCase("command");
    onClientThread(() -> mc().setScreen(new ChatScreen(command ? "/" : "")));
  }

  @Override
  public boolean isScreenOpen(String screenId) {
    Screen screen = mc().currentScreen;
    if (screen == null) {
      return false;
    }
    if (screenId == null || screenId.isEmpty()) {
      return screen instanceof HandledScreen;
    }
    String name = screen.getClass().getSimpleName().toLowerCase(Locale.ROOT);
    switch (screenId) {
      case "inventory":
        return name.contains("inventoryscreen");
      case "chat":
        return screen instanceof ChatScreen;
      case "beacon":
        return name.contains("beacon");
      case "sign":
        return name.contains("signedit");
      case "chest":
        return name.contains("chest");
      case "crafting":
        return name.contains("crafting");
      case "furnace":
        return name.contains("furnace");
      default:
        return false;
    }
  }

  private static HandledScreen openScreen(String screenId) {
    Screen screen = mc().currentScreen;
    if (!(screen instanceof HandledScreen)) {
      throw new IllegalStateException("no container screen is open");
    }
    return (HandledScreen) screen;
  }

  @Override
  public int slotCount(String screenId) {
    try {
      return openScreen(screenId).screenHandler.slots.size();
    } catch (IllegalStateException e) {
      return 0;
    }
  }

  @Override
  public SlotInfo getSlot(int index, String screenId) {
    List<Slot> slots = openScreen(screenId).screenHandler.slots;
    if (index < 0 || index >= slots.size()) {
      throw new IllegalStateException(
          "slot index " + index + " out of range (0.." + (slots.size() - 1) + ")");
    }
    ItemStack stack = slots.get(index).getStack();
    if (stack == null || stack.isEmpty()) {
      return new SlotInfo(true, null, 0, null);
    }
    Identifier itemId = Item.REGISTRY.getIdentifier(stack.getItem());
    NbtCompound nbt = stack.getNbt();
    return new SlotInfo(
        false,
        LegacyFabricNbt.modernId(itemId == null ? "" : itemId.toString()),
        stack.getCount(),
        nbt == null ? null : LegacyFabricNbt.toMap(nbt));
  }


  @Override
  public BlockInfo getBlock(BlockPosition pos) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    BlockPos blockPos = new BlockPos(pos.x(), pos.y(), pos.z());
    if (!isChunkLoaded(pos.x() >> 4, pos.z() >> 4)) {
      return null;
    }
    BlockState state = client.world.getBlockState(blockPos);
    BlockEntity blockEntity = client.world.getBlockEntity(blockPos);
    Identifier blockId = Block.REGISTRY.getIdentifier(state.getBlock());
    return new BlockInfo(
        LegacyFabricNbt.modernId(blockId == null ? "minecraft:air" : blockId.toString()),
        blockEntity == null ? null : LegacyFabricNbt.toMap(blockEntity.toNbt(new NbtCompound())));
  }
  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos);
  }

  @Override
  public net.minecheck.platform.api.BlockInfo getServerBlock(
      net.minecheck.platform.api.BlockPosition pos, String dimension) {
    MinecraftServer server = mc().getServer();
    if (server == null) {
      return null;
    }
    LegacyFabricServerPlatform view = new LegacyFabricServerPlatform();
    view.setServer(server);
    return view.getBlock(pos, dimension);
  }


  @Override
  public Integer groundHeight(int x, int z) {
    MinecraftClient client = mc();
    if (client.world == null) {
      throw new IllegalStateException("not in a world");
    }
    if (!isChunkLoaded(x >> 4, z >> 4)) {
      return null;
    }
    return client.world.getTopPosition(new BlockPos(x, 0, z)).getY();
  }

  @Override
  public boolean isChunkLoaded(int chunkX, int chunkZ) {
    MinecraftClient client = mc();
    return client.world != null
        && client.world.getChunkProvider().getLoadedChunk(chunkX, chunkZ) != null;
  }


  @Override
  public void pinClientClock() {
    MinecraftClient client = mc();
    applyPendingWorldSettings(client);
    ClientWorld level = client.world;
    if (level == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld == null) {
      return;
    }
    long serverTime = overworld.getTimeOfDay();
    level.setTimeOfDay(serverTime);
  }

  private void applyPendingWorldSettings(MinecraftClient client) {
    CreateWorldOptions options = pendingWorldOptions;
    if (options == null) {
      return;
    }
    IntegratedServer server = client.getServer();
    if (server == null) {
      return;
    }
    pendingWorldOptions = null;
    net.minecraft.server.world.ServerWorld overworld = server.getWorld(0);
    if (overworld != null) {
      if (!options.mobSpawning()) {
        overworld.getGameRules().setGameRule("doMobSpawning", "false");
      }
      if (!options.daylightCycle()) {
        overworld.getGameRules().setGameRule("doDaylightCycle", "false");
      }
      if (!options.weatherCycle()) {
        overworld.getGameRules().setGameRule("doWeatherCycle", "false");
      }
    }
    server.setDifficulty(difficulty(options.difficulty()));
  }

  private static GameMode gameMode(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "survival":
        return GameMode.SURVIVAL;
      case "adventure":
        return GameMode.ADVENTURE;
      case "spectator":
        return GameMode.SPECTATOR;
      default:
        return GameMode.CREATIVE;
    }
  }

  private static Difficulty difficulty(String name) {
    switch (name == null ? "" : name.toLowerCase(Locale.ROOT)) {
      case "peaceful":
        return Difficulty.PEACEFUL;
      case "easy":
        return Difficulty.EASY;
      case "hard":
        return Difficulty.HARD;
      default:
        return Difficulty.NORMAL;
    }
  }

  private static volatile boolean renderTickDeltaPinned;

  private static volatile boolean renderTickDeltaUnavailable;

  @Override
  public void pinRenderTickDelta() {
    if (vanillaCameraRestored || renderTickDeltaPinned || renderTickDeltaUnavailable) {
      return;
    }
    try {
      for (Field field : MinecraftClient.class.getDeclaredFields()) {
        if (!field.getType().getSimpleName().equals("ClientTickTracker")) {
          continue;
        }
        field.setAccessible(true);
        Object tracker = field.get(mc());
        for (Field inner : tracker.getClass().getDeclaredFields()) {
          if (inner.getType() != float.class) {
            continue;
          }
          inner.setAccessible(true);
          inner.setFloat(tracker, 1.0f);
          renderTickDeltaPinned = true;
          LOG.info("Minecheck: pinned the render tick delta to 1");
          return;
        }
      }
      renderTickDeltaUnavailable = true;
      LOG.warning("Minecheck: no render tick tracker — captures keep the vanilla partial tick");
    } catch (ReflectiveOperationException | RuntimeException e) {
      renderTickDeltaUnavailable = true;
      LOG.log(Level.WARNING, "Minecheck: could not pin the render tick delta", e);
    }
  }

  @Override
  public void setVanillaCameraRestored(boolean restored) {
    vanillaCameraRestored = restored;
    if (restored) {
      LOG.warning(
          "Minecheck: restoreVanillaCamera is on — the camera/render path is left untouched and"
              + " every capture fails: "
              + ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
    }
  }

  @Override
  public void setViewWindow(ViewWindow window) {
    viewWindow = window;
  }

  @Override
  public void pumpViewWindow() {
    if (reloadTicksRemaining > 0) {
      reloadTicksRemaining--;
    }
    ViewWindow window = viewWindow;
    if (window == null || !window.visible()) {
      return;
    }
    if (viewWindowTicks++ % VIEW_WINDOW_TICK_INTERVAL != 0) {
      return;
    }
    try {
      Framebuffer framebuffer = mc().getFramebuffer();
      int width = framebuffer.textureWidth;
      int height = framebuffer.textureHeight;
      if (width <= 0 || height <= 0) {
        return;
      }
      window.offerFrame(readFramebuffer(), width, height);
    } catch (RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read a frame for the view window", e);
      window.close();
      viewWindow = null;
    }
  }

  @Override
  public void virtualKey(int glfwKey, boolean down) {
    String name = glfwKeyName(glfwKey);
    if (name == null) {
      return;
    }
    int code = Keyboard.getKeyIndex(name);
    if (code == Keyboard.KEY_NONE) {
      return;
    }
    onClientThread(() -> pressKeyCode(code, down));
  }


  private static int[] readFramebuffer() {
    Framebuffer framebuffer = mc().getFramebuffer();
    int width = framebuffer.textureWidth;
    int height = framebuffer.textureHeight;
    ByteBuffer buffer = org.lwjgl.BufferUtils.createByteBuffer(width * height * 4);
    int previous = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
    GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, framebuffer.fbo);
    try {
      GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
      GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
    } finally {
      GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, previous);
    }
    int[] argb = new int[width * height];
    for (int row = 0; row < height; row++) {
      int from = (height - 1 - row) * width * 4; // GL's origin is the bottom-left
      int to = row * width;
      for (int column = 0; column < width; column++) {
        int pixel = from + column * 4;
        argb[to + column] =
            (buffer.get(pixel + 3) & 0xFF) << 24
                | (buffer.get(pixel) & 0xFF) << 16
                | (buffer.get(pixel + 1) & 0xFF) << 8
                | (buffer.get(pixel + 2) & 0xFF);
      }
    }
    return argb;
  }

  @Override
  public void requestScreenshot(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, true));
  }

  @Override
  public void requestFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    onClientThread(() -> captureScreenshot(request, false));
  }

  @Override
  public void writeFrame(ScreenshotRequest request) {
    if (vanillaCameraRestored) {
      request.fail(ClientPlatform.SCREENSHOTS_UNAVAILABLE_VANILLA_CAMERA);
      return;
    }
    request.running();
    encodeFrame(
        request,
        new File(mc().runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath());
  }

  private void captureScreenshot(ScreenshotRequest request, boolean write) {
    MinecraftClient client = mc();
    boolean clearChat = !request.chatVisible() && client.world != null;
    if (clearChat && !request.prepared()) {
      client.inGameHud.getChatHud().clear(true);
      chatClearedAtFrame = DRAWN_FRAMES.get();
      request.markPrepared();
      request.retry("clearing chat before the capture");
      return;
    }
    if (clearChat && DRAWN_FRAMES.get() == chatClearedAtFrame) {
      request.retry("waiting for the first frame drawn after the chat was cleared");
      return;
    }
    Framebuffer framebuffer = client.getFramebuffer();
    int frameWidth = framebuffer.textureWidth;
    int frameHeight = framebuffer.textureHeight;
    if (frameWidth <= 0 || frameHeight <= 0) {
      request.fail("no client framebuffer — is the client in a world?");
      return;
    }
    if (frameWidth != request.frameWidth() || frameHeight != request.frameHeight()) {
      try {
        Display.setDisplayMode(new DisplayMode(request.frameWidth(), request.frameHeight()));
      } catch (org.lwjgl.LWJGLException e) {
        request.fail("could not resize the client window: " + e.getMessage());
        return;
      }
      request.retry(
          "the client window is "
              + frameWidth
              + "x"
              + frameHeight
              + ", not the "
              + request.frameWidth()
              + "x"
              + request.frameHeight()
              + " the screenshot profile pins it to");
      return;
    }

    int guiScale = new Window(client).getScaleFactor();
    int x = 0;
    int y = 0;
    int cropWidth = frameWidth;
    int cropHeight = frameHeight;
    if (request.hasRegion()) {
      long unit = request.unit().equals(ScreenshotRequest.UNIT_GUI) ? guiScale : 1;
      long left = (long) request.x() * unit;
      long top = (long) request.y() * unit;
      long right = left + (long) request.width() * unit;
      long bottom = top + (long) request.height() * unit;
      long fromX = Math.max(0, left);
      long fromY = Math.max(0, top);
      long toX = Math.min(frameWidth, right);
      long toY = Math.min(frameHeight, bottom);
      if (toX <= fromX || toY <= fromY) {
        request.fail(
            "region "
                + request.width()
                + "x"
                + request.height()
                + " at ("
                + request.x()
                + ", "
                + request.y()
                + ") "
                + request.unit()
                + " has no overlap with the "
                + frameWidth
                + "x"
                + frameHeight
                + " frame");
        return;
      }
      x = (int) fromX;
      y = (int) fromY;
      cropWidth = (int) (toX - fromX);
      cropHeight = (int) (toY - fromY);
    }

    int[] frame;
    try {
      frame = readFramebuffer();
    } catch (RuntimeException e) {
      request.fail("framebuffer read failed: " + e.getMessage());
      return;
    }
    if (screenshotRenderer == null) {
      screenshotRenderer = GL11.glGetString(GL11.GL_RENDERER);
    }
    request.running();
    if (!write) {
      readFrame(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale);
      return;
    }
    Path targetPath =
        new File(client.runDirectory, "screenshots")
            .toPath()
            .resolve(request.name() + ".png")
            .toAbsolutePath();
    writeScreenshot(request, frame, frameWidth, x, y, cropWidth, cropHeight, guiScale, targetPath);
  }

  private static void readFrame(
      ScreenshotRequest request,
      int[] source,
      int sourceWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * sourceWidth + sx];
              }
            }
            request.succeedFrame(outWidth, outHeight, pixels, Digests.sha256(pixels), guiScale);
          } catch (RuntimeException e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void encodeFrame(ScreenshotRequest request, Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            writePng(
                request,
                request.pixels(),
                request.outWidth(),
                request.outHeight(),
                target,
                request.guiScale());
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writeScreenshot(
      ScreenshotRequest request,
      int[] source,
      int frameWidth,
      int x,
      int y,
      int cropWidth,
      int cropHeight,
      int guiScale,
      Path target) {
    SCREENSHOT_WRITER.execute(
        () -> {
          try {
            int outWidth = Math.max(1, (int) Math.round(cropWidth * request.scale()));
            int outHeight = Math.max(1, (int) Math.round(cropHeight * request.scale()));
            int[] pixels = new int[outWidth * outHeight];
            int at = 0;
            for (int dy = 0; dy < outHeight; dy++) {
              int sy = y + (int) ((long) dy * cropHeight / outHeight);
              for (int dx = 0; dx < outWidth; dx++) {
                int sx = x + (int) ((long) dx * cropWidth / outWidth);
                pixels[at++] = source[sy * frameWidth + sx];
              }
            }
            writePng(request, pixels, outWidth, outHeight, target, guiScale);
          } catch (Exception e) {
            request.fail(
                "framebuffer read failed: "
                    + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
          }
        });
  }

  private static void writePng(
      ScreenshotRequest request, int[] pixels, int width, int height, Path target, int guiScale)
      throws java.io.IOException {
    java.awt.image.BufferedImage image =
        new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB);
    image.setRGB(0, 0, width, height, pixels, 0, width);
    Path directory = target.getParent();
    java.nio.file.Files.createDirectories(directory);
    Path tmp = directory.resolve(target.getFileName() + ".part");
    javax.imageio.ImageIO.write(image, "png", tmp.toFile());
    java.nio.file.Files.move(tmp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    byte[] bytes = java.nio.file.Files.readAllBytes(target);
    ScreenshotProfile.write(
        directory,
        request.frameWidth(),
        request.frameHeight(),
        request.guiScale(),
        request.scale(),
        request.chatVisible(),
        screenshotRenderer);
    request.succeed(target, width, height, bytes.length, Digests.sha256(bytes));
  }

  private static String glfwKeyName(int key) {
    if (key >= 'A' && key <= 'Z') {
      return String.valueOf((char) key);
    }
    if (key >= '0' && key <= '9') {
      return String.valueOf((char) key);
    }
    if (key >= 290 && key <= 301) {
      return "F" + (key - 289);
    }
    switch (key) {
      case 32:
        return "SPACE";
      case 256:
        return "ESCAPE";
      case 257:
        return "RETURN";
      case 258:
        return "TAB";
      case 259:
        return "BACK";
      case 261:
        return "DELETE";
      case 262:
        return "RIGHT";
      case 263:
        return "LEFT";
      case 264:
        return "DOWN";
      case 265:
        return "UP";
      case 340:
        return "LSHIFT";
      case 344:
        return "RSHIFT";
      case 341:
        return "LCONTROL";
      case 345:
        return "RCONTROL";
      default:
        return null;
    }
  }

  @Override
  public boolean isIntegratedServer() {
    return mc().isIntegratedServerRunning();
  }

}
//?}
