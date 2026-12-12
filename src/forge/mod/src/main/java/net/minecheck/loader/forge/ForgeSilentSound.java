//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 || 1.14.4 {
package net.minecheck.loader.forge;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecheck.common.config.AudioPolicy;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
//? if 1.4.7 {
import cpw.mods.fml.common.Loader;
import net.minecraft.client.audio.SoundManager;
//?}
//? if 1.7.10 {
import cpw.mods.fml.common.Loader;
import java.lang.reflect.Field;
import net.minecraft.client.audio.SoundManager;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 {
import java.lang.reflect.Field;
import net.minecraft.client.audio.SoundManager;
import net.minecraftforge.fml.common.Loader;
//?}
//? if 1.12 || 1.12.2 {
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.audio.SoundManager;
import net.minecraftforge.fml.common.Loader;
//?}
//? if 1.14.4 {
import com.mojang.blaze3d.audio.Library;
import java.lang.reflect.Field;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraftforge.fml.loading.FMLPaths;
//?}
/**
 * Keeps this client silent, when {@code muteAudio} says so.
 *
 * <p>1.7.10 has neither Mixin nor an event that fires before the sound engine starts, so silence is
 * enforced twice: {@code PlaySoundEvent} refuses every play before the engine mixes it, and the
 * sound manager is marked unloaded on the first client tick so every sound call returns before it
 * reaches the engine.
 *
 * <p>This line's event carries the replacement as a public {@code result} field (a {@code
 * SoundPoolEntry}) rather than a setter, and holding {@code null} there is what "play nothing"
 * means to it.
 */
  /** Set once the refusal has been reported, so the reason is logged once per run. */
  /** Set once closing the device has been attempted, so a failure is not retried every tick. */
  /** The config's answer, read through the same cached policy the other loaders use. */
  /** Refuses one play: a {@code null} result is the engine's own "nothing to play". */
  /**
   * Stops vanilla's mixer listening. Called from the client tick, before the camera work, until it
   * has been attempted once.
   *
   * <p>Deliberately not {@code SoundManager.closeMinecraft()}: that runs the paulscode engine's
   * {@code cleanup()}, which drops the engine's command thread but leaves the manager's own {@code
   * loaded} flag set. Every sound call then keeps going through the dead engine, and the first
   * {@code setListener} — which runs once per frame as soon as a world is up — dies with a {@code
   * NullPointerException} in {@code SoundSystem.setListenerPosition} and takes the client down.
   * Clearing {@code loaded} instead is this line's own "no sound" state: every entry point, {@code
   * setListener} included, returns immediately, and nothing is left pointing at a torn-down engine.
   */
  /**
   * Clears the sound manager's {@code loaded} flag, which is the only thing every entry point of it
   * checks before touching the engine. 1.4.7 keeps it static, so it is written as one; a line that
   * keeps it per instance is handled too, since the field is looked up by name.
   */
  /** The client's {@link SoundManager}. 1.4.7 keeps it in a public field on the client. */
//? if 1.4.7 {
final class ForgeSilentSound {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static boolean reported;

  private static boolean quietAttempted;

  private ForgeSilentSound() {}

  static boolean muted() {
    return AudioPolicy.muted(Loader.instance().getConfigDir().toPath());
  }

  static void refuse(PlaySoundEvent event) {
    if (!muted()) {
      return;
    }
    event.result = null;
    if (!reported) {
      reported = true;
      LOG.info(
          "Minecheck: muteAudio is on — no sound will be played (1.7.10 has no hook before the"
              + " engine starts, so vanilla's startup device is closed on the first client tick)");
    }
  }

  static void shutDownDevice() {
    if (quietAttempted || !muted()) {
      return;
    }
    Minecraft minecraft = Minecraft.getMinecraft();
    if (minecraft == null) {
      return;
    }
    SoundManager manager = soundManager(minecraft);
    if (manager == null) {
      LOG.warning(
          "Minecheck: muteAudio is on, but this client's sound handler has no sound manager —"
              + " audio stays enabled");
      quietAttempted = true;
      return;
    }
    quietAttempted = true;
    try {
      manager.stopAllSounds();
      if (markUnloaded()) {
        LOG.info("Minecheck: muteAudio is on — vanilla's sound manager is unloaded for this run");
      } else {
        LOG.warning(
            "Minecheck: muteAudio is on, but vanilla's sound manager could not be unloaded —"
                + " plays are still refused, so the run stays silent");
      }
    } catch (RuntimeException e) {
      LOG.log(
          Level.WARNING,
          "Minecheck: muteAudio is on but the sound manager could not be stopped — plays are still"
              + " refused, so the run stays silent",
          e);
    }
  }

  private static boolean markUnloaded() {
    Minecraft minecraft = Minecraft.getMinecraft();
    if (minecraft == null) {
      return false;
    }
    try {
      java.lang.reflect.Field field = SoundManager.class.getDeclaredField("loaded");
      field.setAccessible(true);
      boolean isStatic = java.lang.reflect.Modifier.isStatic(field.getModifiers());
      field.setBoolean(isStatic ? null : minecraft.sndManager, false);
      return true;
    } catch (ReflectiveOperationException | RuntimeException e) {
      LOG.log(Level.FINE, "Minecheck: could not clear the sound manager's loaded flag", e);
      return false;
    }
  }

  private static SoundManager soundManager(Minecraft minecraft) {
    return minecraft.sndManager;
  }
}
//?}
//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
final class ForgeSilentSound {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static boolean reported;

  private static boolean quietAttempted;

  private ForgeSilentSound() {}

  static boolean muted() {
    return AudioPolicy.muted(Loader.instance().getConfigDir().toPath());
  }

  static void refuse(PlaySoundEvent event) {
    if (!muted()) {
      return;
    }
    event.result = null;
    if (!reported) {
      reported = true;
      LOG.info(
          "Minecheck: muteAudio is on — no sound will be played (1.7.10 has no hook before the"
              + " engine starts, so vanilla's startup device is closed on the first client tick)");
    }
  }

  static void shutDownDevice() {
    if (quietAttempted || !muted()) {
      return;
    }
    Minecraft minecraft = Minecraft.getMinecraft();
    if (minecraft == null) {
      return;
    }
    SoundManager manager = soundManager(minecraft);
    if (manager == null) {
      LOG.warning(
          "Minecheck: muteAudio is on, but this client's sound handler has no sound manager —"
              + " audio stays enabled");
      quietAttempted = true;
      return;
    }
    quietAttempted = true;
    try {
      manager.stopAllSounds();
      manager.unloadSoundSystem();
      LOG.info("Minecheck: muteAudio is on — closed the audio device vanilla opened at startup");
    } catch (RuntimeException e) {
      LOG.log(
          Level.WARNING,
          "Minecheck: muteAudio is on but the audio device could not be closed — plays are still"
              + " refused, so the run stays silent",
          e);
    }
  }

  private static SoundManager soundManager(Minecraft minecraft) {
    try {
      Object handler = minecraft.getSoundHandler();
      for (Field field : handler.getClass().getDeclaredFields()) {
        if (SoundManager.class.isAssignableFrom(field.getType())) {
          field.setAccessible(true);
          return (SoundManager) field.get(handler);
        }
      }
    } catch (ReflectiveOperationException | RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read the sound manager", e);
    }
    return null;
  }
}
//?}
//? if 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 {
final class ForgeSilentSound {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static boolean reported;

  private static boolean quietAttempted;

  private ForgeSilentSound() {}

  static boolean muted() {
    return AudioPolicy.muted(Loader.instance().getConfigDir().toPath());
  }

  static void refuse(PlaySoundEvent event) {
    if (!muted()) {
      return;
    }
    event.setResultSound(null);
    if (!reported) {
      reported = true;
      LOG.info(
          "Minecheck: muteAudio is on — no sound will be played (1.9 has no hook before the"
              + " engine starts, so vanilla's startup device is closed on the first client tick)");
    }
  }

  static void shutDownDevice() {
    if (quietAttempted || !muted()) {
      return;
    }
    Minecraft minecraft = Minecraft.getMinecraft();
    if (minecraft == null) {
      return;
    }
    SoundManager manager = soundManager(minecraft);
    if (manager == null) {
      LOG.warning(
          "Minecheck: muteAudio is on, but this client's sound handler has no sound manager —"
              + " audio stays enabled");
      quietAttempted = true;
      return;
    }
    quietAttempted = true;
    try {
      manager.stopAllSounds();
      manager.unloadSoundSystem();
      LOG.info("Minecheck: muteAudio is on — closed the audio device vanilla opened at startup");
    } catch (RuntimeException e) {
      LOG.log(
          Level.WARNING,
          "Minecheck: muteAudio is on but the audio device could not be closed — plays are still"
              + " refused, so the run stays silent",
          e);
    }
  }

  private static SoundManager soundManager(Minecraft minecraft) {
    try {
      Object handler = minecraft.getSoundHandler();
      for (Field field : handler.getClass().getDeclaredFields()) {
        if (SoundManager.class.isAssignableFrom(field.getType())) {
          field.setAccessible(true);
          return (SoundManager) field.get(handler);
        }
      }
    } catch (ReflectiveOperationException | RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read the sound manager", e);
    }
    return null;
  }
}
//?}
//? if 1.12 || 1.12.2 {
final class ForgeSilentSound {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static boolean reported;

  private static boolean quietAttempted;

  private ForgeSilentSound() {}

  static boolean muted() {
    return AudioPolicy.muted(Loader.instance().getConfigDir().toPath());
  }

  static void refuse(PlaySoundEvent event) {
    if (!muted()) {
      return;
    }
    event.setResultSound(null);
    if (!reported) {
      reported = true;
      LOG.info(
          "Minecheck: muteAudio is on — no sound will be played (1.12.2 has no hook before the"
              + " engine starts, so vanilla's startup device is closed on the first client tick)");
    }
  }

  static void shutDownDevice() {
    if (quietAttempted || !muted()) {
      return;
    }
    Minecraft minecraft = Minecraft.getMinecraft();
    if (minecraft == null) {
      return;
    }
    SoundManager manager = soundManager(minecraft);
    if (manager == null) {
      LOG.warning(
          "Minecheck: muteAudio is on, but this client's sound handler has no sound manager —"
              + " audio stays enabled");
      quietAttempted = true;
      return;
    }
    quietAttempted = true;
    Object library = library(manager);
    if (library == null) {
      LOG.warning(
          "Minecheck: muteAudio is on, but the sound manager has no device library to close —"
              + " plays are still refused, so the run stays silent, but the device stays open");
      return;
    }
    try {
      Method cleanup = library.getClass().getMethod("cleanup");
      cleanup.setAccessible(true);
      cleanup.invoke(library);
      LOG.info("Minecheck: muteAudio is on — closed the audio device vanilla opened at startup");
    } catch (ReflectiveOperationException | RuntimeException e) {
      LOG.log(
          Level.WARNING,
          "Minecheck: muteAudio is on but the audio device could not be closed — plays are still"
              + " refused, so the run stays silent",
          e);
    }
  }

  private static SoundManager soundManager(Minecraft minecraft) {
    try {
      Object handler = minecraft.getSoundHandler();
      for (Field field : handler.getClass().getDeclaredFields()) {
        if (SoundManager.class.isAssignableFrom(field.getType())) {
          field.setAccessible(true);
          return (SoundManager) field.get(handler);
        }
      }
    } catch (ReflectiveOperationException | RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read the sound manager", e);
    }
    return null;
  }

  private static Object library(SoundManager manager) {
    try {
      for (Field field : manager.getClass().getDeclaredFields()) {
        if (field.getType().getName().equals("net.minecraft.client.audio.Library")) {
          field.setAccessible(true);
          return field.get(manager);
        }
      }
    } catch (ReflectiveOperationException | RuntimeException e) {
      LOG.log(Level.WARNING, "Minecheck: could not read the sound device library", e);
    }
    return null;
  }
}
//?}
//? if 1.14.4 {
final class ForgeSilentSound {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static boolean reported;

  private static boolean quieted;

  private static boolean quietAttempted;

  private static Field libraryField;

  private static boolean libraryFieldLookedUp;

  private ForgeSilentSound() {}

  static boolean muted() {
    return AudioPolicy.muted(FMLPaths.CONFIGDIR.get());
  }

  static void refuse(PlaySoundEvent event) {
    if (!muted()) {
      return;
    }
    event.setResultSound(null);
    if (!reported) {
      reported = true;
      LOG.info(
          "Minecheck: muteAudio is on — no sound will be played (Forge 28 has no hook before the"
              + " engine starts, so vanilla's startup device is closed on the first client tick)");
    }
  }

  static void shutDownDevice() {
    if (quieted || quietAttempted || !muted()) {
      return;
    }
    Minecraft minecraft = Minecraft.getInstance();
    if (minecraft == null) {
      return;
    }
    SoundManager manager = minecraft.getSoundManager();
    if (manager == null) {
      return;
    }
    SoundEngine engine = engine(manager);
    if (engine == null) {
      LOG.warning(
          "Minecheck: muteAudio is on, but this client's sound manager has no sound engine —"
              + " audio stays enabled");
      quietAttempted = true;
      return;
    }
    quietAttempted = true;
    try {
      engine.destroy();
      Field field = libraryField(engine.getClass());
      if (field == null) {
        LOG.warning(
            "Minecheck: muteAudio is on, but this sound engine has no device library to refuse —"
                + " a later reload may reopen the device");
        return;
      }
      field.set(engine, new SilentLibrary());
      quieted = true;
      LOG.info(
          "Minecheck: muteAudio is on — closed the audio device vanilla opened at startup; a later"
              + " sound reload stays silent");
    } catch (ReflectiveOperationException | RuntimeException e) {
      LOG.log(
          Level.WARNING,
          "Minecheck: muteAudio is on but the audio device could not be closed — plays are still"
              + " refused, so the run stays silent",
          e);
    }
  }

  private static SoundEngine engine(SoundManager manager) {
    for (Field field : manager.getClass().getDeclaredFields()) {
      if (field.getType() == SoundEngine.class) {
        try {
          field.setAccessible(true);
          return (SoundEngine) field.get(manager);
        } catch (ReflectiveOperationException | RuntimeException e) {
          LOG.log(Level.WARNING, "Minecheck: could not read the sound engine", e);
          return null;
        }
      }
    }
    return null;
  }

  private static Field libraryField(Class<?> engineType) {
    if (!libraryFieldLookedUp) {
      libraryFieldLookedUp = true;
      for (Field field : engineType.getDeclaredFields()) {
        if (field.getType() == Library.class) {
          field.setAccessible(true);
          libraryField = field;
          break;
        }
      }
    }
    return libraryField;
  }

  private static final class SilentLibrary extends Library {

    @Override
    public void init() {
      throw new IllegalStateException("Failed to open OpenAL device");
    }
  }
}
//?}
//?}
