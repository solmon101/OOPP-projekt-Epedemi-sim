package oopp.project.epedemic_simulation.model.simulation;

/**
 * Is told when a simulation has changed (the Observer pattern).
 *
 * <p>Lets the simulation notify others, such as the view or statistics, without knowing who they
 * are.
 *
 * @see ReadableSimulation#addListener(SimulationListener)
 */
@FunctionalInterface
public interface SimulationListener {
  /**
   * Called after each tick and after a reset, once the simulation is in a consistent state.
   *
   * <p>Called from inside {@code tick()}, so it should return quickly: a slow listener slows down
   * the whole simulation.
   */
  void onSimulationUpdated();
}
