package net.minecheck.common.script;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecheck.platform.api.BlockPosition;
import net.minecheck.platform.api.CommandLine;
import net.minecheck.platform.api.ScreenInfo;
import net.minecheck.platform.api.WidgetInfo;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaFunction;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

/** Interaction simulation, screen lifecycle, widget and tooltip inspection (#535, #536). */
final class LuaInteractionActions {

  private LuaInteractionActions() {}

  static void register(
      LuaApiContext api, LuaTable minecheck, LuaTable clientSide, LuaTable serverSide) {
    clientSide.set("useOnBlock", new UseOnBlock(api));
    clientSide.set("useItem", new UseItem(api));
    clientSide.set("attackBlock", new AttackBlock(api));
    clientSide.set("breakBlock", new BreakBlock(api));
    clientSide.set("clickSlot", new ClickSlot(api));
    clientSide.set("closeScreen", new CloseScreen(api));
    clientSide.set("openMenu", new OpenMenu(api));
    clientSide.set("waitForScreen", new WaitForScreen(api));
    clientSide.set("getScreen", new GetScreen(api));
    clientSide.set("getWidgets", new GetWidgets(api));
    clientSide.set("findWidget", new FindWidget(api));
    clientSide.set("clickWidget", new ClickWidget(api));
    clientSide.set("setWidgetText", new SetWidgetText(api));
    clientSide.set("getTooltip", new GetTooltip(api));
    clientSide.set("getTooltipLines", new GetTooltip(api));
  }

  private static Map<String, Object> options(LuaValue value) {
    if (value == null || value.isnil() || !value.istable()) {
      return new LinkedHashMap<>();
    }
    Object converted = LuaApiContext.luaToJava(value);
    Map<String, Object> out = new LinkedHashMap<>();
    if (converted instanceof Map<?, ?> m) {
      for (Map.Entry<?, ?> e : m.entrySet()) {
        out.put(String.valueOf(e.getKey()), e.getValue());
      }
    }
    return out;
  }

  private static String str(Map<String, Object> m, String key, String def) {
    Object v = m.get(key);
    return v == null ? def : String.valueOf(v);
  }

  private static boolean bool(Map<String, Object> m, String key, boolean def) {
    Object v = m.get(key);
    if (v instanceof Boolean b) {
      return b;
    }
    return v == null ? def : def;
  }

  private static int integer(Map<String, Object> m, String key, int def) {
    Object v = m.get(key);
    if (v instanceof Number n) {
      return n.intValue();
    }
    return def;
  }

  static final class UseOnBlock extends VarArgFunction {
    private final LuaApiContext api;

