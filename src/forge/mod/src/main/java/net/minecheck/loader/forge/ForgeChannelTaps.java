package net.minecheck.loader.forge;
import java.util.Map;
import java.util.logging.Logger;
//? if 1.4.7 {
import cpw.mods.fml.common.network.IPacketHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.Player;
import cpw.mods.fml.relauncher.Side;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import net.minecraft.network.INetworkManager;
import net.minecraft.network.packet.Packet250CustomPayload;
//?}
//? if 1.7.10 {
import cpw.mods.fml.common.network.internal.FMLProxyPacket;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraftforge.fml.common.network.internal.FMLProxyPacket;
//?}
//? if 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 || 1.12 || 1.12.2 {
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.client.CPacketCustomPayload;
import net.minecraft.network.play.server.SPacketCustomPayload;
import net.minecraftforge.fml.common.network.internal.FMLProxyPacket;
//?}
//? if 1.14.4 || 1.15.2 || 1.16.4 || 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import net.minecraft.network.Connection;
//?}
/**
 * Observing another mod's channel on 1.4.7.
 *
 * <p>{@link NetworkRegistry} keeps its handlers in a multimap, so registering one more handler for
 * a channel does not take the channel away from the mod that owns it: every handler registered for
 * the channel is handed the payload. Watching a channel is therefore a registration, not a pipeline
 * tap, and it works on a client and a dedicated server the same way.
 *
 * <p>The handler has to be registered <em>for this side</em>. The two-argument registration only
 * fills the universal map, and this line's dispatcher reads the side's own map — which is the one
 * Minecheck's transport registers in, so an observer registered the other way was never called and
 * the tap looked blind on both sides while the transport worked.
 *
 * <p>The handler is registered once per channel and dispatches to the current observer list, so a
 * second engine instance replacing the first cannot accumulate duplicate deliveries.
 */
  /** Watched channels by id, each with its observer; shared with the network platform. */
  /** Channels already registered, so repeated watches do not add a second handler. */
              // An observer must never disturb the connection it observes.
  /** Registers {@code observer} for {@code channel}, adding the handler on first watch. */
    // Replaced, not appended: one engine owns a channel at a time.
//? if 1.4.7 {
final class ForgeChannelTaps {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  private static final Map<String, List<Consumer<byte[]>>> OBSERVERS = new ConcurrentHashMap<>();

  private static final Set<String> REGISTERED =
      Collections.newSetFromMap(new ConcurrentHashMap<>());

  private static final IPacketHandler HANDLER =
      new IPacketHandler() {
        @Override
        public void onPacketData(
            INetworkManager manager, Packet250CustomPayload packet, Player player) {
          if (packet == null || packet.channel == null || packet.data == null) {
            return;
          }
          List<Consumer<byte[]>> observers = OBSERVERS.get(packet.channel);
          if (observers == null || observers.isEmpty()) {
            return;
          }
          byte[] payload = packet.data.clone();
          for (Consumer<byte[]> observer : observers) {
            try {
              observer.accept(payload);
            } catch (RuntimeException e) {
              LOG.warning(String.format("Minecheck: channel tap error (ignored): %s", e));
            }
          }
        }
      };

  private ForgeChannelTaps() {}

  static boolean observe(String channel, Consumer<byte[]> observer, boolean dedicated) {
    OBSERVERS.put(channel, new CopyOnWriteArrayList<>(Collections.singletonList(observer)));
    if (REGISTERED.add(channel)) {
      NetworkRegistry.instance()
          .registerChannel(HANDLER, channel, dedicated ? Side.SERVER : Side.CLIENT);
      LOG.info(String.format("Minecheck: observing channel %s", channel));
    }
    return true;
  }
}
//?}
//? if 1.7.10 {
final class ForgeChannelTaps {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String HANDLER_NAME = "minecheck_tap";

  private ForgeChannelTaps() {}

  static String channelOf(Object msg) {
    if (msg instanceof FMLProxyPacket) {
      return ((FMLProxyPacket) msg).channel();
    }
    if (msg instanceof S3FPacketCustomPayload) {
      return ((S3FPacketCustomPayload) msg).func_149169_c();
    }
    if (msg instanceof C17PacketCustomPayload) {
      return ((C17PacketCustomPayload) msg).getChannel();
    }
    return null;
  }

  static byte[] payloadOf(Object msg) {
    if (msg instanceof S3FPacketCustomPayload) {
      return ((S3FPacketCustomPayload) msg).func_149168_d();
    }
    if (msg instanceof C17PacketCustomPayload) {
      return ((C17PacketCustomPayload) msg).getData();
    }
    if (!(msg instanceof FMLProxyPacket)) {
      return null;
    }
    ByteBuf data = ((FMLProxyPacket) msg).payload();
    if (data == null) {
      return null;
    }
    byte[] payload = new byte[data.readableBytes()];
    data.getBytes(data.readerIndex(), payload);
    return payload;
  }

