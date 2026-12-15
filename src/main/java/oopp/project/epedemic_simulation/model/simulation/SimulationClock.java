package oopp.project.epedemic_simulation.model.simulation;

public class SimulationClock {
  private boolean running = false;

  public boolean isRunning() {
    return running;
  }

  public void toggle() {
    running = !running;
  }
}
