//? if 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 {
package net.minecheck.loader.neoforge;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
/**
 * Registers Minecheck with JEI and hands JEI's runtime to {@link NeoForgeJeiRecipeViewer}.
 *
 * <p>Forge discovers plugins by scanning every mod jar for the {@link JeiPlugin} annotation, so
 * nothing here is touched when JEI is absent. It must stay public with a public no-argument
 * constructor: JEI instantiates plugins reflectively.
 */
//? if 1.20.1 {
@JeiPlugin
public final class NeoForgeJeiPlugin implements IModPlugin {

  @Override
  public ResourceLocation getPluginUid() {
    return new ResourceLocation("minecheck", "jei");
  }

  @Override
  public void onRuntimeAvailable(IJeiRuntime runtime) {
    NeoForgeJeiRecipeViewer.setRuntime(runtime);
  }

  @Override
  public void onRuntimeUnavailable() {
    NeoForgeJeiRecipeViewer.setRuntime(null);
  }
}
//?}
//? if 1.20.4 {
@JeiPlugin
public final class NeoForgeJeiPlugin implements IModPlugin {

  @Override
  public ResourceLocation getPluginUid() {
    return new ResourceLocation("minecheck", "jei");
  }

  @Override
  public void onRuntimeAvailable(IJeiRuntime runtime) {
    NeoForgeJeiRecipeViewer.setRuntime(runtime);
  }

  @Override
  public void onRuntimeUnavailable() {
    NeoForgeJeiRecipeViewer.setRuntime(null);
  }
}
//?}
//? if 1.21 || 1.21.1 || 1.21.4 {
@JeiPlugin
public final class NeoForgeJeiPlugin implements IModPlugin {

  @Override
  public ResourceLocation getPluginUid() {
    return ResourceLocation.fromNamespaceAndPath("minecheck", "jei");
  }

  @Override
  public void onRuntimeAvailable(IJeiRuntime runtime) {
    NeoForgeJeiRecipeViewer.setRuntime(runtime);
  }

  @Override
  public void onRuntimeUnavailable() {
    NeoForgeJeiRecipeViewer.setRuntime(null);
  }
}
//?}
//?}
