//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 || 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.loader.forge;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.logging.Logger;
import net.minecraft.server.MinecraftServer;
//? if 1.7.10 {
import cpw.mods.fml.common.FMLCommonHandler;
import java.util.Collections;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetworkManager;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 {
import java.util.Collections;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetworkManager;
import net.minecraftforge.fml.common.FMLCommonHandler;
//?}
//? if 1.12 || 1.12.2 {
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetworkManager;
import net.minecraftforge.fml.common.FMLCommonHandler;
//?}
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 {
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.server.ServerLifecycleHooks;
//?}
//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 {
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.server.ServerLifecycleHooks;
//?}
//? if 1.20.4 {
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.server.ServerLifecycleHooks;
//?}
//? if 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ForgePayload;
import net.minecraftforge.server.ServerLifecycleHooks;
//?}
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ForgePayload;
import net.minecraftforge.server.ServerLifecycleHooks;
//?}
/**
 * Dedicated-server <em>low-level frame tap</em>: the Forge-only way to observe another mod's
 * channel on the server.
 *
 * <p>The mirror of {@link ForgeClientChannelTap}. A second handler cannot be given a channel an
 * existing one already receives, so instead one netty {@code channelRead} handler is installed per
 * player connection, in front of vanilla's own {@link NetworkManager}, and forwards a <em>copy</em>
 * of each serverbound payload's bytes to the script's observers.
 *
 * <p>Direction: serverbound only — the script is watching what <em>clients</em> send. Connections
 * are per player, so the tap is installed on every player connection that exists when a channel is
 * first watched and on every connection that appears afterwards ({@code ForgeEntrypoint} installs
 * it from the login event).
 *
 * <p>{@code @Sharable} because the tap holds no per-connection state — its only state is the static
 * observer map — and one instance is installed on <em>every</em> player connection. Netty rejects
 * adding the same handler instance to a second pipeline otherwise, which is why the second and
 * later players used to go untapped.
 */
  /** Watched channels by id, each with its observers; shared with the network platform. */
  /**
   * Registers {@code observer} for {@code channel} and installs the tap on every player connection
   * that is already up. Returns false when there is no running server yet (the caller reports the
   * same false to the script); connections that appear later are picked up at login.
   */
    // Replaced, not appended: one engine owns a channel at a time.
  /** Installs the tap on a player's connection, if any channel is actually being watched. */
      // A tap must never disturb the connection it observes.
      // Netty event loop -> server thread, through the tick queue this line's transport drains.
//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
@Sharable
final class ForgeServerChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeServerChannelTap INSTANCE = new ForgeServerChannelTap();

  private ForgeServerChannelTap() {}

  private static MinecraftServer server() {
    return FMLCommonHandler.instance().getMinecraftServerInstance();
  }

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.put(channel, new CopyOnWriteArrayList<>(Collections.singletonList(observer)));
    MinecraftServer server = server();
    if (server == null) {
      return false;
    }
    for (Object candidate : server.getConfigurationManager().playerEntityList) {
      install((EntityPlayerMP) candidate);
    }
    return true;
  }

  static void installFor(EntityPlayerMP player) {
    if (OBSERVERS.isEmpty()) {
      return; // nothing watched: do not pay for (or disturb) a handler on every connection
    }
    install(player);
  }

  private static boolean install(EntityPlayerMP player) {
    if (player == null) {
      return false;
    }
    NetworkManager manager =
        player.playerNetServerHandler == null
            ? null
            : player.playerNetServerHandler.getNetworkManager();
    return ForgeChannelTaps.install(manager, INSTANCE, "server");
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: server channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    String id = ForgeChannelTaps.channelOf(msg);
    if (id == null) {
      return;
    }
    List<Consumer<byte[]>> observers = OBSERVERS.get(id);
    byte[] payload = ForgeChannelTaps.payloadOf(msg);
    if (observers == null || observers.isEmpty() || payload == null) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      ForgeNetworkPlatform.queueForServerThread(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.9 || 1.9.4 {
@Sharable
final class ForgeServerChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeServerChannelTap INSTANCE = new ForgeServerChannelTap();

  private ForgeServerChannelTap() {}

  private static MinecraftServer server() {
    return FMLCommonHandler.instance().getMinecraftServerInstance();
  }

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.put(channel, new CopyOnWriteArrayList<>(Collections.singletonList(observer)));
    MinecraftServer server = server();
    if (server == null) {
      return false;
    }
    for (net.minecraft.world.WorldServer world : server.worldServers) {
      if (world == null) {
        continue;
      }
      for (net.minecraft.entity.player.EntityPlayer candidate : world.playerEntities) {
        install((EntityPlayerMP) candidate);
      }
    }
    return true;
  }

  static void installFor(EntityPlayerMP player) {
    if (OBSERVERS.isEmpty()) {
      return; // nothing watched: do not pay for (or disturb) a handler on every connection
    }
    install(player);
  }

  private static boolean install(EntityPlayerMP player) {
    if (player == null) {
      return false;
    }
    NetworkManager manager =
        player.connection == null ? null : player.connection.getNetworkManager();
    return ForgeChannelTaps.install(manager, INSTANCE, "server");
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: server channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    String id = ForgeChannelTaps.channelOf(msg);
    if (id == null) {
      return;
    }
    List<Consumer<byte[]>> observers = OBSERVERS.get(id);
    byte[] payload = ForgeChannelTaps.payloadOf(msg);
    if (observers == null || observers.isEmpty() || payload == null) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      ForgeNetworkPlatform.queueForServerThread(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.10.2 || 1.11 || 1.11.2 {
@Sharable
final class ForgeServerChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeServerChannelTap INSTANCE = new ForgeServerChannelTap();

  private ForgeServerChannelTap() {}

  private static MinecraftServer server() {
    return FMLCommonHandler.instance().getMinecraftServerInstance();
  }

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.put(channel, new CopyOnWriteArrayList<>(Collections.singletonList(observer)));
    MinecraftServer server = server();
    if (server == null) {
      return false;
    }
    for (net.minecraft.world.WorldServer world : server.worlds) {
      if (world == null) {
        continue;
      }
      for (net.minecraft.entity.player.EntityPlayer candidate : world.playerEntities) {
        install((EntityPlayerMP) candidate);
      }
    }
    return true;
  }

  static void installFor(EntityPlayerMP player) {
    if (OBSERVERS.isEmpty()) {
      return; // nothing watched: do not pay for (or disturb) a handler on every connection
    }
    install(player);
  }

  private static boolean install(EntityPlayerMP player) {
    if (player == null) {
      return false;
    }
    NetworkManager manager =
        player.connection == null ? null : player.connection.getNetworkManager();
    return ForgeChannelTaps.install(manager, INSTANCE, "server");
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: server channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    String id = ForgeChannelTaps.channelOf(msg);
    if (id == null) {
      return;
    }
    List<Consumer<byte[]>> observers = OBSERVERS.get(id);
    byte[] payload = ForgeChannelTaps.payloadOf(msg);
    if (observers == null || observers.isEmpty() || payload == null) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      ForgeNetworkPlatform.queueForServerThread(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.12 || 1.12.2 {
@Sharable
final class ForgeServerChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeServerChannelTap INSTANCE = new ForgeServerChannelTap();

  private ForgeServerChannelTap() {}

  private static MinecraftServer server() {
    return FMLCommonHandler.instance().getMinecraftServerInstance();
  }

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.put(channel, new CopyOnWriteArrayList<>(List.of(observer)));
    MinecraftServer server = server();
    if (server == null) {
      return false;
    }
    for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
      install(player);
    }
    return true;
  }

  static void installFor(EntityPlayerMP player) {
    if (OBSERVERS.isEmpty()) {
      return; // nothing watched: do not pay for (or disturb) a handler on every connection
    }
    install(player);
  }

  private static boolean install(EntityPlayerMP player) {
    if (player == null) {
      return false;
    }
    NetworkManager manager =
        player.connection == null ? null : player.connection.getNetworkManager();
    return ForgeChannelTaps.install(manager, INSTANCE, "server");
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: server channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    String id = ForgeChannelTaps.channelOf(msg);
    if (id == null) {
      return;
    }
    List<Consumer<byte[]>> observers = OBSERVERS.get(id);
    byte[] payload = ForgeChannelTaps.payloadOf(msg);
    if (observers == null || observers.isEmpty() || payload == null) {
      return;
    }
    MinecraftServer server = server();
    if (server == null) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      server.addScheduledTask(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.14.4 || 1.15.2 || 1.16.4 {
@Sharable
final class ForgeServerChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeServerChannelTap INSTANCE = new ForgeServerChannelTap();

  private ForgeServerChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.put(channel, new CopyOnWriteArrayList<>(List.of(observer)));
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return false;
    }
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      install(player);
    }
    return true;
  }

  static void installFor(ServerPlayer player) {
    if (OBSERVERS.isEmpty()) {
      return; // nothing watched: do not pay for (or disturb) a handler on every connection
    }
    install(player);
  }

  private static boolean install(ServerPlayer player) {
    if (player == null) {
      return false;
    }
    Connection connection = player.connection == null ? null : player.connection.getConnection();
    return ForgeChannelTaps.install(connection, INSTANCE, "server");
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: server channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    if (!(msg instanceof ServerboundCustomPayloadPacket packet)) {
      return;
    }
    net.minecraftforge.fml.network.ICustomPacket<?> custom = packet;
    ResourceLocation id = custom.getName();
    FriendlyByteBuf data = custom.getInternalData();
    List<Consumer<byte[]>> observers = OBSERVERS.get(id.toString());
    if (observers == null || observers.isEmpty() || data == null) {
      return;
    }
    byte[] payload = new byte[data.readableBytes()];
    data.getBytes(data.readerIndex(), payload);
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      server.execute(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.16.5 {
@Sharable
final class ForgeServerChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeServerChannelTap INSTANCE = new ForgeServerChannelTap();

  private ForgeServerChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.computeIfAbsent(channel, key -> new CopyOnWriteArrayList<>()).add(observer);
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return false;
    }
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      install(player);
    }
    return true;
  }

  static void installFor(ServerPlayer player) {
    if (OBSERVERS.isEmpty()) {
      return; // nothing watched: do not pay for (or disturb) a handler on every connection
    }
    install(player);
  }

  private static boolean install(ServerPlayer player) {
    if (player == null) {
      return false;
    }
    Connection connection = player.connection == null ? null : player.connection.getConnection();
    return ForgeChannelTaps.install(connection, INSTANCE, "server");
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: server channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    if (!(msg instanceof ServerboundCustomPayloadPacket packet)) {
      return;
    }
    net.minecraftforge.fml.network.ICustomPacket<?> custom = packet;
    ResourceLocation id = custom.getName();
    FriendlyByteBuf data = custom.getInternalData();
    List<Consumer<byte[]>> observers = OBSERVERS.get(id.toString());
    if (observers == null || observers.isEmpty() || data == null) {
      return;
    }
    byte[] payload = new byte[data.readableBytes()];
    data.getBytes(data.readerIndex(), payload);
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      server.execute(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 {
@Sharable
final class ForgeServerChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeServerChannelTap INSTANCE = new ForgeServerChannelTap();

  private ForgeServerChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.computeIfAbsent(channel, key -> new CopyOnWriteArrayList<>()).add(observer);
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return false;
    }
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      install(player);
    }
    return true;
  }

  static void installFor(ServerPlayer player) {
    if (OBSERVERS.isEmpty()) {
      return; // nothing watched: do not pay for (or disturb) a handler on every connection
    }
    install(player);
  }

  private static boolean install(ServerPlayer player) {
    if (player == null) {
      return false;
    }
    Connection connection = player.connection == null ? null : player.connection.getConnection();
    return ForgeChannelTaps.install(connection, INSTANCE, "server");
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: server channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    if (!(msg instanceof ServerboundCustomPayloadPacket packet)) {
      return;
    }
    ResourceLocation id = packet.getIdentifier();
    FriendlyByteBuf data = packet.getData();
    List<Consumer<byte[]>> observers = OBSERVERS.get(id.toString());
    if (observers == null || observers.isEmpty() || data == null) {
      return;
    }
    byte[] payload = new byte[data.readableBytes()];
    data.getBytes(data.readerIndex(), payload);
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      server.execute(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.19.4 || 1.20.1 {
@Sharable
final class ForgeServerChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeServerChannelTap INSTANCE = new ForgeServerChannelTap();

  private ForgeServerChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.computeIfAbsent(channel, key -> new CopyOnWriteArrayList<>()).add(observer);
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return false;
    }
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      install(player);
    }
    return true;
  }

  static void installFor(ServerPlayer player) {
    if (OBSERVERS.isEmpty()) {
      return; // nothing watched: do not pay for (or disturb) a handler on every connection
    }
    install(player);
  }

  private static boolean install(ServerPlayer player) {
    if (player == null) {
      return false;
    }
    Connection connection = player.connection == null ? null : player.connection.connection;
    return ForgeChannelTaps.install(connection, INSTANCE, "server");
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: server channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    if (!(msg instanceof ServerboundCustomPayloadPacket packet)) {
      return;
    }
    ResourceLocation id = packet.getIdentifier();
    FriendlyByteBuf data = packet.getData();
    List<Consumer<byte[]>> observers = OBSERVERS.get(id.toString());
    if (observers == null || observers.isEmpty() || data == null) {
      return;
    }
    byte[] payload = new byte[data.readableBytes()];
    data.getBytes(data.readerIndex(), payload);
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      server.execute(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.20.4 {
@Sharable
final class ForgeServerChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeServerChannelTap INSTANCE = new ForgeServerChannelTap();

  private ForgeServerChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.computeIfAbsent(channel, key -> new CopyOnWriteArrayList<>()).add(observer);
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return false;
    }
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      install(player);
    }
    return true;
  }

  static void installFor(ServerPlayer player) {
    if (OBSERVERS.isEmpty()) {
      return; // nothing watched: do not pay for (or disturb) a handler on every connection
    }
    install(player);
  }

  private static boolean install(ServerPlayer player) {
    if (player == null) {
      return false;
    }
    Connection connection = player.connection == null ? null : player.connection.getConnection();
    return ForgeChannelTaps.install(connection, INSTANCE, "server");
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: server channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    if (!(msg instanceof ServerboundCustomPayloadPacket packet)) {
      return;
    }
    ResourceLocation id = packet.getName();
    FriendlyByteBuf data = packet.getInternalData();
    List<Consumer<byte[]>> observers = OBSERVERS.get(id.toString());
    if (observers == null || observers.isEmpty() || data == null) {
      return;
    }
    byte[] payload = new byte[data.readableBytes()];
    data.getBytes(data.readerIndex(), payload);
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      server.execute(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
@Sharable
final class ForgeServerChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeServerChannelTap INSTANCE = new ForgeServerChannelTap();

  private ForgeServerChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.computeIfAbsent(channel, key -> new CopyOnWriteArrayList<>()).add(observer);
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return false;
    }
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      install(player);
    }
    return true;
  }

  static void installFor(ServerPlayer player) {
    if (OBSERVERS.isEmpty()) {
      return; // nothing watched: do not pay for (or disturb) a handler on every connection
    }
    install(player);
  }

  private static boolean install(ServerPlayer player) {
    if (player == null) {
      return false;
    }
    Connection connection = player.connection == null ? null : player.connection.getConnection();
    return ForgeChannelTaps.install(connection, INSTANCE, "server");
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: server channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    if (!(msg instanceof ServerboundCustomPayloadPacket packet)) {
      return;
    }
    CustomPacketPayload body = packet.payload();
    if (!(body instanceof ForgePayload forge)) {
      return;
    }
    ResourceLocation id = forge.id();
    FriendlyByteBuf data = forge.data();
    List<Consumer<byte[]>> observers = OBSERVERS.get(id.toString());
    if (observers == null || observers.isEmpty() || data == null) {
      return;
    }
    byte[] payload = new byte[data.readableBytes()];
    data.getBytes(data.readerIndex(), payload);
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      server.execute(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
@Sharable
final class ForgeServerChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeServerChannelTap INSTANCE = new ForgeServerChannelTap();

  private ForgeServerChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.computeIfAbsent(channel, key -> new CopyOnWriteArrayList<>()).add(observer);
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return false;
    }
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      install(player);
    }
    return true;
  }

  static void installFor(ServerPlayer player) {
    if (OBSERVERS.isEmpty()) {
      return; // nothing watched: do not pay for (or disturb) a handler on every connection
    }
    install(player);
  }

  private static boolean install(ServerPlayer player) {
    if (player == null) {
      return false;
    }
    Connection connection = player.connection == null ? null : player.connection.getConnection();
    return ForgeChannelTaps.install(connection, INSTANCE, "server");
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: server channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    if (!(msg instanceof ServerboundCustomPayloadPacket packet)) {
      return;
    }
    CustomPacketPayload body = packet.payload();
    if (!(body instanceof ForgePayload forge)) {
      return;
    }
    Identifier id = forge.id();
    FriendlyByteBuf data = forge.data();
    List<Consumer<byte[]>> observers = OBSERVERS.get(id.toString());
    if (observers == null || observers.isEmpty() || data == null) {
      return;
    }
    byte[] payload = new byte[data.readableBytes()];
    data.getBytes(data.readerIndex(), payload);
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return;
    }
    for (Consumer<byte[]> observer : observers) {
      server.execute(() -> observer.accept(payload));
    }
  }
}
//?}
//?}
