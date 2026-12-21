package net.minecheck.platform.api;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecheck.platform.api.net.NetworkPlatform;

/**
 * Real raw-channel transport support shared by every loader platform.
 *
 * <p>Fabric's pre-1.20.5 API can send foreign channels directly; 1.21+ typed payloads need a
 * registered type, so this helper registers one dynamic type per observed/sent channel on demand.
 * Old Forge/LegacyFabric versions build the vanilla custom-payload packet directly. Everything is
 * reflected so the platform API stays free of any Minecraft imports and compiles for every node.
 */
public final class NetworkSupport {

  private static final Map<String, Object> TYPES_YARN_S2C = new ConcurrentHashMap<>();
  private static final Map<String, Object> TYPES_YARN_C2S = new ConcurrentHashMap<>();
  private static final Map<String, Object> TYPES_MOJANG_S2C = new ConcurrentHashMap<>();
  private static final Map<String, Object> TYPES_MOJANG_C2S = new ConcurrentHashMap<>();
  private static final Map<Object, byte[]> PAYLOAD_BYTES =
      java.util.Collections.synchronizedMap(new IdentityHashMap<>());

  private NetworkSupport() {}

  private static boolean serverSide(NetworkPlatform platform) {
    String name = platform.getClass().getSimpleName();
    if (name.contains("Client") && !name.contains("Server")) return false;
    if (name.contains("Server") && !name.contains("Client")) return true;
    Object dedicated = Reflect.field(platform, "dedicated");
    if (dedicated instanceof Boolean) return (Boolean) dedicated;
    Object server = Reflect.field(platform, "server");
    if (server != null) return true;
    return Reflect.findClass(
            "net.minecraft.client.MinecraftClient", "net.minecraft.client.Minecraft")
        == null;
  }

  private static Object currentServer(NetworkPlatform platform) {
    Object server = Reflect.field(platform, "server");
    if (server != null) {
      Object unwrapped = Reflect.unwrapOptional(server);
      if (unwrapped != null) return unwrapped;
    }
    Object lifecycle =
        Reflect.findClass(
            "net.minecraftforge.server.ServerLifecycleHooks",
            "net.neoforged.neoforge.server.ServerLifecycleHooks");
    if (lifecycle != null) {
      server = Reflect.callStaticQuiet((Class<?>) lifecycle, new String[] {"getCurrentServer"});
      if (server != null) return server;
    }
    Object entry = Reflect.findClass("net.minecheck.loader.legacyfabric.LegacyFabricEntrypoint");
    if (entry != null) {
      server = Reflect.callStaticQuiet((Class<?>) entry, new String[] {"server", "getServer"});
      if (server != null) return server;
    }
    return null;
  }

  private static List<Object> players(NetworkPlatform platform) {
    List<Object> out = new ArrayList<>();
    Object server = currentServer(platform);
    if (server == null) return out;
    Object manager =
        Reflect.callQuiet(
            server, new String[] {"getPlayerManager", "getPlayerList", "getConfigurationManager"});
    if (manager == null) manager = server;
    Object list =
        Reflect.callQuiet(manager, new String[] {"getPlayerList", "getPlayers", "playerEntities"});
    if (list == null) list = Reflect.field(manager, "players", "playerEntities", "playerList");
    if (list == null && manager != server) {
      list = Reflect.callQuiet(server, new String[] {"getPlayerList", "getPlayers"});
    }
    for (Object player : Reflect.iterable(list)) {
      if (player != null) out.add(player);
    }
    return out;
  }

  private static String playerName(Object player) {
    Object name =
        Reflect.callQuiet(
            player, new String[] {"getEntityName", "getGameProfile", "getName", "getProfile"});
    if (name != null) {
      Object profileName = Reflect.callQuiet(name, new String[] {"getName", "name"});
      if (profileName != null) name = profileName;
      if (name instanceof String) return (String) name;
      // Some versions return Text.
      String text = Reflect.text(name);
      if (text != null) return text;
    }
    Object field = Reflect.field(player, "gameProfile", "profile");
    if (field != null) {
      Object n = Reflect.callQuiet(field, new String[] {"getName", "name"});
      if (n != null) return String.valueOf(n);
    }
    return null;
  }

