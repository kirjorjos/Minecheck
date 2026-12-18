//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
package net.minecheck.loader.forge;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
//? if 1.18.1 || 1.18.2 || 1.19 {
import java.util.logging.Logger;
//?}
/**
 * Registers Minecheck with JEI and hands JEI's runtime to {@link ForgeJeiRecipeViewer}.
 *
 * <p>Forge discovers plugins by scanning every mod jar for the {@link JeiPlugin} annotation, so
 * nothing here is touched when JEI is absent. It must stay public with a public no-argument
 * constructor: JEI instantiates plugins reflectively.
 */
@JeiPlugin
public final class ForgeJeiPlugin implements IModPlugin {

  @Override
  public ResourceLocation getPluginUid() {
//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 {
    return new ResourceLocation("minecheck", "jei");
//?}
//? if 1.21 || 1.21.1 {
    return ResourceLocation.fromNamespaceAndPath("minecheck", "jei");
//?}
  }

  @Override
  public void onRuntimeAvailable(IJeiRuntime runtime) {
//? if 1.18.1 || 1.18.2 || 1.19 {
    Logger.getLogger("Minecheck").info("JEI handed its runtime to Minecheck");
//?}
    ForgeJeiRecipeViewer.setRuntime(runtime);
  }
//? if 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {

  @Override
  public void onRuntimeUnavailable() {
    ForgeJeiRecipeViewer.setRuntime(null);
  }
//?}
}
//?}