  static boolean install(NetworkManager manager, ChannelInboundHandlerAdapter tap, String label) {
    if (manager == null) {
      return false;
    }
    Channel channel = manager.channel();
    if (channel == null) {
      return false;
    }
    ChannelPipeline pipeline = channel.pipeline();
    if (pipeline.get(HANDLER_NAME) != null) {
      return true; // already tapping this connection
    }
    String anchor = null;
    for (Map.Entry<String, ChannelHandler> entry : pipeline.toMap().entrySet()) {
      ChannelHandler handler = entry.getValue();
      if (handler instanceof NetworkManager
          || handler.getClass().getName().equals("net.minecraft.network.NetworkManager")) {
        anchor = entry.getKey();
        break;
      }
    }
    try {
      if (anchor != null) {
        pipeline.addBefore(anchor, HANDLER_NAME, tap);
      } else if (pipeline.get("packet_handler") != null) {
        anchor = "packet_handler";
        pipeline.addBefore(anchor, HANDLER_NAME, tap);
      } else {
        pipeline.addLast(HANDLER_NAME, tap);
        LOG.warning(
            String.format(
                "Minecheck: no NetworkManager handler to anchor the %s channel tap in front of —"
                    + " the tap is blind (pipeline %s)",
                label, pipeline.names()));
        return true;
      }
      LOG.info(
          String.format(
              "Minecheck: installed the %s channel tap before '%s' (%s, pipeline %s)",
              label, anchor, channel.remoteAddress(), pipeline.names()));
      return true;
    } catch (RuntimeException e) {
      LOG.warning(String.format("Minecheck: could not install the %s channel tap: %s", label, e));
      return false;
    }
  }
}
//?}
//? if 1.8 || 1.8.8 || 1.8.9 {
final class ForgeChannelTaps {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String HANDLER_NAME = "minecheck_tap";

  private ForgeChannelTaps() {}

  static String channelOf(Object msg) {
    if (msg instanceof FMLProxyPacket) {
      return ((FMLProxyPacket) msg).channel();
    }
    if (msg instanceof S3FPacketCustomPayload) {
      return ((S3FPacketCustomPayload) msg).getChannelName();
    }
    if (msg instanceof C17PacketCustomPayload) {
      return ((C17PacketCustomPayload) msg).getChannelName();
    }
    return null;
  }

  static byte[] payloadOf(Object msg) {
    if (msg instanceof S3FPacketCustomPayload) {
      return bytesOf(((S3FPacketCustomPayload) msg).getBufferData());
    }
    if (msg instanceof C17PacketCustomPayload) {
      return bytesOf(((C17PacketCustomPayload) msg).getBufferData());
    }
    if (!(msg instanceof FMLProxyPacket)) {
      return null;
    }
    return bytesOf(((FMLProxyPacket) msg).payload());
  }

  private static byte[] bytesOf(ByteBuf data) {
    if (data == null) {
      return null;
    }
    byte[] payload = new byte[data.readableBytes()];
    data.getBytes(data.readerIndex(), payload);
    return payload;
  }

  static boolean install(NetworkManager manager, ChannelInboundHandlerAdapter tap, String label) {
    if (manager == null) {
      return false;
    }
    Channel channel = manager.channel();
    if (channel == null) {
      return false;
    }
    ChannelPipeline pipeline = channel.pipeline();
    if (pipeline.get(HANDLER_NAME) != null) {
      return true; // already tapping this connection
    }
    String anchor = null;
    for (Map.Entry<String, ChannelHandler> entry : pipeline.toMap().entrySet()) {
      ChannelHandler handler = entry.getValue();
      if (handler instanceof NetworkManager
          || handler.getClass().getName().equals("net.minecraft.network.NetworkManager")) {
        anchor = entry.getKey();
        break;
      }
    }
    try {
      if (anchor != null) {
        pipeline.addBefore(anchor, HANDLER_NAME, tap);
      } else if (pipeline.get("packet_handler") != null) {
        anchor = "packet_handler";
        pipeline.addBefore(anchor, HANDLER_NAME, tap);
      } else {
        pipeline.addLast(HANDLER_NAME, tap);
        LOG.warning(
            String.format(
                "Minecheck: no NetworkManager handler to anchor the %s channel tap in front of —"
                    + " the tap is blind (pipeline %s)",
                label, pipeline.names()));
        return true;
      }
      LOG.info(
          String.format(
              "Minecheck: installed the %s channel tap before '%s' (%s, pipeline %s)",
              label, anchor, channel.remoteAddress(), pipeline.names()));
      return true;
    } catch (RuntimeException e) {
      LOG.warning(String.format("Minecheck: could not install the %s channel tap: %s", label, e));
      return false;
    }
  }
}
//?}
//? if 1.9 || 1.9.4 || 1.10.2 || 1.11 || 1.11.2 {
final class ForgeChannelTaps {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String HANDLER_NAME = "minecheck_tap";

