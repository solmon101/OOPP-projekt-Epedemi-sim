package oopp.project.epedemic_simulation.model.person;

import oopp.project.epedemic_simulation.model.infection.HealthState;

/**
 * Receives the data needed to show a person, one person at a time.
 *
 * <p>Passed to {@link
 * oopp.project.epedemic_simulation.model.simulation.ReadableSimulation#forEachPerson(PersonVisitor)}.
 * Lets a caller, such as the view or the statistics, read where people are and how they are doing
 * without getting access to the person objects themselves. Usually given as a lambda:
 *
 * <pre>{@code
 * simulation.forEachPerson((x, y, state) -> renderer.draw(x, y, state));
 * }</pre>
 */
@FunctionalInterface
public interface PersonVisitor {

  /**
   * Receives one person.
   *
   * @param x the x-coordinate of the person in world units (dm)
   * @param y the x-coordinate of the person in world units (dm)
   * @param state the person's current health state, see {@link HealthState}
   */
  public void visit(int x, int y, HealthState state);
}
