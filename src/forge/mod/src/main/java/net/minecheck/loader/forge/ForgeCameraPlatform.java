package net.minecheck.loader.forge;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecheck.common.camera.CameraController;
import net.minecheck.common.camera.CameraMode;
import net.minecheck.common.camera.CameraMovement;
import net.minecheck.common.camera.CameraPose;
import net.minecheck.common.config.CameraPolicy;
import net.minecheck.common.config.ConfigData;
import net.minecheck.common.config.JsonConfigManager;
import net.minecheck.platform.api.CameraPlatform;
import net.minecraft.client.Minecraft;
//? if 1.4.7 {
import cpw.mods.fml.common.Loader;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;
//?}
//? if 1.7.10 {
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.Loader;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.MathHelper;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Loader;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;
//?}
//? if 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Loader;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;
//?}
//? if 1.14.4 {
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.MultiPlayerLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.glfw.GLFW;
//?}
//? if 1.15.2 || 1.16.4 || 1.16.5 {
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.glfw.GLFW;
//?}
//? if 1.18.1 || 1.18.2 {
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.client.ClientRegistry;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.glfw.GLFW;
//?}
//? if 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 || 26.2 {
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.glfw.GLFW;
//?}
//? if 26.3 {
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.sdl.SDLKeyboard;
import org.lwjgl.sdl.SDLKeycode;
import org.lwjgl.sdl.SDLVideo;
//?}
/**
 * The camera on the Forge 1.7.10 side.
 *
 * <p>It owns the one camera entity, the key binding and the per-tick flight, and delegates every
 * decision about <em>where</em> the camera is to {@link CameraController} in {@code :common}, which
 * is where the flight model is tested. This class only reads keys, publishes a pose to the entity
 * and puts the entity in the level.
 *
 * <p>The camera is installed only when {@code cameraMode} names a mode; with {@code off} no binding
 * is registered and every method is inert.
 */
  /**
   * The client-only entity id, held by {@link MinecheckCameraEntity}: negative, so it cannot
   * collide with a server-assigned one. This line's id field is private, so the entity answers the
   * id itself.
   */
  /** Used when the config cannot be read at construction: the documented default speed. */
  /** The installed platform, for the scroll hook: a wheel notch has no per-instance hook. */
  /** Whether F4 was held last tick, for the polled toggle's rising edge. */
  /**
   * The rotation the player is held at while the camera steers: the last one the server saw, so the
   * body never turns and mouse look has somewhere to be measured from.
   */
  /**
   * One scroll notch while the human may steer: Ctrl+scroll changes the flight speed a notch at a
   * time and the caller cancels the event, so the hotbar does not also change. Returns whether the
   * scroll was the camera's.
   *
   * <p>Speed is human input like any other: in {@code fullControl} the mouse is not the human's, so
   * this answers {@code false} and the scroll falls through to vanilla unchanged.
   */
  /**
   * Nothing to register: 1.4.7 has no key-binding registry. The toggle is polled from the client
   * tick instead, so the F4 press has the same edge behaviour a binding would give it.
   */
  /** Applies the polled F4 toggle's rising edge. Called once per client tick. */
  /**
   * Whether the human's mouse and keys are the camera's this tick. The movement hook asks this to
   * keep the player idle, so it must answer the same way the flight does.
   */
    // Re-asserted every tick: vanilla computes the render camera from this field, and a respawn or
    // a dimension change may have pointed it somewhere else since the last tick.
  // ------------------------------------------------------------------ attach / detach
            // posY is the eye position on this line; the camera starts there.
    // Placed before the first publish so the old position is the camera's, not the origin: without
    // this the first rendered frame would interpolate the camera in from 0,0,0.
  /**
   * Publishes a pose to the entity: the old position is snapshotted first, because the renderer
   * interpolates between it and the new one. Vanilla does that at the start of an entity's tick;
   * this entity's tick is empty on purpose, so it is done here instead.
   */
  // ------------------------------------------------------------------ input
  /**
   * Whether the human's keys are the camera's this tick: only in {@code assist}, and only while
   * there is a window someone can be looking at — the game's own, visible and focused, or the run's
   * view window, whose keys are the human's by rule. A headless client has neither, so this is
   * false there by construction.
   */
  /**
   * Mouse look without touching what the server sees.
   *
   * <p>Vanilla has already turned the player by the time this runs (mouse deltas are applied during
   * a frame, not a tick), so the turn is read as a delta from the angle the player is held at,
   * added to the camera, and the player is put back before the tick that would send it. The body is
   * therefore always at the rotation the server last saw.
   */
        // Sprint has no key of its own before 1.7; Ctrl is what a human uses for it here.