  private static Object identifier(String channel) {
    Class<?> cls =
        Reflect.findClass(
            "net.minecraft.util.Identifier",
            "net.minecraft.resources.ResourceLocation",
            "net.minecraft.resources.Identifier");
    if (cls == null) return channel;
    Object id = Reflect.callStaticQuiet(cls, new String[] {"tryParse", "parse"}, channel);
    if (id != null) return id;
    int colon = channel.indexOf(':');
    String ns = colon < 0 ? "minecraft" : channel.substring(0, colon);
    String path = colon < 0 ? channel : channel.substring(colon + 1);
    id =
        Reflect.callStaticQuiet(
            cls, new String[] {"of", "fromNamespaceAndPath", "tryBuild"}, ns, path);
    if (id != null) return id;
    try {
      return Reflect.construct(cls, channel);
    } catch (Throwable ignored) {
      return channel;
    }
  }

  private static void writeBytes(Object buf, byte[] data) {
    Reflect.callQuiet(buf, new String[] {"writeBytes", "writeByteArray"}, (Object) data);
  }

  private static byte[] readBytes(Object buf) {
    Object readable = Reflect.callQuiet(buf, new String[] {"readableBytes"});
    int len = readable instanceof Number ? ((Number) readable).intValue() : 0;
    if (len <= 0) return new byte[0];
    byte[] data = new byte[len];
    Reflect.callQuiet(buf, new String[] {"readBytes", "getBytes", "readByteArray"}, (Object) data);
    return data;
  }

  private static Object createBuf() {
    Class<?> bufs = Reflect.findClass("net.fabricmc.fabric.api.networking.v1.PacketByteBufs");
    if (bufs != null) {
      Object buf = Reflect.callStaticQuiet(bufs, new String[] {"create", "empty"});
      if (buf != null) return buf;
    }
    Class<?> packetBuf =
        Reflect.findClass(
            "net.minecraft.network.PacketByteBuf",
            "net.minecraft.util.PacketByteBuf",
            "net.minecraft.network.FriendlyByteBuf");
    if (packetBuf == null) return null;
    Class<?> unpooled = Reflect.findClass("io.netty.buffer.Unpooled");
    Object raw =
        unpooled == null ? null : Reflect.callStaticQuiet(unpooled, new String[] {"buffer"});
    if (raw != null) {
      Object buf = Reflect.construct(packetBuf, raw);
      if (buf != null) return buf;
    }
    return null;
  }

  // ------------------------------------------------------------------ Fabric legacy/raw

  private static boolean fabricLegacySend(
      NetworkPlatform platform, String channel, String target, byte[] payload) {
    Class<?> client =
        Reflect.findClass("net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking");
    Class<?> server =
        Reflect.findClass("net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking");
    Object id = identifier(channel);
    Object buf = createBuf();
    if (buf == null) return false;
    writeBytes(buf, payload);
    try {
      if (!serverSide(platform)) {
        if (client == null) return false;
        Object result = Reflect.callStatic(client, new String[] {"send"}, id, buf);
        return result != Reflect.MISSING;
      }
      if (server == null) return false;
      if (target != null && !target.isEmpty()) {
        for (Object player : players(platform)) {
          if (target.equals(playerName(player))) {
            Object result = Reflect.callStatic(server, new String[] {"send"}, player, id, buf);
            return result != Reflect.MISSING;
          }
        }
        return false;
      }
      List<Object> list = players(platform);
      if (list.isEmpty()) return false;
      for (Object player : list) {
        Object result = Reflect.callStatic(server, new String[] {"send"}, player, id, buf);
        if (result == Reflect.MISSING) return false;
      }
      return true;
    } catch (Throwable ignored) {
      return false;
    }
  }

  // ------------------------------------------------------------------ Fabric 1.21+ typed payloads