    UseOnBlock(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      BlockPosition pos = LuaApiContext.blockPos(args.arg1());
      Map<String, Object> opts = options(args.arg(2));
      String face =
          str(opts, "face", args.arg(3).isnil() ? "north" : args.arg(3).optjstring("north"));
      String hand =
          str(opts, "hand", args.arg(4).isnil() ? "main" : args.arg(4).optjstring("main"));
      boolean sneaking = bool(opts, "sneaking", args.arg(5).optboolean(false));
      int slot = integer(opts, "slot", args.arg(6).optint(-1));
      try {
        return LuaValue.valueOf(
            api.callOnClientThread(() -> api.client.useOnBlock(pos, face, hand, sneaking, slot)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("useOnBlock", e);
      }
    }
  }

  static final class UseItem extends VarArgFunction {
    private final LuaApiContext api;

    UseItem(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      Map<String, Object> opts = options(args.arg(1));
      String hand =
          str(opts, "hand", args.arg(2).isnil() ? "main" : args.arg(2).optjstring("main"));
      boolean sneaking = bool(opts, "sneaking", args.arg(3).optboolean(false));
      int slot = integer(opts, "slot", args.arg(4).optint(-1));
      try {
        return LuaValue.valueOf(
            api.callOnClientThread(() -> api.client.useItem(hand, sneaking, slot)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("useItem", e);
      }
    }
  }

  static final class AttackBlock extends VarArgFunction {
    private final LuaApiContext api;

    AttackBlock(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      BlockPosition pos = LuaApiContext.blockPos(args.arg1());
      Map<String, Object> opts = options(args.arg(2));
      String face =
          str(opts, "face", args.arg(3).isnil() ? "north" : args.arg(3).optjstring("north"));
      String hand =
          str(opts, "hand", args.arg(4).isnil() ? "main" : args.arg(4).optjstring("main"));
      boolean sneaking = bool(opts, "sneaking", args.arg(5).optboolean(false));
      int slot = integer(opts, "slot", args.arg(6).optint(-1));
      try {
        return LuaValue.valueOf(
            api.callOnClientThread(() -> api.client.attackBlock(pos, face, hand, sneaking, slot)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("attackBlock", e);
      }
    }
  }

  static final class BreakBlock extends VarArgFunction {
    private final LuaApiContext api;

    BreakBlock(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      BlockPosition pos = LuaApiContext.blockPos(args.arg1());
      Map<String, Object> opts = options(args.arg(2));
      boolean instant =
          bool(
              opts,
              "instant",
              args.arg(2).isboolean() ? args.arg(2).toboolean() : args.arg(3).optboolean(false));
      int ticks = integer(opts, "ticks", args.arg(4).optint(0));
      try {
        return LuaValue.valueOf(
            api.callOnClientThread(() -> api.client.breakBlock(pos, instant, ticks)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("breakBlock", e);
      }
    }
  }

  static final class ClickSlot extends VarArgFunction {
    private final LuaApiContext api;

    ClickSlot(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      int slot = args.arg1().checkint();
      int button = args.arg(2).optint(0);
      String actionType = "pickup";
      Map<String, Object> opts = new LinkedHashMap<>();
      LuaValue arg3 = args.arg(3);
      if (arg3.istable()) {
        opts = options(arg3);
        actionType = str(opts, "action", str(opts, "actionType", "pickup"));
      } else if (arg3.isstring()) {
        String s = arg3.checkjstring();
        if (args.arg(4).istable()) {
          opts = options(args.arg(4));
          actionType = s;
        } else {
          opts.put("screen", s);
        }
      }
      if (Boolean.TRUE.equals(opts.get("shift")) && "pickup".equals(actionType)) {
        actionType = "quick_move";
      }
      if (opts.containsKey("action")) {
        actionType = String.valueOf(opts.get("action"));
      }
      String finalAction = actionType;
      Map<String, Object> finalOpts = opts;
      try {
        return LuaValue.valueOf(
            api.callOnClientThread(
                () -> api.client.clickSlot(slot, button, finalAction, finalOpts)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("clickSlot", e);
      }
    }
  }

  static final class CloseScreen extends VarArgFunction {
    private final LuaApiContext api;

    CloseScreen(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      try {
        return LuaValue.valueOf(api.callOnClientThread(api.client::closeScreen));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("closeScreen", e);
      }
    }
  }

  static final class OpenMenu extends VarArgFunction {
    private final LuaApiContext api;

    OpenMenu(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      String menuId;
      BlockPosition pos = null;
      Integer entityId = null;
      if (args.arg1().istable()) {
        LuaTable t = args.arg1().checktable();
        menuId =
            t.get("menuId").isnil() ? t.get("id").checkjstring() : t.get("menuId").checkjstring();
        if (t.get("pos").istable()) {
          pos = LuaApiContext.blockPos(t.get("pos"));
        }
        if (!t.get("entityId").isnil()) {
          entityId = t.get("entityId").checkint();
        }
      } else {
        menuId = args.arg1().checkjstring();
        if (args.arg(2).istable()) {
          pos = LuaApiContext.blockPos(args.arg(2));
        }
        if (!args.arg(3).isnil()) {
          entityId = args.arg(3).checkint();
        }
      }
      BlockPosition targetPos = pos;
      Integer targetEntity = entityId;
      String targetMenu = menuId;
      try {
        return LuaValue.valueOf(
            api.callOnClientThread(() -> api.client.openMenu(targetMenu, targetPos, targetEntity)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("openMenu", e);
      }
    }
  }

  static boolean screenMatches(LuaApiContext api, LuaValue matcher) {
    if (matcher.isstring()) {
      String id = matcher.checkjstring();
      if (api.client.isScreenOpen(id)) {
        return true;
      }
      ScreenInfo info = api.client.getScreenInfo();
      if (info == null) {
        return false;
      }
      return id.equals(info.id())
          || id.equals(info.menuId())
          || id.equals(info.classId())
          || (id.contains(":") && id.substring(id.indexOf(':') + 1).equals(info.id()));
    }
    if (matcher.istable()) {
      LuaTable t = matcher.checktable();
      ScreenInfo info = api.client.getScreenInfo();
      if (info == null) {
        return false;
      }
      String id = t.get("id").optjstring(null);
      String menuId = t.get("menuId").optjstring(null);
      String className = t.get("class").optjstring(null);
      return (id == null || id.equals(info.id()))
          && (menuId == null || menuId.equals(info.menuId()))
          && (className == null || className.equals(info.classId()));
    }
    return api.client.isScreenOpen(null);
  }

  static final class WaitForScreen extends VarArgFunction {
    private final LuaApiContext api;

    WaitForScreen(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      LuaValue matcher = args.arg1();
      long deadline = api.deadline(args, 2);
      while (true) {
        boolean matched;
        if (matcher.isfunction()) {
          ScreenInfo info = api.callOnClientThread(api.client::getScreenInfo);
          LuaTable screen = LuaApiContext.screenToLua(info);
          matched =
              matcher
                  .checkfunction()
                  .call(screen == null ? LuaValue.NIL : screen)
                  .arg1()
                  .toboolean();
        } else if (matcher.isnil()) {
          matched = api.callOnClientThread(() -> api.client.isScreenOpen(null));
        } else {
          matched = api.callOnClientThread(() -> screenMatches(api, matcher));
        }
        if (matched) {
          return LuaValue.TRUE;
        }
        if (api.clock.getAsLong() > deadline) {
          return LuaValue.FALSE;
        }
        api.globals.yield(LuaValue.NIL);
      }
    }
  }

  static final class GetScreen extends VarArgFunction {
    private final LuaApiContext api;

    GetScreen(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      try {
        ScreenInfo info = api.callOnClientThread(api.client::getScreenInfo);
        LuaTable t = LuaApiContext.screenToLua(info);
        return t == null ? LuaValue.NIL : t;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getScreen", e);
      }
    }
  }

  static final class GetWidgets extends VarArgFunction {
    private final LuaApiContext api;

    GetWidgets(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      try {
        List<WidgetInfo> widgets = api.callOnClientThread(api.client::getWidgets);
        LuaTable out = new LuaTable();
        int i = 1;
        for (WidgetInfo widget : widgets) {
          out.set(i++, LuaApiContext.widgetToLua(widget));
        }
        return out;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getWidgets", e);
      }
    }
  }

  static final class FindWidget extends VarArgFunction {
    private final LuaApiContext api;

    FindWidget(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      LuaValue query = args.arg1();
      try {
        List<WidgetInfo> widgets = api.callOnClientThread(api.client::getWidgets);
        for (WidgetInfo widget : widgets) {
          LuaTable table = LuaApiContext.widgetToLua(widget);
          boolean match;
          if (query.isfunction()) {
            LuaFunction fn = query.checkfunction();
            match = fn.call(table).arg1().toboolean();
          } else if (query.istable()) {
            LuaTable q = query.checktable();
            match = true;
            String label = q.get("label").optjstring(null);
            String type = q.get("type").optjstring(null);
            String text = q.get("text").optjstring(null);
            String id = q.get("id").optjstring(null);
            LuaValue predicate = q.get("predicate");
            if (predicate.isfunction()) {
              match &= predicate.checkfunction().call(table).arg1().toboolean();
            }
            if (label != null) {
              match &=
                  widget.label() != null
                      && widget.label().toLowerCase().contains(label.toLowerCase());
            }
            if (text != null) {
              match &=
                  (widget.label() != null
                          && widget.label().toLowerCase().contains(text.toLowerCase()))
                      || (widget.value() != null
                          && widget.value().toLowerCase().contains(text.toLowerCase()));
            }
            if (type != null) {
              match &= widget.type() != null && widget.type().equalsIgnoreCase(type);
            }
            if (id != null) {
              match &= widget.id() != null && widget.id().equalsIgnoreCase(id);
            }
          } else {
            String wanted = query.checkjstring().toLowerCase();
            match =
                (widget.id() != null && widget.id().toLowerCase().contains(wanted))
                    || (widget.label() != null && widget.label().toLowerCase().contains(wanted))
                    || (widget.type() != null && widget.type().toLowerCase().contains(wanted));
          }
          if (match) {
            LuaTable t = LuaApiContext.widgetToLua(widget);
            t.set("widget", t);
            return t;
          }
        }
        return LuaValue.NIL;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("findWidget", e);
      }
    }
  }

  private static String widgetId(LuaValue value) {
    if (value.istable()) {
      LuaTable t = value.checktable();
      return t.get("id").isnil() ? t.get("label").checkjstring() : t.get("id").checkjstring();
    }
    return value.checkjstring();
  }

  static final class ClickWidget extends VarArgFunction {
    private final LuaApiContext api;

    ClickWidget(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      String id = widgetId(args.arg1());
      int button = args.arg(2).optint(0);
      try {
        return LuaValue.valueOf(api.callOnClientThread(() -> api.client.clickWidget(id, button)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("clickWidget", e);
      }
    }
  }

  static final class SetWidgetText extends VarArgFunction {
    private final LuaApiContext api;

    SetWidgetText(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      String id = widgetId(args.arg1());
      String text = args.arg(2).checkjstring();
      try {
        return LuaValue.valueOf(api.callOnClientThread(() -> api.client.setWidgetText(id, text)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("setWidgetText", e);
      }
    }
  }

  static final class GetTooltip extends VarArgFunction {
    private final LuaApiContext api;

    GetTooltip(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      Map<String, Object> request = new LinkedHashMap<>();
      LuaValue arg = args.arg1();
      if (arg.isnumber()) {
        request.put("slot", arg.toint());
      } else if (arg.istable()) {
        request.putAll(options(arg));
        LuaTable t = arg.checktable();
        if (t.get("shift").isnil()) {
          request.put("shift", args.arg(2).optboolean(false));
        }
      } else if (arg.isstring()) {
        request.put("item", arg.tojstring());
        request.put("shift", args.arg(2).optboolean(false));
      }
      try {
        List<CommandLine> lines = api.callOnClientThread(() -> api.client.getTooltip(request));
        return LuaApiContext.linesToLua(lines);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getTooltip", e);
      }
    }
  }
}
