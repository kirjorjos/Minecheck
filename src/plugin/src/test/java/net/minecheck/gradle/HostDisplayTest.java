package net.minecheck.gradle;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Which hosts get the X11 answers, and which one needs GLFW's main-thread flag.
 *
 * <p>A watched run used to require a {@code DISPLAY} on every host, so a macOS or Windows build
 * failed every client task with "this build has no DISPLAY to show it on" before the game started:
 * neither host has that variable, and neither has an Xvfb to fall back to. Only Linux is an X11
 * host here.
 */
class HostDisplayTest {

  @Test
  void linuxNeedsTheX11Answers() {
    assertTrue(MinecheckLifecycleTest.needsX11("Linux"));
  }

  @Test
  void macOsNeedsNoDisplayButMustOwnTheMainThread() {
    assertFalse(
        MinecheckLifecycleTest.needsX11("Mac OS X"),
        "macOS draws on its window server, with no DISPLAY and no Xvfb");
    assertTrue(
        MinecheckLifecycleTest.isMacOs("Mac OS X"),
        "macOS is where GLFW has to run on the first thread");
  }

  @Test
  void windowsNeedsNoDisplayAndIsNotMacOs() {
    assertFalse(
        MinecheckLifecycleTest.needsX11("Windows 11"),
        "Windows draws on its window server, with no DISPLAY and no Xvfb");
    assertFalse(MinecheckLifecycleTest.isMacOs("Windows 11"));
  }
}