  private ForgeChannelTaps() {}

  static String channelOf(Object msg) {
    if (msg instanceof FMLProxyPacket) {
      return ((FMLProxyPacket) msg).channel();
    }
    if (msg instanceof SPacketCustomPayload) {
      return ((SPacketCustomPayload) msg).getChannelName();
    }
    if (msg instanceof CPacketCustomPayload) {
      return ((CPacketCustomPayload) msg).getChannelName();
    }
    return null;
  }

  static byte[] payloadOf(Object msg) {
    if (msg instanceof SPacketCustomPayload) {
      return bytesOf(((SPacketCustomPayload) msg).getBufferData());
    }
    if (msg instanceof CPacketCustomPayload) {
      return bytesOf(((CPacketCustomPayload) msg).getBufferData());
    }
    if (!(msg instanceof FMLProxyPacket)) {
      return null;
    }
    return bytesOf(((FMLProxyPacket) msg).payload());
  }

  private static byte[] bytesOf(ByteBuf data) {
    if (data == null) {
      return null;
    }
    byte[] payload = new byte[data.readableBytes()];
    data.getBytes(data.readerIndex(), payload);
    return payload;
  }

  static boolean install(NetworkManager manager, ChannelInboundHandlerAdapter tap, String label) {
    if (manager == null) {
      return false;
    }
    Channel channel = manager.channel();
    if (channel == null) {
      return false;
    }
    ChannelPipeline pipeline = channel.pipeline();
    if (pipeline.get(HANDLER_NAME) != null) {
      return true; // already tapping this connection
    }
    String anchor = null;
    for (Map.Entry<String, ChannelHandler> entry : pipeline.toMap().entrySet()) {
      ChannelHandler handler = entry.getValue();
      if (handler instanceof NetworkManager
          || handler.getClass().getName().equals("net.minecraft.network.NetworkManager")) {
        anchor = entry.getKey();
        break;
      }
    }
    try {
      if (anchor != null) {
        pipeline.addBefore(anchor, HANDLER_NAME, tap);
      } else if (pipeline.get("packet_handler") != null) {
        anchor = "packet_handler";
        pipeline.addBefore(anchor, HANDLER_NAME, tap);
      } else {
        pipeline.addLast(HANDLER_NAME, tap);
        LOG.warning(
            String.format(
                "Minecheck: no NetworkManager handler to anchor the %s channel tap in front of —"
                    + " the tap is blind (pipeline %s)",
                label, pipeline.names()));
        return true;
      }
      LOG.info(
          String.format(
              "Minecheck: installed the %s channel tap before '%s' (%s, pipeline %s)",
              label, anchor, channel.remoteAddress(), pipeline.names()));
      return true;
    } catch (RuntimeException e) {
      LOG.warning(String.format("Minecheck: could not install the %s channel tap: %s", label, e));
      return false;
    }
  }
}
//?}
//? if 1.12 || 1.12.2 {
final class ForgeChannelTaps {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String HANDLER_NAME = "minecheck_tap";

  private ForgeChannelTaps() {}

  static String channelOf(Object msg) {
    if (msg instanceof FMLProxyPacket) {
      return ((FMLProxyPacket) msg).channel();
    }
    if (msg instanceof SPacketCustomPayload) {
      return ((SPacketCustomPayload) msg).getChannelName();
    }
    if (msg instanceof CPacketCustomPayload) {
      return ((CPacketCustomPayload) msg).getChannelName();
    }
    return null;
  }

  static byte[] payloadOf(Object msg) {
    ByteBuf data;
    if (msg instanceof FMLProxyPacket) {
      data = ((FMLProxyPacket) msg).payload();
    } else if (msg instanceof SPacketCustomPayload) {
      data = ((SPacketCustomPayload) msg).getBufferData();
    } else if (msg instanceof CPacketCustomPayload) {
      data = ((CPacketCustomPayload) msg).getBufferData();
    } else {
      return null;
    }
    if (data == null) {
      return null;
    }
    byte[] payload = new byte[data.readableBytes()];
    data.getBytes(data.readerIndex(), payload);
    return payload;
  }

