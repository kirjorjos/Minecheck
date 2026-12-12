package net.minecheck.loader.forge;
import java.util.List;
import java.util.function.Consumer;
import java.util.logging.Logger;
import net.minecheck.platform.api.net.MinecheckPacket;
import net.minecheck.platform.api.net.PacketValue;
import net.minecheck.platform.api.net.WireFormatException;
import net.minecraft.server.MinecraftServer;
//? if 1.4.7 {
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.IPacketHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.PacketDispatcher;
import cpw.mods.fml.common.network.Player;
import cpw.mods.fml.relauncher.Side;
import java.util.Arrays;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecheck.platform.api.net.NetworkPlatformBase;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.INetworkManager;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.Packet250CustomPayload;
//?}
//? if 1.7.10 {
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecheck.platform.api.net.NetworkPlatform;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 {
import io.netty.buffer.ByteBuf;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecheck.platform.api.net.NetworkPlatform;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
//?}
//? if 1.12 || 1.12.2 {
import io.netty.buffer.ByteBuf;
import net.minecheck.platform.api.net.NetworkPlatform;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
//?}
//? if 1.14.4 {
import java.util.function.Supplier;
import net.minecheck.platform.api.net.NetworkPlatform;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import net.minecraftforge.fml.server.ServerLifecycleHooks;
//?}
//? if 1.15.2 || 1.16.4 || 1.16.5 {
import java.util.Optional;
import java.util.function.Supplier;
import net.minecheck.platform.api.net.NetworkPlatform;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import net.minecraftforge.fml.server.ServerLifecycleHooks;
//?}
//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 {
import java.util.Optional;
import java.util.function.Supplier;
import net.minecheck.platform.api.net.NetworkPlatform;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;
//?}
//? if 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
import net.minecheck.platform.api.net.NetworkPlatform;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;
//?}
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
import net.minecheck.platform.api.net.NetworkPlatform;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;
//?}
/**
 * Forge transport on a 1.4.7 custom-payload channel.
 *
 * <p>This line has no SimpleNetworkWrapper and no netty: a mod channel is a {@link
 * Packet250CustomPayload} registered with {@link NetworkRegistry}, and every registered handler for
 * a channel receives every payload on it. That last part is what makes {@link #observeChannel}
 * possible without a pipeline tap: an observer is just another handler on the channel, registered
 * beside whichever mod already owns it.
 *
 * <p>1.4.7 processes packets on the game thread itself — the client's read loop runs inside the
 * client tick and the server's inside the server tick — so delivery needs no marshaling. The queue
 * below is only a safety net for a handler invoked from a network thread during login.
 */
  /** 1.4.7 caps a custom-payload channel name at 20 bytes; this one is 14. */
  /** The process's one network platform; the registered handler reaches it through this. */
  /** Frames waiting for the game thread, drained at the end of each server tick. */
  /**
   * Registers the channel.
   *
   * <p>Called when the receiver is bound, because a channel nothing registered cannot receive: the
   * first script to touch the channel on a client is usually a {@code waitForPacket}, not a send,
   * and registering only on send meant the client was not listening when the dedicated server's cue
   * went out. Both halves then waited on each other until their timeouts.
   *
   * <p>The registration used to be deferred because FML exchanges REGISTER packets as a world
   * loads, and 1.4.7's client-side handler casts the client player to FML's {@code Player}
   * interface, which only the server player implemented — the load died with a ClassCastException.
   * That interface is now added to both player classes (see {@code addInterface} in the build), so
   * the exchange is safe.
   */
    // Bound at startup by the composition root, on both sides: this is the earliest point at which
    // packets are meant to arrive, so it is where the channel has to be live.
  /**
   * Adds a handler beside whichever mod already owns {@code channel}. 1.4.7 keeps handlers in a
   * multimap and hands every payload to all of them, so an observer never steals the channel.
   */
  /**
   * Puts the frame behind the leading message index a Forge payload carries.
   *
   * <p>SimpleChannel writes a VarInt message index before the message, so anything watching a Forge
   * channel — a frame tap, another mod's handler — reads that index first and then the frame. This
   * line has no SimpleChannel: a custom payload is whatever the sender put in it, which made the
   * 1.4.7 wire one byte shorter than the same frame on 1.7.10 and a tap decoding it came out one
   * byte off (it read the frame's first discriminator byte as the index). Writing the index this
   * line never uses — zero — keeps the frame identical to see on both lines; it costs one byte per
   * packet and {@link Receiver} removes it again.
   */
  /** Parks work for the server thread, which this line has no task queue to hand it to. */
  /** Runs the work that arrived since the last tick, on the server thread. */
  /** The receiving end of Minecheck's own channel. */
      // The leading message index belongs to the envelope, not to the frame (see envelope()).
//? if 1.4.7 {
public class ForgeNetworkPlatform extends NetworkPlatformBase {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String CHANNEL_NAME = "minecheck:main";

  private static volatile Consumer<MinecheckPacket> sink = packet -> {};

  private static final ConcurrentLinkedQueue<Runnable> SERVER_TASKS = new ConcurrentLinkedQueue<>();

  private final boolean dedicated;
  private volatile boolean registered;

  public ForgeNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
  }

  private synchronized boolean register() {
    if (registered) {
      return true;
    }
    try {
      NetworkRegistry registry = NetworkRegistry.instance();
      registry.registerChannel(new Receiver(), CHANNEL_NAME, dedicated ? Side.SERVER : Side.CLIENT);
      registered = true;
    } catch (RuntimeException e) {
      LOG.severe(
          String.format("Minecheck: failed to register the %s channel: %s", CHANNEL_NAME, e));
    }
    return registered;
  }

  private static MinecraftServer server() {
    return FMLCommonHandler.instance().getMinecraftServerInstance();
  }

  @Override
  public boolean isAvailable() {
    if (!register()) {
      return false;
    }
    if (dedicated) {
      return server() != null;
    }
    return Minecraft.getMinecraft() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = envelope(new MinecheckPacket(name, args).encode());
    try {
      Packet packet = PacketDispatcher.getPacket(CHANNEL_NAME, payload);
      if (dedicated) {
        MinecraftServer current = server();
        if (current == null || current.getConfigurationManager().getCurrentPlayerCount() == 0) {
          return false;
        }
        current.getConfigurationManager().sendPacketToAllPlayers(packet);
      } else {
        PacketDispatcher.sendPacketToServer(packet);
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
    if (!register() || !dedicated) {
      return false;
    }
    MinecraftServer current = server();
    if (current == null) {
      return false;
    }
    EntityPlayerMP player = current.getConfigurationManager().getPlayerForUsername(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = envelope(new MinecheckPacket(name, args).encode());
    try {
      player.playerNetServerHandler.sendPacketToPlayer(
          PacketDispatcher.getPacket(CHANNEL_NAME, payload));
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
    register();
  }

  @Override
  public boolean observeChannel(String channel, Consumer<byte[]> observer) {
    try {
      return ForgeChannelTaps.observe(channel, observer, dedicated);
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to observe channel %s: %s", channel, String.valueOf(e)));
      return false;
    }
  }

  private static byte[] envelope(byte[] frame) {
    byte[] payload = new byte[frame.length + 1];
    System.arraycopy(frame, 0, payload, 1, frame.length);
    return payload;
  }

  private static void deliver(byte[] payload) {
    try {
      sink.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  static void queueForServerThread(Runnable task) {
    SERVER_TASKS.add(task);
  }

  static void drainServerTasks() {
    Runnable task;
    while ((task = SERVER_TASKS.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.warning("Minecheck: a delivered packet failed: " + e);
      }
    }
  }

  public static final class Receiver implements IPacketHandler {

    @Override
    public void onPacketData(
        INetworkManager manager, Packet250CustomPayload packet, Player player) {
      if (packet == null || packet.data == null) {
        return;
      }
      final byte[] payload = packet.data;
      deliver(payload.length == 0 ? payload : Arrays.copyOfRange(payload, 1, payload.length));
    }
  }
}
//?}
//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
public class ForgeNetworkPlatform implements NetworkPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");
  private static final String CHANNEL_NAME = "minecheck:main";

  private static volatile Consumer<MinecheckPacket> sink = packet -> {};

  private static final ConcurrentLinkedQueue<Runnable> SERVER_TASKS = new ConcurrentLinkedQueue<>();

  private final boolean dedicated;
  private final boolean registered;
  private volatile SimpleNetworkWrapper channel;

  public ForgeNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
    boolean ok;
    try {
      SimpleNetworkWrapper net = NetworkRegistry.INSTANCE.newSimpleChannel(CHANNEL_NAME);
      net.registerMessage(HandlerC2S.class, MinecheckC2SMessage.class, 0, Side.SERVER);
      net.registerMessage(HandlerS2C.class, MinecheckS2CMessage.class, 1, Side.CLIENT);
      this.channel = net;
      ok = true;
    } catch (RuntimeException e) {
      LOG.severe(
          String.format("Minecheck: failed to register the %s channel: %s", CHANNEL_NAME, e));
      ok = false;
    }
    this.registered = ok;
  }

  private static MinecraftServer server() {
    return FMLCommonHandler.instance().getMinecraftServerInstance();
  }

  @Override
  public boolean isAvailable() {
    if (!registered) {
      return false;
    }
    if (dedicated) {
      return server() != null;
    }
    return Minecraft.getMinecraft() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        MinecraftServer server = server();
        if (server == null || server.getConfigurationManager().getCurrentPlayerCount() == 0) {
          return false;
        }
        channel.sendToAll(new MinecheckS2CMessage(payload));
      } else {
        channel.sendToServer(new MinecheckC2SMessage(payload));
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
    if (!registered || !dedicated) {
      return false;
    }
    MinecraftServer server = server();
    if (server == null) {
      return false;
    }
    EntityPlayerMP player = server.getConfigurationManager().getPlayerByUsername(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      channel.sendTo(new MinecheckS2CMessage(payload), player);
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
    try {
      return dedicated
          ? ForgeServerChannelTap.observe(channel, observer)
          : ForgeClientChannelTap.observe(channel, observer);
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to observe channel %s: %s", channel, String.valueOf(e)));
      return false;
    }
  }

  private static void deliver(byte[] payload) {
    try {
      sink.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  static void queueForServerThread(Runnable task) {
    SERVER_TASKS.add(task);
  }

  static void drainServerTasks() {
    Runnable task;
    while ((task = SERVER_TASKS.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.warning("Minecheck: a delivered packet failed: " + e);
      }
    }
  }

  public static final class HandlerC2S implements IMessageHandler<MinecheckC2SMessage, IMessage> {

    @Override
    public IMessage onMessage(MinecheckC2SMessage message, MessageContext ctx) {
      final byte[] payload = message.payload();
      SERVER_TASKS.add(() -> deliver(payload));
      return null;
    }
  }

  public static final class HandlerS2C implements IMessageHandler<MinecheckS2CMessage, IMessage> {

    @Override
    public IMessage onMessage(MinecheckS2CMessage message, MessageContext ctx) {
      final byte[] payload = message.payload();
      Minecraft client = Minecraft.getMinecraft();
      if (client == null) {
        return null;
      }
      client.addScheduledTask(() -> deliver(payload));
      return null;
    }
  }

  public static final class MinecheckC2SMessage implements IMessage {

    private byte[] payload;

    public MinecheckC2SMessage() {}

    public MinecheckC2SMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
      payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
    }

    @Override
    public void toBytes(ByteBuf buf) {
      buf.writeBytes(payload);
    }
  }

  public static final class MinecheckS2CMessage implements IMessage {

    private byte[] payload;

    public MinecheckS2CMessage() {}

    public MinecheckS2CMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
      payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
    }

    @Override
    public void toBytes(ByteBuf buf) {
      buf.writeBytes(payload);
    }
  }
}
//?}
//? if 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 {
public class ForgeNetworkPlatform implements NetworkPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");
  private static final String CHANNEL_NAME = "minecheck:main";

  private static volatile Consumer<MinecheckPacket> sink = packet -> {};

  private static final ConcurrentLinkedQueue<Runnable> SERVER_TASKS = new ConcurrentLinkedQueue<>();

  private final boolean dedicated;
  private final boolean registered;
  private volatile SimpleNetworkWrapper channel;

  public ForgeNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
    boolean ok;
    try {
      SimpleNetworkWrapper net = NetworkRegistry.INSTANCE.newSimpleChannel(CHANNEL_NAME);
      net.registerMessage(HandlerC2S.class, MinecheckC2SMessage.class, 0, Side.SERVER);
      net.registerMessage(HandlerS2C.class, MinecheckS2CMessage.class, 1, Side.CLIENT);
      this.channel = net;
      ok = true;
    } catch (RuntimeException e) {
      LOG.severe(
          String.format("Minecheck: failed to register the %s channel: %s", CHANNEL_NAME, e));
      ok = false;
    }
    this.registered = ok;
  }

  private static MinecraftServer server() {
    return FMLCommonHandler.instance().getMinecraftServerInstance();
  }

  @Override
  public boolean isAvailable() {
    if (!registered) {
      return false;
    }
    if (dedicated) {
      return server() != null;
    }
    return Minecraft.getMinecraft() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        MinecraftServer server = server();
        if (server == null || server.getPlayerList().getCurrentPlayerCount() == 0) {
          return false;
        }
        channel.sendToAll(new MinecheckS2CMessage(payload));
      } else {
        channel.sendToServer(new MinecheckC2SMessage(payload));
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
    if (!registered || !dedicated) {
      return false;
    }
    MinecraftServer server = server();
    if (server == null) {
      return false;
    }
    EntityPlayerMP player = server.getPlayerList().getPlayerByUsername(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      channel.sendTo(new MinecheckS2CMessage(payload), player);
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
    try {
      return dedicated
          ? ForgeServerChannelTap.observe(channel, observer)
          : ForgeClientChannelTap.observe(channel, observer);
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to observe channel %s: %s", channel, String.valueOf(e)));
      return false;
    }
  }

  private static void deliver(byte[] payload) {
    try {
      sink.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  static void queueForServerThread(Runnable task) {
    SERVER_TASKS.add(task);
  }

  static void drainServerTasks() {
    Runnable task;
    while ((task = SERVER_TASKS.poll()) != null) {
      try {
        task.run();
      } catch (RuntimeException e) {
        LOG.warning("Minecheck: a delivered packet failed: " + e);
      }
    }
  }

  public static final class HandlerC2S implements IMessageHandler<MinecheckC2SMessage, IMessage> {

    @Override
    public IMessage onMessage(MinecheckC2SMessage message, MessageContext ctx) {
      final byte[] payload = message.payload();
      SERVER_TASKS.add(() -> deliver(payload));
      return null;
    }
  }

  public static final class HandlerS2C implements IMessageHandler<MinecheckS2CMessage, IMessage> {

    @Override
    public IMessage onMessage(MinecheckS2CMessage message, MessageContext ctx) {
      final byte[] payload = message.payload();
      Minecraft client = Minecraft.getMinecraft();
      if (client == null) {
        return null;
      }
      client.addScheduledTask(() -> deliver(payload));
      return null;
    }
  }

  public static final class MinecheckC2SMessage implements IMessage {

    private byte[] payload;

    public MinecheckC2SMessage() {}

    public MinecheckC2SMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
      payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
    }

    @Override
    public void toBytes(ByteBuf buf) {
      buf.writeBytes(payload);
    }
  }

  public static final class MinecheckS2CMessage implements IMessage {

    private byte[] payload;

    public MinecheckS2CMessage() {}

    public MinecheckS2CMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
      payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
    }

    @Override
    public void toBytes(ByteBuf buf) {
      buf.writeBytes(payload);
    }
  }
}
//?}
//? if 1.12 || 1.12.2 {
public class ForgeNetworkPlatform implements NetworkPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");
  private static final String CHANNEL_NAME = "minecheck:main";

  private static volatile Consumer<MinecheckPacket> sink = packet -> {};

  private final boolean dedicated;
  private final boolean registered;
  private volatile SimpleNetworkWrapper channel;

  public ForgeNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
    boolean ok;
    try {
      SimpleNetworkWrapper net = NetworkRegistry.INSTANCE.newSimpleChannel(CHANNEL_NAME);
      net.registerMessage(HandlerC2S.class, MinecheckC2SMessage.class, 0, Side.SERVER);
      net.registerMessage(HandlerS2C.class, MinecheckS2CMessage.class, 1, Side.CLIENT);
      this.channel = net;
      ok = true;
    } catch (RuntimeException e) {
      LOG.severe(
          String.format("Minecheck: failed to register the %s channel: %s", CHANNEL_NAME, e));
      ok = false;
    }
    this.registered = ok;
  }

  private static MinecraftServer server() {
    return FMLCommonHandler.instance().getMinecraftServerInstance();
  }

  @Override
  public boolean isAvailable() {
    return registered && (!dedicated || server() != null);
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        MinecraftServer server = server();
        if (server == null || server.getPlayerList().getCurrentPlayerCount() == 0) {
          return false;
        }
        channel.sendToAll(new MinecheckS2CMessage(payload));
      } else {
        channel.sendToServer(new MinecheckC2SMessage(payload));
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
    if (!registered || !dedicated) {
      return false;
    }
    MinecraftServer server = server();
    if (server == null) {
      return false;
    }
    EntityPlayerMP player = server.getPlayerList().getPlayerByUsername(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      channel.sendTo(new MinecheckS2CMessage(payload), player);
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
    try {
      return dedicated
          ? ForgeServerChannelTap.observe(channel, observer)
          : ForgeClientChannelTap.observe(channel, observer);
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to observe channel %s: %s", channel, String.valueOf(e)));
      return false;
    }
  }

  private static void deliver(byte[] payload) {
    try {
      sink.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  public static final class HandlerC2S implements IMessageHandler<MinecheckC2SMessage, IMessage> {

    @Override
    public IMessage onMessage(MinecheckC2SMessage message, MessageContext ctx) {
      final byte[] payload = message.payload();
      final MinecraftServer server = ctx.getServerHandler().player.getServer();
      server.addScheduledTask(() -> deliver(payload));
      return null;
    }
  }

  public static final class HandlerS2C implements IMessageHandler<MinecheckS2CMessage, IMessage> {

    @Override
    public IMessage onMessage(MinecheckS2CMessage message, MessageContext ctx) {
      final byte[] payload = message.payload();
      Minecraft.getMinecraft().addScheduledTask(() -> deliver(payload));
      return null;
    }
  }

  public static final class MinecheckC2SMessage implements IMessage {

    private byte[] payload;

    public MinecheckC2SMessage() {}

    public MinecheckC2SMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
      payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
    }

    @Override
    public void toBytes(ByteBuf buf) {
      buf.writeBytes(payload);
    }
  }

  public static final class MinecheckS2CMessage implements IMessage {

    private byte[] payload;

    public MinecheckS2CMessage() {}

    public MinecheckS2CMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
      payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
    }

    @Override
    public void toBytes(ByteBuf buf) {
      buf.writeBytes(payload);
    }
  }
}
//?}
//? if 1.14.4 {
public class ForgeNetworkPlatform implements NetworkPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");
  private static final String VERSION = "1";
  private static final ResourceLocation CHANNEL_ID = new ResourceLocation("minecheck", "main");

  private final boolean dedicated;
  private final boolean registered;
  private volatile Consumer<MinecheckPacket> receiver = packet -> {};

  private static java.util.function.Predicate<String> acceptMissingOr(String version) {
    return remote ->
        remote.equals(version)
            || remote.equals(NetworkRegistry.ABSENT)
            || remote.equals(NetworkRegistry.ACCEPTVANILLA);
  }

  public ForgeNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
    boolean ok;
    try {
      SimpleChannel channel =
          NetworkRegistry.newSimpleChannel(
              CHANNEL_ID,
              () -> VERSION,
              acceptMissingOr(VERSION),
              acceptMissingOr(VERSION));
      channel.registerMessage(
          0,
          MinecheckC2SMessage.class,
          MinecheckC2SMessage::encode,
          MinecheckC2SMessage::decode,
          this::onC2S);
      channel.registerMessage(
          1,
          MinecheckS2CMessage.class,
          MinecheckS2CMessage::encode,
          MinecheckS2CMessage::decode,
          this::onS2C);
      this.channel = channel;
      ok = true;
    } catch (RuntimeException e) {
      LOG.severe(String.format("Minecheck: failed to register the minecheck:main channel: %s", e));
      ok = false;
    }
    this.registered = ok;
  }

  private volatile SimpleChannel channel;

  @Override
  public boolean isAvailable() {
    if (!registered) {
      return false;
    }
    return !dedicated || ServerLifecycleHooks.getCurrentServer() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.getPlayerList().getPlayerCount() == 0) {
          return false;
        }
        channel.send(PacketDistributor.ALL.noArg(), new MinecheckS2CMessage(payload));
      } else {
        channel.sendToServer(new MinecheckC2SMessage(payload));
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
    if (!registered || !dedicated) {
      return false;
    }
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return false;
    }
    ServerPlayer player = server.getPlayerList().getPlayerByName(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      channel.send(PacketDistributor.PLAYER.with(() -> player), new MinecheckS2CMessage(payload));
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
    this.receiver = receiver;
  }

  @Override
  public boolean observeChannel(String channel, Consumer<byte[]> observer) {
    try {
      return dedicated
          ? ForgeServerChannelTap.observe(channel, observer)
          : ForgeClientChannelTap.observe(channel, observer);
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to observe channel %s: %s", channel, String.valueOf(e)));
      return false;
    }
  }

  private void onC2S(MinecheckC2SMessage message, Supplier<NetworkEvent.Context> context) {
    NetworkEvent.Context ctx = context.get();
    ctx.enqueueWork(() -> deliver(message.payload()));
    ctx.setPacketHandled(true);
  }

  private void onS2C(MinecheckS2CMessage message, Supplier<NetworkEvent.Context> context) {
    NetworkEvent.Context ctx = context.get();
    ctx.enqueueWork(() -> deliver(message.payload()));
    ctx.setPacketHandled(true);
  }

  private void deliver(byte[] payload) {
    try {
      receiver.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  public static final class MinecheckC2SMessage {

    private final byte[] payload;

    public MinecheckC2SMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    public static void encode(MinecheckC2SMessage message, FriendlyByteBuf buf) {
      buf.writeBytes(message.payload);
    }

    public static MinecheckC2SMessage decode(FriendlyByteBuf buf) {
      byte[] payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
      return new MinecheckC2SMessage(payload);
    }
  }

  public static final class MinecheckS2CMessage {

    private final byte[] payload;

    public MinecheckS2CMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    public static void encode(MinecheckS2CMessage message, FriendlyByteBuf buf) {
      buf.writeBytes(message.payload);
    }

    public static MinecheckS2CMessage decode(FriendlyByteBuf buf) {
      byte[] payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
      return new MinecheckS2CMessage(payload);
    }
  }
}
//?}
//? if 1.15.2 || 1.16.4 {
public class ForgeNetworkPlatform implements NetworkPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");
  private static final String VERSION = "1";
  private static final ResourceLocation CHANNEL_ID = new ResourceLocation("minecheck", "main");

  private final boolean dedicated;
  private final boolean registered;
  private volatile Consumer<MinecheckPacket> receiver = packet -> {};

  private static java.util.function.Predicate<String> acceptMissingOr(String version) {
    return remote ->
        remote.equals(version)
            || remote.equals(NetworkRegistry.ABSENT)
            || remote.equals(NetworkRegistry.ACCEPTVANILLA);
  }

  public ForgeNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
    boolean ok;
    try {
      SimpleChannel channel =
          NetworkRegistry.newSimpleChannel(
              CHANNEL_ID,
              () -> VERSION,
              acceptMissingOr(VERSION),
              acceptMissingOr(VERSION));
      channel.registerMessage(
          0,
          MinecheckC2SMessage.class,
          MinecheckC2SMessage::encode,
          MinecheckC2SMessage::decode,
          this::onC2S,
          Optional.of(NetworkDirection.PLAY_TO_SERVER));
      channel.registerMessage(
          1,
          MinecheckS2CMessage.class,
          MinecheckS2CMessage::encode,
          MinecheckS2CMessage::decode,
          this::onS2C,
          Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      this.channel = channel;
      ok = true;
    } catch (RuntimeException e) {
      LOG.severe(String.format("Minecheck: failed to register the minecheck:main channel: %s", e));
      ok = false;
    }
    this.registered = ok;
  }

  private volatile SimpleChannel channel;

  @Override
  public boolean isAvailable() {
    if (!registered) {
      return false;
    }
    return !dedicated || ServerLifecycleHooks.getCurrentServer() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.getPlayerList().getPlayerCount() == 0) {
          return false;
        }
        channel.send(PacketDistributor.ALL.noArg(), new MinecheckS2CMessage(payload));
      } else {
        channel.sendToServer(new MinecheckC2SMessage(payload));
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
    if (!registered || !dedicated) {
      return false;
    }
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return false;
    }
    ServerPlayer player = server.getPlayerList().getPlayerByName(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      channel.send(PacketDistributor.PLAYER.with(() -> player), new MinecheckS2CMessage(payload));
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
    this.receiver = receiver;
  }

  @Override
  public boolean observeChannel(String channel, Consumer<byte[]> observer) {
    try {
      return dedicated
          ? ForgeServerChannelTap.observe(channel, observer)
          : ForgeClientChannelTap.observe(channel, observer);
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to observe channel %s: %s", channel, String.valueOf(e)));
      return false;
    }
  }

  private void onC2S(MinecheckC2SMessage message, Supplier<NetworkEvent.Context> context) {
    NetworkEvent.Context ctx = context.get();
    ctx.enqueueWork(() -> deliver(message.payload()));
    ctx.setPacketHandled(true);
  }

  private void onS2C(MinecheckS2CMessage message, Supplier<NetworkEvent.Context> context) {
    NetworkEvent.Context ctx = context.get();
    ctx.enqueueWork(() -> deliver(message.payload()));
    ctx.setPacketHandled(true);
  }

  private void deliver(byte[] payload) {
    try {
      receiver.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  public static final class MinecheckC2SMessage {

    private final byte[] payload;

    public MinecheckC2SMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    public static void encode(MinecheckC2SMessage message, FriendlyByteBuf buf) {
      buf.writeBytes(message.payload);
    }

    public static MinecheckC2SMessage decode(FriendlyByteBuf buf) {
      byte[] payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
      return new MinecheckC2SMessage(payload);
    }
  }

  public static final class MinecheckS2CMessage {

    private final byte[] payload;

    public MinecheckS2CMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    public static void encode(MinecheckS2CMessage message, FriendlyByteBuf buf) {
      buf.writeBytes(message.payload);
    }

    public static MinecheckS2CMessage decode(FriendlyByteBuf buf) {
      byte[] payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
      return new MinecheckS2CMessage(payload);
    }
  }
}
//?}
//? if 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 {
public class ForgeNetworkPlatform implements NetworkPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");
  private static final String VERSION = "1";
  private static final ResourceLocation CHANNEL_ID = new ResourceLocation("minecheck", "main");

  private final boolean dedicated;
  private final boolean registered;
  private volatile Consumer<MinecheckPacket> receiver = packet -> {};

  public ForgeNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
    boolean ok;
    try {
      SimpleChannel channel =
          NetworkRegistry.newSimpleChannel(
              CHANNEL_ID,
              () -> VERSION,
              NetworkRegistry.acceptMissingOr(VERSION),
              NetworkRegistry.acceptMissingOr(VERSION));
      channel.registerMessage(
          0,
          MinecheckC2SMessage.class,
          MinecheckC2SMessage::encode,
          MinecheckC2SMessage::decode,
          this::onC2S,
          Optional.of(NetworkDirection.PLAY_TO_SERVER));
      channel.registerMessage(
          1,
          MinecheckS2CMessage.class,
          MinecheckS2CMessage::encode,
          MinecheckS2CMessage::decode,
          this::onS2C,
          Optional.of(NetworkDirection.PLAY_TO_CLIENT));
      this.channel = channel;
      ok = true;
    } catch (RuntimeException e) {
      LOG.severe(String.format("Minecheck: failed to register the minecheck:main channel: %s", e));
      ok = false;
    }
    this.registered = ok;
  }

  private volatile SimpleChannel channel;

  @Override
  public boolean isAvailable() {
    if (!registered) {
      return false;
    }
    return !dedicated || ServerLifecycleHooks.getCurrentServer() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.getPlayerList().getPlayerCount() == 0) {
          return false;
        }
        channel.send(PacketDistributor.ALL.noArg(), new MinecheckS2CMessage(payload));
      } else {
        channel.sendToServer(new MinecheckC2SMessage(payload));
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
    if (!registered || !dedicated) {
      return false;
    }
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return false;
    }
    ServerPlayer player = server.getPlayerList().getPlayerByName(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      channel.send(PacketDistributor.PLAYER.with(() -> player), new MinecheckS2CMessage(payload));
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
    this.receiver = receiver;
  }

  @Override
  public boolean observeChannel(String channel, Consumer<byte[]> observer) {
    try {
      return dedicated
          ? ForgeServerChannelTap.observe(channel, observer)
          : ForgeClientChannelTap.observe(channel, observer);
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to observe channel %s: %s", channel, String.valueOf(e)));
      return false;
    }
  }

  private void onC2S(MinecheckC2SMessage message, Supplier<NetworkEvent.Context> context) {
    NetworkEvent.Context ctx = context.get();
    ctx.enqueueWork(() -> deliver(message.payload()));
    ctx.setPacketHandled(true);
  }

  private void onS2C(MinecheckS2CMessage message, Supplier<NetworkEvent.Context> context) {
    NetworkEvent.Context ctx = context.get();
    ctx.enqueueWork(() -> deliver(message.payload()));
    ctx.setPacketHandled(true);
  }

  private void deliver(byte[] payload) {
    try {
      receiver.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  public static final class MinecheckC2SMessage {

    private final byte[] payload;

    public MinecheckC2SMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    public static void encode(MinecheckC2SMessage message, FriendlyByteBuf buf) {
      buf.writeBytes(message.payload);
    }

    public static MinecheckC2SMessage decode(FriendlyByteBuf buf) {
      byte[] payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
      return new MinecheckC2SMessage(payload);
    }
  }

  public static final class MinecheckS2CMessage {

    private final byte[] payload;

    public MinecheckS2CMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    public static void encode(MinecheckS2CMessage message, FriendlyByteBuf buf) {
      buf.writeBytes(message.payload);
    }

    public static MinecheckS2CMessage decode(FriendlyByteBuf buf) {
      byte[] payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
      return new MinecheckS2CMessage(payload);
    }
  }
}
//?}
//? if 1.20.4 {
public class ForgeNetworkPlatform implements NetworkPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");
  private static final int VERSION = 1;
  private static final ResourceLocation CHANNEL_ID = new ResourceLocation("minecheck", "main");

  private final boolean dedicated;
  private final boolean registered;
  private volatile Consumer<MinecheckPacket> receiver = packet -> {};

  public ForgeNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
    boolean ok;
    try {
      SimpleChannel channel =
          ChannelBuilder.named(CHANNEL_ID)
              .networkProtocolVersion(VERSION)
              .clientAcceptedVersions((status, version) -> true)
              .serverAcceptedVersions((status, version) -> true)
              .simpleChannel();
      channel
          .messageBuilder(MinecheckC2SMessage.class, NetworkDirection.PLAY_TO_SERVER)
          .encoder(MinecheckC2SMessage::encode)
          .decoder(MinecheckC2SMessage::decode)
          .consumerMainThread(
              (message, context) -> {
                context.setPacketHandled(true);
                deliver(message.payload());
              })
          .add();
      channel
          .messageBuilder(MinecheckS2CMessage.class, NetworkDirection.PLAY_TO_CLIENT)
          .encoder(MinecheckS2CMessage::encode)
          .decoder(MinecheckS2CMessage::decode)
          .consumerMainThread(
              (message, context) -> {
                context.setPacketHandled(true);
                deliver(message.payload());
              })
          .add();
      this.channel = channel;
      ok = true;
    } catch (RuntimeException e) {
      LOG.severe(String.format("Minecheck: failed to register the minecheck:main channel: %s", e));
      ok = false;
    }
    this.registered = ok;
  }

  private volatile SimpleChannel channel;

  @Override
  public boolean isAvailable() {
    if (!registered) {
      return false;
    }
    return !dedicated || ServerLifecycleHooks.getCurrentServer() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.getPlayerList().getPlayerCount() == 0) {
          return false;
        }
        channel.send(new MinecheckS2CMessage(payload), PacketDistributor.ALL.noArg());
      } else {
        channel.send(new MinecheckC2SMessage(payload), PacketDistributor.SERVER.noArg());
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
    if (!registered || !dedicated) {
      return false;
    }
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return false;
    }
    ServerPlayer player = server.getPlayerList().getPlayerByName(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      channel.send(new MinecheckS2CMessage(payload), PacketDistributor.PLAYER.with(player));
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
    this.receiver = receiver;
  }

  @Override
  public boolean observeChannel(String channel, Consumer<byte[]> observer) {
    try {
      return dedicated
          ? ForgeServerChannelTap.observe(channel, observer)
          : ForgeClientChannelTap.observe(channel, observer);
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to observe channel %s: %s", channel, String.valueOf(e)));
      return false;
    }
  }

  private void deliver(byte[] payload) {
    try {
      receiver.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  public static final class MinecheckC2SMessage {

    private final byte[] payload;

    public MinecheckC2SMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    public static void encode(MinecheckC2SMessage message, FriendlyByteBuf buf) {
      buf.writeBytes(message.payload);
    }

    public static MinecheckC2SMessage decode(FriendlyByteBuf buf) {
      byte[] payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
      return new MinecheckC2SMessage(payload);
    }
  }

  public static final class MinecheckS2CMessage {

    private final byte[] payload;

    public MinecheckS2CMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    public static void encode(MinecheckS2CMessage message, FriendlyByteBuf buf) {
      buf.writeBytes(message.payload);
    }

    public static MinecheckS2CMessage decode(FriendlyByteBuf buf) {
      byte[] payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
      return new MinecheckS2CMessage(payload);
    }
  }
}
//?}
//? if 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
public class ForgeNetworkPlatform implements NetworkPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");
  private static final int VERSION = 1;
  private static final ResourceLocation CHANNEL_ID =
      ResourceLocation.fromNamespaceAndPath("minecheck", "main");

  private final boolean dedicated;
  private final boolean registered;
  private volatile Consumer<MinecheckPacket> receiver = packet -> {};

  public ForgeNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
    boolean ok;
    try {
      SimpleChannel channel =
          ChannelBuilder.named(CHANNEL_ID)
              .networkProtocolVersion(VERSION)
              .clientAcceptedVersions((status, version) -> true)
              .serverAcceptedVersions((status, version) -> true)
              .simpleChannel();
      channel
          .messageBuilder(MinecheckC2SMessage.class, NetworkDirection.PLAY_TO_SERVER)
          .encoder(MinecheckC2SMessage::encode)
          .decoder(MinecheckC2SMessage::decode)
          .consumerMainThread(
              (message, context) -> {
                context.setPacketHandled(true);
                deliver(message.payload());
              })
          .add();
      channel
          .messageBuilder(MinecheckS2CMessage.class, NetworkDirection.PLAY_TO_CLIENT)
          .encoder(MinecheckS2CMessage::encode)
          .decoder(MinecheckS2CMessage::decode)
          .consumerMainThread(
              (message, context) -> {
                context.setPacketHandled(true);
                deliver(message.payload());
              })
          .add();
      this.channel = channel;
      ok = true;
    } catch (RuntimeException e) {
      LOG.severe(String.format("Minecheck: failed to register the minecheck:main channel: %s", e));
      ok = false;
    }
    this.registered = ok;
  }

  private volatile SimpleChannel channel;

  @Override
  public boolean isAvailable() {
    if (!registered) {
      return false;
    }
    return !dedicated || ServerLifecycleHooks.getCurrentServer() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.getPlayerList().getPlayerCount() == 0) {
          return false;
        }
        channel.send(new MinecheckS2CMessage(payload), PacketDistributor.ALL.noArg());
      } else {
        channel.send(new MinecheckC2SMessage(payload), PacketDistributor.SERVER.noArg());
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
    if (!registered || !dedicated) {
      return false;
    }
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return false;
    }
    ServerPlayer player = server.getPlayerList().getPlayerByName(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      channel.send(new MinecheckS2CMessage(payload), PacketDistributor.PLAYER.with(player));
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
    this.receiver = receiver;
  }

  @Override
  public boolean observeChannel(String channel, Consumer<byte[]> observer) {
    try {
      return dedicated
          ? ForgeServerChannelTap.observe(channel, observer)
          : ForgeClientChannelTap.observe(channel, observer);
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to observe channel %s: %s", channel, String.valueOf(e)));
      return false;
    }
  }

  private void deliver(byte[] payload) {
    try {
      receiver.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  public static final class MinecheckC2SMessage {

    private final byte[] payload;

    public MinecheckC2SMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    public static void encode(MinecheckC2SMessage message, FriendlyByteBuf buf) {
      buf.writeBytes(message.payload);
    }

    public static MinecheckC2SMessage decode(FriendlyByteBuf buf) {
      byte[] payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
      return new MinecheckC2SMessage(payload);
    }
  }

  public static final class MinecheckS2CMessage {

    private final byte[] payload;

    public MinecheckS2CMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    public static void encode(MinecheckS2CMessage message, FriendlyByteBuf buf) {
      buf.writeBytes(message.payload);
    }

    public static MinecheckS2CMessage decode(FriendlyByteBuf buf) {
      byte[] payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
      return new MinecheckS2CMessage(payload);
    }
  }
}
//?}
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
public class ForgeNetworkPlatform implements NetworkPlatform {

  private static final Logger LOG = Logger.getLogger("Minecheck");
  private static final int VERSION = 1;
  private static final Identifier CHANNEL_ID =
      Identifier.fromNamespaceAndPath("minecheck", "main");

  private final boolean dedicated;
  private final boolean registered;
  private volatile Consumer<MinecheckPacket> receiver = packet -> {};

  public ForgeNetworkPlatform(boolean dedicated) {
    this.dedicated = dedicated;
    boolean ok;
    try {
      SimpleChannel channel =
          ChannelBuilder.named(CHANNEL_ID)
              .networkProtocolVersion(VERSION)
              .clientAcceptedVersions((status, version) -> true)
              .serverAcceptedVersions((status, version) -> true)
              .simpleChannel();
      channel
          .messageBuilder(MinecheckC2SMessage.class, NetworkDirection.PLAY_TO_SERVER)
          .encoder(MinecheckC2SMessage::encode)
          .decoder(MinecheckC2SMessage::decode)
          .consumerMainThread(
              (message, context) -> {
                context.setPacketHandled(true);
                deliver(message.payload());
              })
          .add();
      channel
          .messageBuilder(MinecheckS2CMessage.class, NetworkDirection.PLAY_TO_CLIENT)
          .encoder(MinecheckS2CMessage::encode)
          .decoder(MinecheckS2CMessage::decode)
          .consumerMainThread(
              (message, context) -> {
                context.setPacketHandled(true);
                deliver(message.payload());
              })
          .add();
      this.channel = channel;
      ok = true;
    } catch (RuntimeException e) {
      LOG.severe(String.format("Minecheck: failed to register the minecheck:main channel: %s", e));
      ok = false;
    }
    this.registered = ok;
  }

  private volatile SimpleChannel channel;

  @Override
  public boolean isAvailable() {
    if (!registered) {
      return false;
    }
    return !dedicated || ServerLifecycleHooks.getCurrentServer() != null;
  }

  @Override
  public boolean send(String name, List<PacketValue> args) {
    if (!isAvailable()) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      if (dedicated) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || server.getPlayerList().getPlayerCount() == 0) {
          return false;
        }
        channel.send(new MinecheckS2CMessage(payload), PacketDistributor.ALL.noArg());
      } else {
        channel.send(new MinecheckC2SMessage(payload), PacketDistributor.SERVER.noArg());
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
    if (!registered || !dedicated) {
      return false;
    }
    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null) {
      return false;
    }
    ServerPlayer player = server.getPlayerList().getPlayerByName(playerName);
    if (player == null) {
      return false;
    }
    byte[] payload = new MinecheckPacket(name, args).encode();
    try {
      channel.send(new MinecheckS2CMessage(payload), PacketDistributor.PLAYER.with(player));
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
    this.receiver = receiver;
  }

  @Override
  public boolean observeChannel(String channel, Consumer<byte[]> observer) {
    try {
      return dedicated
          ? ForgeServerChannelTap.observe(channel, observer)
          : ForgeClientChannelTap.observe(channel, observer);
    } catch (RuntimeException e) {
      LOG.warning(
          String.format("Minecheck: failed to observe channel %s: %s", channel, String.valueOf(e)));
      return false;
    }
  }

  private void deliver(byte[] payload) {
    try {
      receiver.accept(MinecheckPacket.decode(payload));
    } catch (WireFormatException e) {
      LOG.warning(
          String.format(
              "Minecheck: dropped a malformed packet: %s", String.valueOf(e.getMessage())));
    }
  }

  public static final class MinecheckC2SMessage {

    private final byte[] payload;

    public MinecheckC2SMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    public static void encode(MinecheckC2SMessage message, FriendlyByteBuf buf) {
      buf.writeBytes(message.payload);
    }

    public static MinecheckC2SMessage decode(FriendlyByteBuf buf) {
      byte[] payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
      return new MinecheckC2SMessage(payload);
    }
  }

  public static final class MinecheckS2CMessage {

    private final byte[] payload;

    public MinecheckS2CMessage(byte[] payload) {
      this.payload = payload;
    }

    public byte[] payload() {
      return payload;
    }

    public static void encode(MinecheckS2CMessage message, FriendlyByteBuf buf) {
      buf.writeBytes(message.payload);
    }

    public static MinecheckS2CMessage decode(FriendlyByteBuf buf) {
      byte[] payload = new byte[buf.readableBytes()];
      buf.readBytes(payload);
      return new MinecheckS2CMessage(payload);
    }
  }
}
//?}