  private static Object customPayloadInterface() {
    return Reflect.findClass(
        "net.minecraft.network.packet.CustomPayload",
        "net.minecraft.network.protocol.common.custom.CustomPacketPayload");
  }

  private static Object payloadType(String channel, boolean clientbound, boolean mojang) {
    Object iface = customPayloadInterface();
    Object id = identifier(channel);
    if (iface == null) return null;
    Class<?> typeClass =
        Reflect.findClass(
            mojang
                ? "net.minecraft.network.protocol.common.custom.CustomPacketPayload$Type"
                : "net.minecraft.network.packet.CustomPayload$Id");
    if (typeClass == null) return null;
    Object type = Reflect.construct(typeClass, id);
    if (type == null) type = Reflect.construct(typeClass, new Object[] {id});
    return type;
  }

  private static Object payloadInstance(Object type, byte[] data) {
    Object iface = customPayloadInterface();
    if (iface == null) return null;
    final Object[] bytes = new Object[] {data};
    Object payload =
        Reflect.proxy(
            (Class<?>) iface,
            (proxy, method, args) -> {
              String name = method.getName();
              if (name.equals("getId") || name.equals("type")) return type;
              if (name.equals("write") && args != null && args.length > 0) {
                writeBytes(args[0], (byte[]) bytes[0]);
                return null;
              }
              if (name.equals("toString")) return "MinecheckRawPayload";
              if (name.equals("hashCode")) return System.identityHashCode(proxy);
              if (name.equals("equals")) return proxy == args[0];
              return null;
            });
    if (payload != null) PAYLOAD_BYTES.put(payload, data);
    return payload;
  }

  private static Object payloadData(Object payload) {
    if (payload == null) return null;
    byte[] known = PAYLOAD_BYTES.get(payload);
    if (known != null) return known;
    Object data = Reflect.callQuiet(payload, new String[] {"data", "payload", "bytes"});
    if (data instanceof byte[]) return data;
    data = Reflect.field(payload, "data", "payload", "bytes");
    if (data instanceof byte[]) return data;
    // UnknownCustomPayload in Yarn 1.21.4 holds the raw bytes in a final field.
    Class<?> unknown = Reflect.findClass("net.minecraft.network.packet.UnknownCustomPayload");
    if (unknown != null && unknown.isInstance(payload)) {
      Object buf = Reflect.field(payload, "data", "buf", "payload");
      if (buf != null && !(buf instanceof byte[])) {
        byte[] read = readBytes(buf);
        if (read.length > 0) return read;
      }
    }
    return null;
  }

  private static Object codecFor(boolean mojang, Consumer<byte[]> receiver, Object type) {
    Class<?> codecIface =
        Reflect.findClass(
            mojang
                ? "net.minecraft.network.codec.StreamCodec"
                : "net.minecraft.network.codec.PacketCodec");
    if (codecIface == null) return null;
    Class<?> encIface =
        Reflect.findClass(
            mojang
                ? "net.minecraft.network.codec.StreamEncoder"
                : "net.minecraft.network.codec.ValueFirstEncoder");
    Class<?> decIface =
        Reflect.findClass(
            mojang
                ? "net.minecraft.network.codec.StreamDecoder"
                : "net.minecraft.network.codec.PacketDecoder");
    if (encIface == null || decIface == null) return null;
    Object encoder =
        Reflect.proxy(
            encIface,
            (proxy, method, args) -> {
              if (method.getName().equals("encode") && args != null && args.length >= 2) {
                Object buf = null;
                Object payload = null;
                Object iface = customPayloadInterface();
                for (Object arg : args) {
                  if (arg != null && iface != null && ((Class<?>) iface).isInstance(arg)) {
                    payload = arg;
                  } else if (arg != null) {
                    buf = arg;
                  }
                }
                if (payload != null && buf != null) {
                  Object data = payloadData(payload);
                  if (data instanceof byte[]) {
                    writeBytes(buf, (byte[]) data);
                    return null;
                  }
                  // Write the payload directly via its own write method when the codec receives a
                  // loader-owned payload instance.
                  Reflect.callQuiet(payload, new String[] {"write"}, buf);
                }
                return null;
              }
              if (method.getName().equals("toString")) return "MinecheckRawEncoder";
              return null;
            });
    Object decoder =
        Reflect.proxy(
            decIface,
            (proxy, method, args) -> {
              if (method.getName().equals("decode") && args != null && args.length >= 1) {
                byte[] data = readBytes(args[0]);
                if (receiver != null) receiver.accept(data);
                Object payload = payloadInstance(type, data);
                return payload;
              }
              if (method.getName().equals("toString")) return "MinecheckRawDecoder";
              return null;
            });
    try {
      return Reflect.callStatic(codecIface, new String[] {"of"}, encoder, decoder);
    } catch (Throwable ignored) {
      try {
        return Reflect.callStatic(codecIface, new String[] {"ofStatic"}, encoder, decoder);
      } catch (Throwable ignoredToo) {
        return null;
      }
    }
  }

