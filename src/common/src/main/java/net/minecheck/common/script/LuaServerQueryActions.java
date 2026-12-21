package net.minecheck.common.script;

import java.util.Map;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

/** Server registry/resource queries and reload synchronization (#540). */
final class LuaServerQueryActions {

  private LuaServerQueryActions() {}

  static void register(
      LuaApiContext api, LuaTable minecheck, LuaTable clientSide, LuaTable serverSide) {
    RegistryQuery registryQuery = new RegistryQuery(api);
    minecheck.set("registry", registryQuery);
    minecheck.set("hasResource", new HasResource(api));
    minecheck.set("readResource", new ReadResource(api));
    minecheck.set("listResources", new ListResources(api));
    serverSide.set("registry", registryQuery);
    serverSide.set("listRegistry", new ListRegistry(api));
    serverSide.set("registryEntry", new RegistryEntry(api));
    serverSide.set("hasResource", new HasResource(api));
    serverSide.set("readResource", new ReadResource(api));
    serverSide.set("listResources", new ListResources(api));
    serverSide.set("recipe", new RecipeQuery(api));
    serverSide.set("recipes", new RecipesList(api));
    serverSide.set("lootTable", new LootTableQuery(api));
    serverSide.set("tags", new TagsQuery(api));
    serverSide.set("reloadResources", new ReloadResources(api));
    serverSide.set("isReloading", new IsReloading(api));
    serverSide.set("waitForReload", new WaitForReload(api));
  }

  static final class RegistryQuery extends VarArgFunction {
    private final LuaApiContext api;

    RegistryQuery(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      String registryId = args.arg1().checkjstring();
      if (api.server == null) {
        return args.narg() >= 2 ? LuaValue.NIL : new LuaTable();
      }
      try {
        if (args.narg() >= 2 && !args.arg(2).isnil()) {
          Map<String, Object> entry =
              api.server.getRegistryEntry(registryId, args.arg(2).checkjstring());
          return entry == null ? LuaValue.NIL : LuaApiContext.mapToLua(entry);
        }
        return LuaApiContext.stringsToLua(api.server.listRegistry(registryId));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("registry", e);
      }
    }
  }

  static final class ListRegistry extends VarArgFunction {
    private final LuaApiContext api;

    ListRegistry(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String registryId = args.arg1().checkjstring();
      try {
        return LuaApiContext.stringsToLua(api.server.listRegistry(registryId));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("listRegistry", e);
      }
    }
  }

  static final class RegistryEntry extends VarArgFunction {
    private final LuaApiContext api;

    RegistryEntry(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String registryId = args.arg1().checkjstring();
      String entryId = args.arg(2).checkjstring();
      try {
        Map<String, Object> entry = api.server.getRegistryEntry(registryId, entryId);
        return entry == null ? LuaValue.NIL : LuaApiContext.mapToLua(entry);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("registryEntry", e);
      }
    }
  }

  static final class HasResource extends VarArgFunction {
    private final LuaApiContext api;

    HasResource(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String packType = args.arg1().checkjstring();
      String id = args.arg(2).checkjstring();
      try {
        return LuaValue.valueOf(api.server.hasResource(packType, id));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("hasResource", e);
      }
    }
  }

  static final class ReadResource extends VarArgFunction {
    private final LuaApiContext api;

    ReadResource(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String packType = args.arg1().checkjstring();
      String id = args.arg(2).checkjstring();
      try {
        String text = api.server.readResource(packType, id);
        if (text == null) {
          return LuaValue.NIL;
        }
        if (args.arg(3).istable() && args.arg(3).checktable().get("json").optboolean(false)) {
          // Minimal JSON value conversion is delegated to platform-aware callers; return raw text
          // when parsing is unavailable so scripts can fall back explicitly.
          return LuaValue.valueOf(text);
        }
        return LuaValue.valueOf(text);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("readResource", e);
      }
    }
  }

  static final class ListResources extends VarArgFunction {
    private final LuaApiContext api;

    ListResources(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String packType = args.arg1().checkjstring();
      String prefix = args.arg(2).isnil() ? null : args.arg(2).optjstring(null);
      try {
        return LuaApiContext.stringsToLua(api.server.listResources(packType, prefix));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("listResources", e);
      }
    }
  }

  static final class RecipeQuery extends VarArgFunction {
    private final LuaApiContext api;

    RecipeQuery(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String id = args.arg1().checkjstring();
      try {
        Map<String, Object> recipe = api.server.getRecipe(id);
        return recipe == null ? LuaValue.NIL : LuaApiContext.mapToLua(recipe);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("recipe", e);
      }
    }
  }

  static final class RecipesList extends VarArgFunction {
    private final LuaApiContext api;

    RecipesList(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      try {
        return LuaApiContext.stringsToLua(api.server.listRecipes());
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("recipes", e);
      }
    }
  }

  static final class LootTableQuery extends VarArgFunction {
    private final LuaApiContext api;

    LootTableQuery(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String id = args.arg1().checkjstring();
      try {
        Map<String, Object> table = api.server.getLootTable(id);
        return table == null ? LuaValue.NIL : LuaApiContext.mapToLua(table);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("lootTable", e);
      }
    }
  }

  static final class TagsQuery extends VarArgFunction {
    private final LuaApiContext api;

    TagsQuery(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String registryId = args.arg1().checkjstring();
      String tagId = args.arg(2).isnil() ? null : args.arg(2).optjstring(null);
      try {
        Map<String, Object> tags = api.server.getTags(registryId, tagId);
        return tags == null ? LuaValue.NIL : LuaApiContext.mapToLua(tags);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("tags", e);
      }
    }
  }

  static final class IsReloading extends VarArgFunction {
    private final LuaApiContext api;

    IsReloading(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      try {
        return LuaValue.valueOf(api.server.isReloading());
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("isReloading", e);
      }
    }
  }

  static final class ReloadResources extends VarArgFunction {
    private final LuaApiContext api;

    ReloadResources(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      long deadline = api.deadline(args, 1);
      try {
        boolean started = api.server.startReload();
        if (!started) {
          api.server.runCommand("reload");
        }
        boolean sawReloading = api.server.isReloading();
        while (api.server.isReloading()) {
          if (api.clock.getAsLong() > deadline) {
            return LuaValue.FALSE;
          }
          api.globals.yield(LuaValue.NIL);
        }
        // A command-driven reload may start asynchronously on the next server tick.
        if (!sawReloading) {
          api.globals.yield(LuaValue.NIL);
          while (api.server.isReloading()) {
            if (api.clock.getAsLong() > deadline) {
              return LuaValue.FALSE;
            }
            api.globals.yield(LuaValue.NIL);
          }
        }
        return LuaValue.TRUE;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("reloadResources", e);
      }
    }
  }

  static final class WaitForReload extends VarArgFunction {
    private final LuaApiContext api;

    WaitForReload(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      long deadline = api.deadline(args, 1);
      try {
        // Give a just-issued reload command one server tick to enter the reloading state.
        if (!api.server.isReloading()) {
          api.globals.yield(LuaValue.NIL);
        }
        while (api.server.isReloading()) {
          if (api.clock.getAsLong() > deadline) {
            return LuaValue.FALSE;
          }
          api.globals.yield(LuaValue.NIL);
        }
        return LuaValue.TRUE;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("waitForReload", e);
      }
    }
  }
}
