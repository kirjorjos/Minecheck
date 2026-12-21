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
    return ReflectiveRecipeViewer.listCategories(this);
  }

  /** Entries indexed in a category. */
  default List<java.util.Map<String, Object>> listEntries(String categoryId) {
    return ReflectiveRecipeViewer.listEntries(this, categoryId);
  }

  /** Recipes indexed for a category id or item/fluid id. */
  default List<java.util.Map<String, Object>> listRecipes(String query) {
    return ReflectiveRecipeViewer.listRecipes(this, query);
  }

  /** True when the viewer knows the recipe. */
  default boolean hasRecipe(String recipeId) {
    return ReflectiveRecipeViewer.hasRecipe(this, recipeId);
  }

  /** True when the viewer hides/removes the recipe. */
  default boolean isRecipeHidden(String recipeId) {
    return ReflectiveRecipeViewer.isRecipeHidden(this, recipeId);
  }

  /** Normalized recipe/display data for a recipe id, or {@code null}. */
  default java.util.Map<String, Object> getRecipe(String recipeId) {
    return ReflectiveRecipeViewer.getRecipe(this, recipeId);
  }

  /** Item information pages added by scripts, or {@code null}. */
  default java.util.Map<String, Object> getItemInfo(String itemId) {
    return ReflectiveRecipeViewer.getItemInfo(this, itemId);
  }

  /** Fluid information pages added by scripts, or {@code null}. */
  default java.util.Map<String, Object> getFluidInfo(String fluidId) {
    return ReflectiveRecipeViewer.getFluidInfo(this, fluidId);
  }

  /** Subtypes registered for an item. */
  default List<java.util.Map<String, Object>> getSubtypes(String itemId) {
    return ReflectiveRecipeViewer.getSubtypes(this, itemId);
  }

  /** Lookup groups registered by scripts. */
  default List<java.util.Map<String, Object>> getGroups() {
    return ReflectiveRecipeViewer.getGroups(this);
  }

  /** True when the viewer's recipe index has finished loading. */
  default boolean isIndexed() {
    return ReflectiveRecipeViewer.isIndexed(this);
  }

  /** Navigate the viewer to a category; default unsupported. */
  default boolean openCategory(String categoryId) {
    return ReflectiveRecipeViewer.openCategory(this, categoryId);
  }

  /** Navigate the viewer to a recipe; default unsupported. */
  default boolean showRecipe(String recipeId) {
    return ReflectiveRecipeViewer.showRecipe(this, recipeId);
  }
}
