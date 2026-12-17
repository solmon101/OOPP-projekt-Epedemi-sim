package oopp.project.epedemic_simulation.model.simulation;

import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.geometry.RingVisitor;
import oopp.project.epedemic_simulation.model.location.LocationVisitor;
import oopp.project.epedemic_simulation.model.person.PersonVisitor;

/**
 * A read-only view of a simulation, for the view and for statistics.
 *
 * <p>Everything here reads the current state, nothing changes it. Data is handed out through
 * visitors, so callers get plain values (positions, states, names) and never the model's own
 * objects. To run the simulation, use {@link Simulation}.
 */
public interface ReadableSimulation {
  /**
   * Calls the visitor once for each person, with their current position and health state.
   *
   * @param personVisitor receives each person
   */
  void forEachPerson(PersonVisitor personVisitor);

  /**
   * Calls the visitor once for each location: every workplace and shop.
   *
   * @param visitor receives each location
   */
  void forEachLocation(LocationVisitor visitor);

  /**
   * Returns the number of people in the simulation.
   *
   * @return the population, fixed for the whole run
   */
  int getPopulation();

  /**
   * Returns the number of people who have died. Always 0 for now: deaths are not modelled yet
   *
   * @return the number of deaths so far, >= 0
   */
  int getNrDead();

  /**
   * Registers a listener that is told every time the simulation changes.
   *
   * @param listener the listener to add
   */
  void addListener(SimulationListener listener);

  /**
   * Calls the visitor once for each ring of the simulated area's boundary.
   *
   * @param visitor receives each ring; see {@link
   *     oopp.project.epedemic_simulation.model.geometry.Area#forEachRing(RingVisitor)}
   */
  void forEachBoundaryRing(RingVisitor visitor);

  /**
   * Returns the rectangle that contains everything in the simulation.
   *
   * <p>The view uses it to scale the world to the screen.
   *
   * @return the world's bounding box in dm
   */
  Bounds getWorldBounds();
}
