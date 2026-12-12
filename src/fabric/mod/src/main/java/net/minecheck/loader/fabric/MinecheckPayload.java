//? if 26.1 || 26.1.1 || 26.1.2 || 26.2 || 26.3 {
package net.minecheck.loader.fabric;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
/**
 * The single {@code minecheck:main} payload.
 *
 * <p>1.20.5 replaced raw channel buffers with typed payloads: a receiver is registered for a
 * payload {@link CustomPacketPayload.Type}, and both sides must declare a codec for that id before
 * the play phase. Registering in this class's initialiser (rather than in either transport) means a
 * client that also constructs the server-side transport registers the pair exactly once.
 */
public record MinecheckPayload(byte[] data) implements CustomPacketPayload {

  public static final CustomPacketPayload.Type<MinecheckPayload> ID =
      new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("minecheck", "main"));

  public static final StreamCodec<RegistryFriendlyByteBuf, MinecheckPayload> CODEC =
      StreamCodec.of(
          // StreamEncoder.encode takes the buffer first, unlike the member encoder.
          (RegistryFriendlyByteBuf buf, MinecheckPayload payload) ->
              buf.writeBytes(payload.data()),
          (RegistryFriendlyByteBuf buf) -> {
            byte[] data = new byte[buf.readableBytes()];
            buf.readBytes(data);
            return new MinecheckPayload(data);
          });

  static {
    // 26.1's networking API names the two play registries by direction.
    PayloadTypeRegistry.serverboundPlay().register(ID, CODEC);
    PayloadTypeRegistry.clientboundPlay().register(ID, CODEC);
  }

  @Override
  public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
    return ID;
  }
}
//?}
