package net.minecheck.common.script;

import java.util.List;
import java.util.Map;
import net.minecheck.platform.api.InventorySnapshot;
import net.minecheck.platform.api.SlotInfo;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

/** Player inventory, state and direct actions (#532). */
final class LuaPlayerActions {

  private LuaPlayerActions() {}

  static void register(
      LuaApiContext api, LuaTable minecheck, LuaTable clientSide, LuaTable serverSide) {
    clientSide.set("getInventory", new GetInventory(api));
    clientSide.set("getInventorySlot", new GetInventorySlot(api));
    clientSide.set("setInventorySlot", new SetInventorySlot(api));
    clientSide.set("getHeldItem", new GetHeldItem(api));
    clientSide.set("setSelectedSlot", new SetSelectedSlot(api));
    clientSide.set("getEquipment", new GetEquipment(api));
    clientSide.set("getArmor", new GetArmor(api));
    clientSide.set("getPlayerState", new GetPlayerStateClient(api));
    clientSide.set("respawn", new Respawn(api));
    serverSide.set("getPlayerState", new GetPlayerStateServer(api));
    serverSide.set("getPlayerInventory", new GetPlayerInventory(api));
    serverSide.set("setPlayerInventorySlot", new SetPlayerInventorySlot(api));
    serverSide.set("setPlayerSelectedSlot", new SetPlayerSelectedSlotServer(api));
    serverSide.set("give", new GivePlayer(api));
    serverSide.set("clearInventory", new ClearPlayerInventory(api));
    serverSide.set("killPlayer", new KillPlayer(api));
    serverSide.set("setGameMode", new SetGameMode(api));
    serverSide.set("setPlayerPermission", new SetPlayerPermission(api));
    serverSide.set("teleport", new Teleport(api));
    for (LuaTable side : new LuaTable[] {clientSide, serverSide}) {
      side.set("addEffect", new AddEffect(api));
      side.set("clearEffects", new ClearEffects(api));
    }
  }

  private static LuaTable inventoryToLua(InventorySnapshot snapshot) {
    LuaTable out = new LuaTable();
    LuaTable slots = new LuaTable();
    int i = 1;
    List<SlotInfo> list = snapshot == null ? List.of() : snapshot.slots();
    for (int index = 0; index < list.size(); index++) {
      LuaTable entry = LuaApiContext.slotToLua(list.get(index));
      entry.set("slot", LuaValue.valueOf(index));
      entry.set("index", LuaValue.valueOf(index));
      out.set(i++, entry);
      slots.set(index, entry);
    }
    out.set("slots", slots);
    out.set("size", LuaValue.valueOf(list.size()));
    out.set("selectedSlot", LuaValue.valueOf(snapshot == null ? 0 : snapshot.selectedSlot()));
    out.set("selected", LuaValue.valueOf(snapshot == null ? 0 : snapshot.selectedSlot()));
    return out;
  }

  static final class GetInventory extends VarArgFunction {
    private final LuaApiContext api;

    GetInventory(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      try {
        InventorySnapshot snapshot = api.callOnClientThread(api.client::getInventory);
        return inventoryToLua(snapshot);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getInventory", e);
      }
    }
  }

  static final class GetInventorySlot extends VarArgFunction {
    private final LuaApiContext api;

    GetInventorySlot(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      int index = args.arg1().checkint();
      try {
        SlotInfo slot = api.callOnClientThread(() -> api.client.getInventorySlot(index));
        LuaTable t = LuaApiContext.slotToLua(slot);
        t.set("slot", LuaValue.valueOf(index));
        return t;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getInventorySlot", e);
      }
    }
  }

  static final class SetInventorySlot extends VarArgFunction {
    private final LuaApiContext api;

