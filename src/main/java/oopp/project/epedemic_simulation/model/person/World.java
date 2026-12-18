package oopp.project.epedemic_simulation.model.person;

import java.util.Random;
import oopp.project.epedemic_simulation.model.location.LocationPicker;
import oopp.project.epedemic_simulation.model.movement.Movement;

/**
 * What an {@link Activity} may see of the simulation while it updates a person.
 *
 * <p>Gives activities exactly the shared things they need, they cannot reach other people, the
 * infection or the list of all locations.
 *
 * <p>The interface belongs to this package so that person does not depend on simulation
 */
public interface World {
  /**
   * Returns how people move when they have nothing else to do.
   *
   * <p>Shared by everyone wandering, so it must not hold any per-person state.
   *
   * @return the wander movement, never {@code null}
   */
  Movement getWanderMovement();

  /**
   * Returns the simulation's random generator.
   *
   * <p>Activities should use this one rather than creating their own, so that a run can be repeated
   * by using the same seed.
   *
   * @return the shared random generator
   */
  Random getRandom();

  /**
   * Returns what activities use to choose a shop to visit
   *
   * @return the location picker
   */
  LocationPicker getLocationPicker();

  /**
   * Returns how far a person travels in one tick when going somewhere.
   *
   * @return the travel speed in dm per tick, > 0
   */
  int getTravelSpeed();
}
