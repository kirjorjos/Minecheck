package net.minecheck.platform.api;

/**
 * A client toast notification, e.g. a KubeJS {@code NotificationPayload}.
 *
 * @param id the toast's icon/item/type identifier where available
 * @param type the toast type or class simple name
 * @param title the toast title text
 * @param text the toast body/description text
 */
public record ToastInfo(String id, String type, String title, String text) {}
