package oopp.project.epedemic_simulation.model.simulation;

/**
 * Keeps track of whether the simulation is running or paused.
 * <p>The main loop checks {@link #isRunning()} before each tick. The start/pause button calls
 * {@link #toggle()}. The simulation starts paused.</p>
 */
public class SimulationClock {
  private boolean running = false;

  /**
   * Returns whether the simulation should advance.
   * @return {@code true} if running, {@code false} if paused
   */
  public boolean isRunning() {
    return running;
  }

  /**
   * Switches between running and paused.
   */
  public void toggle() {
    running = !running;
  }
}
