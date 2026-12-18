//? if 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.mixin.mojmap;
import com.mojang.blaze3d.audio.Library;
import net.minecheck.common.config.AudioPolicy;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.openal.ALC10;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
//? if 1.15.2 || 1.16.4 || 1.16.5 {
import java.nio.ByteBuffer;
//?}
/**
 * The Forge/Mojmap twin of {@code net.minecheck.mixin.yarn.SoundEngineMixin}: refuses the audio
 * device when {@code muteAudio} says so, so that no ALC context, source set or mixer thread is ever
 * created. The reasoning lives in the Yarn mixin's javadoc — in short, a null device handle makes
 * Mojmap's {@code openDeviceOrFallback} throw the "Failed to open OpenAL device" state exception
 * that {@code SoundEngine} already catches, which is how the engine handles a machine with no sound
 * card.
 *
 * <p>Only the target names differ: in Mojmap the OpenAL wrapper is {@code
 * com.mojang.blaze3d.audio.Library}, and the member that touches the device is {@code
 * tryOpenDevice}.
 *
 * <p>A redirect handler for a static target method must itself be static.
 */
@Mixin(Library.class)
public class SoundEngineMixin {

//? if 1.15.2 || 1.16.4 || 1.16.5 {
  @Redirect(
      method = "tryOpenDevice",
      at =
          @At(
              value = "INVOKE",
              target = "Lorg/lwjgl/openal/ALC10;alcOpenDevice(Ljava/nio/ByteBuffer;)J"))
  private static long minecheck$neverOpenAudioDevice(ByteBuffer device) {
    if (AudioPolicy.muted(FMLPaths.CONFIGDIR.get())) {
      return 0L;
    }
    return ALC10.alcOpenDevice(device);
  }
//?}
//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
  @Redirect(
      method = "tryOpenDevice",
      at =
          @At(
              value = "INVOKE",
              target = "Lorg/lwjgl/openal/ALC10;alcOpenDevice(Ljava/lang/CharSequence;)J"))
  private static long minecheck$neverOpenAudioDevice(CharSequence device) {
    if (AudioPolicy.muted(FMLPaths.CONFIGDIR.get())) {
      return 0L;
    }
    return ALC10.alcOpenDevice(device);
  }
//?}
}
//?}