  private static Object fabricTypedType(
      NetworkPlatform platform, String channel, boolean clientbound, Consumer<byte[]> receiver) {
    boolean mojang =
        Reflect.findClass("net.minecraft.network.protocol.common.custom.CustomPacketPayload")
            != null;
    Map<String, Object> cache =
        mojang
            ? (clientbound ? TYPES_MOJANG_S2C : TYPES_MOJANG_C2S)
            : (clientbound ? TYPES_YARN_S2C : TYPES_YARN_C2S);
    Object existing = cache.get(channel);
    if (existing != null) return existing;
    Object type = payloadType(channel, clientbound, mojang);
    if (type == null) return null;
    Object codec = codecFor(mojang, receiver, type);
    if (codec == null) return null;
    try {
      Object registry;
      Class<?> ptr = Reflect.findClass("net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry");
      if (ptr == null) return null;
      if (mojang) {
        Object side =
            Reflect.callStatic(
                ptr, new String[] {clientbound ? "clientboundPlay" : "serverboundPlay"});
        if (side == Reflect.MISSING) {
          side = Reflect.callStatic(ptr, new String[] {clientbound ? "playS2C" : "playC2S"});
        }
        registry = side;
      } else {
        registry = Reflect.callStatic(ptr, new String[] {clientbound ? "playS2C" : "playC2S"});
      }
      if (registry == null || registry == Reflect.MISSING) return null;
      Object registered = Reflect.callOpt(registry, new String[] {"register"}, type, codec);
      if (registered == null) return null;
      if (registered == Reflect.MISSING) {
        // Already registered by the mod that owns the channel; still expose the type id.
        cache.put(channel, type);
        return type;
      }
      cache.put(channel, type);
      return type;
    } catch (Throwable ignored) {
      // Another mod already registered this id; remember the type so a receiver can still attach.
      cache.put(channel, type);
      return type;
    }
  }

  private static boolean fabricTypedSend(
      NetworkPlatform platform, String channel, String target, byte[] payload) {
    boolean server = serverSide(platform);
    if (Reflect.findClass("net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry") == null)
      return false;
    boolean mojang =
        Reflect.findClass("net.minecraft.network.protocol.common.custom.CustomPacketPayload")
            != null;
    // Register the outbound type so Fabric's packet encoder knows the channel: a client sends
    // serverbound and a server sends clientbound.
    Object type = fabricTypedType(platform, channel, server, null);
    if (type == null) return false;
    Object body = payloadInstance(type, payload);
    if (body == null) return false;
    if (!server) {
      Class<?> client =
          Reflect.findClass("net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking");
      if (client == null) return false;
      try {
        Object result = Reflect.callStatic(client, new String[] {"send"}, body);
        return result != Reflect.MISSING;
      } catch (Throwable ignored) {
        return false;
      }
    }
    Class<?> srv = Reflect.findClass("net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking");
    if (srv == null) return false;
    List<Object> targets = new ArrayList<>();
    if (target != null && !target.isEmpty()) {
      for (Object player : players(platform)) {
        if (target.equals(playerName(player))) {
          targets.add(player);
          break;
        }
      }
    } else {
      targets.addAll(players(platform));
    }
    if (targets.isEmpty()) return false;
    try {
      for (Object player : targets) {
        Object result = Reflect.callStatic(srv, new String[] {"send"}, player, body);
        if (result == Reflect.MISSING) return false;
      }
      return true;
    } catch (Throwable ignored) {
      return false;
    }
  }

