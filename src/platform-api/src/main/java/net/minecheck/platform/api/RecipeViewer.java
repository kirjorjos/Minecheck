package net.minecheck.platform.api;

import java.util.List;

/**
 * Loader-independent bridge to a recipe-viewer mod (EMI, JEI, REI, ...).
 *
 * <p>Viewers are <b>soft dependencies</b>: a loader registers one provider per viewer it finds
 * installed (see {@link RecipeViewers#active(List)}), the provider lives in its own class, and that
 * class only touches the viewer's API inside method bodies — so an absent viewer is never resolved.
 * With no viewer installed the Lua actions report "unavailable" instead of failing.
 */
public interface RecipeViewer {

  /** Short viewer id, e.g. {@code "emi"} or {@code "jei"}. */
  String id();

  /** True when the viewer is loaded and its API is ready to answer queries. */
  boolean isAvailable();

  /**
   * The ghost ingredient slots of the recipe with the given registry id, in slot order. Empty when
   * the recipe is unknown to the viewer (or the viewer is not ready).
   */
  List<GhostSlot> recipeSlots(String recipeId);

  /**
   * Asks the viewer to fill the currently open container from the named recipe (its recipe-transfer
   * / fill action). {@code maxItems} caps how many items may be placed; {@code 0} uses the viewer's
   * default. Returns {@code true} when the viewer accepted the request.
   */
  boolean fillFromRecipe(String recipeId, int maxItems);

  // ------------------------------------------------ semantic viewer queries (default unavailable)

  /** Categories exposed by the viewer: {@code { id, title, icon, ... }}. */
  default List<java.util.Map<String, Object>> listCategories() {
    return List.of();
  }

  /** Entries indexed in a category. */
  default List<java.util.Map<String, Object>> listEntries(String categoryId) {
    return List.of();
  }

  /** Recipes indexed for a category id or item/fluid id. */
  default List<java.util.Map<String, Object>> listRecipes(String query) {
    return List.of();
  }

  /** True when the viewer knows the recipe. */
  default boolean hasRecipe(String recipeId) {
    return !recipeSlots(recipeId).isEmpty();
  }

  /** True when the viewer hides/removes the recipe. */
  default boolean isRecipeHidden(String recipeId) {
    return false;
  }

  /** Normalized recipe/display data for a recipe id, or {@code null}. */
  default java.util.Map<String, Object> getRecipe(String recipeId) {
    return null;
  }

  /** Item information pages added by scripts, or {@code null}. */
  default java.util.Map<String, Object> getItemInfo(String itemId) {
    return null;
  }

  /** Fluid information pages added by scripts, or {@code null}. */
  default java.util.Map<String, Object> getFluidInfo(String fluidId) {
    return null;
  }

  /** Subtypes registered for an item. */
  default List<java.util.Map<String, Object>> getSubtypes(String itemId) {
    return List.of();
  }

  /** Lookup groups registered by scripts. */
  default List<java.util.Map<String, Object>> getGroups() {
    return List.of();
  }

  /** True when the viewer's recipe index has finished loading. */
  default boolean isIndexed() {
    return isAvailable();
  }

  /** Navigate the viewer to a category; default unsupported. */
  default boolean openCategory(String categoryId) {
    return false;
  }

  /** Navigate the viewer to a recipe; default unsupported. */
  default boolean showRecipe(String recipeId) {
    return false;
  }
}
