package net.minecheck.common.checkpoint;

/** A checkpoint could not be captured or restored; the message is the reason a suite reports. */
public final class CheckpointException extends RuntimeException {

  public CheckpointException(String message) {
    super(message);
  }

  public CheckpointException(String message, Throwable cause) {
    super(message, cause);
  }
}
