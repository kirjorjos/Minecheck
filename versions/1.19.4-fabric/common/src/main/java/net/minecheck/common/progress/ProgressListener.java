package net.minecheck.common.progress;

import net.minecheck.platform.api.ProgressSnapshot;

/** Receives progress samples. Implementations must never block or throw into the engine. */
public interface ProgressListener {
  void onProgress(ProgressSnapshot snapshot);
}
