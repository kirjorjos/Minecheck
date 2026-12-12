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
import net.minecraft.client.Minecraft;
//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 || 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 {
import java.util.Collections;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.NetworkManager;
//?}
//? if 1.12 || 1.12.2 {
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.NetworkManager;
//?}
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 {
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
//?}
//? if 1.20.4 {
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
//?}
//? if 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.ForgePayload;
//?}
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraftforge.network.ForgePayload;
//?}
/**
 * Client-side <em>low-level frame tap</em>: the Forge-only way to observe another mod's channel.
 *
 * <p>No loader's play-channel API can hand a second handler the same channel: FML's {@code
 * SimpleNetworkWrapper} is single-receiver per channel per connection, and it cannot be shared or
 * chained around. The only way to see a channel someone else already owns is therefore to look at
 * the play connection's decoded custom-payload frames, below the channel. This installs one netty
 * {@code channelRead} handler into that pipeline, in front of vanilla's own {@link NetworkManager},
 * and forwards a <em>copy</em> of the payload's bytes to the script's observers.
 *
 * <p>Deliberately defensive: every failure is swallowed (logged at most), the original message is
 * always forwarded untouched, and nothing is retained, so a bug here cannot break the connection.
 * This class references client classes and is therefore only loaded on a physical client.
 *
 * <p>{@code @Sharable} because the tap is stateless (its only state is the static observer map) and
 * the same instance is installed on each new play connection; Netty refuses to add one handler
 * instance to a second pipeline otherwise.
 */
  /** Watched channels by id, each with its observers; shared with the network platform. */
  /**
   * Registers {@code observer} for {@code channel}, installing the tap on the current play
   * connection. Returns false when there is no play connection yet (the caller reports the same
   * false to the script).
   */
    // Replaced, not appended: one engine owns a channel at a time, and an older engine instance's
    // observer would otherwise keep receiving payloads into a history no script polls.
      // A tap must never disturb the connection it observes.
    // Clientbound only: the tap is about what *another mod* sent us. Echoing our own outbound
    // frames back into the script's history would be noise, not observation.
//? if 1.7.10 || 1.8 || 1.8.8 || 1.8.9 {
@Sharable
final class ForgeClientChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeClientChannelTap INSTANCE = new ForgeClientChannelTap();

  private ForgeClientChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.put(channel, new CopyOnWriteArrayList<>(Collections.singletonList(observer)));
    return install();
  }

  private static boolean install() {
    return ForgeChannelTaps.install(connection(), INSTANCE, "client");
  }

  private static NetworkManager connection() {
    NetHandlerPlayClient listener = Minecraft.getMinecraft().getNetHandler();
    return listener == null ? null : listener.getNetworkManager();
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: channel tap error (ignored): %s", t));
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
    Minecraft client = Minecraft.getMinecraft();
    for (Consumer<byte[]> observer : observers) {
      client.addScheduledTask(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 {
@Sharable
final class ForgeClientChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeClientChannelTap INSTANCE = new ForgeClientChannelTap();

  private ForgeClientChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.put(channel, new CopyOnWriteArrayList<>(Collections.singletonList(observer)));
    return install();
  }

  private static boolean install() {
    return ForgeChannelTaps.install(connection(), INSTANCE, "client");
  }

  private static NetworkManager connection() {
    NetHandlerPlayClient listener = Minecraft.getMinecraft().getConnection();
    return listener == null ? null : listener.getNetworkManager();
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: channel tap error (ignored): %s", t));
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
    Minecraft client = Minecraft.getMinecraft();
    for (Consumer<byte[]> observer : observers) {
      client.addScheduledTask(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.12 || 1.12.2 {
@Sharable
final class ForgeClientChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeClientChannelTap INSTANCE = new ForgeClientChannelTap();

  private ForgeClientChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.put(channel, new CopyOnWriteArrayList<>(List.of(observer)));
    return install();
  }

  private static boolean install() {
    return ForgeChannelTaps.install(connection(), INSTANCE, "client");
  }

  private static NetworkManager connection() {
    NetHandlerPlayClient listener = Minecraft.getMinecraft().getConnection();
    return listener == null ? null : listener.getNetworkManager();
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: channel tap error (ignored): %s", t));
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
    Minecraft client = Minecraft.getMinecraft();
    for (Consumer<byte[]> observer : observers) {
      client.addScheduledTask(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.14.4 || 1.15.2 || 1.16.4 {
@Sharable
final class ForgeClientChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeClientChannelTap INSTANCE = new ForgeClientChannelTap();

  private ForgeClientChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.put(channel, new CopyOnWriteArrayList<>(List.of(observer)));
    return install();
  }

  private static boolean install() {
    return ForgeChannelTaps.install(connection(), INSTANCE, "client");
  }

  private static Connection connection() {
    ClientPacketListener listener = Minecraft.getInstance().getConnection();
    return listener == null ? null : listener.getConnection();
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    if (!(msg instanceof ClientboundCustomPayloadPacket packet)) {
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
    Minecraft client = Minecraft.getInstance();
    for (Consumer<byte[]> observer : observers) {
      client.execute(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.16.5 {
@Sharable
final class ForgeClientChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeClientChannelTap INSTANCE = new ForgeClientChannelTap();

  private ForgeClientChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.computeIfAbsent(channel, key -> new CopyOnWriteArrayList<>()).add(observer);
    return install();
  }

  private static boolean install() {
    return ForgeChannelTaps.install(connection(), INSTANCE, "client");
  }

  private static Connection connection() {
    ClientPacketListener listener = Minecraft.getInstance().getConnection();
    return listener == null ? null : listener.getConnection();
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    if (!(msg instanceof ClientboundCustomPayloadPacket packet)) {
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
    Minecraft client = Minecraft.getInstance();
    for (Consumer<byte[]> observer : observers) {
      client.execute(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 {
@Sharable
final class ForgeClientChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeClientChannelTap INSTANCE = new ForgeClientChannelTap();

  private ForgeClientChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.computeIfAbsent(channel, key -> new CopyOnWriteArrayList<>()).add(observer);
    return install();
  }

  private static boolean install() {
    return ForgeChannelTaps.install(connection(), INSTANCE, "client");
  }

  private static Connection connection() {
    ClientPacketListener listener = Minecraft.getInstance().getConnection();
    return listener == null ? null : listener.getConnection();
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    if (!(msg instanceof ClientboundCustomPayloadPacket packet)) {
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
    Minecraft client = Minecraft.getInstance();
    for (Consumer<byte[]> observer : observers) {
      client.execute(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.20.4 {
@Sharable
final class ForgeClientChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeClientChannelTap INSTANCE = new ForgeClientChannelTap();

  private ForgeClientChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.computeIfAbsent(channel, key -> new CopyOnWriteArrayList<>()).add(observer);
    return install();
  }

  private static boolean install() {
    return ForgeChannelTaps.install(connection(), INSTANCE, "client");
  }

  private static Connection connection() {
    ClientPacketListener listener = Minecraft.getInstance().getConnection();
    return listener == null ? null : listener.getConnection();
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    if (!(msg instanceof ClientboundCustomPayloadPacket packet)) {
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
    Minecraft client = Minecraft.getInstance();
    for (Consumer<byte[]> observer : observers) {
      client.execute(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 {
@Sharable
final class ForgeClientChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeClientChannelTap INSTANCE = new ForgeClientChannelTap();

  private ForgeClientChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.computeIfAbsent(channel, key -> new CopyOnWriteArrayList<>()).add(observer);
    return install();
  }

  private static boolean install() {
    return ForgeChannelTaps.install(connection(), INSTANCE, "client");
  }

  private static Connection connection() {
    ClientPacketListener listener = Minecraft.getInstance().getConnection();
    return listener == null ? null : listener.getConnection();
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    if (!(msg instanceof ClientboundCustomPayloadPacket packet)) {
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
    Minecraft client = Minecraft.getInstance();
    for (Consumer<byte[]> observer : observers) {
      client.execute(() -> observer.accept(payload));
    }
  }
}
//?}
//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
@Sharable
final class ForgeClientChannelTap extends ChannelInboundHandlerAdapter {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final ForgeClientChannelTap INSTANCE = new ForgeClientChannelTap();

  private ForgeClientChannelTap() {}

  static boolean observe(String channel, Consumer<byte[]> observer) {
    OBSERVERS.computeIfAbsent(channel, key -> new CopyOnWriteArrayList<>()).add(observer);
    return install();
  }

  private static boolean install() {
    return ForgeChannelTaps.install(connection(), INSTANCE, "client");
  }

  private static Connection connection() {
    ClientPacketListener listener = Minecraft.getInstance().getConnection();
    return listener == null ? null : listener.getConnection();
  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {
    try {
      capture(msg);
    } catch (Throwable t) {
      LOG.warning(String.format("Minecheck: channel tap error (ignored): %s", t));
    }
    ctx.fireChannelRead(msg);
  }

  private static void capture(Object msg) {
    if (!(msg instanceof ClientboundCustomPayloadPacket packet)) {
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
    Minecraft client = Minecraft.getInstance();
    for (Consumer<byte[]> observer : observers) {
      client.execute(() -> observer.accept(payload));
    }
  }
}
//?}
//?}
