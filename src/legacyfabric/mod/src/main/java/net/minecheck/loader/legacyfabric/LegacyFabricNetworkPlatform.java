package net.minecheck.loader.legacyfabric;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.logging.Logger;
import net.minecheck.platform.api.net.MinecheckPacket;
import net.minecheck.platform.api.net.PacketValue;
import net.minecheck.platform.api.net.WireFormatException;
//? if 1.4.7 {
import net.minecheck.platform.api.net.NetworkPlatformBase;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
//?}
//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9.4 || 1.10.2 || 1.11.2 || 1.12.2 {
import net.minecheck.platform.api.net.NetworkPlatform;
//?}
/**
 * Legacy Fabric transport over vanilla custom-payload packets.
 *
 * <p>Legacy Fabric ships the loader and Mixin but no Fabric API, so there is no channel API to
 * register on: the mod's own channel travels as an ordinary {@code minecheck:main} custom payload,
 * sent with the packet vanilla already has and received through the two payload mixins. That is the
 * same wire shape the Forge line puts inside its network wrapper, so a client and a server of
 * either loader can exchange the same encoded {@link MinecheckPacket} frames.
 *
 * <p>1.4.7 has one payload packet class for both directions, so both directions are built by {@link
 * LegacyPayloads}. Observing <em>another mod's</em> channel is the same hook: the play handler sees
 * every custom payload, unknown channels included.
 */
  /** The mod's own channel, and the one both directions of the packet protocol share. */
  /** The process's one network platform; the mixins deliver into it. */
  /** Watched channels by id, each with its observers. */
        // This line keeps the players in a raw public list rather than behind an accessor.
  /**
   * Registers {@code observer} for {@code channel}. Unlike the Forge line this needs no
   * per-connection install: the payload mixins are always in the path. A client that is not on a
   * server yet still answers true, because the observer is what is being registered and the
   * connection that matters may come later.
   */
      // The mod's own transport consumes this channel in the payload mixin, so a second observer
      // here would be shadowed rather than fed. Reporting it as watched would be a lie.
    // Replaced, not appended: one engine owns a channel at a time.
  /** One decoded custom payload, from the netty thread, re-dispatched by the payload mixins. */
  /** One payload on the mod's own channel, decoded into the script engine's inbox. */
  /** Whether the channel is the mod's own. */
  /**
   * One clientbound custom payload, on the client thread.
   *
   * <p>This line's client play handler runs on the client thread (there is no netty pipeline in
   * front of it), so the payload is dispatched where it arrives rather than queued.
   */
  /**
   * One serverbound custom payload: the server side has no task queue exposed here, so the payload
   * is parked and drained from the server tick, which is where the inbox and the observers run.
   */
  /** Payloads waiting for the server thread, drained at the end of each tick. */
  /** Runs the payloads that arrived since the last tick, on the server thread. */
  /** Hands one payload to the mod's inbox or to the channel's observers. */
//? if 1.4.7 {
public class LegacyFabricNetworkPlatform extends NetworkPlatformBase {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String CHANNEL_NAME = "minecheck:main";

  private static volatile Consumer<MinecheckPacket> sink = packet -> {};

  private static final java.util.Map<String, List<Consumer<byte[]>>> OBSERVERS =
      new java.util.concurrent.ConcurrentHashMap<>();

  private final boolean dedicated;

