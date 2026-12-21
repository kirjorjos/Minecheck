package net.minecheck.common.script;

import java.util.Map;
import net.minecheck.platform.api.BlockPosition;
import net.minecheck.platform.api.BlockStateInfo;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

/** Block state, fluid, redstone and environment queries (#534). */
final class LuaBlockActions {

  private LuaBlockActions() {}

  static void register(
      LuaApiContext api, LuaTable minecheck, LuaTable clientSide, LuaTable serverSide) {
    clientSide.set("getBlockState", new GetBlockState(api, true));
    serverSide.set("getBlockState", new GetBlockState(api, false));
    clientSide.set("getBiome", new GetBiome(api, true));
    serverSide.set("getBiome", new GetBiome(api, false));
    clientSide.set("listDimensions", new ListDimensions(api));
    serverSide.set("listDimensions", new ListDimensions(api));
    serverSide.set("getDimension", new GetDimension(api));
    serverSide.set("setBlockState", new SetBlockState(api));
    serverSide.set("simulateUse", new SimulateUse(api));
  }

  static String dimensionArg(Varargs args, int index) {
    if (args.narg() < index || args.arg(index).isnil()) {
      return null;
    }
    if (args.arg(index).istable()) {
      LuaValue d = args.arg(index).checktable().get("dimension");
      return d.isnil() ? null : d.checkjstring();
    }
    return args.arg(index).checkjstring();
  }

  static final class GetBlockState extends VarArgFunction {
    private final LuaApiContext api;
    private final boolean clientSide;

    GetBlockState(LuaApiContext api, boolean clientSide) {
      this.api = api;
      this.clientSide = clientSide;
    }

    @Override
    public Varargs invoke(Varargs args) {
      BlockPosition pos = LuaApiContext.blockPos(args.arg1());
      String dimension = dimensionArg(args, 2);
      try {
        BlockStateInfo state =
            clientSide
                ? api.callOnClientThread(() -> api.client.getBlockState(pos, dimension))
                : api.server.getBlockState(pos, dimension);
        LuaTable t = LuaApiContext.blockStateToLua(state);
        return t == null ? LuaValue.NIL : t;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getBlockState", e);
      }
    }
  }

  static final class GetBiome extends VarArgFunction {
    private final LuaApiContext api;
    private final boolean clientSide;

    GetBiome(LuaApiContext api, boolean clientSide) {
      this.api = api;
      this.clientSide = clientSide;
    }

    @Override
    public Varargs invoke(Varargs args) {
      BlockPosition pos = LuaApiContext.blockPos(args.arg1());
      String dimension = dimensionArg(args, 2);
      try {
        String biome =
            clientSide
                ? api.callOnClientThread(() -> api.client.getBiome(pos, dimension))
                : api.server.getBiome(pos, dimension);
        return biome == null ? LuaValue.NIL : LuaValue.valueOf(biome);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getBiome", e);
      }
    }
  }

  static final class ListDimensions extends VarArgFunction {
    private final LuaApiContext api;

    ListDimensions(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      try {
        if (api.client != null && !api.services.dedicatedServer()) {
          return LuaApiContext.stringsToLua(api.callOnClientThread(api.client::listDimensions));
        }
        api.requireServer();
        return LuaApiContext.stringsToLua(api.server.listDimensions());
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("listDimensions", e);
      }
    }
  }

  static final class GetDimension extends VarArgFunction {
    private final LuaApiContext api;

    GetDimension(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String id = args.arg1().isnil() ? null : args.arg1().checkjstring();
      try {
        return LuaApiContext.mapToLua(api.server.getDimension(id));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getDimension", e);
      }
    }
  }

  static final class SetBlockState extends VarArgFunction {
    private final LuaApiContext api;

    SetBlockState(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      BlockPosition pos = LuaApiContext.blockPos(args.arg1());
      String id = args.arg(2).checkjstring();
      Map<String, String> properties = LuaApiContext.stringMap(args.arg(3));
      String nbt = "";
      boolean replace = true;
      String fluidId = null;
      if (args.arg(4).istable()) {
        LuaTable table = args.arg(4).checktable();
        if (table.get("nbt").istable()) {
          LuaTable t = table.get("nbt").checktable();
          StringBuilder sb = new StringBuilder("{");
          boolean first = true;
          Varargs n = t.next(LuaValue.NIL);
          while (!n.arg1().isnil()) {
            if (!first) {
              sb.append(',');
            }
            sb.append(n.arg1().tojstring())
                .append(':')
                .append(
                    LuaValue.valueOf(
                        LuaApiContext.luaToJava(n.arg(2)) instanceof String
                            ? "\"" + LuaApiContext.luaToJava(n.arg(2)) + "\""
                            : String.valueOf(LuaApiContext.luaToJava(n.arg(2)))));
            first = false;
            n = t.next(n.arg1());
          }
          nbt = sb.append('}').toString();
        }
        if (!table.get("fluid").isnil()) {
          LuaValue fluid = table.get("fluid");
          fluidId =
              fluid.istable()
                  ? fluid.checktable().get("id").optjstring(null)
                  : fluid.optjstring(null);
        }
      } else if (args.arg(4).isstring()) {
        nbt = args.arg(4).tojstring();
      }
      if (!args.arg(5).isnil()) {
        replace = args.arg(5).optboolean(true);
      }
      if (!args.arg(6).isnil()) {
        fluidId = args.arg(6).optjstring(null);
      }
      try {
        boolean ok =
            api.server.setBlockState(
                id, pos.x(), pos.y(), pos.z(), nbt, replace, properties, fluidId);
        return LuaValue.valueOf(ok);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("setBlockState", e);
      }
    }
  }

  static final class SimulateUse extends VarArgFunction {
    private final LuaApiContext api;

    SimulateUse(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String player = args.arg1().checkjstring();
      BlockPosition pos = LuaApiContext.blockPos(args.arg(2));
      String face = args.arg(3).isnil() ? "north" : args.arg(3).optjstring("north");
      String hand = args.arg(4).isnil() ? "main" : args.arg(4).optjstring("main");
      boolean sneaking = args.arg(5).optboolean(false);
      try {
        return LuaValue.valueOf(api.server.simulateUse(player, pos, face, hand, sneaking));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("simulateUse", e);
      }
    }
  }
}
