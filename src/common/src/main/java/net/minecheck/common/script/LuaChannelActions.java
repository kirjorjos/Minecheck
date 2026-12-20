package net.minecheck.common.script;

import java.util.List;
import net.minecheck.common.net.PacketChannel;
import net.minecheck.common.net.PacketValues;
import org.luaj.vm2.LuaError;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

/** Arbitrary modded channel payload send/observe/wait/history actions (#539). */
final class LuaChannelActions {

  private LuaChannelActions() {}

  static void register(
      LuaApiContext api, LuaTable minecheck, LuaTable clientSide, LuaTable serverSide) {
    minecheck.set("sendChannelPayload", new SendChannelPayload(api, "sendChannelPayload"));
    minecheck.set("sendRawPayload", new SendChannelPayload(api, "sendRawPayload"));
    minecheck.set("sendMalformedPayload", new SendChannelPayload(api, "sendMalformedPayload"));
    minecheck.set("waitForChannelPacket", new WaitForChannelPacket(api));
    minecheck.set("channelHistory", new ChannelHistory(api));
    clientSide.set("sendChannelPayload", new SendChannelPayload(api, "sendChannelPayload"));
    serverSide.set("sendChannelPayload", new SendChannelPayload(api, "sendChannelPayload"));
    clientSide.set("waitForChannelPacket", new WaitForChannelPacket(api));
    serverSide.set("waitForChannelPacket", new WaitForChannelPacket(api));
  }

  static final class SendChannelPayload extends VarArgFunction {
    private final LuaApiContext api;
    private final String action;

    SendChannelPayload(LuaApiContext api, String action) {
      this.api = api;
      this.action = action;
    }

    @Override
    public Varargs invoke(Varargs args) {
      String channel = args.arg1().checkjstring();
      String target = null;
      LuaValue payloadValue;
      LuaTable options = null;
      if (args.arg(2).istable()
          && args.arg(2).checktable().get("bytes").isnil()
          && args.arg(2).checktable().get("payload").isnil()
          && args.arg(2).checktable().get(PacketValues.BYTES_KEY).isnil()) {
        options = args.arg(2).checktable();
        payloadValue = options.get("payload").isnil() ? args.arg(3) : options.get("payload");
        target = options.get("target").optjstring(null);
      } else if (args.arg(3).isnil()) {
        payloadValue = args.arg(2);
      } else if (args.arg(2).istable()
          && args.arg(2).checktable().get(PacketValues.BYTES_KEY).isnil()) {
        options = args.arg(2).checktable();
        payloadValue = options.get("payload").isnil() ? args.arg(3) : options.get("payload");
        target = options.get("target").optjstring(null);
      } else if (args.arg(2).istable()
          && !args.arg(2).checktable().get(PacketValues.BYTES_KEY).isnil()) {
        payloadValue = args.arg(2);
        options = args.arg(3).istable() ? args.arg(3).checktable() : null;
        if (options != null) {
          target = options.get("target").optjstring(null);
        }
      } else {
        target = args.arg(2).checkjstring();
        payloadValue = args.arg(3);
        options = args.arg(4).istable() ? args.arg(4).checktable() : null;
      }
      if (options != null) {
        LuaTable t = options;
        if (t.get("payload").isnil() == false && payloadValue.isnil()) {
          payloadValue = t.get("payload");
        }
        if (target == null) {
          target = t.get("target").optjstring(null);
        }
      }
      byte[] payload;
      try {
        payload = PacketValues.bytesOf(action, payloadValue);
      } catch (LuaError e) {
        throw new LuaError(action + ": " + e.getMessage());
      }
      if (target == null || target.isEmpty() || target.equalsIgnoreCase("auto")) {
        if (api.server != null && api.client == null) {
          target = "@a";
        } else {
          target = "server";
        }
      }
      try {
        boolean ok = api.packets.sendChannelPayload(channel, target, payload);
        if (!ok) {
          java.util.logging.Logger.getLogger("Minecheck")
              .warning(
                  action
                      + ": this loader/transport cannot send raw payloads on "
                      + channel
                      + " (typed payload restrictions)");
        }
        return LuaValue.valueOf(ok);
      } catch (LuaError e) {
        throw e;
      } catch (RuntimeException e) {
        throw LuaApiContext.wrap(action, e);
      }
    }
  }

  static boolean matchesRaw(LuaValue matcher, PacketChannel.RawPacket packet) {
    LuaTable table = packet.toLua();
    if (matcher.isfunction()) {
      return matcher.checkfunction().invoke(table).arg1().toboolean();
    }
    if (matcher.istable()) {
      LuaTable m = matcher.checktable();
      String direction = m.get("direction").optjstring(null);
      String phase = m.get("phase").optjstring(null);
      String contains = m.get("contains").optjstring(null);
      if (direction != null && !direction.equalsIgnoreCase(packet.direction())) {
        return false;
      }
      if (phase != null && !phase.equalsIgnoreCase(packet.phase())) {
        return false;
      }
      if (contains != null) {
        return new String(packet.bytes(), java.nio.charset.StandardCharsets.ISO_8859_1)
            .contains(contains);
      }
      return true;
    }
    return true;
  }

  static final class WaitForChannelPacket extends VarArgFunction {
    private final LuaApiContext api;

    WaitForChannelPacket(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      String channel = args.arg1().checkjstring();
      LuaValue matcher = args.arg(2);
      boolean hasPredicate = matcher.isfunction() || matcher.istable();
      int timeoutIndex = hasPredicate ? 3 : 2;
      if (!hasPredicate) {
        matcher = LuaValue.NIL;
      }
      long deadline = api.deadline(args, timeoutIndex);
      int startIndex = 0;
      if (args.arg(4).istable() && args.arg(4).checktable().get("from").isnumber()) {
        startIndex = args.arg(4).checktable().get("from").toint();
      }
      while (true) {
        List<PacketChannel.RawPacket> packets = api.packets.rawReceived(channel);
        for (int i = Math.max(0, startIndex); i < packets.size(); i++) {
          PacketChannel.RawPacket packet = packets.get(i);
          if (!hasPredicate || matchesRaw(matcher, packet)) {
            return packet.toLua();
          }
        }
        if (!api.packets.hasTransport()) {
          return LuaValue.FALSE;
        }
        if (api.clock.getAsLong() > deadline) {
          return LuaValue.FALSE;
        }
        api.globals.yield(LuaValue.NIL);
      }
    }
  }

  static final class ChannelHistory extends VarArgFunction {
    private final LuaApiContext api;

    ChannelHistory(LuaApiContext api) {
      this.api = api;
    }

    @Override
    public Varargs invoke(Varargs args) {
      String channel = args.arg1().isnil() ? null : args.arg1().checkjstring();
      int limit = args.arg(2).optint(256);
      List<PacketChannel.RawPacket> packets =
          channel == null ? List.of() : api.packets.rawReceived(channel);
      int from = Math.max(0, packets.size() - Math.max(0, limit));
      LuaTable out = new LuaTable();
      int i = 1;
      for (PacketChannel.RawPacket packet : packets.subList(from, packets.size())) {
        out.set(i++, packet.toLua());
      }
      return out;
    }
  }
}