  private static boolean fabricTypedObserve(
      NetworkPlatform platform, String channel, boolean clientbound, Consumer<byte[]> observer) {
    boolean mojang =
        Reflect.findClass("net.minecraft.network.protocol.common.custom.CustomPacketPayload")
            != null;
    Object type = fabricTypedType(platform, channel, clientbound, null);
    if (type == null) return false;
    Class<?> handlerIface =
        Reflect.findClass(
            clientbound
                ? "net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking$PlayPayloadHandler"
                : "net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking$PlayPayloadHandler");
    if (handlerIface == null) return false;
    Object handler =
        Reflect.proxy(
            handlerIface,
            (proxy, method, args) -> {
              if (!method.getName().equals("receive") || args == null || args.length < 2)
                return null;
              Object body = args[0];
              Object context = args[1];
              Object rawData = payloadData(body);
              byte[] data = rawData instanceof byte[] ? (byte[]) rawData : null;
              if (data == null) {
                // Loader-owned payload instance: serialize through its codec/write path.
                Object buf = createBuf();
                if (buf != null) {
                  Reflect.callQuiet(body, new String[] {"write"}, buf);
                  data = readBytes(buf);
                }
              }
              if (data != null && data.length > 0) {
                byte[] bytes = data;
                Object scheduler =
                    context == null
                        ? null
                        : Reflect.callQuiet(
                            context, new String[] {"client", "server", "getClient", "getServer"});
                if (scheduler != null) {
                  try {
                    Object result =
                        Reflect.call(
                            scheduler,
                            new String[] {"execute"},
                            (Runnable) () -> observer.accept(bytes));
                    if (result != Reflect.MISSING) return null;
                  } catch (Throwable ignored) {
                    // fall through
                  }
                }
                observer.accept(bytes);
              }
              return null;
            });
    Class<?> networking =
        Reflect.findClass(
            clientbound
                ? "net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking"
                : "net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking");
    if (networking == null) return false;
    try {
      Object result =
          Reflect.callStatic(networking, new String[] {"registerGlobalReceiver"}, type, handler);
      if (result == Reflect.MISSING || Boolean.FALSE.equals(result)) return false;
      if (serverSide(platform) && clientbound == false) {
        // Existing connections may already have snapshotted the global receiver table; register
        // the same handler on each of them too, mirroring the pre-1.21 per-connection path.
        for (Object player : players(platform)) {
          Object connection =
              Reflect.callQuiet(player, new String[] {"networkHandler", "connection"});
          if (connection == null)
            connection = Reflect.field(player, "networkHandler", "connection");
          if (connection != null) {
            try {
              Reflect.callStatic(
                  networking, new String[] {"registerReceiver"}, connection, type, handler);
            } catch (Throwable ignored) {
              // best effort: the global receiver still applies to new joins
            }
          }
        }
      }
      return true;
    } catch (Throwable ignored) {
      return false;
    }
  }

  // ------------------------------------------------------------------ legacy vanilla packet
  // fallback (old Forge/LegacyFabric)

