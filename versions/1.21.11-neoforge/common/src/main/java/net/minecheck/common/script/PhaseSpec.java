package net.minecheck.common.script;

/** One phase declared in a script's top-of-file manifest. */
public record PhaseSpec(String name, double expectedSeconds) {}
