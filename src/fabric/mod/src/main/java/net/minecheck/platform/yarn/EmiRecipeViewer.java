//? if 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
package net.minecheck.platform.yarn;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecheck.platform.api.GhostSlot;
import net.minecheck.platform.api.RecipeViewer;
import net.minecraft.util.Identifier;
//? if 1.18.2 || 1.19 {
import dev.emi.emi.EmiRecipes;
import dev.emi.emi.api.EmiFillAction;
//?}
//? if 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 {
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
//?}
/**
 * EMI-backed {@link RecipeViewer}.
 *
 * <p>EMI is a soft dependency: this class is only instantiated when the mod is loaded, and every
 * EMI type it touches is used inside method bodies, so an absent EMI is never resolved.
 *
 * <p>EMI 0.7 (the 1.18.2 line) has no public recipe manager: the index it bakes is reachable as the
 * {@code EmiRecipes} tables, and filling a recipe is {@link EmiApi#performFill}. Both are read
 * defensively so a build that moves them reports "no ghost slots" instead of failing the script.
 */
      // The index is what a script can read: baked and non-empty means EMI is up.
//? if 1.18.2 || 1.19 {
public final class EmiRecipeViewer implements RecipeViewer {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  @Override
  public String id() {
    return "emi";
  }

  @Override
  public boolean isAvailable() {
    try {
      return EmiRecipes.recipes != null && !EmiRecipes.recipes.isEmpty();
    } catch (Throwable t) {
      return false;
    }
  }

  @Override
  public List<GhostSlot> recipeSlots(String recipeId) {
    EmiRecipe recipe = recipe(recipeId);
    if (recipe == null) {
      return List.of();
    }
    List<EmiIngredient> inputs = recipe.getInputs();
    List<GhostSlot> slots = new ArrayList<>(inputs.size());
    for (int i = 0; i < inputs.size(); i++) {
      List<String> ids = new ArrayList<>();
      for (EmiStack stack : inputs.get(i).getEmiStacks()) {
        if (!stack.isEmpty()) {
          Identifier id = stack.getId();
          if (id != null && !ids.contains(id.toString())) {
            ids.add(id.toString());
          }
        }
      }
      slots.add(new GhostSlot(i, ids));
    }
    return slots;
  }

  @Override
  public boolean fillFromRecipe(String recipeId, int maxItems) {
    EmiRecipe recipe = recipe(recipeId);
    if (recipe == null) {
      return false;
    }
    if (EmiApi.getHandledScreen() == null) {
      return false;
    }
    try {
      return EmiApi.performFill(recipe, EmiFillAction.FILL, maxItems);
    } catch (Throwable t) {
      LOG.log(Level.WARNING, String.format("EMI could not fill from recipe %s", recipeId), t);
      return false;
    }
  }

  private static EmiRecipe recipe(String recipeId) {
    try {
      Identifier id = Identifier.tryParse(recipeId);
      if (id == null) {
        return null;
      }
      return EmiRecipes.byId.get(id);
    } catch (Throwable t) {
      LOG.log(Level.FINE, String.format("EMI recipe lookup failed for %s", recipeId), t);
      return null;
    }
  }
}
//?}
//? if 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 {
public final class EmiRecipeViewer implements RecipeViewer {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  @Override
  public String id() {
    return "emi";
  }

  @Override
  public boolean isAvailable() {
    try {
      return EmiApi.getRecipeManager() != null;
    } catch (Throwable t) {
      return false;
    }
  }

  @Override
  public List<GhostSlot> recipeSlots(String recipeId) {
    EmiRecipe recipe = recipe(recipeId);
    if (recipe == null) {
      return List.of();
    }
    List<EmiIngredient> inputs = recipe.getInputs();
    List<GhostSlot> slots = new ArrayList<>(inputs.size());
    for (int i = 0; i < inputs.size(); i++) {
      List<String> ids = new ArrayList<>();
      for (EmiStack stack : inputs.get(i).getEmiStacks()) {
        if (!stack.isEmpty()) {
          Identifier id = stack.getId();
          if (id != null && !ids.contains(id.toString())) {
            ids.add(id.toString());
          }
        }
      }
      slots.add(new GhostSlot(i, ids));
    }
    return slots;
  }

  @Override
  public boolean fillFromRecipe(String recipeId, int maxItems) {
    EmiRecipe recipe = recipe(recipeId);
    if (recipe == null) {
      return false;
    }
    HandledScreen<?> screen = EmiApi.getHandledScreen();
    if (screen == null) {
      return false;
    }
    try {
      return dev.emi.emi.registry.EmiRecipeFiller.performFill(
          recipe,
          screen,
          EmiCraftContext.Type.FILL_BUTTON,
          EmiCraftContext.Destination.NONE,
          maxItems);
    } catch (Throwable t) {
      LOG.log(Level.WARNING, String.format("EMI could not fill from recipe %s", recipeId), t);
      return false;
    }
  }

  private static EmiRecipe recipe(String recipeId) {
    try {
      return EmiApi.getRecipeManager().getRecipe(new Identifier(recipeId));
    } catch (Throwable t) {
      LOG.log(Level.FINE, String.format("EMI recipe lookup failed for %s", recipeId), t);
      return null;
    }
  }
}
//?}
//? if 1.21 || 1.21.1 {
public final class EmiRecipeViewer implements RecipeViewer {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  @Override
  public String id() {
    return "emi";
  }

  @Override
  public boolean isAvailable() {
    try {
      return EmiApi.getRecipeManager() != null;
    } catch (Throwable t) {
      return false;
    }
  }

  @Override
  public List<GhostSlot> recipeSlots(String recipeId) {
    EmiRecipe recipe = recipe(recipeId);
    if (recipe == null) {
      return List.of();
    }
    List<EmiIngredient> inputs = recipe.getInputs();
    List<GhostSlot> slots = new ArrayList<>(inputs.size());
    for (int i = 0; i < inputs.size(); i++) {
      List<String> ids = new ArrayList<>();
      for (EmiStack stack : inputs.get(i).getEmiStacks()) {
        if (!stack.isEmpty()) {
          Identifier id = stack.getId();
          if (id != null && !ids.contains(id.toString())) {
            ids.add(id.toString());
          }
        }
      }
      slots.add(new GhostSlot(i, ids));
    }
    return slots;
  }

  @Override
  public boolean fillFromRecipe(String recipeId, int maxItems) {
    EmiRecipe recipe = recipe(recipeId);
    if (recipe == null) {
      return false;
    }
    HandledScreen<?> screen = EmiApi.getHandledScreen();
    if (screen == null) {
      return false;
    }
    try {
      return dev.emi.emi.registry.EmiRecipeFiller.performFill(
          recipe,
          screen,
          EmiCraftContext.Type.FILL_BUTTON,
          EmiCraftContext.Destination.NONE,
          maxItems);
    } catch (Throwable t) {
      LOG.log(Level.WARNING, String.format("EMI could not fill from recipe %s", recipeId), t);
      return false;
    }
  }

  private static EmiRecipe recipe(String recipeId) {
    try {
      return EmiApi.getRecipeManager().getRecipe(Identifier.tryParse(recipeId));
    } catch (Throwable t) {
      LOG.log(Level.FINE, String.format("EMI recipe lookup failed for %s", recipeId), t);
      return null;
    }
  }
}
//?}
//?}
