//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.mixin.mojmap;
import java.util.Locale;
import net.minecraft.client.main.Main;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/**
 * Puts {@code java.awt.headless} back to the JVM's own answer on a machine that has a display.
 *
 * <p>Minecraft's client entry point sets {@code java.awt.headless} to {@code true} in its static
 * initializer, unconditionally and before anything else runs. That answer is right for the game -
 * it draws with LWJGL and never with AWT - and wrong for the one AWT surface a run can have: the
 * view window a {@code visible} run shows its frames in. AWT caches the answer the first time it
 * is asked, seconds into startup, after no mixin or mod can influence it any more; the property
 * therefore has to be corrected in the same initializer that sets it, not at the point the window
 * is wanted.
 *
 * <p>The correction is only made when there is a display to correct for: on Linux that is {@code
 * DISPLAY} (AWT is X11-only on this JDK) or {@code WAYLAND_DISPLAY}, and elsewhere the question
 * is left alone, since macOS and Windows have a display without an environment variable saying so.
 * A headless runner keeps the property Minecraft chose, so nothing about a headless run changes.
 *
 * <p>{@code require = 0} rather than the config's default: the hook is a convenience for a watched
 * run, not something the mod needs to load, so a client whose entry point never sets the property
 * (or has no static initializer to hang it off) should lose the hook and not the run. Every node
 * that ships this config does set it - the client jars of 1.14.4 through 26.3 all carry the call.
 */
  /** Whether AWT has a display to connect to on this machine. */
//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
@Mixin(Main.class)
public class ClientMainMixin {

  @Inject(method = "<clinit>", at = @At("TAIL"), require = 0)
  private static void minecheck$leaveTheDisplayToAwt(CallbackInfo callback) {
    if (!"true".equals(System.getProperty("java.awt.headless"))) {
      return;
    }
    if (!hasDisplay()) {
      return;
    }
    System.setProperty("java.awt.headless", "false");
  }

  private static boolean hasDisplay() {
    String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
    if (!os.contains("linux")) {
      return true;
    }
    return present(System.getenv("DISPLAY")) || present(System.getenv("WAYLAND_DISPLAY"));
  }

  private static boolean present(String value) {
    return value != null && !value.isBlank();
  }
}
//?}
//? if 1.21.4 {
@Mixin(Main.class)
public class ClientMainMixin {

  @Inject(method = "<clinit>", at = @At("TAIL"), require = 0)
  private static void minecheck$leaveTheDisplayToAwt(CallbackInfo callback) {
    if (!"true".equals(System.getProperty("java.awt.headless"))) {
      return;
    }
    if (!hasDisplay()) {
      return;
    }
    System.setProperty("java.awt.headless", "false");
  }

  private static boolean hasDisplay() {
    String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
    if (!os.contains("linux")) {
      return true;
    }
    return present(System.getenv("DISPLAY")) || present(System.getenv("WAYLAND_DISPLAY"));
  }

  private static boolean present(String value) {
    return value != null && !value.isBlank();
  }
}
//?}
//?}