//? if 1.4.7 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private boolean toggleHeld;

  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = Loader.instance().getConfigDir().toPath();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.currentScreen != null) {
      return false;
    }
    boolean control =
        Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {}

  static void pollToggle(boolean down) {
    ForgeCameraPlatform platform = current;
    if (platform == null) {
      return;
    }
    if (down && !platform.toggleHeld && platform.humanInputAllowed()) {
      platform.toggle();
    }
    platform.toggleHeld = down;
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getMinecraft().currentScreen == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.thePlayer == null || mc.theWorld == null || camera.worldObj != mc.theWorld) {
      detach();
      return;
    }
    mc.renderViewEntity = camera;
    steer(mc.thePlayer, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    EntityClientPlayerMP player = mc.thePlayer;
    WorldClient level = mc.theWorld;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(
            player.posX,
            player.posY,
            player.posZ,
            player.rotationYaw,
            player.rotationPitch);
    baseYaw = player.rotationYaw;
    basePitch = player.rotationPitch;
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setPosition(start.x(), start.y(), start.z());
    place(entity, start);
    level.spawnEntityInWorld(entity);
    mc.renderViewEntity = entity;
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.renderViewEntity == entity) {
        mc.renderViewEntity = mc.thePlayer;
      }
      entity.setDead();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.prevPosX = entity.posX;
    entity.prevPosY = entity.posY;
    entity.prevPosZ = entity.posZ;
    entity.setPosition(pose.x(), pose.y(), pose.z());
    entity.rotationYaw = pose.yaw();
    entity.rotationPitch = pose.pitch();
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    return Display.isVisible() && Display.isActive();
  }

  private void steer(EntityClientPlayerMP player, boolean allowed) {
    if (!allowed || mc().currentScreen != null) {
      baseYaw = player.rotationYaw;
      basePitch = player.rotationPitch;
      return;
    }
    float yawDelta = MathHelper.wrapAngleTo180_float(player.rotationYaw - (float) baseYaw);
    float pitchDelta = player.rotationPitch - (float) basePitch;
    player.rotationYaw = (float) baseYaw;
    player.rotationPitch = (float) basePitch;
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose pose = controller.pose();
    if (pose == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            pose.x(),
            pose.y(),
            pose.z(),
            MathHelper.wrapAngleTo180_float((float) pose.yaw() + yawDelta),
            MathHelper.clamp_float((float) pose.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.currentScreen != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.gameSettings.keyBindForward.pressed,
        mc.gameSettings.keyBindBack.pressed,
        mc.gameSettings.keyBindLeft.pressed,
        mc.gameSettings.keyBindRight.pressed,
        mc.gameSettings.keyBindJump.pressed,
        mc.gameSettings.keyBindSneak.pressed,
        Keyboard.isKeyDown(Keyboard.KEY_LCONTROL));
  }

  private static Minecraft mc() {
    return Minecraft.getMinecraft();
  }
}
//?}
//? if 1.7.10 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private KeyBinding toggleKey;
  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = Loader.instance().getConfigDir().toPath();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.currentScreen != null) {
      return false;
    }
    boolean control =
        Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {
    if (!mode.enabled() || toggleKey != null) {
      return;
    }
    toggleKey =
        new KeyBinding("key.minecheck.camera.toggle", Keyboard.KEY_F4, "key.categories.minecheck");
    ClientRegistry.registerKeyBinding(toggleKey);
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getMinecraft().currentScreen == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (toggleKey != null) {
      while (toggleKey.isPressed()) {
        if (allowed) {
          toggle();
        }
      }
    }
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.thePlayer == null || mc.theWorld == null || camera.worldObj != mc.theWorld) {
      detach();
      return;
    }
    mc.renderViewEntity = camera;
    steer(mc.thePlayer, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    EntityClientPlayerMP player = mc.thePlayer;
    WorldClient level = mc.theWorld;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(
            player.posX,
            player.posY,
            player.posZ,
            player.rotationYaw,
            player.rotationPitch);
    baseYaw = player.rotationYaw;
    basePitch = player.rotationPitch;
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setPosition(start.x(), start.y(), start.z());
    place(entity, start);
    level.spawnEntityInWorld(entity);
    mc.renderViewEntity = entity;
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.renderViewEntity == entity) {
        mc.renderViewEntity = mc.thePlayer;
      }
      entity.setDead();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.prevPosX = entity.posX;
    entity.prevPosY = entity.posY;
    entity.prevPosZ = entity.posZ;
    entity.setPosition(pose.x(), pose.y(), pose.z());
    entity.rotationYaw = pose.yaw();
    entity.rotationPitch = pose.pitch();
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    return Display.isVisible() && Display.isActive();
  }

  private void steer(EntityClientPlayerMP player, boolean allowed) {
    if (!allowed || mc().currentScreen != null) {
      baseYaw = player.rotationYaw;
      basePitch = player.rotationPitch;
      return;
    }
    float yawDelta = MathHelper.wrapAngleTo180_float(player.rotationYaw - (float) baseYaw);
    float pitchDelta = player.rotationPitch - (float) basePitch;
    player.rotationYaw = (float) baseYaw;
    player.rotationPitch = (float) basePitch;
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose pose = controller.pose();
    if (pose == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            pose.x(),
            pose.y(),
            pose.z(),
            MathHelper.wrapAngleTo180_float((float) pose.yaw() + yawDelta),
            MathHelper.clamp_float((float) pose.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.currentScreen != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.gameSettings.keyBindForward.getIsKeyPressed(),
        mc.gameSettings.keyBindBack.getIsKeyPressed(),
        mc.gameSettings.keyBindLeft.getIsKeyPressed(),
        mc.gameSettings.keyBindRight.getIsKeyPressed(),
        mc.gameSettings.keyBindJump.getIsKeyPressed(),
        mc.gameSettings.keyBindSneak.getIsKeyPressed(),
        mc.gameSettings.keyBindSprint.getIsKeyPressed());
  }

  private static Minecraft mc() {
    return Minecraft.getMinecraft();
  }
}
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private KeyBinding toggleKey;
  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = Loader.instance().getConfigDir().toPath();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.currentScreen != null) {
      return false;
    }
    boolean control =
        Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {
    if (!mode.enabled() || toggleKey != null) {
      return;
    }
    toggleKey =
        new KeyBinding("key.minecheck.camera.toggle", Keyboard.KEY_F4, "key.categories.minecheck");
    ClientRegistry.registerKeyBinding(toggleKey);
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getMinecraft().currentScreen == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (toggleKey != null) {
      while (toggleKey.isPressed()) {
        if (allowed) {
          toggle();
        }
      }
    }
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.thePlayer == null || mc.theWorld == null || camera.worldObj != mc.theWorld) {
      detach();
      return;
    }
    mc.setRenderViewEntity(camera);
    steer(mc.thePlayer, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    EntityPlayerSP player = mc.thePlayer;
    WorldClient level = mc.theWorld;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(
            player.posX,
            player.posY,
            player.posZ,
            player.rotationYaw,
            player.rotationPitch);
    baseYaw = player.rotationYaw;
    basePitch = player.rotationPitch;
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setPosition(start.x(), start.y(), start.z());
    place(entity, start);
    level.spawnEntityInWorld(entity);
    mc.setRenderViewEntity(entity);
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.getRenderViewEntity() == entity) {
        mc.setRenderViewEntity(mc.thePlayer);
      }
      entity.setDead();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.prevPosX = entity.posX;
    entity.prevPosY = entity.posY;
    entity.prevPosZ = entity.posZ;
    entity.setPosition(pose.x(), pose.y(), pose.z());
    entity.rotationYaw = pose.yaw();
    entity.rotationPitch = pose.pitch();
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    return Display.isVisible() && Display.isActive();
  }

  private void steer(EntityPlayerSP player, boolean allowed) {
    if (!allowed || mc().currentScreen != null) {
      baseYaw = player.rotationYaw;
      basePitch = player.rotationPitch;
      return;
    }
    float yawDelta = MathHelper.wrapAngleTo180_float(player.rotationYaw - (float) baseYaw);
    float pitchDelta = player.rotationPitch - (float) basePitch;
    player.rotationYaw = (float) baseYaw;
    player.rotationPitch = (float) basePitch;
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose pose = controller.pose();
    if (pose == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            pose.x(),
            pose.y(),
            pose.z(),
            MathHelper.wrapAngleTo180_float((float) pose.yaw() + yawDelta),
            MathHelper.clamp_float((float) pose.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.currentScreen != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.gameSettings.keyBindForward.isKeyDown(),
        mc.gameSettings.keyBindBack.isKeyDown(),
        mc.gameSettings.keyBindLeft.isKeyDown(),
        mc.gameSettings.keyBindRight.isKeyDown(),
        mc.gameSettings.keyBindJump.isKeyDown(),
        mc.gameSettings.keyBindSneak.isKeyDown(),
        mc.gameSettings.keyBindSprint.isKeyDown());
  }

  private static Minecraft mc() {
    return Minecraft.getMinecraft();
  }
}
//?}
//? if 1.9 || 1.9.4 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private KeyBinding toggleKey;
  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = Loader.instance().getConfigDir().toPath();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.currentScreen != null) {
      return false;
    }
    boolean control =
        Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {
    if (!mode.enabled() || toggleKey != null) {
      return;
    }
    toggleKey =
        new KeyBinding("key.minecheck.camera.toggle", Keyboard.KEY_F4, "key.categories.minecheck");
    ClientRegistry.registerKeyBinding(toggleKey);
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getMinecraft().currentScreen == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (toggleKey != null) {
      while (toggleKey.isPressed()) {
        if (allowed) {
          toggle();
        }
      }
    }
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.thePlayer == null || mc.theWorld == null || camera.worldObj != mc.theWorld) {
      detach();
      return;
    }
    mc.setRenderViewEntity(camera);
    steer(mc.thePlayer, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    EntityPlayerSP player = mc.thePlayer;
    WorldClient level = mc.theWorld;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(
            player.posX,
            player.posY,
            player.posZ,
            player.rotationYaw,
            player.rotationPitch);
    baseYaw = player.rotationYaw;
    basePitch = player.rotationPitch;
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setPosition(start.x(), start.y(), start.z());
    place(entity, start);
    level.spawnEntityInWorld(entity);
    mc.setRenderViewEntity(entity);
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.getRenderViewEntity() == entity) {
        mc.setRenderViewEntity(mc.thePlayer);
      }
      entity.setDead();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.prevPosX = entity.posX;
    entity.prevPosY = entity.posY;
    entity.prevPosZ = entity.posZ;
    entity.setPosition(pose.x(), pose.y(), pose.z());
    entity.rotationYaw = pose.yaw();
    entity.rotationPitch = pose.pitch();
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    return Display.isVisible() && Display.isActive();
  }

  private void steer(EntityPlayerSP player, boolean allowed) {
    if (!allowed || mc().currentScreen != null) {
      baseYaw = player.rotationYaw;
      basePitch = player.rotationPitch;
      return;
    }
    float yawDelta = MathHelper.wrapDegrees(player.rotationYaw - (float) baseYaw);
    float pitchDelta = player.rotationPitch - (float) basePitch;
    player.rotationYaw = (float) baseYaw;
    player.rotationPitch = (float) basePitch;
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose pose = controller.pose();
    if (pose == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            pose.x(),
            pose.y(),
            pose.z(),
            MathHelper.wrapDegrees((float) pose.yaw() + yawDelta),
            MathHelper.clamp_float((float) pose.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.currentScreen != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.gameSettings.keyBindForward.isKeyDown(),
        mc.gameSettings.keyBindBack.isKeyDown(),
        mc.gameSettings.keyBindLeft.isKeyDown(),
        mc.gameSettings.keyBindRight.isKeyDown(),
        mc.gameSettings.keyBindJump.isKeyDown(),
        mc.gameSettings.keyBindSneak.isKeyDown(),
        mc.gameSettings.keyBindSprint.isKeyDown());
  }

  private static Minecraft mc() {
    return Minecraft.getMinecraft();
  }
}
//?}
//? if 1.10.2 || 1.11 || 1.11.2 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private KeyBinding toggleKey;
  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = Loader.instance().getConfigDir().toPath();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.currentScreen != null) {
      return false;
    }
    boolean control =
        Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {
    if (!mode.enabled() || toggleKey != null) {
      return;
    }
    toggleKey =
        new KeyBinding("key.minecheck.camera.toggle", Keyboard.KEY_F4, "key.categories.minecheck");
    ClientRegistry.registerKeyBinding(toggleKey);
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getMinecraft().currentScreen == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (toggleKey != null) {
      while (toggleKey.isPressed()) {
        if (allowed) {
          toggle();
        }
      }
    }
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.player == null || mc.world == null || camera.world != mc.world) {
      detach();
      return;
    }
    mc.setRenderViewEntity(camera);
    steer(mc.player, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    EntityPlayerSP player = mc.player;
    WorldClient level = mc.world;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(
            player.posX,
            player.posY,
            player.posZ,
            player.rotationYaw,
            player.rotationPitch);
    baseYaw = player.rotationYaw;
    basePitch = player.rotationPitch;
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setPosition(start.x(), start.y(), start.z());
    place(entity, start);
    level.spawnEntity(entity);
    mc.setRenderViewEntity(entity);
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.getRenderViewEntity() == entity) {
        mc.setRenderViewEntity(mc.player);
      }
      entity.setDead();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.prevPosX = entity.posX;
    entity.prevPosY = entity.posY;
    entity.prevPosZ = entity.posZ;
    entity.setPosition(pose.x(), pose.y(), pose.z());
    entity.rotationYaw = pose.yaw();
    entity.rotationPitch = pose.pitch();
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    return Display.isVisible() && Display.isActive();
  }

  private void steer(EntityPlayerSP player, boolean allowed) {
    if (!allowed || mc().currentScreen != null) {
      baseYaw = player.rotationYaw;
      basePitch = player.rotationPitch;
      return;
    }
    float yawDelta = MathHelper.wrapDegrees(player.rotationYaw - (float) baseYaw);
    float pitchDelta = player.rotationPitch - (float) basePitch;
    player.rotationYaw = (float) baseYaw;
    player.rotationPitch = (float) basePitch;
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose pose = controller.pose();
    if (pose == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            pose.x(),
            pose.y(),
            pose.z(),
            MathHelper.wrapDegrees((float) pose.yaw() + yawDelta),
            MathHelper.clamp((float) pose.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.currentScreen != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.gameSettings.keyBindForward.isKeyDown(),
        mc.gameSettings.keyBindBack.isKeyDown(),
        mc.gameSettings.keyBindLeft.isKeyDown(),
        mc.gameSettings.keyBindRight.isKeyDown(),
        mc.gameSettings.keyBindJump.isKeyDown(),
        mc.gameSettings.keyBindSneak.isKeyDown(),
        mc.gameSettings.keyBindSprint.isKeyDown());
  }

  private static Minecraft mc() {
    return Minecraft.getMinecraft();
  }
}
//?}
//? if 1.12 || 1.12.2 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private KeyBinding toggleKey;
  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = Loader.instance().getConfigDir().toPath();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.currentScreen != null) {
      return false;
    }
    boolean control =
        Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {
    if (!mode.enabled() || toggleKey != null) {
      return;
    }
    toggleKey =
        new KeyBinding("key.minecheck.camera.toggle", Keyboard.KEY_F4, "key.categories.minecheck");
    ClientRegistry.registerKeyBinding(toggleKey);
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getMinecraft().currentScreen == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (toggleKey != null) {
      while (toggleKey.isPressed()) {
        if (allowed) {
          toggle();
        }
      }
    }
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.player == null || mc.world == null || camera.world != mc.world) {
      detach();
      return;
    }
    mc.setRenderViewEntity(camera);
    steer(mc.player, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    EntityPlayerSP player = mc.player;
    WorldClient level = mc.world;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(
            player.posX,
            player.posY + player.getEyeHeight(),
            player.posZ,
            player.rotationYaw,
            player.rotationPitch);
    baseYaw = player.rotationYaw;
    basePitch = player.rotationPitch;
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setEntityId(CAMERA_ENTITY_ID);
    entity.setPosition(start.x(), start.y(), start.z());
    place(entity, start);
    level.spawnEntity(entity);
    mc.setRenderViewEntity(entity);
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.getRenderViewEntity() == entity) {
        mc.setRenderViewEntity(mc.player);
      }
      entity.setDead();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.prevPosX = entity.posX;
    entity.prevPosY = entity.posY;
    entity.prevPosZ = entity.posZ;
    entity.setPosition(pose.x(), pose.y(), pose.z());
    entity.rotationYaw = pose.yaw();
    entity.rotationPitch = pose.pitch();
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    return Display.isVisible() && Display.isActive();
  }

  private void steer(EntityPlayerSP player, boolean allowed) {
    if (!allowed || mc().currentScreen != null) {
      baseYaw = player.rotationYaw;
      basePitch = player.rotationPitch;
      return;
    }
    float yawDelta = MathHelper.wrapDegrees(player.rotationYaw - (float) baseYaw);
    float pitchDelta = player.rotationPitch - (float) basePitch;
    player.rotationYaw = (float) baseYaw;
    player.rotationPitch = (float) basePitch;
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose pose = controller.pose();
    if (pose == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            pose.x(),
            pose.y(),
            pose.z(),
            MathHelper.wrapDegrees((float) pose.yaw() + yawDelta),
            MathHelper.clamp((float) pose.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.currentScreen != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.gameSettings.keyBindForward.isKeyDown(),
        mc.gameSettings.keyBindBack.isKeyDown(),
        mc.gameSettings.keyBindLeft.isKeyDown(),
        mc.gameSettings.keyBindRight.isKeyDown(),
        mc.gameSettings.keyBindJump.isKeyDown(),
        mc.gameSettings.keyBindSneak.isKeyDown(),
        mc.gameSettings.keyBindSprint.isKeyDown());
  }

  private static Minecraft mc() {
    return Minecraft.getMinecraft();
  }
}
//?}
//? if 1.14.4 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private KeyMapping toggleKey;
  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = FMLPaths.CONFIGDIR.get();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.screen != null) {
      return false;
    }
    long handle = mc.window.getWindow();
    boolean control =
        GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {
    if (!mode.enabled() || toggleKey != null) {
      return;
    }
    toggleKey =
        new KeyMapping("key.minecheck.camera.toggle", GLFW.GLFW_KEY_F4, "key.categories.minecheck");
    ClientRegistry.registerKeyBinding(toggleKey);
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getInstance().screen == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (toggleKey != null) {
      while (toggleKey.consumeClick()) {
        if (allowed) {
          toggle();
        }
      }
    }
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.player == null || mc.level == null || camera.level != mc.level) {
      detach();
      return;
    }
    mc.cameraEntity = camera;
    steer(mc.player, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    LocalPlayer player = mc.player;
    MultiPlayerLevel level = mc.level;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(
            player.x, player.y + player.getEyeHeight(), player.z, player.yRot, player.xRot);
    baseYaw = player.yRot;
    basePitch = player.xRot;
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setId(CAMERA_ENTITY_ID);
    entity.setPos(start.x(), start.y(), start.z());
    place(entity, start);
    level.addFreshEntity(entity);
    mc.cameraEntity = entity;
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.cameraEntity == entity) {
        mc.cameraEntity = mc.player;
      }
      entity.remove();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.xo = entity.x;
    entity.yo = entity.y;
    entity.zo = entity.z;
    entity.setPos(pose.x(), pose.y(), pose.z());
    entity.yRot = pose.yaw();
    entity.xRot = pose.pitch();
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    long handle = mc().window.getWindow();
    return GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_VISIBLE) == GLFW.GLFW_TRUE
        && GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
  }

  private void steer(LocalPlayer player, boolean allowed) {
    if (!allowed || mc().screen != null) {
      baseYaw = player.yRot;
      basePitch = player.xRot;
      return;
    }
    float yawDelta = Mth.wrapDegrees(player.yRot - (float) baseYaw);
    float pitchDelta = player.xRot - (float) basePitch;
    player.yRot = (float) baseYaw;
    player.xRot = (float) basePitch;
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose current = controller.pose();
    if (current == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            current.x(),
            current.y(),
            current.z(),
            Mth.wrapDegrees((float) current.yaw() + yawDelta),
            Mth.clamp((float) current.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.screen != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.options.keyUp.isDown(),
        mc.options.keyDown.isDown(),
        mc.options.keyLeft.isDown(),
        mc.options.keyRight.isDown(),
        mc.options.keyJump.isDown(),
        mc.options.keySneak.isDown(),
        mc.options.keySprint.isDown());
  }

  private static Minecraft mc() {
    return Minecraft.getInstance();
  }
}
//?}
//? if 1.15.2 || 1.16.4 || 1.16.5 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private KeyMapping toggleKey;
  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = FMLPaths.CONFIGDIR.get();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.screen != null) {
      return false;
    }
    long handle = mc.getWindow().getWindow();
    boolean control =
        GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {
    if (!mode.enabled() || toggleKey != null) {
      return;
    }
    toggleKey =
        new KeyMapping("key.minecheck.camera.toggle", GLFW.GLFW_KEY_F4, "key.categories.minecheck");
    ClientRegistry.registerKeyBinding(toggleKey);
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getInstance().screen == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (toggleKey != null) {
      while (toggleKey.consumeClick()) {
        if (allowed) {
          toggle();
        }
      }
    }
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.player == null || mc.level == null || camera.level != mc.level) {
      detach();
      return;
    }
    mc.cameraEntity = camera;
    steer(mc.player, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    LocalPlayer player = mc.player;
    ClientLevel level = mc.level;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(player.getX(), player.getEyeY(), player.getZ(), player.yRot, player.xRot);
    baseYaw = player.yRot;
    basePitch = player.xRot;
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setId(CAMERA_ENTITY_ID);
    entity.setPos(start.x(), start.y(), start.z());
    place(entity, start);
    level.addFreshEntity(entity);
    mc.cameraEntity = entity;
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.cameraEntity == entity) {
        mc.cameraEntity = mc.player;
      }
      entity.remove();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.xo = entity.getX();
    entity.yo = entity.getY();
    entity.zo = entity.getZ();
    entity.setPos(pose.x(), pose.y(), pose.z());
    entity.yRot = pose.yaw();
    entity.xRot = pose.pitch();
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    long handle = mc().getWindow().getWindow();
    return GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_VISIBLE) == GLFW.GLFW_TRUE
        && GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
  }

  private void steer(LocalPlayer player, boolean allowed) {
    if (!allowed || mc().screen != null) {
      baseYaw = player.yRot;
      basePitch = player.xRot;
      return;
    }
    float yawDelta = Mth.wrapDegrees(player.yRot - (float) baseYaw);
    float pitchDelta = player.xRot - (float) basePitch;
    player.yRot = (float) baseYaw;
    player.xRot = (float) basePitch;
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose current = controller.pose();
    if (current == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            current.x(),
            current.y(),
            current.z(),
            Mth.wrapDegrees((float) current.yaw() + yawDelta),
            Mth.clamp((float) current.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.screen != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.options.keyUp.isDown(),
        mc.options.keyDown.isDown(),
        mc.options.keyLeft.isDown(),
        mc.options.keyRight.isDown(),
        mc.options.keyJump.isDown(),
        mc.options.keyShift.isDown(),
        mc.options.keySprint.isDown());
  }

  private static Minecraft mc() {
    return Minecraft.getInstance();
  }
}
//?}
//? if 1.18.1 || 1.18.2 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private KeyMapping toggleKey;
  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = FMLPaths.CONFIGDIR.get();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.screen != null) {
      return false;
    }
    long handle = mc.getWindow().getWindow();
    boolean control =
        GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {
    if (!mode.enabled() || toggleKey != null) {
      return;
    }
    toggleKey =
        new KeyMapping(
            "key.minecheck.camera.toggle",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F4,
            "key.categories.minecheck");
    ClientRegistry.registerKeyBinding(toggleKey);
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getInstance().screen == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (toggleKey != null) {
      while (toggleKey.consumeClick()) {
        if (allowed) {
          toggle();
        }
      }
    }
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.player == null || mc.level == null || camera.level != mc.level) {
      detach();
      return;
    }
    mc.cameraEntity = camera;
    steer(mc.player, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    LocalPlayer player = mc.player;
    ClientLevel level = mc.level;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(
            player.getX(), player.getEyeY(), player.getZ(), player.getYRot(), player.getXRot());
    baseYaw = player.getYRot();
    basePitch = player.getXRot();
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setId(CAMERA_ENTITY_ID);
    entity.setPos(start.x(), start.y(), start.z());
    place(entity, start);
    level.addFreshEntity(entity);
    mc.cameraEntity = entity;
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.cameraEntity == entity) {
        mc.cameraEntity = mc.player;
      }
      entity.discard();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.xo = entity.getX();
    entity.yo = entity.getY();
    entity.zo = entity.getZ();
    entity.setPos(pose.x(), pose.y(), pose.z());
    entity.setYRot(pose.yaw());
    entity.setXRot(pose.pitch());
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    long handle = mc().getWindow().getWindow();
    return GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_VISIBLE) == GLFW.GLFW_TRUE
        && GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
  }

  private void steer(LocalPlayer player, boolean allowed) {
    if (!allowed || mc().screen != null) {
      baseYaw = player.getYRot();
      basePitch = player.getXRot();
      return;
    }
    float yawDelta = Mth.wrapDegrees(player.getYRot() - (float) baseYaw);
    float pitchDelta = player.getXRot() - (float) basePitch;
    player.setYRot((float) baseYaw);
    player.setXRot((float) basePitch);
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose current = controller.pose();
    if (current == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            current.x(),
            current.y(),
            current.z(),
            Mth.wrapDegrees((float) current.yaw() + yawDelta),
            Mth.clamp((float) current.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.screen != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.options.keyUp.isDown(),
        mc.options.keyDown.isDown(),
        mc.options.keyLeft.isDown(),
        mc.options.keyRight.isDown(),
        mc.options.keyJump.isDown(),
        mc.options.keyShift.isDown(),
        mc.options.keySprint.isDown());
  }

  private static Minecraft mc() {
    return Minecraft.getInstance();
  }
}
//?}
//? if 1.19 || 1.19.2 || 1.19.3 || 1.19.4 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private KeyMapping toggleKey;
  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = FMLPaths.CONFIGDIR.get();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.screen != null) {
      return false;
    }
    long handle = mc.getWindow().getWindow();
    boolean control =
        GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {
    if (!mode.enabled() || toggleKey != null) {
      return;
    }
    toggleKey =
        new KeyMapping(
            "key.minecheck.camera.toggle",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F4,
            "key.categories.minecheck");
  }

  public void registerBindings(RegisterKeyMappingsEvent event) {
    registerBindings();
    if (toggleKey != null) {
      event.register(toggleKey);
    }
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getInstance().screen == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (toggleKey != null) {
      while (toggleKey.consumeClick()) {
        if (allowed) {
          toggle();
        }
      }
    }
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.player == null || mc.level == null || camera.level != mc.level) {
      detach();
      return;
    }
    mc.cameraEntity = camera;
    steer(mc.player, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    LocalPlayer player = mc.player;
    ClientLevel level = mc.level;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(
            player.getX(), player.getEyeY(), player.getZ(), player.getYRot(), player.getXRot());
    baseYaw = player.getYRot();
    basePitch = player.getXRot();
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setId(CAMERA_ENTITY_ID);
    entity.setPos(start.x(), start.y(), start.z());
    place(entity, start);
    level.addFreshEntity(entity);
    mc.cameraEntity = entity;
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.cameraEntity == entity) {
        mc.cameraEntity = mc.player;
      }
      entity.discard();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.xo = entity.getX();
    entity.yo = entity.getY();
    entity.zo = entity.getZ();
    entity.setPos(pose.x(), pose.y(), pose.z());
    entity.setYRot(pose.yaw());
    entity.setXRot(pose.pitch());
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    long handle = mc().getWindow().getWindow();
    return GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_VISIBLE) == GLFW.GLFW_TRUE
        && GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
  }

  private void steer(LocalPlayer player, boolean allowed) {
    if (!allowed || mc().screen != null) {
      baseYaw = player.getYRot();
      basePitch = player.getXRot();
      return;
    }
    float yawDelta = Mth.wrapDegrees(player.getYRot() - (float) baseYaw);
    float pitchDelta = player.getXRot() - (float) basePitch;
    player.setYRot((float) baseYaw);
    player.setXRot((float) basePitch);
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose current = controller.pose();
    if (current == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            current.x(),
            current.y(),
            current.z(),
            Mth.wrapDegrees((float) current.yaw() + yawDelta),
            Mth.clamp((float) current.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.screen != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.options.keyUp.isDown(),
        mc.options.keyDown.isDown(),
        mc.options.keyLeft.isDown(),
        mc.options.keyRight.isDown(),
        mc.options.keyJump.isDown(),
        mc.options.keyShift.isDown(),
        mc.options.keySprint.isDown());
  }

  private static Minecraft mc() {
    return Minecraft.getInstance();
  }
}
//?}
//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private KeyMapping toggleKey;
  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = FMLPaths.CONFIGDIR.get();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.screen != null) {
      return false;
    }
    long handle = mc.getWindow().getWindow();
    boolean control =
        GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {
    if (!mode.enabled() || toggleKey != null) {
      return;
    }
    toggleKey =
        new KeyMapping(
            "key.minecheck.camera.toggle",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F4,
            "key.categories.minecheck");
  }

  public void registerBindings(RegisterKeyMappingsEvent event) {
    registerBindings();
    if (toggleKey != null) {
      event.register(toggleKey);
    }
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getInstance().screen == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (toggleKey != null) {
      while (toggleKey.consumeClick()) {
        if (allowed) {
          toggle();
        }
      }
    }
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.player == null || mc.level == null || camera.level() != mc.level) {
      detach();
      return;
    }
    mc.cameraEntity = camera;
    steer(mc.player, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    LocalPlayer player = mc.player;
    ClientLevel level = mc.level;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(
            player.getX(), player.getEyeY(), player.getZ(), player.getYRot(), player.getXRot());
    baseYaw = player.getYRot();
    basePitch = player.getXRot();
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setId(CAMERA_ENTITY_ID);
    entity.setPos(start.x(), start.y(), start.z());
    place(entity, start);
    level.addFreshEntity(entity);
    mc.cameraEntity = entity;
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.cameraEntity == entity) {
        mc.cameraEntity = mc.player;
      }
      entity.discard();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.xo = entity.getX();
    entity.yo = entity.getY();
    entity.zo = entity.getZ();
    entity.setPos(pose.x(), pose.y(), pose.z());
    entity.setYRot(pose.yaw());
    entity.setXRot(pose.pitch());
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    long handle = mc().getWindow().getWindow();
    return GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_VISIBLE) == GLFW.GLFW_TRUE
        && GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
  }

  private void steer(LocalPlayer player, boolean allowed) {
    if (!allowed || mc().screen != null) {
      baseYaw = player.getYRot();
      basePitch = player.getXRot();
      return;
    }
    float yawDelta = Mth.wrapDegrees(player.getYRot() - (float) baseYaw);
    float pitchDelta = player.getXRot() - (float) basePitch;
    player.setYRot((float) baseYaw);
    player.setXRot((float) basePitch);
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose current = controller.pose();
    if (current == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            current.x(),
            current.y(),
            current.z(),
            Mth.wrapDegrees((float) current.yaw() + yawDelta),
            Mth.clamp((float) current.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.screen != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.options.keyUp.isDown(),
        mc.options.keyDown.isDown(),
        mc.options.keyLeft.isDown(),
        mc.options.keyRight.isDown(),
        mc.options.keyJump.isDown(),
        mc.options.keyShift.isDown(),
        mc.options.keySprint.isDown());
  }

  private static Minecraft mc() {
    return Minecraft.getInstance();
  }
}
//?}
//? if 1.21.10 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private KeyMapping toggleKey;
  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = FMLPaths.CONFIGDIR.get();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.screen != null) {
      return false;
    }
    long handle =     mc.getWindow().handle();
    boolean control =
        GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {
    if (!mode.enabled() || toggleKey != null) {
      return;
    }
    toggleKey =
        new KeyMapping(
            "key.minecheck.camera.toggle",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F4,
            net.minecraft.client.KeyMapping.Category.register(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                    "minecheck", "camera")));
  }

  public void registerBindings(RegisterKeyMappingsEvent event) {
    registerBindings();
    if (toggleKey != null) {
      event.register(toggleKey);
    }
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getInstance().screen == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (toggleKey != null) {
      while (toggleKey.consumeClick()) {
        if (allowed) {
          toggle();
        }
      }
    }
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.player == null || mc.level == null || camera.level() != mc.level) {
      detach();
      return;
    }
    mc.setCameraEntity(camera);
    steer(mc.player, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    LocalPlayer player = mc.player;
    ClientLevel level = mc.level;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(
            player.getX(), player.getEyeY(), player.getZ(), player.getYRot(), player.getXRot());
    baseYaw = player.getYRot();
    basePitch = player.getXRot();
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setId(CAMERA_ENTITY_ID);
    entity.setPos(start.x(), start.y(), start.z());
    place(entity, start);
    level.addFreshEntity(entity);
    mc.setCameraEntity(entity);
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.getCameraEntity() == entity) {
        mc.setCameraEntity(mc.player);
      }
      entity.discard();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.xo = entity.getX();
    entity.yo = entity.getY();
    entity.zo = entity.getZ();
    entity.setPos(pose.x(), pose.y(), pose.z());
    entity.setYRot(pose.yaw());
    entity.setXRot(pose.pitch());
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    long handle =     mc().getWindow().handle();
    return GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_VISIBLE) == GLFW.GLFW_TRUE
        && GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
  }

  private void steer(LocalPlayer player, boolean allowed) {
    if (!allowed || mc().screen != null) {
      baseYaw = player.getYRot();
      basePitch = player.getXRot();
      return;
    }
    float yawDelta = Mth.wrapDegrees(player.getYRot() - (float) baseYaw);
    float pitchDelta = player.getXRot() - (float) basePitch;
    player.setYRot((float) baseYaw);
    player.setXRot((float) basePitch);
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose current = controller.pose();
    if (current == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            current.x(),
            current.y(),
            current.z(),
            Mth.wrapDegrees((float) current.yaw() + yawDelta),
            Mth.clamp((float) current.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.screen != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.options.keyUp.isDown(),
        mc.options.keyDown.isDown(),
        mc.options.keyLeft.isDown(),
        mc.options.keyRight.isDown(),
        mc.options.keyJump.isDown(),
        mc.options.keyShift.isDown(),
        mc.options.keySprint.isDown());
  }

  private static Minecraft mc() {
    return Minecraft.getInstance();
  }
}
//?}
//? if 26.1 || 26.1.1 || 26.1.2 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private KeyMapping toggleKey;
  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = FMLPaths.CONFIGDIR.get();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.screen != null) {
      return false;
    }
    long handle =     mc.getWindow().handle();
    boolean control =
        GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {
    if (!mode.enabled() || toggleKey != null) {
      return;
    }
    toggleKey =
        new KeyMapping(
            "key.minecheck.camera.toggle",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F4,
            net.minecraft.client.KeyMapping.Category.register(
                net.minecraft.resources.Identifier.fromNamespaceAndPath(
                    "minecheck", "camera")));
  }

  public void registerBindings(RegisterKeyMappingsEvent event) {
    registerBindings();
    if (toggleKey != null) {
      event.register(toggleKey);
    }
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getInstance().screen == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (toggleKey != null) {
      while (toggleKey.consumeClick()) {
        if (allowed) {
          toggle();
        }
      }
    }
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.player == null || mc.level == null || camera.level() != mc.level) {
      detach();
      return;
    }
    mc.setCameraEntity(camera);
    steer(mc.player, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    LocalPlayer player = mc.player;
    ClientLevel level = mc.level;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(
            player.getX(), player.getEyeY(), player.getZ(), player.getYRot(), player.getXRot());
    baseYaw = player.getYRot();
    basePitch = player.getXRot();
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setId(CAMERA_ENTITY_ID);
    entity.setPos(start.x(), start.y(), start.z());
    place(entity, start);
    level.addFreshEntity(entity);
    mc.setCameraEntity(entity);
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.getCameraEntity() == entity) {
        mc.setCameraEntity(mc.player);
      }
      entity.discard();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.xo = entity.getX();
    entity.yo = entity.getY();
    entity.zo = entity.getZ();
    entity.setPos(pose.x(), pose.y(), pose.z());
    entity.setYRot(pose.yaw());
    entity.setXRot(pose.pitch());
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    long handle =     mc().getWindow().handle();
    return GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_VISIBLE) == GLFW.GLFW_TRUE
        && GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
  }

  private void steer(LocalPlayer player, boolean allowed) {
    if (!allowed || mc().screen != null) {
      baseYaw = player.getYRot();
      basePitch = player.getXRot();
      return;
    }
    float yawDelta = Mth.wrapDegrees(player.getYRot() - (float) baseYaw);
    float pitchDelta = player.getXRot() - (float) basePitch;
    player.setYRot((float) baseYaw);
    player.setXRot((float) basePitch);
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose current = controller.pose();
    if (current == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            current.x(),
            current.y(),
            current.z(),
            Mth.wrapDegrees((float) current.yaw() + yawDelta),
            Mth.clamp((float) current.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.screen != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.options.keyUp.isDown(),
        mc.options.keyDown.isDown(),
        mc.options.keyLeft.isDown(),
        mc.options.keyRight.isDown(),
        mc.options.keyJump.isDown(),
        mc.options.keyShift.isDown(),
        mc.options.keySprint.isDown());
  }

  private static Minecraft mc() {
    return Minecraft.getInstance();
  }
}
//?}
//? if 26.2 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private KeyMapping toggleKey;
  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = FMLPaths.CONFIGDIR.get();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.gui.screen() != null) {
      return false;
    }
    long handle =     mc.getWindow().handle();
    boolean control =
        GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {
    if (!mode.enabled() || toggleKey != null) {
      return;
    }
    toggleKey =
        new KeyMapping(
            "key.minecheck.camera.toggle",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F4,
            net.minecraft.client.KeyMapping.Category.register(
                net.minecraft.resources.Identifier.fromNamespaceAndPath(
                    "minecheck", "camera")));
  }

  public void registerBindings(RegisterKeyMappingsEvent event) {
    registerBindings();
    if (toggleKey != null) {
      event.register(toggleKey);
    }
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getInstance().gui.screen() == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (toggleKey != null) {
      while (toggleKey.consumeClick()) {
        if (allowed) {
          toggle();
        }
      }
    }
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.player == null || mc.level == null || camera.level() != mc.level) {
      detach();
      return;
    }
    mc.setCameraEntity(camera);
    steer(mc.player, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    LocalPlayer player = mc.player;
    ClientLevel level = mc.level;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(
            player.getX(), player.getEyeY(), player.getZ(), player.getYRot(), player.getXRot());
    baseYaw = player.getYRot();
    basePitch = player.getXRot();
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setId(CAMERA_ENTITY_ID);
    entity.setPos(start.x(), start.y(), start.z());
    place(entity, start);
    level.addFreshEntity(entity);
    mc.setCameraEntity(entity);
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.getCameraEntity() == entity) {
        mc.setCameraEntity(mc.player);
      }
      entity.discard();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.xo = entity.getX();
    entity.yo = entity.getY();
    entity.zo = entity.getZ();
    entity.setPos(pose.x(), pose.y(), pose.z());
    entity.setYRot(pose.yaw());
    entity.setXRot(pose.pitch());
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    long handle =     mc().getWindow().handle();
    return GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_VISIBLE) == GLFW.GLFW_TRUE
        && GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
  }

  private void steer(LocalPlayer player, boolean allowed) {
    if (!allowed || mc().gui.screen() != null) {
      baseYaw = player.getYRot();
      basePitch = player.getXRot();
      return;
    }
    float yawDelta = Mth.wrapDegrees(player.getYRot() - (float) baseYaw);
    float pitchDelta = player.getXRot() - (float) basePitch;
    player.setYRot((float) baseYaw);
    player.setXRot((float) basePitch);
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose current = controller.pose();
    if (current == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            current.x(),
            current.y(),
            current.z(),
            Mth.wrapDegrees((float) current.yaw() + yawDelta),
            Mth.clamp((float) current.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.gui.screen() != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.options.keyUp.isDown(),
        mc.options.keyDown.isDown(),
        mc.options.keyLeft.isDown(),
        mc.options.keyRight.isDown(),
        mc.options.keyJump.isDown(),
        mc.options.keyShift.isDown(),
        mc.options.keySprint.isDown());
  }

  private static Minecraft mc() {
    return Minecraft.getInstance();
  }
}
//?}
//? if 26.3 {
public final class ForgeCameraPlatform implements CameraPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final int CAMERA_ENTITY_ID = -1;

  private static final double DEFAULT_SPEED = 1.0;

  private static volatile ForgeCameraPlatform current;

  private final ForgeClientPlatform owner;
  private final CameraMode mode;
  private final CameraController controller;

  private KeyMapping toggleKey;
  private MinecheckCameraEntity camera;

  private double baseYaw;

  private double basePitch;

  public ForgeCameraPlatform(ForgeClientPlatform owner) {
    this.owner = owner;
    Path configDir = FMLPaths.CONFIGDIR.get();
    this.mode = CameraPolicy.mode(configDir);

    double horizontal = DEFAULT_SPEED;
    double vertical = DEFAULT_SPEED;
    if (mode.enabled()) {
      try {
        ConfigData config = new JsonConfigManager(configDir).load();
        horizontal = config.cameraHorizontalSpeed();
        vertical = config.cameraVerticalSpeed();
      } catch (Exception e) {
        LOG.log(
            Level.WARNING,
            "Minecheck: could not read the camera's speed settings — using the default",
            e);
      }
    }
    this.controller = new CameraController(mode, horizontal, vertical);
    if (mode.enabled()) {
      current = this;
    }
  }

  public static boolean handleScroll(double vertical) {
    ForgeCameraPlatform platform = current;
    if (platform == null || !platform.active() || !platform.humanInputAllowed()) {
      return false;
    }
    Minecraft mc = mc();
    if (mc.gui.screen() != null) {
      return false;
    }
    boolean control = (SDLKeyboard.SDL_GetModState() & SDLKeycode.SDL_KMOD_CTRL) != 0;
    if (!control) {
      return false;
    }
    platform.controller.adjustSpeed(vertical);
    return true;
  }

  @Override
  public void registerBindings() {
    if (!mode.enabled() || toggleKey != null) {
      return;
    }
    toggleKey =
        new KeyMapping(
            "key.minecheck.camera.toggle",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_F4,
            net.minecraft.client.KeyMapping.Category.register(
                net.minecraft.resources.Identifier.fromNamespaceAndPath(
                    "minecheck", "camera")));
  }

  public void registerBindings(RegisterKeyMappingsEvent event) {
    registerBindings();
    if (toggleKey != null) {
      event.register(toggleKey);
    }
  }

  public static boolean steering() {
    ForgeCameraPlatform platform = current;
    return platform != null
        && platform.active()
        && platform.humanInputAllowed()
        && Minecraft.getInstance().gui.screen() == null;
  }

  @Override
  public boolean installed() {
    return mode.enabled();
  }

  @Override
  public boolean active() {
    return camera != null;
  }

  @Override
  public void toggle() {
    if (!mode.enabled()) {
      return;
    }
    if (camera != null) {
      detach();
    } else {
      attach();
    }
  }

  @Override
  public void tick() {
    if (!mode.enabled()) {
      return;
    }
    boolean allowed = humanInputAllowed();
    if (toggleKey != null) {
      while (toggleKey.consumeClick()) {
        if (allowed) {
          toggle();
        }
      }
    }
    if (camera == null) {
      return;
    }
    Minecraft mc = mc();
    if (mc.player == null || mc.level == null || camera.level() != mc.level) {
      detach();
      return;
    }
    mc.setCameraEntity(camera);
    steer(mc.player, allowed);
    CameraPose moved = controller.tick(inputs(), allowed);
    if (moved != null) {
      place(camera, moved);
    }
  }

  @Override
  public void move(double forward, double up, double right) {
    if (camera == null) {
      return;
    }
    if (controller.move(forward, up, right)) {
      place(camera, controller.pose());
    }
  }

  @Override
  public State pose() {
    CameraPose pose = controller.pose();
    if (pose == null) {
      return null;
    }
    return new State(pose.x(), pose.y(), pose.z(), pose.yaw(), pose.pitch());
  }


  private void attach() {
    Minecraft mc = mc();
    LocalPlayer player = mc.player;
    ClientLevel level = mc.level;
    if (player == null || level == null) {
      LOG.info("Minecheck: the camera cannot attach before the client is in a world");
      return;
    }
    CameraPose start =
        new CameraPose(
            player.getX(), player.getEyeY(), player.getZ(), player.getYRot(), player.getXRot());
    baseYaw = player.getYRot();
    basePitch = player.getXRot();
    if (!controller.attach(start)) {
      return;
    }
    MinecheckCameraEntity entity = new MinecheckCameraEntity(level);
    entity.setId(CAMERA_ENTITY_ID);
    entity.setPos(start.x(), start.y(), start.z());
    place(entity, start);
    level.addFreshEntity(entity);
    mc.setCameraEntity(entity);
    camera = entity;
    LOG.info(
        String.format(
            "Minecheck: camera attached at %.2f %.2f %.2f (%s)",
            start.x(), start.y(), start.z(), mode.jsonName()));
  }

  private void detach() {
    MinecheckCameraEntity entity = camera;
    camera = null;
    controller.detach();
    Minecraft mc = mc();
    if (entity != null) {
      if (mc.getCameraEntity() == entity) {
        mc.setCameraEntity(mc.player);
      }
      entity.discard();
    }
    LOG.info("Minecheck: camera detached");
  }

  private static void place(MinecheckCameraEntity entity, CameraPose pose) {
    entity.xo = entity.getX();
    entity.yo = entity.getY();
    entity.zo = entity.getZ();
    entity.setPos(pose.x(), pose.y(), pose.z());
    entity.setYRot(pose.yaw());
    entity.setXRot(pose.pitch());
  }


  private boolean humanInputAllowed() {
    if (mode != CameraMode.ASSIST) {
      return false;
    }
    if (owner.viewWindowVisible()) {
      return true;
    }
    long flags = SDLVideo.SDL_GetWindowFlags(mc().getWindow().handle());
    return (flags & SDLVideo.SDL_WINDOW_HIDDEN) == 0
        && (flags & SDLVideo.SDL_WINDOW_INPUT_FOCUS) != 0;
  }

  private void steer(LocalPlayer player, boolean allowed) {
    if (!allowed || mc().gui.screen() != null) {
      baseYaw = player.getYRot();
      basePitch = player.getXRot();
      return;
    }
    float yawDelta = Mth.wrapDegrees(player.getYRot() - (float) baseYaw);
    float pitchDelta = player.getXRot() - (float) basePitch;
    player.setYRot((float) baseYaw);
    player.setXRot((float) basePitch);
    if (yawDelta == 0.0f && pitchDelta == 0.0f) {
      return;
    }
    CameraPose current = controller.pose();
    if (current == null) {
      return;
    }
    CameraPose turned =
        new CameraPose(
            current.x(),
            current.y(),
            current.z(),
            Mth.wrapDegrees((float) current.yaw() + yawDelta),
            Mth.clamp((float) current.pitch() + pitchDelta, -90.0f, 90.0f));
    if (controller.setPose(turned)) {
      place(camera, turned);
    }
  }

  private CameraMovement.Inputs inputs() {
    Minecraft mc = mc();
    if (mc.gui.screen() != null) {
      return CameraMovement.Inputs.none();
    }
    return new CameraMovement.Inputs(
        mc.options.keyUp.isDown(),
        mc.options.keyDown.isDown(),
        mc.options.keyLeft.isDown(),
        mc.options.keyRight.isDown(),
        mc.options.keyJump.isDown(),
        mc.options.keyShift.isDown(),
        mc.options.keySprint.isDown());
  }

  private static Minecraft mc() {
    return Minecraft.getInstance();
  }
}
//?}
