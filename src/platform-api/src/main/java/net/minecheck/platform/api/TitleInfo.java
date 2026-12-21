package net.minecheck.platform.api;

/**
 * The client's current title/subtitle display and its timing fields.
 *
 * @param title the title text, or {@code null}
 * @param subtitle the subtitle text, or {@code null}
 * @param fadeIn fade-in ticks
 * @param stay stay ticks
 * @param fadeOut fade-out ticks
 */
public record TitleInfo(String title, String subtitle, int fadeIn, int stay, int fadeOut) {}
