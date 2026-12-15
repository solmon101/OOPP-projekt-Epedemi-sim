package oopp.project.epedemic_simulation.model.simulation;

import oopp.project.epedemic_simulation.model.location.ReadableRegion;

public interface Simulation extends ReadableRegion {
  public void tick();

  public void reset();
}