  private static boolean oldVanillaPacketSend(
      NetworkPlatform platform, String channel, String target, byte[] payload) {
    boolean server = serverSide(platform);
    Object buf = null;
    if (Reflect.findClass(
            "net.minecraft.network.PacketByteBuf",
            "net.minecraft.util.PacketByteBuf",
            "net.minecraft.network.FriendlyByteBuf")
        != null) {
      buf = createBuf();
      if (buf != null) writeBytes(buf, payload);
    }
    String[] packetNames =
        server
            ? new String[] {
              "net.minecraft.network.play.server.S3FPacketCustomPayload",
              "net.minecraft.network.play.server.SPacketCustomPayload",
              "net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket",
              "net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket"
            }
            : new String[] {
              "net.minecraft.network.play.client.C17PacketCustomPayload",
              "net.minecraft.network.play.client.CPacketCustomPayload",
              "net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket",
              "net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket"
            };
    Object packet = null;
    for (String className : packetNames) {
      Class<?> cls = Reflect.findClass(className);
      if (cls == null) continue;
      try {
        packet =
            Reflect.construct(
                cls,
                channel,
                buf != null
                        && !className.endsWith("S3FPacketCustomPayload")
                        && !className.endsWith("S3FPacketCustomPayload")
                    ? buf
                    : payload);
        if (packet == null) packet = Reflect.construct(cls, channel, payload);
        if (packet == null) packet = Reflect.construct(cls, identifier(channel), payload);
        if (packet == null) packet = Reflect.construct(cls, channel, buf);
        if (packet != null) break;
      } catch (Throwable ignored) {
        // try next packet spelling
      }
    }
    if (packet == null) return false;
    try {
      if (!server) {
        Object client =
            Reflect.findClass("net.minecraft.client.MinecraftClient") != null
                ? Reflect.callStatic(
                    Reflect.findClass("net.minecraft.client.MinecraftClient"),
                    new String[] {"getInstance"})
                : Reflect.callStatic(
                    Reflect.findClass("net.minecraft.client.Minecraft"),
                    new String[] {"getMinecraft"});
        if (client == null || client == Reflect.MISSING) return false;
        Object handler =
            Reflect.callQuiet(client, new String[] {"getNetworkHandler", "getConnection"});
        if (handler == null) handler = Reflect.field(client, "networkHandler", "netHandler");
        Object sent =
            handler == null
                ? Reflect.MISSING
                : Reflect.callQuiet(handler, new String[] {"sendPacket", "addToSendQueue"}, packet);
        if (sent != Reflect.MISSING) return true;
        Object connection =
            Reflect.field(handler == null ? client : handler, "connection", "networkManager");
        if (connection != null) {
          sent = Reflect.callQuiet(connection, new String[] {"send", "sendPacket"}, packet);
          if (sent != Reflect.MISSING) return true;
        }
        return false;
      }
      List<Object> targets = new ArrayList<>();
      if (target != null && !target.isEmpty()) {
        for (Object player : players(platform))
          if (target.equals(playerName(player))) targets.add(player);
      } else {
        targets.addAll(players(platform));
      }
      if (targets.isEmpty()) return false;
      for (Object player : targets) {
        Object sent =
            Reflect.callQuiet(
                player, new String[] {"sendPacket", "sendPacketToPlayer", "send"}, packet);
        if (sent == Reflect.MISSING) {
          Object handler =
              Reflect.callQuiet(
                  player, new String[] {"getNetworkHandler", "networkHandler", "getConnection"});
          if (handler == null)
            handler =
                Reflect.field(player, "networkHandler", "playerNetServerHandler", "connection");
          sent =
              handler == null
                  ? Reflect.MISSING
                  : Reflect.callQuiet(handler, new String[] {"sendPacket", "send"}, packet);
        }
        if (sent == Reflect.MISSING) return false;
      }
      return true;
    } catch (Throwable ignored) {
      return false;
    }
  }

  // ------------------------------------------------------------------ public entry points

  public static boolean sendChannelPayload(
      NetworkPlatform platform, String channel, String target, byte[] payload) {
    if (platform == null || channel == null || channel.isEmpty()) return false;
    byte[] data = payload == null ? new byte[0] : payload;
    if (fabricTypedSend(platform, channel, target, data)) return true;
    if (fabricLegacySend(platform, channel, target, data)) return true;
    return oldVanillaPacketSend(platform, channel, target, data);
  }

