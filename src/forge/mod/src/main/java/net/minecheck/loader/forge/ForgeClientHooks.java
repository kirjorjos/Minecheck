//? if 1.4.7 || 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 || 1.14.4 {
package net.minecheck.loader.forge;
//? if 1.4.7 {
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.MovementInput;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.ForgeSubscribe;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
//?}
//? if 1.7.10 {
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.util.MovementInput;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 {
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.MovementInput;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
//?}
//? if 1.12.2 {
import net.minecraft.util.MovementInput;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
//?}
//? if 1.14.4 {
import net.minecraftforge.eventbus.api.SubscribeEvent;
//?}
/**
 * This line's client-only hooks.
 *
 * <p>1.4.7 ships no Mixin and no tick event bus, so the hooks the newer lines carry as mixins are
 * polled from the tick handler here:
 *
 * <ul>
 *   <li>the camera's F4 toggle and Ctrl+scroll shortcut, read from LWJGL directly because this line
 *       has no key-binding registry and no mouse event;
 *   <li>the idle-player rule, applied at the start of the client tick — the input object vanilla is
 *       about to read is cleared there, which is where the {@code Input#tick} injection sits on the
 *       newer lines.
 * </ul>
 *
 * <p>Scroll cannot be cancelled on this line, so a camera speed change also moves the hotbar by the
 * same notch. That is a difference the game imposes; the camera itself still answers.
 *
 * <p>The sound refusal lives here too: {@code PlaySoundEvent} names a client-only sound class, and
 * {@code muteAudio} is a client setting.
 */
  /** Forge's own "play nothing" answer, for {@code muteAudio}. */
  /**
   * Canonicalises the language code the client is about to load.
   *
   * <p>1.4.7 reads its translations by exact file name ({@code lang/xx_YY.lang}) and hands the
   * {@code options.txt} value straight to that lookup, while a modern client — and so the pinned
   * capture profile — writes the lowercase {@code en_us}. The lookup then finds no file, and the
   * client's own startup dies before a world exists. The code is canonicalised here, before the
   * client reads its settings, which is what the newer lines' case-insensitive lookup does.
   */
  /** Polls the camera's input and clears the movement input vanilla is about to tick. */
//? if 1.4.7 {
public final class ForgeClientHooks {

  @ForgeSubscribe
  public void onPlaySound(PlaySoundEvent event) {
    ForgeSilentSound.refuse(event);
  }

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

  static void tickStart() {
    ForgeCameraPlatform.pollToggle(Keyboard.isKeyDown(Keyboard.KEY_F4));
    int wheel = Mouse.getDWheel();
    if (wheel != 0) {
      ForgeCameraPlatform.handleScroll(wheel);
    }
    if (!ForgeCameraPlatform.steering()) {
      return;
    }
    EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
    if (player == null) {
      return;
    }
    MovementInput input = player.movementInput;
    if (input == null) {
      return;
    }
    input.moveForward = 0.0f;
    input.moveStrafe = 0.0f;
    input.jump = false;
    input.sneak = false;
  }
}
//?}
//? if 1.7.10 {
public final class ForgeClientHooks {

  @SubscribeEvent
  public void onPlaySound(PlaySoundEvent event) {
    ForgeSilentSound.refuse(event);
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase != TickEvent.Phase.START || !ForgeCameraPlatform.steering()) {
      return;
    }
    EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
    if (player == null) {
      return;
    }
    MovementInput input = player.movementInput;
    if (input == null) {
      return;
    }
    input.moveForward = 0.0f;
    input.moveStrafe = 0.0f;
    input.jump = false;
    input.sneak = false;
  }

  @SubscribeEvent
  public void onMouseScroll(MouseEvent event) {
    if (ForgeCameraPlatform.handleScroll(event.dwheel)) {
      event.setCanceled(true);
    }
  }
}
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
public final class ForgeClientHooks {

  @SubscribeEvent
  public void onPlaySound(PlaySoundEvent event) {
    ForgeSilentSound.refuse(event);
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase != TickEvent.Phase.START || !ForgeCameraPlatform.steering()) {
      return;
    }
    EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
    if (player == null) {
      return;
    }
    MovementInput input = player.movementInput;
    if (input == null) {
      return;
    }
    input.moveForward = 0.0f;
    input.moveStrafe = 0.0f;
    input.jump = false;
    input.sneak = false;
  }

  @SubscribeEvent
  public void onMouseScroll(MouseEvent event) {
    if (ForgeCameraPlatform.handleScroll(event.dwheel)) {
      event.setCanceled(true);
    }
  }
}
//?}
//? if 1.9 || 1.9.4 {
public final class ForgeClientHooks {

