package net.minecheck.common.script;

import java.util.Map;
import net.minecheck.platform.api.RecipeViewer;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

/** Generic semantic recipe-viewer action (#538), optionally bound to a viewer id. */
final class ViewerAction extends VarArgFunction {

  private final LuaApiContext api;
  private final String name;
  private final String boundViewerId;

  ViewerAction(LuaApiContext api, String name) {
    this(api, name, null);
  }

  ViewerAction(LuaApiContext api, String name, String boundViewerId) {
    this.api = api;
    this.name = name;
    this.boundViewerId = boundViewerId;
  }

  private RecipeViewer viewer(String viewerId) {
    try {
      RecipeViewer viewer =
          viewerId == null ? api.services.recipeViewer() : api.services.recipeViewer(viewerId);
      return viewer == null || !viewer.isAvailable() ? null : viewer;
    } catch (RuntimeException e) {
      throw LuaApiContext.wrap(name, e);
    }
  }

  private String resolveViewerId(Varargs args, int directArg) {
    if (boundViewerId != null) {
      return boundViewerId;
    }
    if (args.narg() < directArg) {
      return null;
    }
    LuaValue value = args.arg(directArg);
    if (value.isstring()) {
      return value.checkjstring();
    }
    return null;
  }

  @Override
  public Varargs invoke(Varargs args) {
    api.requireClient();
    int offset = boundViewerId != null ? 0 : 1;
    try {
      switch (name) {
        case "listCategories":
          {
            String viewerId = resolveViewerId(args, 1);
            RecipeViewer viewer = viewer(viewerId);
            if (viewer == null) {
              return new LuaTable();
            }
            return LuaApiContext.mapListToLua(api.callOnClientThread(viewer::listCategories));
          }
        case "listEntries":
          {
            String categoryId = args.arg(1).checkjstring();
            String viewerId = resolveViewerId(args, 2);
            RecipeViewer viewer = viewer(viewerId);
            if (viewer == null) {
              return new LuaTable();
            }
            return LuaApiContext.mapListToLua(
                api.callOnClientThread(() -> viewer.listEntries(categoryId)));
          }
        case "listRecipes":
          {
            String query = offset == 0 ? args.arg(1).optjstring("") : args.arg(1).optjstring("");
            String viewerId = resolveViewerId(args, 2);
            RecipeViewer viewer = viewer(viewerId);
            if (viewer == null) {
              return new LuaTable();
            }
            return LuaApiContext.mapListToLua(
                api.callOnClientThread(() -> viewer.listRecipes(query)));
          }
        case "hasRecipe":
          {
            String id = args.arg(1).checkjstring();
            RecipeViewer viewer = viewer(resolveViewerId(args, 2));
            if (viewer == null) {
              return LuaValue.FALSE;
            }
            return LuaValue.valueOf(api.callOnClientThread(() -> viewer.hasRecipe(id)));
          }
        case "isRecipeHidden":
          {
            String id = args.arg(1).checkjstring();
            RecipeViewer viewer = viewer(resolveViewerId(args, 2));
            if (viewer == null) {
              return LuaValue.FALSE;
            }
            return LuaValue.valueOf(api.callOnClientThread(() -> viewer.isRecipeHidden(id)));
          }
        case "getRecipe":
          {
            String id = args.arg(1).checkjstring();
            RecipeViewer viewer = viewer(resolveViewerId(args, 2));
            if (viewer == null) {
              return LuaValue.NIL;
            }
            Map<String, Object> recipe = api.callOnClientThread(() -> viewer.getRecipe(id));
            return recipe == null ? LuaValue.NIL : LuaApiContext.mapToLua(recipe);
          }
        case "getItemInfo":
          {
            String id = args.arg(1).checkjstring();
            RecipeViewer viewer = viewer(resolveViewerId(args, 2));
            if (viewer == null) {
              return LuaValue.NIL;
            }
            Map<String, Object> info = api.callOnClientThread(() -> viewer.getItemInfo(id));
            return info == null ? LuaValue.NIL : LuaApiContext.mapToLua(info);
          }
        case "getFluidInfo":
          {
            String id = args.arg(1).checkjstring();
            RecipeViewer viewer = viewer(resolveViewerId(args, 2));
            if (viewer == null) {
              return LuaValue.NIL;
            }
            Map<String, Object> info = api.callOnClientThread(() -> viewer.getFluidInfo(id));
            return info == null ? LuaValue.NIL : LuaApiContext.mapToLua(info);
          }
        case "getSubtypes":
          {
            String id = args.arg(1).checkjstring();
            RecipeViewer viewer = viewer(resolveViewerId(args, 2));
            if (viewer == null) {
              return new LuaTable();
            }
            return LuaApiContext.mapListToLua(api.callOnClientThread(() -> viewer.getSubtypes(id)));
          }
        case "getGroups":
          {
            RecipeViewer viewer = viewer(resolveViewerId(args, 1));
            if (viewer == null) {
              return new LuaTable();
            }
            return LuaApiContext.mapListToLua(api.callOnClientThread(viewer::getGroups));
          }
        case "isIndexed":
          {
            RecipeViewer viewer = viewer(resolveViewerId(args, 1));
            if (viewer == null) {
              return LuaValue.FALSE;
            }
            return LuaValue.valueOf(api.callOnClientThread(viewer::isIndexed));
          }
        case "openCategory":
          {
            String categoryId = args.arg(1).checkjstring();
            RecipeViewer viewer = viewer(resolveViewerId(args, 2));
            if (viewer == null) {
              return LuaValue.FALSE;
            }
            return LuaValue.valueOf(api.callOnClientThread(() -> viewer.openCategory(categoryId)));
          }
        case "showRecipe":
          {
            String recipeId = args.arg(1).checkjstring();
            RecipeViewer viewer = viewer(resolveViewerId(args, 2));
            if (viewer == null) {
              return LuaValue.FALSE;
            }
            return LuaValue.valueOf(api.callOnClientThread(() -> viewer.showRecipe(recipeId)));
          }
        case "waitForViewerIndex":
          {
            String viewerId;
            double timeout;
            if (boundViewerId != null) {
              viewerId = boundViewerId;
              timeout = args.arg(1).optdouble(api.config.defaultTimeout());
            } else if (args.arg1().isstring()) {
              viewerId = args.arg1().checkjstring();
              timeout = args.arg(2).optdouble(api.config.defaultTimeout());
            } else {
              viewerId = null;
              timeout = args.arg(1).optdouble(api.config.defaultTimeout());
            }
            RecipeViewer viewer = viewer(viewerId);
            if (viewer == null) {
              return LuaValue.FALSE;
            }
            boolean ready =
                api.await(() -> api.callOnClientThread(viewer::isIndexed), (long) (timeout * 1000));
            return LuaValue.valueOf(ready);
          }
        default:
          throw new LuaError("unknown recipe viewer action: " + name);
      }
    } catch (LuaError e) {
      throw e;
    } catch (RuntimeException e) {
      throw LuaApiContext.wrap(name, e);
    }
  }
}
