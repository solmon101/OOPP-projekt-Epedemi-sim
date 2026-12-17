package oopp.project.epedemic_simulation.model.simulation;

/**
 * A simulation that can be run: read access plus the operations that move it forward.
 *
 * <p>Only the code that drives the simulation, such as the main loop, should hold a {@code
 * Simulation}. Everything that only reads, such as the view, should be given a {@link
 * ReadableSimulation}.
 */
public interface Simulation extends ReadableSimulation {
  /**
   * Advances the simulation by one tick: everyone moves, infections spread and illnesses progress.
   * Listeners are notified afterwards.
   */
  void tick();

  /**
   * Starts the simulation over with a new population, with the first cases infected and everyone
   * else susceptible and illnesses progress. Listeners are notified afterwards.
   */
  void reset();
}
