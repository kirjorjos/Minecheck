package net.minecheck.platform.api;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Mapping- and viewer-version-independent implementations for semantic {@link RecipeViewer}
 * queries.
 */
final class ReflectiveRecipeViewer {

  private ReflectiveRecipeViewer() {}

  private static String viewerId(RecipeViewer viewer) {
    try {
      String id = viewer.id();
      return id == null ? "" : id.toLowerCase(Locale.ROOT);
    } catch (Throwable ignored) {
      return "";
    }
  }

  // ------------------------------------------------------------------ categories

  static List<Map<String, Object>> listCategories(RecipeViewer viewer) {
    String id = viewerId(viewer);
    try {
      switch (id) {
        case "emi":
          return emiCategories();
        case "jei":
          return jeiCategories(viewer);
        case "rei":
          return reiCategories();
        default:
          return Collections.emptyList();
      }
    } catch (Throwable t) {
      return Collections.emptyList();
    }
  }

  static List<Map<String, Object>> listEntries(RecipeViewer viewer, String categoryId) {
    if (categoryId == null) return Collections.emptyList();
    String id = viewerId(viewer);
    try {
      switch (id) {
        case "emi":
          return emiEntries(categoryId);
        case "jei":
          return jeiEntries(viewer, categoryId);
        case "rei":
          return reiEntries(categoryId);
        default:
          return Collections.emptyList();
      }
    } catch (Throwable t) {
      return Collections.emptyList();
    }
  }

  static List<Map<String, Object>> listRecipes(RecipeViewer viewer, String query) {
    String id = viewerId(viewer);
    try {
      switch (id) {
        case "emi":
          return emiRecipes(query);
        case "jei":
          return jeiRecipes(viewer, query);
        case "rei":
          return reiRecipes(query);
        default:
          return Collections.emptyList();
      }
    } catch (Throwable t) {
      return Collections.emptyList();
    }
  }

  static boolean hasRecipe(RecipeViewer viewer, String recipeId) {
    if (recipeId == null) return false;
    String id = viewerId(viewer);
    try {
      switch (id) {
        case "emi":
          return emiFindRecipe(recipeId) != null;
        case "jei":
          return jeiFindRecipe(viewer, recipeId, true) != null;
        case "rei":
          return reiFindDisplay(recipeId) != null;
        default:
          return !viewer.recipeSlots(recipeId).isEmpty();
      }
    } catch (Throwable t) {
      return false;
    }
  }

  static boolean isRecipeHidden(RecipeViewer viewer, String recipeId) {
    if (recipeId == null) return false;
    String id = viewerId(viewer);
    try {
      switch (id) {
        case "emi":
          return emiHidden(recipeId);
        case "jei":
          return jeiHidden(viewer, recipeId);
        case "rei":
          return reiHidden(recipeId);
        default:
          return false;
      }
    } catch (Throwable t) {
      return false;
    }
  }

  static Map<String, Object> getRecipe(RecipeViewer viewer, String recipeId) {
    if (recipeId == null) return null;
    String id = viewerId(viewer);
    try {
      switch (id) {
        case "emi":
          return emiGetRecipe(recipeId);
        case "jei":
          return jeiGetRecipe(viewer, recipeId);
        case "rei":
          return reiGetRecipe(recipeId);
        default:
          return null;
      }
    } catch (Throwable t) {
      return null;
    }
  }

  static Map<String, Object> getItemInfo(RecipeViewer viewer, String itemId) {
    if (itemId == null) return null;
    String id = viewerId(viewer);
    try {
      if (id.equals("emi")) return emiInfo(itemId, false);
      if (id.equals("jei")) return jeiInfo(viewer, itemId, false);
      if (id.equals("rei")) return reiInfo(itemId, false);
    } catch (Throwable ignored) {
      // fall through
    }
    return null;
  }

  static Map<String, Object> getFluidInfo(RecipeViewer viewer, String fluidId) {
    if (fluidId == null) return null;
    String id = viewerId(viewer);
    try {
      if (id.equals("emi")) return emiInfo(fluidId, true);
      if (id.equals("jei")) return jeiInfo(viewer, fluidId, true);
      if (id.equals("rei")) return reiInfo(fluidId, true);
    } catch (Throwable ignored) {
      // fall through
    }
    return null;
  }

  static List<Map<String, Object>> getSubtypes(RecipeViewer viewer, String itemId) {
    if (itemId == null) return Collections.emptyList();
    String id = viewerId(viewer);
    try {
      if (id.equals("emi")) return emiSubtypes(itemId);
      if (id.equals("jei")) return jeiSubtypes(viewer, itemId);
      if (id.equals("rei")) return reiSubtypes(itemId);
    } catch (Throwable ignored) {
      // fall through
    }
    return Collections.emptyList();
  }

  static List<Map<String, Object>> getGroups(RecipeViewer viewer) {
    // Viewers built on this API do not register lookup groups; scripts get their declared groups.
    return Collections.emptyList();
  }

  static boolean isIndexed(RecipeViewer viewer) {
    String id = viewerId(viewer);
    try {
      switch (id) {
        case "emi":
          {
            Object manager = emiManager();
            if (manager != null) return true;
            Object recipes =
                Reflect.field(Reflect.findClass("dev.emi.emi.EmiRecipes"), "recipes", "byId");
            return recipes != null;
          }
        case "jei":
          {
            Object runtime = jeiRuntime(viewer);
            if (runtime == null) return false;
            Object manager = Reflect.callQuiet(runtime, new String[] {"getRecipeManager"});
            return manager != null;
          }
        case "rei":
          {
            Object registry = reiDisplayRegistry();
            if (registry == null) return false;
            Object all = Reflect.callQuiet(registry, new String[] {"getAll"});
            return all != null;
          }
        default:
          return viewer.isAvailable();
      }
    } catch (Throwable t) {
      return false;
    }
  }

  static boolean openCategory(RecipeViewer viewer, String categoryId) {
    if (categoryId == null) return false;
    String id = viewerId(viewer);
    try {
      switch (id) {
        case "emi":
          {
            Object category = emiCategory(categoryId);
            if (category == null) return false;
            return emiOpenCategory(category);
          }
        case "jei":
          {
            Object category = jeiCategory(viewer, categoryId);
            if (category == null) return false;
            return jeiOpenCategory(viewer, category);
          }
        case "rei":
          {
            Object category = reiCategory(categoryId);
            if (category == null) return false;
            return reiOpenCategory(category);
          }
        default:
          return false;
      }
    } catch (Throwable t) {
      return false;
    }
  }

