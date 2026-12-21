package net.minecheck.platform.api;

/**
 * A widget on an open client screen, described generically enough for vanilla and modded screens.
 *
 * @param id a stable identifier within the screen (label or generated type/index)
 * @param type the widget class simple name where available
 * @param label the widget's displayed text/label, or {@code null}
 * @param value the widget's current value (text fields, sliders), or {@code null}
 * @param x scaled GUI x of the widget's top-left corner
 * @param y scaled GUI y of the widget's top-left corner
 * @param width scaled GUI width
 * @param height scaled GUI height
 * @param visible whether the widget is visible
 * @param enabled whether the widget is active/enabled
 * @param slotIndex container slot index when the widget represents a slot, otherwise {@code -1}
 */
public record WidgetInfo(
    String id,
    String type,
    String label,
    String value,
    double x,
    double y,
    double width,
    double height,
    boolean visible,
    boolean enabled,
    int slotIndex) {}
