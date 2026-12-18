//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 || 1.14.4 {
package net.minecheck.loader.forge;

//? if 1.4.7 {
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.event.ForgeSubscribe;
//?}
//? if 1.7.10 {
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
//?}
//? if 1.14.4 {
import net.minecraftforge.eventbus.api.SubscribeEvent;
//?}

/**
 * This line's client-only hooks.
 *
 * <p>The sound refusal lives here: {@code PlaySoundEvent} names a client-only sound class, and
 * {@code muteAudio} is a client setting.
 */
//? if 1.4.7 {
public final class ForgeClientHooks {

  @ForgeSubscribe
  public void onPlaySound(net.minecraftforge.client.event.sound.PlaySoundEvent event) {
    ForgeSilentSound.refuse(event);
  }

  /**
   * Canonicalises the language code the client is about to load.
   *
   * <p>1.4.7 reads its translations by exact file name ({@code lang/xx_YY.lang}) and hands the
   * {@code options.txt} value straight to that lookup, while a modern client — and so the pinned
   * capture profile — writes the lowercase {@code en_us}. The lookup then finds no file, and the
   * client's own startup dies before a world exists. The code is canonicalised here, before the
   * client reads its settings, which is what the newer lines' case-insensitive lookup does.
   */
  static void canonicaliseLanguage() {
    Minecraft client = Minecraft.getMinecraft();
    if (client == null) {
      return;
    }
    GameSettings settings = client.gameSettings;
    if (settings == null || settings.language == null) {
      return;
    }
    String code = settings.language;
    if (code.matches("[a-z]{2}_[a-z]{2}")) {
      settings.language = code.substring(0, 2) + "_" + code.substring(3).toUpperCase(Locale.ROOT);
    }
  }
}
//?}
//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 || 1.14.4 {
public final class ForgeClientHooks {

  @SubscribeEvent
  public void onPlaySound(net.minecraftforge.client.event.sound.PlaySoundEvent event) {
    ForgeSilentSound.refuse(event);
  }
}
//?}
//?}
