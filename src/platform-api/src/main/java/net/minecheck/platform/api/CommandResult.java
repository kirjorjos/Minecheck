package net.minecheck.platform.api;

import java.util.List;

/**
 * The result of executing a command, including the feedback lines it produced when captured.
 *
 * @param success true when the command was dispatched/executed, even if it reported a failure
 * @param result the command's integer result (0 when unavailable or unsuccessful)
 * @param error the failure message, or {@code null}
 * @param output normalized feedback lines, oldest first (empty when not captured)
 */
public record CommandResult(boolean success, int result, String error, List<CommandLine> output) {

  public CommandResult(boolean success, int result, String error) {
    this(success, result, error, List.of());
  }

  public static CommandResult ok(int result) {
    return new CommandResult(true, result, null, List.of());
  }
}