  @SubscribeEvent
  public void onPlaySound(PlaySoundEvent event) {
    ForgeSilentSound.refuse(event);
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase != TickEvent.Phase.START || !ForgeCameraPlatform.steering()) {
      return;
    }
    EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
    if (player == null) {
      return;
    }
    MovementInput input = player.movementInput;
    if (input == null) {
      return;
    }
    input.moveForward = 0.0f;
    input.moveStrafe = 0.0f;
    input.jump = false;
    input.sneak = false;
  }

  @SubscribeEvent
  public void onMouseScroll(MouseEvent event) {
    if (ForgeCameraPlatform.handleScroll(event.getDwheel())) {
      event.setCanceled(true);
    }
  }
}
//?}
//? if 1.10.2 || 1.11 || 1.11.2 {
public final class ForgeClientHooks {

  @SubscribeEvent
  public void onPlaySound(PlaySoundEvent event) {
    ForgeSilentSound.refuse(event);
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase != TickEvent.Phase.START || !ForgeCameraPlatform.steering()) {
      return;
    }
    EntityPlayerSP player = Minecraft.getMinecraft().player;
    if (player == null) {
      return;
    }
    MovementInput input = player.movementInput;
    if (input == null) {
      return;
    }
    input.moveForward = 0.0f;
    input.moveStrafe = 0.0f;
    input.jump = false;
    input.sneak = false;
  }

  @SubscribeEvent
  public void onMouseScroll(MouseEvent event) {
    if (ForgeCameraPlatform.handleScroll(event.getDwheel())) {
      event.setCanceled(true);
    }
  }
}
//?}
//? if 1.12 {
public final class ForgeClientHooks {

  @SubscribeEvent
  public void onPlaySound(PlaySoundEvent event) {
    ForgeSilentSound.refuse(event);
  }

  @SubscribeEvent
  public void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase != TickEvent.Phase.START || !ForgeCameraPlatform.steering()) {
      return;
    }
    EntityPlayerSP player = Minecraft.getMinecraft().player;
    if (player == null) {
      return;
    }
    MovementInput input = player.movementInput;
    if (input == null) {
      return;
    }
    input.moveForward = 0.0f;
    input.moveStrafe = 0.0f;
    input.jump = false;
    input.sneak = false;
  }

  @SubscribeEvent
  public void onMouseScroll(MouseEvent event) {
    if (ForgeCameraPlatform.handleScroll(event.getDwheel())) {
      event.setCanceled(true);
    }
  }
}
//?}
//? if 1.12.2 {
public final class ForgeClientHooks {

  @SubscribeEvent
  public void onPlaySound(PlaySoundEvent event) {
    ForgeSilentSound.refuse(event);
  }

  @SubscribeEvent
  public void onInputUpdate(InputUpdateEvent event) {
    if (!ForgeCameraPlatform.steering()) {
      return;
    }
    MovementInput input = event.getMovementInput();
    input.moveForward = 0.0f;
    input.moveStrafe = 0.0f;
    input.jump = false;
    input.sneak = false;
  }

  @SubscribeEvent
  public void onMouseScroll(MouseEvent event) {
    if (ForgeCameraPlatform.handleScroll(event.getDwheel())) {
      event.setCanceled(true);
    }
  }
}
//?}
//? if 1.14.4 {
public final class ForgeClientHooks {

  @SubscribeEvent
  public void onPlaySound(net.minecraftforge.client.event.sound.PlaySoundEvent event) {
    ForgeSilentSound.refuse(event);
  }

  @SubscribeEvent
  public void onInputUpdate(net.minecraftforge.client.event.InputUpdateEvent event) {
    if (!ForgeCameraPlatform.steering()) {
      return;
    }
    net.minecraft.client.player.Input input = event.getMovementInput();
    input.up = false;
    input.down = false;
    input.left = false;
    input.right = false;
    input.jumping = false;
    input.sneakKeyDown = false;
    input.forwardImpulse = 0.0f;
    input.leftImpulse = 0.0f;
  }

  @SubscribeEvent
  public void onMouseScroll(net.minecraftforge.client.event.InputEvent.MouseScrollEvent event) {
    if (ForgeCameraPlatform.handleScroll(event.getScrollDelta())) {
      event.setCanceled(true);
    }
  }
}
//?}
//?}