  static boolean showRecipe(RecipeViewer viewer, String recipeId) {
    if (recipeId == null) return false;
    String id = viewerId(viewer);
    try {
      switch (id) {
        case "emi":
          {
            Object recipe = emiFindRecipe(recipeId);
            if (recipe == null) return false;
            return emiShowRecipe(recipe);
          }
        case "jei":
          {
            Object[] match = jeiFindRecipe(viewer, recipeId, true);
            if (match == null) return false;
            return jeiShowRecipe(viewer, match[0], match[1]);
          }
        case "rei":
          {
            Object display = reiFindDisplay(recipeId);
            if (display == null) return false;
            return reiShowRecipe(display);
          }
        default:
          return false;
      }
    } catch (Throwable t) {
      return false;
    }
  }

  // ------------------------------------------------------------------ EMI

  private static Object emiManager() {
    Class<?> api = Reflect.findClass("dev.emi.emi.api.EmiApi");
    Object manager =
        api == null ? null : Reflect.callStaticQuiet(api, new String[] {"getRecipeManager"});
    return manager == null || manager == Reflect.MISSING ? null : manager;
  }

  private static Object emiRecipesMap() {
    Class<?> cls = Reflect.findClass("dev.emi.emi.EmiRecipes");
    if (cls == null) return null;
    Object map = Reflect.field(cls, "recipes", "recipeMap", "byCategory");
    return map;
  }

  private static Object emiByIdMap() {
    Class<?> cls = Reflect.findClass("dev.emi.emi.EmiRecipes");
    if (cls == null) return null;
    return Reflect.field(cls, "byId", "recipesById");
  }

  private static List<Map<String, Object>> emiCategories() {
    List<Map<String, Object>> out = new ArrayList<>();
    Set<String> seen = new LinkedHashSet<>();
    Object manager = emiManager();
    Object categories =
        manager == null
            ? null
            : Reflect.callQuiet(manager, new String[] {"getCategories", "categories"});
    if (categories == null) {
      Class<?> cls = Reflect.findClass("dev.emi.emi.EmiRecipes");
      categories = cls == null ? null : Reflect.field(cls, "categories");
    }
    if (categories == null) categories = emiRecipesMap();
    for (Object category : Reflect.iterable(categories)) {
      if (categories instanceof Map<?, ?>) {
        category = ((Map<?, ?>) categories).get(category);
        if (category == null) continue;
      }
      Map<String, Object> map = categoryMap(category);
      String id = stringAt(map, "id");
      if (id != null && seen.add(id)) out.add(map);
    }
    if (out.isEmpty()) {
      for (Object group : Reflect.iterable(emiRecipesMap())) {
        Object cat = Reflect.callQuiet(group, new String[] {"getCategory"});
        if (cat == null && group instanceof Map.Entry<?, ?>)
          cat = ((Map.Entry<?, ?>) group).getKey();
        if (cat != null) {
          Map<String, Object> map = categoryMap(cat);
          String id = stringAt(map, "id");
          if (id != null && seen.add(id)) out.add(map);
        }
      }
    }
    return out;
  }

  private static Map<String, Object> categoryMap(Object category) {
    Map<String, Object> out = new LinkedHashMap<>();
    String id = categoryId(category);
    out.put("id", id);
    Object name =
        Reflect.callQuiet(
            category, new String[] {"getName", "getTitle", "getDisplayName", "getCategoryId"});
    String title = Reflect.text(name);
    out.put("title", title == null ? id : title);
    out.put("name", title == null ? id : title);
    Object icon = Reflect.callQuiet(category, new String[] {"getIcon", "getLogo"});
    out.put("icon", icon == null ? null : String.valueOf(icon));
    return out;
  }

  private static String categoryId(Object category) {
    if (category == null) return null;
    Object id =
        Reflect.callOpt(
            category, new String[] {"getId", "getIdentifier", "getUid", "getCategoryId"});
    if (id == null || id == Reflect.MISSING) id = Reflect.field(category, "id", "identifier");
    if (id == null && category instanceof Enum<?>) id = ((Enum<?>) category).name();
    if (id == null) return String.valueOf(category);
    Object loc =
        Reflect.callOpt(id, new String[] {"getIdentifier", "getValue", "location", "getPath"});
    if (loc != null && loc != Reflect.MISSING) id = loc;
    String text = String.valueOf(id);
    return text.contains(":") ? text : "minecraft:" + text;
  }

  private static Object emiCategory(String categoryId) {
    Object manager = emiManager();
    if (manager != null) {
      Object cat =
          Reflect.callQuiet(manager, new String[] {"getCategory"}, McAccess.identifier(categoryId));
      if (cat != null) return cat;
      Object categories = Reflect.callQuiet(manager, new String[] {"getCategories", "categories"});
      for (Object c : Reflect.iterable(categories)) {
        if (categoryId.equals(categoryId(c))) return c;
      }
    }
    Class<?> cls = Reflect.findClass("dev.emi.emi.registry.EmiRecipeCategories");
    if (cls != null) {
      Object categories = Reflect.field(cls, "categories", "byId");
      if (categories instanceof Map<?, ?>) {
        Object cat = ((Map<?, ?>) categories).get(McAccess.identifier(categoryId));
        if (cat == null) cat = ((Map<?, ?>) categories).get(categoryId);
        if (cat != null) return cat;
      }
      for (Object c : Reflect.iterable(categories)) {
        if (categoryId.equals(categoryId(c))) return c;
      }
    }
    Object map = emiRecipesMap();
    if (map instanceof Map<?, ?>) {
      for (Object key : ((Map<?, ?>) map).keySet()) {
        if (categoryId.equals(categoryId(key))) return key;
      }
    }
    return null;
  }

  private static List<Object> emiRecipesForCategory(Object category) {
    List<Object> out = new ArrayList<>();
    Object map = emiRecipesMap();
    if (map instanceof Map<?, ?>) {
      for (Map.Entry<?, ?> e : ((Map<?, ?>) map).entrySet()) {
        if (category == e.getKey() || categoryId(category).equals(categoryId(e.getKey()))) {
          for (Object r : Reflect.iterable(e.getValue())) if (r != null) out.add(r);
        }
      }
    }
    Object manager = emiManager();
    if (out.isEmpty() && manager != null) {
      Object recipes = Reflect.callQuiet(manager, new String[] {"getRecipes"}, category);
      if (recipes == null) recipes = Reflect.callQuiet(manager, new String[] {"getRecipes"});
      for (Object r : Reflect.iterable(recipes)) {
        Object cat = Reflect.callQuiet(r, new String[] {"getCategory"});
        if (cat == null || category == cat || categoryId(category).equals(categoryId(cat)))
          out.add(r);
      }
    }
    return out;
  }

