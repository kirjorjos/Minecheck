package net.minecheck.common.script;

import org.luaj.vm2.LuaError;

/**
 * A failure raised inside {@code minecheck.test}. It is a Lua error on purpose, so a script's own
 * {@code pcall} can observe it, but the test wrapper catches it and continues the suite instead of
 * ending the process.
 */
public final class TestFailure extends LuaError {

  public TestFailure(String message) {
    super(message);
  }
}
