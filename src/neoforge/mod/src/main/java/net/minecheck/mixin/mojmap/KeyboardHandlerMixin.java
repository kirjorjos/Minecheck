//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.mixin.mojmap;
import net.minecheck.platform.api.InjectedInput;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Ignores OS keyboard/text input; synthetic input marked with {@link InjectedInput} still passes. */
@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {

//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 {
  @Inject(method = "setup", at = @At("HEAD"), cancellable = true)
  private void minecheck$suppressHumanInput(long handle, CallbackInfo ci) {
    ci.cancel();
  }
//?}

//? if 1.21.10 || 1.21.11 || 26.1 || 26.1.1 || 26.1.2 || 26.2 {
  @Inject(method = "setup", at = @At("HEAD"), cancellable = true)
  private void minecheck$suppressHumanInput(com.mojang.blaze3d.platform.Window window, CallbackInfo ci) {
    ci.cancel();
  }
//?}

//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 {
  @Inject(method = "preeditCallback", at = @At("HEAD"), cancellable = true)
  private void minecheck$guardPreedit(
      long handle, net.minecraft.client.input.PreeditEvent event, CallbackInfo ci) {
    if (!InjectedInput.active()) {
      ci.cancel();
    }
  }
//?}

//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
  @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
  private void minecheck$guardKey(
      long handle, int action, net.minecraft.client.input.KeyEvent event, CallbackInfo ci) {
    if (!InjectedInput.active()) {
      ci.cancel();
    }
  }

  @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
  private void minecheck$guardChar(
      long handle, net.minecraft.client.input.CharacterEvent event, CallbackInfo ci) {
    if (!InjectedInput.active()) {
      ci.cancel();
    }
  }
//?}

//? if 26.3 {
  @Inject(method = "textInput", at = @At("HEAD"), cancellable = true)
  private void minecheck$guardText(long handle, String text, CallbackInfo ci) {
    if (!InjectedInput.active()) {
      ci.cancel();
    }
  }

  @Inject(method = "textEditing", at = @At("HEAD"), cancellable = true)
  private void minecheck$guardEditing(
      long handle, net.minecraft.client.input.PreeditEvent event, CallbackInfo ci) {
    if (!InjectedInput.active()) {
      ci.cancel();
    }
  }
//?}
}
//?}