  private static List<Object> emiAllRecipes() {
    List<Object> out = new ArrayList<>();
    Object map = emiRecipesMap();
    if (map instanceof Map<?, ?>) {
      for (Object value : ((Map<?, ?>) map).values()) {
        for (Object r : Reflect.iterable(value)) if (r != null) out.add(r);
      }
    }
    if (out.isEmpty()) {
      Object byId = emiByIdMap();
      for (Object r : Reflect.iterable(byId)) {
        if (r instanceof Map.Entry<?, ?>) r = ((Map.Entry<?, ?>) r).getValue();
        if (r != null) out.add(r);
      }
    }
    if (out.isEmpty()) {
      Object manager = emiManager();
      Object recipes =
          manager == null
              ? null
              : Reflect.callQuiet(manager, new String[] {"getRecipes", "getAllRecipes"});
      for (Object r : Reflect.iterable(recipes)) if (r != null) out.add(r);
    }
    return out;
  }

  private static String emiRecipeId(Object recipe) {
    Object id = Reflect.callOpt(recipe, new String[] {"getId", "getIdAsString"});
    if (id == null || id == Reflect.MISSING) id = Reflect.field(recipe, "id");
    if (id == null) return null;
    Object value = Reflect.callQuiet(id, new String[] {"getValue", "toString"});
    return String.valueOf(id);
  }

  private static Object emiFindRecipe(String recipeId) {
    Object byId = emiByIdMap();
    if (byId instanceof Map<?, ?>) {
      Map<?, ?> map = (Map<?, ?>) byId;
      Object recipe = map.get(McAccess.identifier(recipeId));
      if (recipe == null) recipe = map.get(recipeId);
      if (recipe != null) return unwrapValue(recipe);
    }
    for (Object recipe : emiAllRecipes()) {
      if (recipeId.equals(emiRecipeId(recipe))) return recipe;
    }
    return null;
  }

  private static Object unwrapValue(Object value) {
    if (value instanceof Map.Entry<?, ?>) return ((Map.Entry<?, ?>) value).getValue();
    return value;
  }

  private static boolean emiHidden(String recipeId) {
    Object recipe = emiFindRecipe(recipeId);
    if (recipe == null) return false;
    Object manager = emiManager();
    if (manager != null) {
      Object result =
          Reflect.callQuiet(manager, new String[] {"isRecipeHidden", "isHidden"}, recipe);
      if (result instanceof Boolean) return (Boolean) result;
    }
    Class<?> api = Reflect.findClass("dev.emi.emi.api.EmiApi");
    if (api != null) {
      Object result =
          Reflect.callStaticQuiet(api, new String[] {"isRecipeHidden", "isHidden"}, recipe);
      if (result instanceof Boolean) return (Boolean) result;
    }
    return false;
  }

  private static Map<String, Object> emiRecipeMap(Object recipe, String categoryId) {
    Map<String, Object> out = new LinkedHashMap<>();
    String id = emiRecipeId(recipe);
    out.put("id", id);
    out.put("recipeId", id);
    Object category = Reflect.callQuiet(recipe, new String[] {"getCategory"});
    String cat = categoryId == null || categoryId.isEmpty() ? categoryId(category) : categoryId;
    out.put("category", cat);
    out.put("categoryId", cat);
    Object title =
        Reflect.callQuiet(recipe, new String[] {"getDisplayName", "getTitle", "getName"});
    String titleText = Reflect.text(title);
    out.put("title", titleText == null ? id : titleText);
    out.put("name", titleText == null ? id : titleText);
    out.put("type", "emi");
    out.put("class", recipe.getClass().getSimpleName());
    List<String> inputs = entryIds(Reflect.callQuiet(recipe, new String[] {"getInputs"}));
    List<String> outputs = entryIds(Reflect.callQuiet(recipe, new String[] {"getOutputs"}));
    out.put("inputs", inputs);
    out.put("outputs", outputs);
    out.put("input", inputs);
    out.put("output", outputs);
    out.put("hidden", id != null && emiHidden(id));
    return out;
  }

  private static List<Map<String, Object>> emiRecipes(String query) {
    List<Map<String, Object>> out = new ArrayList<>();
    if (query != null && !query.isEmpty()) {
      Object category = emiCategory(query);
      if (category != null) {
        String cid = categoryId(category);
        for (Object recipe : emiRecipesForCategory(category)) out.add(emiRecipeMap(recipe, cid));
        return out;
      }
      Object exact = emiFindRecipe(query);
      if (exact != null) {
        out.add(emiRecipeMap(exact, null));
        return out;
      }
    }
    String wanted = query == null ? "" : query;
    for (Object recipe : emiAllRecipes()) {
      Map<String, Object> map = emiRecipeMap(recipe, null);
      if (wanted.isEmpty() || matchesItem(map, wanted)) out.add(map);
    }
    return out;
  }

  private static Map<String, Object> emiGetRecipe(String recipeId) {
    Object recipe = emiFindRecipe(recipeId);
    return recipe == null ? null : emiRecipeMap(recipe, null);
  }

  private static List<Map<String, Object>> emiEntries(String categoryId) {
    Object category = emiCategory(categoryId);
    if (category == null) return Collections.emptyList();
    List<Map<String, Object>> out = new ArrayList<>();
    String cid = categoryId(category);
    for (Object recipe : emiRecipesForCategory(category)) out.add(emiRecipeMap(recipe, cid));
    return out;
  }