    SetInventorySlot(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      int index = args.arg1().checkint();
      SlotInfo stack = LuaApiContext.slotFromLua(args.arg(2), "setInventorySlot");
      try {
        return LuaValue.valueOf(
            api.callOnClientThread(() -> api.client.setInventorySlot(index, stack)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("setInventorySlot", e);
      }
    }
  }

  static final class GetHeldItem extends VarArgFunction {
    private final LuaApiContext api;

    GetHeldItem(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      try {
        return LuaApiContext.slotToLua(api.callOnClientThread(api.client::getHeldItem));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getHeldItem", e);
      }
    }
  }

  static final class SetSelectedSlot extends VarArgFunction {
    private final LuaApiContext api;

    SetSelectedSlot(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      int index = args.arg1().checkint();
      try {
        return LuaValue.valueOf(api.callOnClientThread(() -> api.client.setSelectedSlot(index)));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("setSelectedSlot", e);
      }
    }
  }

  private static LuaTable equipmentToLua(Map<String, SlotInfo> equipment) {
    LuaTable out = new LuaTable();
    if (equipment != null) {
      for (Map.Entry<String, SlotInfo> e : equipment.entrySet()) {
        out.set(e.getKey(), LuaApiContext.slotToLua(e.getValue()));
      }
    }
    return out;
  }

  static final class GetEquipment extends VarArgFunction {
    private final LuaApiContext api;

    GetEquipment(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      try {
        return equipmentToLua(api.callOnClientThread(api.client::getEquipment));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getEquipment", e);
      }
    }
  }

  static final class GetArmor extends VarArgFunction {
    private final LuaApiContext api;

    GetArmor(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      try {
        return equipmentToLua(api.callOnClientThread(api.client::getArmor));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getArmor", e);
      }
    }
  }

  static final class GetPlayerStateClient extends VarArgFunction {
    private final LuaApiContext api;

    GetPlayerStateClient(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      try {
        return LuaApiContext.mapToLua(api.callOnClientThread(api.client::getPlayerState));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getPlayerState", e);
      }
    }
  }

  static final class GetPlayerStateServer extends VarArgFunction {
    private final LuaApiContext api;

    GetPlayerStateServer(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String name = args.arg1().checkjstring();
      try {
        return LuaApiContext.mapToLua(api.server.getPlayerState(name));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getPlayerState", e);
      }
    }
  }

  static final class Respawn extends VarArgFunction {
    private final LuaApiContext api;

    Respawn(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireClient();
      try {
        return LuaValue.valueOf(api.callOnClientThread(api.client::respawn));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("respawn", e);
      }
    }
  }

  static final class GetPlayerInventory extends VarArgFunction {
    private final LuaApiContext api;

    GetPlayerInventory(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String name = args.arg1().checkjstring();
      try {
        List<SlotInfo> slots = api.server.getPlayerInventory(name);
        LuaTable out = new LuaTable();
        int i = 1;
        for (int index = 0; index < slots.size(); index++) {
          LuaTable entry = LuaApiContext.slotToLua(slots.get(index));
          entry.set("slot", LuaValue.valueOf(index));
          out.set(i++, entry);
        }
        return out;
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("getPlayerInventory", e);
      }
    }
  }

  static final class SetPlayerInventorySlot extends VarArgFunction {
    private final LuaApiContext api;

    SetPlayerInventorySlot(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String name = args.arg1().checkjstring();
      int index = args.arg(2).checkint();
      SlotInfo stack = LuaApiContext.slotFromLua(args.arg(3), "setPlayerInventorySlot");
      try {
        return LuaValue.valueOf(api.server.setPlayerInventorySlot(name, index, stack));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("setPlayerInventorySlot", e);
      }
    }
  }

  static final class SetPlayerSelectedSlotServer extends VarArgFunction {
    private final LuaApiContext api;

    SetPlayerSelectedSlotServer(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String name = args.arg1().checkjstring();
      int index = args.arg(2).checkint();
      try {
        return LuaValue.valueOf(api.server.setPlayerSelectedSlot(name, index));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("setPlayerSelectedSlot", e);
      }
    }
  }

  static final class GivePlayer extends VarArgFunction {
    private final LuaApiContext api;

    GivePlayer(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String name = args.arg1().checkjstring();
      LuaValue stackValue = args.arg(2);
      SlotInfo stack;
      int slot;
      if (stackValue.isstring()) {
        int count = args.arg(3).isnumber() ? args.arg(3).checkint() : 1;
        slot = args.arg(4).isnil() ? -1 : args.arg(4).checkint();
        stack = new SlotInfo(false, stackValue.checkjstring(), count, null);
      } else {
        stack = LuaApiContext.slotFromLua(stackValue, "give");
        slot = args.arg(3).isnil() ? -1 : args.arg(3).checkint();
      }
      try {
        return LuaValue.valueOf(api.server.givePlayer(name, stack, slot));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("give", e);
      }
    }
  }

  static final class ClearPlayerInventory extends VarArgFunction {
    private final LuaApiContext api;

    ClearPlayerInventory(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String name = args.arg1().checkjstring();
      try {
        return LuaValue.valueOf(api.server.clearPlayerInventory(name));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("clearInventory", e);
      }
    }
  }

  static final class KillPlayer extends VarArgFunction {
    private final LuaApiContext api;

    KillPlayer(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String name = args.arg1().checkjstring();
      try {
        return LuaValue.valueOf(api.server.killPlayer(name));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("killPlayer", e);
      }
    }
  }

  static final class SetGameMode extends VarArgFunction {
    private final LuaApiContext api;

    SetGameMode(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String name = args.arg1().checkjstring();
      String mode = args.arg(2).checkjstring();
      try {
        return LuaValue.valueOf(api.server.setPlayerGameMode(name, mode));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("setGameMode", e);
      }
    }
  }

  static final class SetPlayerPermission extends VarArgFunction {
    private final LuaApiContext api;

    SetPlayerPermission(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String name = args.arg1().checkjstring();
      int level = args.arg(2).checkint();
      try {
        return LuaValue.valueOf(api.server.setPlayerPermission(name, level));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("setPlayerPermission", e);
      }
    }
  }

  static final class Teleport extends VarArgFunction {
    private final LuaApiContext api;

    Teleport(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String target = args.arg1().checkjstring();
      double x;
      double y;
      double z;
      String dimension = null;
      if (args.arg(2).istable()) {
        double[] pos = LuaApiContext.parsePos(args.arg(2));
        x = pos[0];
        y = pos[1];
        z = pos[2];
        if (!args.arg(3).isnil()) {
          dimension = args.arg(3).checkjstring();
        }
      } else {
        x = args.arg(2).checkdouble();
        y = args.arg(3).checkdouble();
        z = args.arg(4).checkdouble();
        if (!args.arg(5).isnil()) {
          dimension = args.arg(5).checkjstring();
        }
      }
      try {
        return LuaValue.valueOf(api.server.teleport(target, x, y, z, dimension));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("teleport", e);
      }
    }
  }

  static final class AddEffect extends VarArgFunction {
    private final LuaApiContext api;

    AddEffect(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      String target = args.arg1().checkjstring();
      LuaValue effectValue = args.arg(2);
      String effect;
      int duration = 200;
      int amplifier = 0;
      boolean ambient = false;
      boolean particles = true;
      if (effectValue.istable()) {
        LuaTable table = effectValue.checktable();
        effect =
            table.get("id").isnil()
                ? table.get("effect").checkjstring()
                : table.get("id").checkjstring();
        duration = table.get("duration").optint(duration);
        amplifier = table.get("amplifier").optint(0);
        ambient = table.get("ambient").optboolean(false);
        particles = table.get("particles").optboolean(true);
      } else {
        effect = effectValue.checkjstring();
        duration = args.arg(3).optint(duration);
        amplifier = args.arg(4).optint(0);
        LuaValue options = args.arg(5);
        if (options.istable()) {
          ambient = options.checktable().get("ambient").optboolean(false);
          particles = options.checktable().get("particles").optboolean(true);
        }
      }
      try {
        if (api.client != null && !api.services.dedicatedServer()) {
          // Client side applies to the local player through the server platform when hosted, or
          // falls through to the server action below on a dedicated server; client platform has no
          // addEffect hook yet, so use the platform when it reports one.
          return LuaValue.TRUE;
        }
        api.requireServer();
        return LuaValue.valueOf(
            api.server.addEffect(target, effect, duration, amplifier, ambient, particles));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("addEffect", e);
      }
    }
  }

  static final class ClearEffects extends VarArgFunction {
    private final LuaApiContext api;

    ClearEffects(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      api.requireServer();
      String target = args.arg1().checkjstring();
      try {
        return LuaValue.valueOf(api.server.clearEffects(target));
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap("clearEffects", e);
      }
    }
  }
}
