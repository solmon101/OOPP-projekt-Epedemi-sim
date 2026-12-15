package oopp.project.epedemic_simulation.model.simulation;

public interface Simulation extends ReadableSimulation {
  public void tick();

  public void reset();
}
