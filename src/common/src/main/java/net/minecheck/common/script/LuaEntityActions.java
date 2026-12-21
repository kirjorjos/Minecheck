package net.minecheck.common.script;

import java.util.Map;
import net.minecheck.platform.api.SlotInfo;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

/** Entity data and entity actions (#533). */
final class LuaEntityActions {

  private LuaEntityActions() {}

  static void register(
      LuaApiContext api, LuaTable minecheck, LuaTable clientSide, LuaTable serverSide) {
    serverSide.set("getEntityData", new GetEntityData(api));
    serverSide.set("findEntity", new FindEntity(api));
    serverSide.set("setEntityNbt", new SetEntityNbt(api));
    serverSide.set("hurtEntity", new HurtEntity(api));
    serverSide.set("healEntity", new HealEntity(api));
    serverSide.set("killEntity", new KillEntity(api));
    serverSide.set("removeEntity", new RemoveEntity(api));
    serverSide.set("setEquipment", new SetEntityEquipment(api));
    serverSide.set("setAttribute", new SetEntityAttribute(api));
  }

  static String target(Varargs args, int index) {
    LuaValue value = args.arg(index);
    if (value.isnumber()) {
      return String.valueOf(value.checkint());
    }
    return value.checkjstring();
  }

  static final class GetEntityData extends VarArgFunction {
    private final LuaApiContext api;

    GetEntityData(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String target = target(args, 1);
      try {
        Map<String, Object> data = api.server.getEntityData(target);
        return data == null ? LuaValue.NIL : LuaApiContext.mapToLua(data);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getEntityData", e);
      }
    }
  }

  static final class FindEntity extends VarArgFunction {
    private final LuaApiContext api;

    FindEntity(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String target = target(args, 1);
      try {
        Map<String, Object> data = api.server.getEntityData(target);
        return data == null ? LuaValue.NIL : LuaApiContext.mapToLua(data);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("findEntity", e);
      }
    }
  }

  static final class SetEntityNbt extends VarArgFunction {
    private final LuaApiContext api;

    SetEntityNbt(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String target = target(args, 1);
      String snbt = args.arg(2).istable() ? snbt(args.arg(2)) : args.arg(2).checkjstring();
      try {
        return LuaValue.valueOf(api.server.setEntityNbt(target, snbt));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("setEntityNbt", e);
      }
    }
  }

  private static String snbt(LuaValue table) {
    // Small local SNBT writer matching the form used by spawnEntity/spawnBlock.
    Object converted = LuaApiContext.luaToJava(table);
    return snbtValue(converted);
  }

  private static String snbtValue(Object v) {
    if (v == null) {
      return "";
    }
    if (v instanceof Boolean b) {
      return b ? "1b" : "0b";
    }
    if (v instanceof String s) {
      return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
    if (v instanceof Number n) {
      double d = n.doubleValue();
      if (d == Math.floor(d) && !Double.isInfinite(d) && Math.abs(d) < 1e15) {
        return (long) d + "L";
      }
      return Double.toString(d);
    }
    if (v instanceof Map<?, ?> m) {
      StringBuilder sb = new StringBuilder("{");
      boolean first = true;
      for (Map.Entry<?, ?> e : m.entrySet()) {
        if (!first) {
          sb.append(',');
        }
        sb.append(e.getKey()).append(':').append(snbtValue(e.getValue()));
        first = false;
      }
      return sb.append('}').toString();
    }
    if (v instanceof java.util.List<?> l) {
      StringBuilder sb = new StringBuilder("[");
      for (int i = 0; i < l.size(); i++) {
        if (i > 0) {
          sb.append(',');
        }
        sb.append(snbtValue(l.get(i)));
      }
      return sb.append(']').toString();
    }
    return "\"" + String.valueOf(v) + "\"";
  }

  static final class HurtEntity extends VarArgFunction {
    private final LuaApiContext api;

    HurtEntity(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String target = target(args, 1);
      double amount = args.arg(2).checkdouble();
      String source = args.arg(3).isnil() ? null : args.arg(3).checkjstring();
      try {
        return LuaValue.valueOf(api.server.hurtEntity(target, amount, source));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("hurtEntity", e);
      }
    }
  }

  static final class HealEntity extends VarArgFunction {
    private final LuaApiContext api;

    HealEntity(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String target = target(args, 1);
      double amount = args.arg(2).checkdouble();
      try {
        return LuaValue.valueOf(api.server.healEntity(target, amount));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("healEntity", e);
      }
    }
  }

  static final class KillEntity extends VarArgFunction {
    private final LuaApiContext api;

    KillEntity(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String target = target(args, 1);
      try {
        return LuaValue.valueOf(api.server.killEntity(target));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("killEntity", e);
      }
    }
  }

  static final class RemoveEntity extends VarArgFunction {
    private final LuaApiContext api;

    RemoveEntity(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String target = target(args, 1);
      try {
        return LuaValue.valueOf(api.server.removeEntity(target));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("removeEntity", e);
      }
    }
  }

  static final class SetEntityEquipment extends VarArgFunction {
    private final LuaApiContext api;

    SetEntityEquipment(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String target = target(args, 1);
      String slot = args.arg(2).checkjstring();
      SlotInfo stack = LuaApiContext.slotFromLua(args.arg(3), "setEquipment");
      try {
        return LuaValue.valueOf(api.server.setEntityEquipment(target, slot, stack));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("setEquipment", e);
      }
    }
  }

  static final class SetEntityAttribute extends VarArgFunction {
    private final LuaApiContext api;

    SetEntityAttribute(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String target = target(args, 1);
      String attribute = args.arg(2).checkjstring();
      double value = args.arg(3).checkdouble();
      try {
        return LuaValue.valueOf(api.server.setEntityAttribute(target, attribute, value));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("setAttribute", e);
      }
    }
  }
}
