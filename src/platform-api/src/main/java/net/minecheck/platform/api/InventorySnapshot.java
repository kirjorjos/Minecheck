package net.minecheck.platform.api;

import java.util.List;

/**
 * A player inventory snapshot.
 *
 * <p>The slot list uses the portable index layout: {@code 0..8} hotbar, {@code 9..35} main
 * inventory, {@code 36..39} armor (boots, leggings, chestplate, helmet) and {@code 40} offhand.
 * Platforms that use another internal ordering map onto this layout at the boundary.
 */
public record InventorySnapshot(List<SlotInfo> slots, int selectedSlot) {}
