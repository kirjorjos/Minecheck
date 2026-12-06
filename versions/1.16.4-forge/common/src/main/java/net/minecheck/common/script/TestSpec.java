package net.minecheck.common.script;

/** One entry in a coordinator's plan. */
public record TestSpec(
    String name,
    String script,
    boolean setup,
    boolean abortOnFailure,
    boolean skip,
    String entry) {}
