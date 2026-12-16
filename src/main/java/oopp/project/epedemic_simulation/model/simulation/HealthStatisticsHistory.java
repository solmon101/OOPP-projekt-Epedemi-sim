package oopp.project.epedemic_simulation.model.simulation;

import java.util.ArrayList;
import java.util.List;
import oopp.project.epedemic_simulation.model.infection.HealthState;

public class HealthStatisticsHistory {

  private final List<int[]> history = new ArrayList<>();

  public void record(ReadableSimulation region) {

    int[] counts = new int[HealthState.values().length];
    region.forEachPerson((x, y, state) -> counts[state.ordinal()]++);
    history.add(counts);
  }

  public List<int[]> getHistory() {
    return history;
  }

  public void clear() {
    history.clear();
  }
}
