package net.minecheck.platform.api;

import java.util.Map;

/**
 * One line of text captured from a command, chat, tooltip or log stream.
 *
 * <p>{@code text} is the normalized plain text scripts match against. {@code role} names the source
 * where the platform knows it ({@code chat}, {@code system}, {@code command}, {@code action_bar},
 * {@code tooltip}, ...); {@code raw} optionally carries platform-specific structured data (for
 * example a component tree) and is {@code null} when unavailable.
 */
public record CommandLine(String text, String role, Map<String, Object> raw) {

  public CommandLine(String text, String role) {
    this(text, role == null ? "system" : role, null);
  }
}