  public LegacyFabricNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
  }

  @Override
  public boolean isAvailable() {
    if (dedicated) {
      return LegacyFabricEntrypoint.server() != null;
    }
    return net.minecraft.client.Minecraft.getMinecraft() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
        if (server == null || server.getPlayerManager().getCurrentPlayerCount() == 0) {
          return false;
        }
        for (Object candidate : server.getPlayerManager().players) {
          net.minecraft.entity.player.ServerPlayerEntity player =
              (net.minecraft.entity.player.ServerPlayerEntity) candidate;
          player.field_2823.sendPacket(LegacyPayloads.toClient(payload));
        }
      } else {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getMinecraft();
        net.minecraft.client.network.ClientLoopbackPlayNetworkHandler handler =
            client == null ? null : client.method_2960();
        if (handler == null) {
          return false;
        }
        handler.sendPacket(LegacyPayloads.toServer(payload));
      }
      return true;
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to send packet %s: %s", name, String.valueOf(e)));
      return false;
    }
  }

  @Override
  public boolean sendTo(String playerName, String name, List<PacketValue> args) {
    if (!dedicated) {
      return false;
    }
    net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
    if (server == null) {
      return false;
    }
    net.minecraft.entity.player.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      player.field_2823.sendPacket(LegacyPayloads.toClient(payload));
      return true;
    } catch (RuntimeException e) {
      LOG.warning(
          String.format(
              "Minecheck: failed to send packet %s to %s: %s",
              name, playerName, String.valueOf(e)));
      return false;
    }
  }

  @Override
  public void setReceiver(Consumer<MinecheckPacket> receiver) {
    sink = receiver;
  }

  @Override
  public boolean observeChannel(String channel, Consumer<byte[]> observer) {
    if (ours(channel)) {
      return false;
    }
    OBSERVERS.put(
        channel, new CopyOnWriteArrayList<>(java.util.Collections.singletonList(observer)));
    return true;
  }

  static void observe(String channel, byte[] payload) {
    List<Consumer<byte[]>> observers = OBSERVERS.get(channel);
    if (observers == null || observers.isEmpty()) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      observer.accept(payload);
    }
  }

  static void deliver(byte[] payload) {
    try {
      sink.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  static boolean ours(String channel) {
    return CHANNEL_NAME.equals(channel);
  }

  public static void onClientPayload(CustomPayloadC2SPacket packet) {
    if (packet == null) {
      return;
    }
    String channel = LegacyPayloads.channelOf(packet);
    byte[] payload = LegacyPayloads.bytesOf(packet);
    if (channel == null || payload == null) {
      return;
    }
    dispatch(channel, payload);
  }

  public static void onServerPayload(CustomPayloadC2SPacket packet) {
    if (packet == null) {
      return;
    }
    String channel = LegacyPayloads.channelOf(packet);
    byte[] payload = LegacyPayloads.bytesOf(packet);
    if (channel == null || payload == null) {
      return;
    }
    if (LegacyFabricEntrypoint.server() == null) {
      return;
    }
    SERVER_TASKS.add(() -> dispatch(channel, payload));
  }

  private static final java.util.Queue<Runnable> SERVER_TASKS =
      new java.util.concurrent.ConcurrentLinkedQueue<>();

  static void drainServerTasks() {
    Runnable task;
    while ((task = SERVER_TASKS.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.warning("Minecheck: a delivered payload failed: " + e);
      }
    }
  }

  private static void dispatch(String channel, byte[] payload) {
    if (ours(channel)) {
      deliver(payload);
      return;
    }
    observe(channel, payload);
  }
}
//?}
//? if 1.7.10 {
public class LegacyFabricNetworkPlatform implements NetworkPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String CHANNEL_NAME = "minecheck:main";

  private static volatile Consumer<MinecheckPacket> sink = packet -> {};

  private static final java.util.Map<String, List<Consumer<byte[]>>> OBSERVERS =
      new java.util.concurrent.ConcurrentHashMap<>();

  private final boolean dedicated;

  public LegacyFabricNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
  }

  @Override
  public boolean isAvailable() {
    if (dedicated) {
      return LegacyFabricEntrypoint.server() != null;
    }
    return net.minecraft.client.MinecraftClient.getInstance() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
        if (server == null || server.getPlayerManager().getCurrentPlayerCount() == 0) {
          return false;
        }
        for (Object candidate : server.getPlayerManager().players) {
          net.minecraft.entity.player.ServerPlayerEntity player =
              (net.minecraft.entity.player.ServerPlayerEntity) candidate;
          player.networkHandler.sendPacket(LegacyPayloads.toClient(payload));
        }
      } else {
        net.minecraft.client.MinecraftClient client =
            net.minecraft.client.MinecraftClient.getInstance();
        if (client == null || client.getNetworkHandler() == null) {
          return false;
        }
        client.getNetworkHandler().sendPacket(LegacyPayloads.toServer(payload));
      }
      return true;
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to send packet %s: %s", name, String.valueOf(e)));
      return false;
    }
  }

  @Override
  public boolean sendTo(String playerName, String name, List<PacketValue> args) {
    if (!dedicated) {
      return false;
    }
    net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
    if (server == null) {
      return false;
    }
    net.minecraft.entity.player.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      player.networkHandler.sendPacket(LegacyPayloads.toClient(payload));
      return true;
    } catch (RuntimeException e) {
      LOG.warning(
          String.format(
              "Minecheck: failed to send packet %s to %s: %s",
              name, playerName, String.valueOf(e)));
      return false;
    }
  }

  @Override
  public void setReceiver(Consumer<MinecheckPacket> receiver) {
    sink = receiver;
  }

  @Override
  public boolean observeChannel(String channel, Consumer<byte[]> observer) {
    if (ours(channel)) {
      return false;
    }
    OBSERVERS.put(
        channel, new CopyOnWriteArrayList<>(java.util.Collections.singletonList(observer)));
    return true;
  }

  static void observe(String channel, byte[] payload) {
    List<Consumer<byte[]>> observers = OBSERVERS.get(channel);
    if (observers == null || observers.isEmpty()) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      observer.accept(payload);
    }
  }

  static void deliver(byte[] payload) {
    try {
      sink.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  static boolean ours(String channel) {
    return CHANNEL_NAME.equals(channel);
  }

  public static void onClientPayload(
      net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket packet) {
    if (packet == null) {
      return;
    }
    String channel = packet.getChannel();
    byte[] payload = packet.getPayload();
    if (channel == null || payload == null) {
      return;
    }
    net.minecraft.client.MinecraftClient client =
        net.minecraft.client.MinecraftClient.getInstance();
    if (client == null) {
      return;
    }
    client.execute(
        () -> {
          dispatch(channel, payload);
          return null;
        });
  }

  public static void onServerPayload(
      net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket packet) {
    if (packet == null) {
      return;
    }
    String channel = packet.getChannel();
    byte[] payload = packet.method_7981();
    if (channel == null || payload == null) {
      return;
    }
    net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
    if (server == null) {
      return;
    }
    SERVER_TASKS.add(() -> dispatch(channel, payload));
  }

  private static final java.util.Queue<Runnable> SERVER_TASKS =
      new java.util.concurrent.ConcurrentLinkedQueue<>();

  static void drainServerTasks() {
    Runnable task;
    while ((task = SERVER_TASKS.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.warning("Minecheck: a delivered payload failed: " + e);
      }
    }
  }

  private static void dispatch(String channel, byte[] payload) {
    if (ours(channel)) {
      deliver(payload);
      return;
    }
    observe(channel, payload);
  }
}
//?}
//? if 1.8 {
public class LegacyFabricNetworkPlatform implements NetworkPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String CHANNEL_NAME = "minecheck:main";

  private static volatile Consumer<MinecheckPacket> sink = packet -> {};

  private static final java.util.Map<String, List<Consumer<byte[]>>> OBSERVERS =
      new java.util.concurrent.ConcurrentHashMap<>();

  private final boolean dedicated;

  public LegacyFabricNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
  }

  @Override
  public boolean isAvailable() {
    if (dedicated) {
      return LegacyFabricEntrypoint.server() != null;
    }
    return net.minecraft.client.MinecraftClient.getInstance() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
        if (server == null || server.getPlayerManager().getCurrentPlayerCount() == 0) {
          return false;
        }
        for (Object candidate : server.getPlayerManager().players) {
          net.minecraft.entity.player.ServerPlayerEntity player =
              (net.minecraft.entity.player.ServerPlayerEntity) candidate;
          player.networkHandler.sendPacket(LegacyPayloads.toClient(payload));
        }
      } else {
        net.minecraft.client.MinecraftClient client =
            net.minecraft.client.MinecraftClient.getInstance();
        if (client == null || client.getNetworkHandler() == null) {
          return false;
        }
        client.getNetworkHandler().sendPacket(LegacyPayloads.toServer(payload));
      }
      return true;
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to send packet %s: %s", name, String.valueOf(e)));
      return false;
    }
  }

  @Override
  public boolean sendTo(String playerName, String name, List<PacketValue> args) {
    if (!dedicated) {
      return false;
    }
    net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
    if (server == null) {
      return false;
    }
    net.minecraft.entity.player.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      player.networkHandler.sendPacket(LegacyPayloads.toClient(payload));
      return true;
    } catch (RuntimeException e) {
      LOG.warning(
          String.format(
              "Minecheck: failed to send packet %s to %s: %s",
              name, playerName, String.valueOf(e)));
      return false;
    }
  }

  @Override
  public void setReceiver(Consumer<MinecheckPacket> receiver) {
    sink = receiver;
  }

  @Override
  public boolean observeChannel(String channel, Consumer<byte[]> observer) {
    if (ours(channel)) {
      return false;
    }
    OBSERVERS.put(
        channel, new CopyOnWriteArrayList<>(java.util.Collections.singletonList(observer)));
    return true;
  }

  static void observe(String channel, byte[] payload) {
    List<Consumer<byte[]>> observers = OBSERVERS.get(channel);
    if (observers == null || observers.isEmpty()) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      observer.accept(payload);
    }
  }

  static void deliver(byte[] payload) {
    try {
      sink.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  static boolean ours(String channel) {
    return CHANNEL_NAME.equals(channel);
  }

  public static void onClientPayload(
      net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket packet) {
    if (packet == null) {
      return;
    }
    String channel = packet.getChannel();
    byte[] payload = bytesOf(packet.getPayload());
    if (channel == null || payload == null) {
      return;
    }
    net.minecraft.client.MinecraftClient client =
        net.minecraft.client.MinecraftClient.getInstance();
    if (client == null) {
      return;
    }
    client.execute(
        () -> {
          dispatch(channel, payload);
          return null;
        });
  }

  public static void onServerPayload(
      net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket packet) {
    if (packet == null) {
      return;
    }
    String channel = packet.getChannel();
    byte[] payload = bytesOf(packet.getPayload());
    if (channel == null || payload == null) {
      return;
    }
    net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
    if (server == null) {
      return;
    }
    SERVER_TASKS.add(() -> dispatch(channel, payload));
  }

  private static final java.util.Queue<Runnable> SERVER_TASKS =
      new java.util.concurrent.ConcurrentLinkedQueue<>();

  static void drainServerTasks() {
    Runnable task;
    while ((task = SERVER_TASKS.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.warning("Minecheck: a delivered payload failed: " + e);
      }
    }
  }

  private static void dispatch(String channel, byte[] payload) {
    if (ours(channel)) {
      deliver(payload);
      return;
    }
    observe(channel, payload);
  }

  private static byte[] bytesOf(net.minecraft.util.PacketByteBuf buf) {
    if (buf == null) {
      return null;
    }
    byte[] payload = new byte[buf.readableBytes()];
    buf.getBytes(buf.readerIndex(), payload);
    return payload;
  }
}
//?}
//? if 1.8.8 {
public class LegacyFabricNetworkPlatform implements NetworkPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String CHANNEL_NAME = "minecheck:main";

  private static volatile Consumer<MinecheckPacket> sink = packet -> {};

  private static final java.util.Map<String, List<Consumer<byte[]>>> OBSERVERS =
      new java.util.concurrent.ConcurrentHashMap<>();

  private final boolean dedicated;

  public LegacyFabricNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
  }

  @Override
  public boolean isAvailable() {
    if (dedicated) {
      return LegacyFabricEntrypoint.server() != null;
    }
    return net.minecraft.client.MinecraftClient.getInstance() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
        if (server == null || server.getPlayerManager().getCurrentPlayerCount() == 0) {
          return false;
        }
        for (Object candidate : server.getPlayerManager().getPlayers()) {
          net.minecraft.entity.player.ServerPlayerEntity player =
              (net.minecraft.entity.player.ServerPlayerEntity) candidate;
          player.networkHandler.sendPacket(LegacyPayloads.toClient(payload));
        }
      } else {
        net.minecraft.client.MinecraftClient client =
            net.minecraft.client.MinecraftClient.getInstance();
        if (client == null || client.getNetworkHandler() == null) {
          return false;
        }
        client.getNetworkHandler().sendPacket(LegacyPayloads.toServer(payload));
      }
      return true;
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to send packet %s: %s", name, String.valueOf(e)));
      return false;
    }
  }

  @Override
  public boolean sendTo(String playerName, String name, List<PacketValue> args) {
    if (!dedicated) {
      return false;
    }
    net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
    if (server == null) {
      return false;
    }
    net.minecraft.entity.player.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      player.networkHandler.sendPacket(LegacyPayloads.toClient(payload));
      return true;
    } catch (RuntimeException e) {
      LOG.warning(
          String.format(
              "Minecheck: failed to send packet %s to %s: %s",
              name, playerName, String.valueOf(e)));
      return false;
    }
  }

  @Override
  public void setReceiver(Consumer<MinecheckPacket> receiver) {
    sink = receiver;
  }

  @Override
  public boolean observeChannel(String channel, Consumer<byte[]> observer) {
    if (ours(channel)) {
      return false;
    }
    OBSERVERS.put(
        channel, new CopyOnWriteArrayList<>(java.util.Collections.singletonList(observer)));
    return true;
  }

  static void observe(String channel, byte[] payload) {
    List<Consumer<byte[]>> observers = OBSERVERS.get(channel);
    if (observers == null || observers.isEmpty()) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      observer.accept(payload);
    }
  }

  static void deliver(byte[] payload) {
    try {
      sink.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  static boolean ours(String channel) {
    return CHANNEL_NAME.equals(channel);
  }

  public static void onClientPayload(
      net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket packet) {
    if (packet == null) {
      return;
    }
    String channel = packet.getChannel();
    byte[] payload = bytesOf(packet.getPayload());
    if (channel == null || payload == null) {
      return;
    }
    net.minecraft.client.MinecraftClient client =
        net.minecraft.client.MinecraftClient.getInstance();
    if (client == null) {
      return;
    }
    client.execute(
        () -> {
          dispatch(channel, payload);
          return null;
        });
  }

  public static void onServerPayload(
      net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket packet) {
    if (packet == null) {
      return;
    }
    String channel = packet.getChannel();
    byte[] payload = bytesOf(packet.getPayload());
    if (channel == null || payload == null) {
      return;
    }
    net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
    if (server == null) {
      return;
    }
    SERVER_TASKS.add(() -> dispatch(channel, payload));
  }

  private static final java.util.Queue<Runnable> SERVER_TASKS =
      new java.util.concurrent.ConcurrentLinkedQueue<>();

  static void drainServerTasks() {
    Runnable task;
    while ((task = SERVER_TASKS.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.warning("Minecheck: a delivered payload failed: " + e);
      }
    }
  }

  private static void dispatch(String channel, byte[] payload) {
    if (ours(channel)) {
      deliver(payload);
      return;
    }
    observe(channel, payload);
  }

  private static byte[] bytesOf(net.minecraft.util.PacketByteBuf buf) {
    if (buf == null) {
      return null;
    }
    byte[] payload = new byte[buf.readableBytes()];
    buf.getBytes(buf.readerIndex(), payload);
    return payload;
  }
}
//?}
//? if 1.8.9 || 1.9.4 || 1.10.2 || 1.11.2 {
public class LegacyFabricNetworkPlatform implements NetworkPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String CHANNEL_NAME = "minecheck:main";

  private static volatile Consumer<MinecheckPacket> sink = packet -> {};

  private static final java.util.Map<String, List<Consumer<byte[]>>> OBSERVERS =
      new java.util.concurrent.ConcurrentHashMap<>();

  private final boolean dedicated;

  public LegacyFabricNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
  }

  @Override
  public boolean isAvailable() {
    if (dedicated) {
      return LegacyFabricEntrypoint.server() != null;
    }
    return net.minecraft.client.MinecraftClient.getInstance() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
        if (server == null || server.getPlayerManager().getCurrentPlayerCount() == 0) {
          return false;
        }
        for (Object candidate : server.getPlayerManager().getPlayers()) {
          net.minecraft.entity.player.ServerPlayerEntity player =
              (net.minecraft.entity.player.ServerPlayerEntity) candidate;
          player.networkHandler.sendPacket(LegacyPayloads.toClient(payload));
        }
      } else {
        net.minecraft.client.MinecraftClient client =
            net.minecraft.client.MinecraftClient.getInstance();
        if (client == null || client.getNetworkHandler() == null) {
          return false;
        }
        client.getNetworkHandler().sendPacket(LegacyPayloads.toServer(payload));
      }
      return true;
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to send packet %s: %s", name, String.valueOf(e)));
      return false;
    }
  }

  @Override
  public boolean sendTo(String playerName, String name, List<PacketValue> args) {
    if (!dedicated) {
      return false;
    }
    net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
    if (server == null) {
      return false;
    }
    net.minecraft.entity.player.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      player.networkHandler.sendPacket(LegacyPayloads.toClient(payload));
      return true;
    } catch (RuntimeException e) {
      LOG.warning(
          String.format(
              "Minecheck: failed to send packet %s to %s: %s",
              name, playerName, String.valueOf(e)));
      return false;
    }
  }

  @Override
  public void setReceiver(Consumer<MinecheckPacket> receiver) {
    sink = receiver;
  }

  @Override
  public boolean observeChannel(String channel, Consumer<byte[]> observer) {
    if (ours(channel)) {
      return false;
    }
    OBSERVERS.put(
        channel, new CopyOnWriteArrayList<>(java.util.Collections.singletonList(observer)));
    return true;
  }

  static void observe(String channel, byte[] payload) {
    List<Consumer<byte[]>> observers = OBSERVERS.get(channel);
    if (observers == null || observers.isEmpty()) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      observer.accept(payload);
    }
  }

  static void deliver(byte[] payload) {
    try {
      sink.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  static boolean ours(String channel) {
    return CHANNEL_NAME.equals(channel);
  }

  public static void onClientPayload(
      net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket packet) {
    if (packet == null) {
      return;
    }
    String channel = packet.getChannel();
    byte[] payload = bytesOf(packet.getPayload());
    if (channel == null || payload == null) {
      return;
    }
    net.minecraft.client.MinecraftClient client =
        net.minecraft.client.MinecraftClient.getInstance();
    if (client == null) {
      return;
    }
    client.execute(
        () -> {
          dispatch(channel, payload);
          return null;
        });
  }

  public static void onServerPayload(
      net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket packet) {
    if (packet == null) {
      return;
    }
    String channel = packet.getChannel();
    byte[] payload = bytesOf(packet.getPayload());
    if (channel == null || payload == null) {
      return;
    }
    net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
    if (server == null) {
      return;
    }
    SERVER_TASKS.add(() -> dispatch(channel, payload));
  }

  private static final java.util.Queue<Runnable> SERVER_TASKS =
      new java.util.concurrent.ConcurrentLinkedQueue<>();

  static void drainServerTasks() {
    Runnable task;
    while ((task = SERVER_TASKS.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.warning("Minecheck: a delivered payload failed: " + e);
      }
    }
  }

  private static void dispatch(String channel, byte[] payload) {
    if (ours(channel)) {
      deliver(payload);
      return;
    }
    observe(channel, payload);
  }

  private static byte[] bytesOf(net.minecraft.util.PacketByteBuf buf) {
    if (buf == null) {
      return null;
    }
    byte[] payload = new byte[buf.readableBytes()];
    buf.getBytes(buf.readerIndex(), payload);
    return payload;
  }
}
//?}
//? if 1.12.2 {
public class LegacyFabricNetworkPlatform implements NetworkPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String CHANNEL_NAME = "minecheck:main";

  private static volatile Consumer<MinecheckPacket> sink = packet -> {};

  private static final java.util.Map<String, List<Consumer<byte[]>>> OBSERVERS =
      new java.util.concurrent.ConcurrentHashMap<>();

  private final boolean dedicated;

  public LegacyFabricNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
  }

  @Override
  public boolean isAvailable() {
    if (dedicated) {
      return LegacyFabricEntrypoint.server() != null;
    }
    return net.minecraft.client.MinecraftClient.getInstance() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
        if (server == null || server.getPlayerManager().getCurrentPlayerCount() == 0) {
          return false;
        }
        for (net.minecraft.entity.player.ServerPlayerEntity player :
            server.getPlayerManager().getPlayers()) {
          player.networkHandler.sendPacket(LegacyPayloads.toClient(payload));
        }
      } else {
        net.minecraft.client.MinecraftClient client =
            net.minecraft.client.MinecraftClient.getInstance();
        if (client == null || client.getNetworkHandler() == null) {
          return false;
        }
        client.getNetworkHandler().sendPacket(LegacyPayloads.toServer(payload));
      }
      return true;
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to send packet %s: %s", name, String.valueOf(e)));
      return false;
    }
  }

  @Override
  public boolean sendTo(String playerName, String name, List<PacketValue> args) {
    if (!dedicated) {
      return false;
    }
    net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
    if (server == null) {
      return false;
    }
    net.minecraft.entity.player.ServerPlayerEntity player =
        server.getPlayerManager().getPlayer(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      player.networkHandler.sendPacket(LegacyPayloads.toClient(payload));
      return true;
    } catch (RuntimeException e) {
      LOG.warning(
          String.format(
              "Minecheck: failed to send packet %s to %s: %s",
              name, playerName, String.valueOf(e)));
      return false;
    }
  }

  @Override
  public void setReceiver(Consumer<MinecheckPacket> receiver) {
    sink = receiver;
  }

  @Override
  public boolean observeChannel(String channel, Consumer<byte[]> observer) {
    if (ours(channel)) {
      return false;
    }
    OBSERVERS.put(channel, new CopyOnWriteArrayList<>(List.of(observer)));
    return true;
  }

  static void observe(String channel, byte[] payload) {
    List<Consumer<byte[]>> observers = OBSERVERS.get(channel);
    if (observers == null || observers.isEmpty()) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      observer.accept(payload);
    }
  }

  static void deliver(byte[] payload) {
    try {
      sink.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  static boolean ours(String channel) {
    return CHANNEL_NAME.equals(channel);
  }

  public static void onClientPayload(
      net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket packet) {
    if (packet == null) {
      return;
    }
    String channel = packet.getChannel();
    byte[] payload = LegacyPayloads.bytesOf(packet.getPayload());
    if (channel == null || payload == null) {
      return;
    }
    net.minecraft.client.MinecraftClient client =
        net.minecraft.client.MinecraftClient.getInstance();
    if (client == null) {
      return;
    }
    client.execute(
        () -> {
          dispatch(channel, payload);
          return null;
        });
  }

  public static void onServerPayload(
      net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket packet) {
    if (packet == null) {
      return;
    }
    String channel = packet.getChannel();
    byte[] payload = LegacyPayloads.bytesOf(packet.getPayload());
    if (channel == null || payload == null) {
      return;
    }
    net.minecraft.server.MinecraftServer server = LegacyFabricEntrypoint.server();
    if (server == null) {
      return;
    }
    server.submit(() -> dispatch(channel, payload));
  }

  private static void dispatch(String channel, byte[] payload) {
    if (ours(channel)) {
      deliver(payload);
      return;
    }
    observe(channel, payload);
  }
}
//?}
