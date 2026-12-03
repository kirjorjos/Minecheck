package net.minecheck.common.script;

import java.util.List;

/** The active setup and test entries after `when` and `-Pminecheck.tests` filtering. */
public record TestPlan(List<TestSpec> setups, List<TestSpec> tests) {

  public TestPlan {
    setups = setups == null ? List.of() : List.copyOf(setups);
    tests = tests == null ? List.of() : List.copyOf(tests);
  }

  public TestSpec test(String name) {
    for (TestSpec spec : tests) {
      if (spec.name().equals(name)) {
        return spec;
      }
    }
    return null;
  }

  public TestSpec setup(String name) {
    for (TestSpec spec : setups) {
      if (spec.name().equals(name)) {
        return spec;
      }
    }
    return null;
  }
}
