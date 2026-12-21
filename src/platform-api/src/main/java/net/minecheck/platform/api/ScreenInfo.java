package net.minecheck.platform.api;

import java.util.List;

/**
 * The currently open client screen: identifiers, title, widgets and container slot count.
 *
 * @param id the portable screen id (for example {@code chest}, {@code inventory}, or a registry
 *     menu id/class simple name for custom screens)
 * @param menuId the menu type registry id when the screen is backed by a menu, or {@code null}
 * @param classId the screen class simple name
 * @param title the screen's title text, or {@code null}
 * @param widgets the screen's widgets in child order
 * @param slotCount number of container slots on the screen, or 0 when it has none
 */
public record ScreenInfo(
    String id,
    String menuId,
    String classId,
    String title,
    List<WidgetInfo> widgets,
    int slotCount) {}
