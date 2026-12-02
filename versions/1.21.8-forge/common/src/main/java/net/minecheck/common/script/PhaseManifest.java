package net.minecheck.common.script;

import java.util.List;

/** The ordered phases a script declares before its bodies run. */
public record PhaseManifest(List<PhaseSpec> phases) {

  public PhaseManifest {
    phases = phases == null ? List.of() : List.copyOf(phases);
  }

  public int indexOf(String name) {
    for (int i = 0; i < phases.size(); i++) {
      if (phases.get(i).name().equals(name)) {
        return i + 1;
      }
    }
    return -1;
  }

  public PhaseSpec spec(String name) {
    int index = indexOf(name);
    return index < 0 ? null : phases.get(index - 1);
  }
}
