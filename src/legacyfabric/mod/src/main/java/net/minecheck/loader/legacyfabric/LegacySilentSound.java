package net.minecheck.loader.legacyfabric;
import java.util.logging.Logger;
import net.minecheck.common.config.AudioPolicy;
//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9.4 || 1.10.2 || 1.11.2 || 1.12.2 {
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
//?}
/**
 * Keeps this client silent, when {@code muteAudio} says so.
 *
 * <p>There is one half here, not the two the newer lines carry: the sound-system mixin refuses
 * every play before the engine mixes it, and the engine itself is left alone. 1.4.7's sound wrapper
 * keeps calling {@code setListenerPosition} on the paulscode engine every frame, so stopping that
 * engine nulls the state the render loop reads and crashes the client. A refused play never reaches
 * the device, which is the silence that matters.
 */
  /** Set once the refusal has been reported, so the reason is logged once per run. */
  /** Set once the one-time report has been made. */
  /** The config's answer, read through the same cached policy the other loaders use. */
  /** Whether one play should be dropped. Answers the mixin's question and reports once. */
  /**
   * Reports the silence once, from the first client tick.
   *
   * <p>The device vanilla opened at startup is deliberately not touched: see the class comment.
   */
//? if 1.4.7 {
public final class LegacySilentSound {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static boolean reported;

  private static boolean quietAttempted;

  private LegacySilentSound() {}

  static boolean muted() {
    return AudioPolicy.muted(LegacyFabricLoaders.get().getConfigDir());
  }

  public static boolean refuse() {
    if (!muted()) {
      return false;
    }
    if (!reported) {
      reported = true;
      LOG.info(
          "Minecheck: muteAudio is on — every play is refused before it reaches the audio device");
    }
    return true;
  }

  static void shutDownDevice() {
    if (quietAttempted || !muted()) {
      return;
    }
    quietAttempted = true;
    LOG.info(
        "Minecheck: muteAudio is on — the audio device is opened by vanilla and left running; no"
            + " play reaches it");
  }
}
//?}
//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9.4 || 1.10.2 || 1.11.2 || 1.12.2 {
public final class LegacySilentSound {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static boolean reported;

  private static boolean quietAttempted;

  private LegacySilentSound() {}

  static boolean muted() {
    return AudioPolicy.muted(FabricLoader.getInstance().getConfigDir());
  }

  public static boolean refuse() {
    if (!muted()) {
      return false;
    }
    if (!reported) {
      reported = true;
      LOG.info(
          "Minecheck: muteAudio is on — no sound will be played (the device vanilla opened at"
              + " startup is closed on the first client tick)");
    }
    return true;
  }

  static void shutDownDevice() {
    if (quietAttempted || !muted()) {
      return;
    }
    quietAttempted = true;
    MinecraftClient minecraft = MinecraftClient.getInstance();
    if (minecraft == null) {
      return;
    }
    try {
      minecraft.getSoundManager().close();
      minecraft.getSoundManager().stopAll();
      LOG.info("Minecheck: muteAudio is on — closed the audio device vanilla opened at startup");
    } catch (RuntimeException e) {
      LOG.warning(
          "Minecheck: muteAudio is on but the audio device could not be closed — plays are still"
              + " refused, so the run stays silent");
    }
  }
}
//?}
