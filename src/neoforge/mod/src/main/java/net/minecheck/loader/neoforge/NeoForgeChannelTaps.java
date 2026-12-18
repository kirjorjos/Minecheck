package net.minecheck.loader.neoforge;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import java.util.Map;
import java.util.logging.Logger;
import net.minecraft.network.Connection;
/**
 * Shared plumbing for the Forge low-level frame taps ({@link NeoForgeClientChannelTap} on a physical
 * client, {@link NeoForgeServerChannelTap} on a dedicated server).
 *
 * <p>Both taps are the same trick: a netty {@code channelRead} handler inserted <em>in front of
 * vanilla's own {@link Connection}</em> sees every already-decoded packet while still passing it on
 * untouched. Anchoring on the handler instance rather than a pipeline name keeps this working
 * across mappings and loader versions, where the handler's name is not stable.
 */
  /** Handler name used in the pipeline; also how a repeat install is detected. */
  /**
   * Inserts {@code tap} in front of vanilla's {@link Connection} handler on {@code connection}'s
   * channel — or at the end of the pipeline when that handler is not found (still better than not
   * observing at all). Idempotent per connection. Never throws: a tap is an observer, so failing to
   * install it must not disturb the connection.
   */
//? if 1.20.1 {
final class NeoForgeChannelTaps {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String HANDLER_NAME = "minecheck_tap";

  private NeoForgeChannelTaps() {}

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
//? if 1.20.4 || 1.21 || 1.21.1 || 1.21.4 || 1.21.6 || 1.21.7 || 1.21.8 || 1.21.10 || 1.21.11 || 26.1.2 || 26.2 || 26.3 {
final class NeoForgeChannelTaps {

  private static final Logger LOG = Logger.getLogger("Minecheck");

  static final String HANDLER_NAME = "minecheck_tap";

  private NeoForgeChannelTaps() {}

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