  static boolean install(NetworkManager manager, ChannelInboundHandlerAdapter tap, String label) {
    if (manager == null) {
      return false;
    }
    Channel channel = manager.channel();
    if (channel == null) {
      return false;
    }
    ChannelPipeline pipeline = channel.pipeline();
    if (pipeline.get(HANDLER_NAME) != null) {
      return true; // already tapping this connection
    }
    String anchor = null;
    for (Map.Entry<String, ChannelHandler> entry : pipeline.toMap().entrySet()) {
      ChannelHandler handler = entry.getValue();
      if (handler instanceof NetworkManager
          || handler.getClass().getName().equals("net.minecraft.network.NetworkManager")) {
        anchor = entry.getKey();
        break;
      }
    }
    try {
      if (anchor != null) {
        pipeline.addBefore(anchor, HANDLER_NAME, tap);
      } else if (pipeline.get("packet_handler") != null) {
        anchor = "packet_handler";
        pipeline.addBefore(anchor, HANDLER_NAME, tap);
      } else {
        pipeline.addLast(HANDLER_NAME, tap);
        LOG.warning(
            String.format(
                "Minecheck: no NetworkManager handler to anchor the %s channel tap in front of —"
                    + " the tap is blind (pipeline %s)",
                label, pipeline.names()));
        return true;
      }
      LOG.info(
          String.format(
              "Minecheck: installed the %s channel tap before '%s' (%s, pipeline %s)",
              label, anchor, channel.remoteAddress(), pipeline.names()));
      return true;
    } catch (RuntimeException e) {
      LOG.warning(String.format("Minecheck: could not install the %s channel tap: %s", label, e));
      return false;
    }
  }
}
//?}
//? if 1.14.4 || 1.15.2 || 1.16.4 {
final class ForgeChannelTaps {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String HANDLER_NAME = "minecheck_tap";

  private ForgeChannelTaps() {}

  static boolean install(Connection connection, ChannelInboundHandlerAdapter tap, String label) {
    if (connection == null) {
      return false;
    }
    Channel channel = connection.channel();
    if (channel == null) {
      return false;
    }
    ChannelPipeline pipeline = channel.pipeline();
    if (pipeline.get(HANDLER_NAME) != null) {
      return true; // already tapping this connection
    }
    String anchor = null;
    for (Map.Entry<String, ChannelHandler> entry : pipeline.toMap().entrySet()) {
      ChannelHandler handler = entry.getValue();
      if (handler instanceof Connection
          || handler.getClass().getName().equals("net.minecraft.network.Connection")) {
        anchor = entry.getKey();
        break;
      }
    }
    try {
      if (anchor != null) {
        pipeline.addBefore(anchor, HANDLER_NAME, tap);
      } else if (pipeline.get("packet_handler") != null) {
        anchor = "packet_handler";
        pipeline.addBefore(anchor, HANDLER_NAME, tap);
      } else {
        pipeline.addLast(HANDLER_NAME, tap);
        LOG.warning(
            String.format(
                "Minecheck: no Connection handler to anchor the %s channel tap in front of —"
                    + " the tap is blind (pipeline %s)",
                label, pipeline.names()));
        return true;
      }
      LOG.info(
          String.format(
              "Minecheck: installed the %s channel tap before '%s' (%s, pipeline %s)",
              label, anchor, channel.remoteAddress(), pipeline.names()));
      return true;
    } catch (RuntimeException e) {
      LOG.warning(String.format("Minecheck: could not install the %s channel tap: %s", label, e));
      return false;
    }
  }
}
//?}
//? if 1.16.5 || 1.18.1 || 1.18.2 || 1.19 || 1.19.2 || 1.19.3 || 1.19.4 || 1.20.1 || 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
final class ForgeChannelTaps {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String HANDLER_NAME = "minecheck_tap";

  private ForgeChannelTaps() {}

  static boolean install(Connection connection, ChannelInboundHandlerAdapter tap, String label) {
    if (connection == null) {
      return false;
    }
    Channel channel = connection.channel();
    if (channel == null) {
      return false;
    }
    ChannelPipeline pipeline = channel.pipeline();
    if (pipeline.get(HANDLER_NAME) != null) {
      return true; // already tapping this connection
    }
    String anchor = null;
    for (Map.Entry<String, ChannelHandler> entry : pipeline.toMap().entrySet()) {
      if (entry.getValue() instanceof Connection) {
        anchor = entry.getKey();
        break;
      }
    }
    try {
      if (anchor != null) {
        pipeline.addBefore(anchor, HANDLER_NAME, tap);
      } else {
        pipeline.addLast(HANDLER_NAME, tap);
      }
      LOG.info(
          String.format(
              "Minecheck: installed the %s channel tap (%s)", label, channel.remoteAddress()));
      return true;
    } catch (RuntimeException e) {
      LOG.warning(String.format("Minecheck: could not install the %s channel tap: %s", label, e));
      return false;
    }
  }
}
//?}