  public static boolean observeChannel(
      NetworkPlatform platform, String channel, String direction, Consumer<byte[]> receiver) {
    if (platform == null || channel == null || channel.isEmpty() || receiver == null) return false;
    boolean server = serverSide(platform);
    String captureDirection = server ? "serverbound" : "clientbound";
    String normalized = direction == null ? "" : direction.toLowerCase(java.util.Locale.ROOT);
    if (normalized.equals("s2c") || normalized.equals("server_to_client"))
      normalized = "clientbound";
    if (normalized.equals("c2s") || normalized.equals("client_to_server"))
      normalized = "serverbound";
    if (!normalized.isEmpty() && !normalized.equals(captureDirection)) {
      // Matching direction is the one this side captures; check whether another loader tap was
      // already installed for the other side (shared server/client switches).
      try {
        Object existing =
            Reflect.callQuiet(platform, new String[] {"observeChannel"}, channel, receiver);
        if (existing instanceof Boolean && (Boolean) existing) return true;
      } catch (Throwable ignored) {
        // continue to typed path
      }
      return false;
    }
    // First let a loader implementation with an existing pipeline tap/registration handle it.
    try {
      Object existing =
          Reflect.callQuiet(platform, new String[] {"observeChannel"}, channel, receiver);
      if (existing instanceof Boolean && (Boolean) existing) return true;
    } catch (Throwable ignored) {
      // continue
    }
    // Fabric typed payloads (1.21+) or legacy raw registration.
    if (fabricTypedObserve(platform, channel, !server, receiver)) return true;
    return fabricLegacyObserve(platform, channel, receiver);
  }

  private static boolean fabricLegacyObserve(
      NetworkPlatform platform, String channel, Consumer<byte[]> receiver) {
    Class<?> networking =
        Reflect.findClass(
            serverSide(platform)
                ? "net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking"
                : "net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking");
    if (networking == null) return false;
    Object id = identifier(channel);
    Class<?> handlerIface =
        Reflect.findClass(
            serverSide(platform)
                ? "net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking$PlayChannelHandler"
                : "net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking$PlayChannelHandler");
    if (handlerIface == null) return false;
    if (serverSide(platform)) {
      Object handler =
          Reflect.proxy(
              handlerIface,
              (proxy, method, args) -> {
                if (!method.getName().equals("receive") || args == null || args.length < 4)
                  return null;
                byte[] data = readBytes(args[3]);
                Object srv = args[0];
                Object task = (Runnable) () -> receiver.accept(data);
                if (srv != null
                    && Reflect.callQuiet(srv, new String[] {"execute"}, task) != Reflect.MISSING)
                  return null;
                receiver.accept(data);
                return null;
              });
      try {
        Object result =
            Reflect.callStatic(networking, new String[] {"registerGlobalReceiver"}, id, handler);
        return result != Reflect.MISSING && !Boolean.FALSE.equals(result);
      } catch (Throwable ignored) {
        return false;
      }
    }
    Object handler =
        Reflect.proxy(
            handlerIface,
            (proxy, method, args) -> {
              if (!method.getName().equals("receive") || args == null || args.length < 4)
                return null;
              byte[] data = readBytes(args[2]);
              Object client = args[0];
              Object task = (Runnable) () -> receiver.accept(data);
              if (client != null
                  && Reflect.callQuiet(client, new String[] {"execute"}, task) != Reflect.MISSING)
                return null;
              receiver.accept(data);
              return null;
            });
    try {
      Object result =
          Reflect.callStatic(networking, new String[] {"registerGlobalReceiver"}, id, handler);
      return result != Reflect.MISSING && !Boolean.FALSE.equals(result);
    } catch (Throwable ignored) {
      return false;
    }
  }

  /**
   * Registers a raw channel observer without consulting the loader's own two-argument {@link
   * NetworkPlatform#observeChannel(String, Consumer)} override. Used by loader platforms whose own
   * override implements the pre-typed receiver API but needs the typed payload path on 1.21+.
   */
  public static boolean observeChannelDirect(
      NetworkPlatform platform, String channel, Consumer<byte[]> receiver) {
    if (platform == null || channel == null || channel.isEmpty() || receiver == null) return false;
    boolean server = serverSide(platform);
    if (fabricTypedObserve(platform, channel, !server, receiver)) return true;
    return fabricLegacyObserve(platform, channel, receiver);
  }
}
