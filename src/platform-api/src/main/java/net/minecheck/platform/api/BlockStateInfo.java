package net.minecheck.platform.api;

import java.util.Map;

/**
 * A block state read from a loaded world: registry id, state properties, fluid content, light and
 * redstone values, and the block entity's saved NBT when present.
 *
 * <p>{@code properties} maps state property names to their string forms (for example {@code facing
 * = "north"}). Enum-valued properties use their registry/name spelling so cross-version scripts can
 * compare them consistently.
 */
public record BlockStateInfo(
    String id,
    Map<String, String> properties,
    String fluidId,
    int fluidAmount,
    int lightBlock,
    int lightSky,
    int redstonePower,
    int redstoneSignal,
    Map<String, Object> nbt) {}
