package net.minecheck.common.script;

import org.luaj.vm2.LuaTable;

/** Recipe viewer semantic queries (#538). */
final class LuaViewerActions {

  private LuaViewerActions() {}

  static void register(
      LuaApiContext api, LuaTable minecheck, LuaTable clientSide, LuaTable serverSide) {
    for (String name :
        new String[] {
          "listCategories",
          "listEntries",
          "listRecipes",
          "hasRecipe",
          "isRecipeHidden",
          "getRecipe",
          "getItemInfo",
          "getFluidInfo",
          "getSubtypes",
          "getGroups",
          "isIndexed",
          "openCategory",
          "showRecipe",
          "waitForViewerIndex"
        }) {
      clientSide.set(name, new ViewerAction(api, name));
    }
  }
}