  private static Map<String, Object> emiInfo(String id, boolean fluid) {
    for (Object recipe : emiAllRecipes()) {
      String rid = emiRecipeId(recipe);
      if (rid == null) continue;
      String lower = rid.toLowerCase(Locale.ROOT);
      if (!lower.contains("info") && !lower.contains("information")) continue;
      Map<String, Object> map = emiRecipeMap(recipe, null);
      List<String> inputs = new ArrayList<String>();
      @SuppressWarnings("unchecked")
      List<String> in = (List<String>) map.get("inputs");
      if (in != null) inputs.addAll(in);
      if (inputs.contains(id)) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("id", id);
        info.put("type", fluid ? "fluid" : "item");
        info.put("pages", map.get("outputs"));
        info.put("recipes", Collections.singletonList(map));
        return info;
      }
    }
    return null;
  }

  private static List<Map<String, Object>> emiSubtypes(String itemId) {
    Map<String, Map<String, Object>> out = new LinkedHashMap<>();
    for (Object recipe : emiAllRecipes()) {
      for (Object input :
          Reflect.iterable(Reflect.callQuiet(recipe, new String[] {"getInputs", "getOutputs"}))) {
        collectSubtypeStacks(input, itemId, out);
      }
    }
    return new ArrayList<>(out.values());
  }

  private static boolean emiOpenCategory(Object category) {
    Class<?> api = Reflect.findClass("dev.emi.emi.api.EmiApi");
    if (api == null) return false;
    Object result =
        Reflect.callStaticQuiet(
            api, new String[] {"displayCategory", "viewCategory", "openCategory"}, category, null);
    if (result == Reflect.MISSING)
      result =
          Reflect.callStaticQuiet(
              api, new String[] {"displayCategory", "viewCategory", "openCategory"}, category);
    return result != Reflect.MISSING && result != null;
  }

  private static boolean emiShowRecipe(Object recipe) {
    Class<?> api = Reflect.findClass("dev.emi.emi.api.EmiApi");
    if (api == null) return false;
    Object result =
        Reflect.callStaticQuiet(
            api, new String[] {"displayRecipe", "viewRecipeTree", "openRecipe"}, recipe);
    return result != Reflect.MISSING && result != null;
  }

  // ------------------------------------------------------------------ JEI

  private static Object jeiRuntime(RecipeViewer viewer) {
    Field field = Reflect.findField(viewer.getClass(), "runtime");
    if (field != null) {
      try {
        Object runtime = field.get(null);
        if (runtime != null) return runtime;
      } catch (Throwable ignored) {
        // try instance field
      }
      try {
        Object runtime = field.get(viewer);
        if (runtime != null) return runtime;
      } catch (Throwable ignored) {
        // ignore
      }
    }
    Class<?> api = Reflect.findClass("mezz.jei.api.JeiApi", "mezz.jei.api.runtime.JeiRuntime");
    return api == null
        ? null
        : Reflect.callStaticQuiet(api, new String[] {"getInstance", "getRuntime"});
  }

  private static Object jeiCategoryLookup(RecipeViewer viewer, boolean includeHidden) {
    Object runtime = jeiRuntime(viewer);
    if (runtime == null) return null;
    Object manager = Reflect.callQuiet(runtime, new String[] {"getRecipeManager"});
    if (manager == null) return null;
    Object lookup = Reflect.callQuiet(manager, new String[] {"createRecipeCategoryLookup"});
    if (lookup == null) return null;
    if (includeHidden) {
      Object hidden = Reflect.callQuiet(lookup, new String[] {"includeHidden"});
      if (hidden != null) lookup = hidden;
    }
    Object result = Reflect.callQuiet(lookup, new String[] {"get"});
    return result;
  }

  private static Object jeiRecipeLookup(
      RecipeViewer viewer, Object category, boolean includeHidden) {
    Object runtime = jeiRuntime(viewer);
    if (runtime == null) return null;
    Object manager = Reflect.callQuiet(runtime, new String[] {"getRecipeManager"});
    if (manager == null || category == null) return null;
    Object type = Reflect.callQuiet(category, new String[] {"getRecipeType"});
    if (type == null) type = category;
    Object lookup = Reflect.callQuiet(manager, new String[] {"createRecipeLookup"}, type);
    if (lookup == null) return null;
    if (includeHidden) {
      Object hidden = Reflect.callQuiet(lookup, new String[] {"includeHidden"});
      if (hidden != null) lookup = hidden;
    }
    return Reflect.callQuiet(lookup, new String[] {"get"});
  }

  private static String jeiCategoryId(Object category) {
    if (category == null) return null;
    Object type = Reflect.callQuiet(category, new String[] {"getRecipeType"});
    Object id =
        type == null
            ? null
            : Reflect.callQuiet(type, new String[] {"getUid", "getId", "getIdentifier"});
    if (id == null)
      id = Reflect.callQuiet(category, new String[] {"getUid", "getId", "getIdentifier"});
    if (id == null) return null;
    String s = String.valueOf(id);
    return s.contains(":") ? s : "minecraft:" + s;
  }

  private static Map<String, Object> jeiCategoryMap(Object category) {
    Map<String, Object> out = new LinkedHashMap<>();
    String id = jeiCategoryId(category);
    out.put("id", id);
    Object title = Reflect.callQuiet(category, new String[] {"getTitle"});
    String titleText = Reflect.text(title);
    out.put("title", titleText == null ? id : titleText);
    out.put("name", titleText == null ? id : titleText);
    Object icon = Reflect.callQuiet(category, new String[] {"getIcon"});
    out.put("icon", icon == null ? null : String.valueOf(icon));
    return out;
  }

  private static List<Map<String, Object>> jeiCategories(RecipeViewer viewer) {
    List<Map<String, Object>> out = new ArrayList<>();
    List<Object> categories = Reflect.iterable(jeiCategoryLookup(viewer, false));
    if (categories.isEmpty()) categories = Reflect.iterable(jeiCategoryLookup(viewer, true));
    for (Object category : categories) {
      if (category != null) out.add(jeiCategoryMap(category));
    }
    return out;
  }

  private static Object jeiCategory(RecipeViewer viewer, String categoryId) {
    for (Object category : Reflect.iterable(jeiCategoryLookup(viewer, true))) {
      if (categoryId.equals(jeiCategoryId(category))) return category;
    }
    return null;
  }

  private static String jeiRecipeId(Object category, Object recipe) {
    if (category != null) {
      Object id = Reflect.callOpt(category, new String[] {"getRegistryName"}, recipe);
      if (id != null && id != Reflect.MISSING) {
        Object unwrapped = Reflect.unwrapOptional(id);
        if (unwrapped != null) return String.valueOf(unwrapped);
      }
    }
    Object id = Reflect.callOpt(recipe, new String[] {"getId", "getRegistryName", "id"});
    if (id != null && id != Reflect.MISSING) {
      Object unwrapped = Reflect.unwrapOptional(id);
      if (unwrapped != null) return String.valueOf(unwrapped);
    }
    return null;
  }

  private static Object[] jeiFindRecipe(
      RecipeViewer viewer, String recipeId, boolean includeHidden) {
    for (Object category : Reflect.iterable(jeiCategoryLookup(viewer, includeHidden))) {
      for (Object recipe : Reflect.iterable(jeiRecipeLookup(viewer, category, includeHidden))) {
        String id = jeiRecipeId(category, recipe);
        if (recipeId.equals(id)) return new Object[] {category, recipe};
      }
    }
    return null;
  }

  private static boolean jeiHidden(RecipeViewer viewer, String recipeId) {
    if (jeiFindRecipe(viewer, recipeId, false) != null) return false;
    return jeiFindRecipe(viewer, recipeId, true) != null;
  }

  private static Map<String, Object> jeiRecipeMap(
      RecipeViewer viewer, Object category, Object recipe) {
    Map<String, Object> out = new LinkedHashMap<>();
    String id = jeiRecipeId(category, recipe);
    String cid = jeiCategoryId(category);
    out.put("id", id);
    out.put("recipeId", id);
    out.put("category", cid);
    out.put("categoryId", cid);
    Object title = Reflect.callQuiet(category, new String[] {"getTitle"}, recipe);
    String titleText = Reflect.text(title);
    if (titleText == null || titleText.equals(jeiCategoryTitle(category))) {
      titleText =
          Reflect.text(
              Reflect.callQuiet(recipe, new String[] {"getTitle", "getDisplayName", "getName"}));
    }
    out.put("title", titleText == null ? id : titleText);
    out.put("name", titleText == null ? id : titleText);
    out.put("type", "jei");
    out.put("class", recipe.getClass().getSimpleName());
    List<String> inputs = new ArrayList<>();
    List<String> outputs = new ArrayList<>();
    if (viewer != null && id != null) {
      try {
        for (GhostSlot slot : viewer.recipeSlots(id)) {
          inputs.addAll(slot.itemIds());
        }
      } catch (Throwable ignored) {
        // layout unavailable
      }
    }
    // Try the category's slot view when available for output ids.
    Object slotsView = jeiSlotsView(viewer, category, recipe);
    if (slotsView != null) {
      inputs = slotViewIds(slotsView, "INPUT");
      if (inputs.isEmpty() && id != null && viewer != null) {
        try {
          for (GhostSlot slot : viewer.recipeSlots(id)) inputs.addAll(slot.itemIds());
        } catch (Throwable ignored) {
          // ignore
        }
      }
      outputs = slotViewIds(slotsView, "OUTPUT");
    }
    out.put("inputs", inputs);
    out.put("outputs", outputs);
    out.put("input", inputs);
    out.put("output", outputs);
    out.put("hidden", id != null && jeiHidden(viewer, id));
    return out;
  }

  private static String jeiCategoryTitle(Object category) {
    if (category == null) return null;
    return Reflect.text(Reflect.callQuiet(category, new String[] {"getTitle"}));
  }

  private static Object jeiSlotsView(RecipeViewer viewer, Object category, Object recipe) {
    Object runtime = jeiRuntime(viewer);
    if (runtime == null) return null;
    Object manager = Reflect.callOpt(runtime, new String[] {"getRecipeManager"});
    if (manager == null) return null;
    Object drawable =
        Reflect.callOpt(
            manager,
            new String[] {"createRecipeLayoutDrawable", "createRecipeLayoutDrawableOrShowError"},
            category,
            recipe,
            null);
    if (drawable == null) return null;
    Object slots = Reflect.callOpt(drawable, new String[] {"getRecipeSlotsView", "getRecipeSlots"});
    if (slots == null || slots == Reflect.MISSING) {
      Object internal = Reflect.field(drawable, "recipeSlots", "layout");
      if (internal != null) {
        Object view = Reflect.callQuiet(internal, new String[] {"getView", "getRecipeSlotsView"});
        if (view != null) slots = view;
      }
    }
    return slots;
  }

  private static List<String> slotViewIds(Object slotsView, String role) {
    List<String> out = new ArrayList<>();
    Class<?> roleCls =
        Reflect.findClass(
            "mezz.jei.api.recipe.RecipeIngredientRole",
            "mezz.jei.api.recipe.IRecipeIngredientRole");
    Object roleObj = roleCls == null ? null : Reflect.field(roleCls, role);
    List<Object> views;
    if (roleObj != null) {
      views =
          Reflect.iterable(Reflect.callQuiet(slotsView, new String[] {"getSlotViews"}, roleObj));
    } else {
      views = Reflect.iterable(Reflect.callQuiet(slotsView, new String[] {"getSlotViews"}));
    }
    for (Object view : views) {
      Object stacks =
          Reflect.callQuiet(view, new String[] {"getItemStacks", "getDisplayedIngredient"});
      for (Object stack : Reflect.iterable(stacks)) {
        String id = stackId(stack);
        if (id != null && !out.contains(id)) out.add(id);
      }
      if (out.isEmpty()) {
        Object ids = Reflect.callQuiet(view, new String[] {"getItemIds"});
        for (Object id : Reflect.iterable(ids)) {
          if (id != null) out.add(String.valueOf(id));
        }
      }
    }
    return out;
  }

  private static List<Map<String, Object>> jeiEntries(RecipeViewer viewer, String categoryId) {
    Object category = jeiCategory(viewer, categoryId);
    if (category == null) return Collections.emptyList();
    List<Map<String, Object>> out = new ArrayList<>();
    for (Object recipe : Reflect.iterable(jeiCategoryLookup(viewer, true))) {
      // no-op; iterate lookup below
    }
    for (Object recipe : Reflect.iterable(jeiRecipeLookup(viewer, category, true))) {
      out.add(jeiRecipeMap(viewer, category, recipe));
    }
    return out;
  }

  private static List<Map<String, Object>> jeiRecipes(RecipeViewer viewer, String query) {
    List<Map<String, Object>> out = new ArrayList<>();
    Object category = query == null || query.isEmpty() ? null : jeiCategory(viewer, query);
    if (category != null) {
      for (Object recipe : Reflect.iterable(jeiRecipeLookup(viewer, category, true))) {
        out.add(jeiRecipeMap(viewer, category, recipe));
      }
      return out;
    }
    if (query != null && !query.isEmpty()) {
      Object[] exact = jeiFindRecipe(viewer, query, true);
      if (exact != null) {
        out.add(jeiRecipeMap(viewer, exact[0], exact[1]));
        return out;
      }
    }
    String wanted = query == null ? "" : query;
    for (Object cat : Reflect.iterable(jeiCategoryLookup(viewer, true))) {
      for (Object recipe : Reflect.iterable(jeiRecipeLookup(viewer, cat, true))) {
        Map<String, Object> map = jeiRecipeMap(viewer, cat, recipe);
        if (wanted.isEmpty() || matchesItem(map, wanted)) out.add(map);
      }
    }
    return out;
  }

  private static Map<String, Object> jeiGetRecipe(RecipeViewer viewer, String recipeId) {
    Object[] match = jeiFindRecipe(viewer, recipeId, true);
    return match == null ? null : jeiRecipeMap(viewer, match[0], match[1]);
  }

  private static Map<String, Object> jeiInfo(RecipeViewer viewer, String id, boolean fluid) {
    for (Object mapObj : jeiRecipes(viewer, "")) {
      @SuppressWarnings("unchecked")
      Map<String, Object> map = (Map<String, Object>) mapObj;
      Object cat = map.get("category");
      if (cat == null || (!String.valueOf(cat).toLowerCase(Locale.ROOT).contains("info"))) continue;
      Object inputs = map.get("inputs");
      if (inputs instanceof Collection<?> && ((Collection<?>) inputs).contains(id)) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("id", id);
        info.put("type", fluid ? "fluid" : "item");
        info.put("pages", map.get("outputs"));
        info.put("recipes", Collections.singletonList(map));
        return info;
      }
    }
    return null;
  }

  private static List<Map<String, Object>> jeiSubtypes(RecipeViewer viewer, String itemId) {
    Map<String, Map<String, Object>> out = new LinkedHashMap<>();
    Object runtime = jeiRuntime(viewer);
    if (runtime != null) {
      Object ingredients = Reflect.callQuiet(runtime, new String[] {"getIngredientManager"});
      if (ingredients != null) {
        Object stacks = Reflect.callQuiet(ingredients, new String[] {"getAllItemStacks"});
        if (stacks == null) {
          Object type =
              Reflect.field(Reflect.findClass("mezz.jei.api.constants.VanillaTypes"), "ITEM");
          if (type != null)
            stacks = Reflect.callQuiet(ingredients, new String[] {"getAllIngredients"}, type);
        }
        for (Object stack : Reflect.iterable(stacks)) {
          addSubtype(stack, itemId, out);
        }
      }
    }
    if (out.isEmpty()) {
      for (Object recipe : jeiRecipes(viewer, "")) {
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) recipe;
        Object inputs = map.get("inputs");
        for (Object input : Reflect.iterable(inputs)) {
          if (String.valueOf(input).equals(itemId)) {
            Map<String, Object> sub = new LinkedHashMap<>();
            sub.put("id", itemId);
            sub.put("name", itemId);
            sub.put("empty", false);
            out.put(itemId, sub);
          }
        }
      }
    }
    return new ArrayList<>(out.values());
  }

  private static boolean jeiOpenCategory(RecipeViewer viewer, Object category) {
    Object runtime = jeiRuntime(viewer);
    if (runtime == null) return false;
    Object gui = Reflect.callOpt(runtime, new String[] {"getRecipesGui"});
    if (gui == null) return false;
    Object type = Reflect.callOpt(category, new String[] {"getRecipeType"});
    if (type == null) type = category;
    Object result =
        Reflect.callOpt(gui, new String[] {"showCategories"}, Collections.singletonList(type));
    if (result != Reflect.MISSING) return true;
    result = Reflect.callOpt(gui, new String[] {"openCategory"}, category);
    return result != Reflect.MISSING;
  }

  private static boolean jeiShowRecipe(RecipeViewer viewer, Object category, Object recipe) {
    Object runtime = jeiRuntime(viewer);
    if (runtime == null) return false;
    Object gui = Reflect.callOpt(runtime, new String[] {"getRecipesGui"});
    if (gui == null) return false;
    Object type = Reflect.callOpt(category, new String[] {"getRecipeType"});
    Object focus = Reflect.callOpt(gui, new String[] {"createFocusFactory"});
    Object result = Reflect.callOpt(gui, new String[] {"showRecipes"}, type, recipe);
    if (result == Reflect.MISSING) {
      result =
          Reflect.callOpt(
              gui, new String[] {"showRecipes"}, type, Collections.singletonList(recipe));
    }
    if (result == Reflect.MISSING) {
      result = Reflect.callOpt(gui, new String[] {"showRecipe"}, category, recipe);
    }
    return result != Reflect.MISSING;
  }

  // ------------------------------------------------------------------ REI

  private static Object reiDisplayRegistry() {
    Class<?> cls =
        Reflect.findClass("me.shedaniel.rei.api.client.registry.display.DisplayRegistry");
    return cls == null ? null : Reflect.callStaticQuiet(cls, new String[] {"getInstance"});
  }

  private static Map<?, ?> reiAllDisplays() {
    Object registry = reiDisplayRegistry();
    if (registry == null) return Collections.emptyMap();
    Object all = Reflect.callQuiet(registry, new String[] {"getAll"});
    if (all instanceof Map<?, ?>) return (Map<?, ?>) all;
    // Some REI versions return a collection of displays under getAll.
    Map<Object, List<Object>> grouped = new LinkedHashMap<>();
    for (Object display : Reflect.iterable(all)) {
      Object cat = Reflect.callQuiet(display, new String[] {"getCategoryIdentifier"});
      List<Object> group = grouped.computeIfAbsent(cat, k -> new ArrayList<>());
      group.add(display);
    }
    return grouped;
  }

  private static String reiDisplayId(Object display) {
    Object loc = Reflect.callOpt(display, new String[] {"getDisplayLocation", "getId"});
    if (loc instanceof Optional<?>) {
      Object inner = ((Optional<?>) loc).orElse(null);
      if (inner != null) return String.valueOf(inner);
    } else if (loc != null && loc != Reflect.MISSING) {
      return String.valueOf(loc);
    }
    return null;
  }

  private static String reiCategoryId(Object keyOrDisplay) {
    if (keyOrDisplay == null) return null;
    Object id =
        Reflect.callOpt(
            keyOrDisplay, new String[] {"getCategoryIdentifier", "getIdentifier", "getId"});
    if (id == null || id == Reflect.MISSING) id = keyOrDisplay;
    Object inner = Reflect.callOpt(id, new String[] {"getIdentifier", "getValue", "location"});
    if (inner != null && inner != Reflect.MISSING) id = inner;
    return String.valueOf(id);
  }

  private static Object reiCategoryRegistry() {
    Class<?> cls =
        Reflect.findClass("me.shedaniel.rei.api.client.registry.category.CategoryRegistry");
    return cls == null ? null : Reflect.callStaticQuiet(cls, new String[] {"getInstance"});
  }

  private static Object reiCategory(String categoryId) {
    Object registry = reiCategoryRegistry();
    if (registry != null) {
      Object id = McAccess.identifier(categoryId);
      Object category = Reflect.callOpt(registry, new String[] {"get"}, id);
      if (category == null) category = Reflect.callOpt(registry, new String[] {"get"}, categoryId);
      if (category != null && category != Reflect.MISSING) return category;
      for (Object cat :
          Reflect.iterable(Reflect.callQuiet(registry, new String[] {"getAll", "categories"}))) {
        if (categoryId.equals(reiCategoryId(cat))) return cat;
      }
    }
    for (Object key : reiAllDisplays().keySet()) {
      if (categoryId.equals(reiCategoryId(key))) return key;
    }
    return null;
  }

  private static Map<String, Object> reiCategoryMap(Object key) {
    Map<String, Object> out = new LinkedHashMap<>();
    String id = reiCategoryId(key);
    out.put("id", id);
    Object category = reiCategory(id);
    Object title =
        category == null
            ? null
            : Reflect.callQuiet(category, new String[] {"getTitle", "getName", "getCategoryId"});
    String titleText = Reflect.text(title);
    out.put("title", titleText == null ? id : titleText);
    out.put("name", titleText == null ? id : titleText);
    Object icon =
        category == null ? null : Reflect.callQuiet(category, new String[] {"getIcon", "getLogo"});
    out.put("icon", icon == null ? null : String.valueOf(icon));
    return out;
  }

  private static List<Map<String, Object>> reiCategories() {
    Set<String> seen = new LinkedHashSet<>();
    List<Map<String, Object>> out = new ArrayList<>();
    Object registry = reiCategoryRegistry();
    if (registry != null) {
      Object cats = Reflect.callQuiet(registry, new String[] {"getAll", "categories"});
      if (cats instanceof Map<?, ?>) {
        for (Object key : ((Map<?, ?>) cats).keySet()) {
          String id = reiCategoryId(key);
          if (id != null && seen.add(id)) out.add(reiCategoryMap(key));
        }
      } else {
        for (Object key : Reflect.iterable(cats)) {
          String id = reiCategoryId(key);
          if (id != null && seen.add(id)) out.add(reiCategoryMap(key));
        }
      }
    }
    for (Object key : reiAllDisplays().keySet()) {
      String id = reiCategoryId(key);
      if (id != null && seen.add(id)) out.add(reiCategoryMap(key));
    }
    return out;
  }

  private static Object reiFindDisplay(String recipeId) {
    for (List<Object> group : reiGroups()) {
      for (Object display : group) {
        if (recipeId.equals(reiDisplayId(display))) return display;
      }
    }
    return null;
  }

  private static List<List<Object>> reiGroups() {
    List<List<Object>> groups = new ArrayList<>();
    for (Object value : reiAllDisplays().values()) {
      List<Object> group = new ArrayList<>();
      for (Object d : Reflect.iterable(value)) if (d != null) group.add(d);
      groups.add(group);
    }
    return groups;
  }

  private static Map<String, Object> reiRecipeMap(Object display, String categoryId) {
    Map<String, Object> out = new LinkedHashMap<>();
    String id = reiDisplayId(display);
    out.put("id", id);
    out.put("recipeId", id);
    Object key = Reflect.callQuiet(display, new String[] {"getCategoryIdentifier"});
    String cat = categoryId == null || categoryId.isEmpty() ? reiCategoryId(key) : categoryId;
    out.put("category", cat);
    out.put("categoryId", cat);
    Object title =
        Reflect.callQuiet(display, new String[] {"getDisplayName", "getTitle", "getName"});
    String titleText = Reflect.text(title);
    out.put("title", titleText == null ? id : titleText);
    out.put("name", titleText == null ? id : titleText);
    out.put("type", "rei");
    out.put("class", display.getClass().getSimpleName());
    List<String> inputs = entryIds(Reflect.callQuiet(display, new String[] {"getInputEntries"}));
    List<String> outputs = entryIds(Reflect.callQuiet(display, new String[] {"getOutputEntries"}));
    out.put("inputs", inputs);
    out.put("outputs", outputs);
    out.put("input", inputs);
    out.put("output", outputs);
    out.put("hidden", id != null && reiHidden(id));
    return out;
  }

  private static List<Map<String, Object>> reiEntries(String categoryId) {
    List<Map<String, Object>> out = new ArrayList<>();
    for (Map.Entry<?, ?> e : reiAllDisplays().entrySet()) {
      String id = reiCategoryId(e.getKey());
      if (!categoryId.equals(id)) continue;
      for (Object display : Reflect.iterable(e.getValue())) {
        out.add(reiRecipeMap(display, id));
      }
    }
    return out;
  }

  private static List<Map<String, Object>> reiRecipes(String query) {
    List<Map<String, Object>> out = new ArrayList<>();
    if (query != null && !query.isEmpty()) {
      for (Map.Entry<?, ?> e : reiAllDisplays().entrySet()) {
        String cid = reiCategoryId(e.getKey());
        if (!query.equals(cid)) continue;
        for (Object display : Reflect.iterable(e.getValue())) out.add(reiRecipeMap(display, cid));
      }
      if (!out.isEmpty()) return out;
      Object exact = reiFindDisplay(query);
      if (exact != null) {
        out.add(reiRecipeMap(exact, null));
        return out;
      }
    }
    String wanted = query == null ? "" : query;
    for (Map.Entry<?, ?> e : reiAllDisplays().entrySet()) {
      String cid = reiCategoryId(e.getKey());
      for (Object display : Reflect.iterable(e.getValue())) {
        Map<String, Object> map = reiRecipeMap(display, cid);
        if (wanted.isEmpty() || matchesItem(map, wanted)) out.add(map);
      }
    }
    return out;
  }

  private static Map<String, Object> reiGetRecipe(String recipeId) {
    Object display = reiFindDisplay(recipeId);
    return display == null ? null : reiRecipeMap(display, null);
  }

  private static boolean reiHidden(String recipeId) {
    Object display = reiFindDisplay(recipeId);
    if (display == null) return false;
    Object registry = reiDisplayRegistry();
    if (registry == null) return false;
    Object loc = Reflect.callQuiet(display, new String[] {"getDisplayLocation"});
    if (loc instanceof Optional<?>) loc = ((Optional<?>) loc).orElse(null);
    Object result =
        Reflect.callQuiet(
            registry, new String[] {"isDisplayHidden", "isHidden", "isRecipeHidden"}, display);
    if (result instanceof Boolean) return (Boolean) result;
    if (loc != null) {
      result =
          Reflect.callQuiet(
              registry, new String[] {"isDisplayHidden", "isHidden", "isRecipeHidden"}, loc);
      if (result instanceof Boolean) return (Boolean) result;
    }
    return false;
  }

  private static Map<String, Object> reiInfo(String id, boolean fluid) {
    for (Object mapObj : reiRecipes("")) {
      @SuppressWarnings("unchecked")
      Map<String, Object> map = (Map<String, Object>) mapObj;
      Object cat = map.get("category");
      if (cat == null || !String.valueOf(cat).toLowerCase(Locale.ROOT).contains("info")) continue;
      Object inputs = map.get("inputs");
      if (inputs instanceof Collection<?> && ((Collection<?>) inputs).contains(id)) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("id", id);
        info.put("type", fluid ? "fluid" : "item");
        info.put("pages", map.get("outputs"));
        info.put("recipes", Collections.singletonList(map));
        return info;
      }
    }
    return null;
  }

  private static List<Map<String, Object>> reiSubtypes(String itemId) {
    Map<String, Map<String, Object>> out = new LinkedHashMap<>();
    for (List<Object> group : reiGroups()) {
      for (Object display : group) {
        Object inputs = Reflect.callQuiet(display, new String[] {"getInputEntries"});
        for (Object entry : Reflect.iterable(inputs)) {
          for (Object stack : Reflect.iterable(entry)) {
            addSubtype(stack, itemId, out);
          }
        }
        Object outputs = Reflect.callQuiet(display, new String[] {"getOutputEntries"});
        for (Object entry : Reflect.iterable(outputs)) {
          for (Object stack : Reflect.iterable(entry)) {
            addSubtype(stack, itemId, out);
          }
        }
      }
    }
    return new ArrayList<>(out.values());
  }

  private static boolean reiOpenCategory(Object category) {
    Class<?> helper = Reflect.findClass("me.shedaniel.rei.api.client.ClientHelper");
    if (helper == null) return false;
    Object instance = Reflect.callStaticQuiet(helper, new String[] {"getInstance"});
    if (instance == null) return false;
    Object result = Reflect.callOpt(instance, new String[] {"openCategory"}, category, null);
    if (result == Reflect.MISSING)
      result = Reflect.callOpt(instance, new String[] {"openCategory"}, category);
    return result != Reflect.MISSING;
  }

  private static boolean reiShowRecipe(Object display) {
    Class<?> helper = Reflect.findClass("me.shedaniel.rei.api.client.ClientHelper");
    if (helper != null) {
      Object instance = Reflect.callStaticQuiet(helper, new String[] {"getInstance"});
      if (instance != null) {
        Object result =
            Reflect.callOpt(instance, new String[] {"openRecipe", "showRecipe"}, display);
        if (result != Reflect.MISSING) return true;
      }
    }
    // ViewSearchBuilder.builder().addRecipe(display).open()
    Class<?> builder = Reflect.findClass("me.shedaniel.rei.api.client.view.ViewSearchBuilder");
    if (builder != null) {
      Object b = Reflect.callStaticQuiet(builder, new String[] {"builder"});
      if (b != null) {
        Object added = Reflect.callOpt(b, new String[] {"addRecipe"}, display);
        if (added != null && added != Reflect.MISSING) b = added;
        Object opened = Reflect.callOpt(b, new String[] {"open"});
        if (opened != Reflect.MISSING) return true;
      }
    }
    return false;
  }

  // ------------------------------------------------------------------ shared helpers

  private static List<String> entryIds(Object entries) {
    List<String> out = new ArrayList<>();
    for (Object entry : Reflect.iterable(entries)) {
      if (entry == null) continue;
      for (Object stack : Reflect.iterable(entry)) {
        String id = stackId(stack);
        if (id != null && !out.contains(id)) out.add(id);
      }
    }
    return out;
  }

  private static String stackId(Object stack) {
    if (stack == null) return null;
    Object empty = Reflect.callOpt(stack, new String[] {"isEmpty"});
    if (empty instanceof Boolean && (Boolean) empty) return null;
    Object value = Reflect.callOpt(stack, new String[] {"getValue", "getItemStack", "getItem"});
    if (value == null || value == Reflect.MISSING) value = stack;
    Object item = Reflect.callOpt(value, new String[] {"getItem", "getItemStack"});
    if (item != null && item != Reflect.MISSING && !(item instanceof String)) {
      String id = McAccess.registryId("item", item);
      if (id != null && !"minecraft:air".equals(id)) return id;
    }
    String id = McAccess.registryId("item", value);
    if (id != null && !"minecraft:air".equals(id)) return id;
    Object stackId = Reflect.callOpt(stack, new String[] {"getId"});
    if (stackId != null && stackId != Reflect.MISSING) {
      String s = String.valueOf(stackId);
      if (!s.isEmpty() && s.contains(":")) return s;
    }
    // Fluid stacks.
    Object fluid = Reflect.callOpt(value, new String[] {"getFluid", "getFluidStack"});
    if (fluid != null && fluid != Reflect.MISSING) {
      String fid = McAccess.registryId("fluid", fluid);
      if (fid != null) return fid;
    }
    return null;
  }

  private static void collectSubtypeStacks(
      Object entry, String itemId, Map<String, Map<String, Object>> out) {
    for (Object stack : Reflect.iterable(entry)) {
      addSubtype(stack, itemId, out);
    }
  }

  private static void addSubtype(
      Object stack, String itemId, Map<String, Map<String, Object>> out) {
    if (stack == null) return;
    Object empty = Reflect.callOpt(stack, new String[] {"isEmpty"});
    if (empty instanceof Boolean && (Boolean) empty) return;
    Object value = Reflect.callOpt(stack, new String[] {"getValue", "getItemStack", "getItem"});
    if (value == null || value == Reflect.MISSING) value = stack;
    Object itemStack = value;
    Object item = Reflect.callOpt(value, new String[] {"getItem", "getItemStack"});
    if (item != null && item != Reflect.MISSING) itemStack = value;
    SlotInfo info = McAccess.stackInfo(itemStack);
    if (!info.empty() && !itemId.equals(info.id())) return;
    if (info.empty()) {
      // Fall back to stack id string comparison.
      String sid = stackId(stack);
      if (!itemId.equals(sid)) return;
    }
    Map<String, Object> sub = new LinkedHashMap<>();
    sub.put("id", itemId);
    sub.put("count", info.empty() ? 1 : info.count());
    if (!info.empty() && info.nbt() != null) sub.put("nbt", info.nbt());
    sub.put("name", itemId);
    String key = itemId + "|" + (info.nbt() == null ? "" : info.nbt().toString());
    out.put(key, sub);
  }

  private static boolean matchesItem(Map<String, Object> map, String wanted) {
    for (String key : new String[] {"inputs", "outputs", "input", "output"}) {
      Object value = map.get(key);
      for (Object item : Reflect.iterable(value)) {
        if (wanted.equals(String.valueOf(item))) return true;
      }
    }
    return false;
  }

  private static String stringAt(Map<String, Object> map, String key) {
    Object value = map.get(key);
    return value == null ? null : String.valueOf(value);
  }
}
