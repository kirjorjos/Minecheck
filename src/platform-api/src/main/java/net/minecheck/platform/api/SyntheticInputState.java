package net.minecheck.platform.api;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keys and mouse buttons currently held by synthetic input.
 *
 * <p>Vanilla reads modifier state straight from GLFW/InputConstants instead of from the
 * Screen/KeyboardHandler key maps, so a synthetic Ctrl/Shift key press would not be visible to
 * shortcuts unless it is mirrored here. The sets are updated when synthetic input is dispatched and
 * read by the platform's InputConstants.isKeyDown/InputUtil.isKeyPressed mixin.
 */
public final class SyntheticInputState {
  private static final Set<Integer> KEYS =
      Collections.newSetFromMap(new ConcurrentHashMap<Integer, Boolean>());
  private static final Set<Integer> MOUSE_BUTTONS =
      Collections.newSetFromMap(new ConcurrentHashMap<Integer, Boolean>());

  private SyntheticInputState() {}

  /** Records an input action: 1 is press, 0 is release (GLFW and SDL both use those values). */
  public static void recordKey(int key, int action) {
    if (action == 1) {
      keyDown(key);
    } else if (action == 0) {
      keyUp(key);
    }
  }

  public static void keyDown(int key) {
    KEYS.add(key);
  }

  public static void keyUp(int key) {
    KEYS.remove(key);
  }

  public static boolean isKeyDown(int key) {
    return KEYS.contains(key);
  }

  /** Records a mouse action: 1 is press, 0 is release. */
  public static void recordMouse(int button, int action) {
    if (action == 1) {
      mouseDown(button);
    } else if (action == 0) {
      mouseUp(button);
    }
  }

  public static void mouseDown(int button) {
    MOUSE_BUTTONS.add(button);
  }

  public static void mouseUp(int button) {
    MOUSE_BUTTONS.remove(button);
  }

  public static boolean isMouseDown(int button) {
    return MOUSE_BUTTONS.contains(button);
  }

  /** Forgets every held synthetic key, e.g. after a world change or a failed dispatch. */
  public static void clear() {
    KEYS.clear();
    MOUSE_BUTTONS.clear();
  }
}
