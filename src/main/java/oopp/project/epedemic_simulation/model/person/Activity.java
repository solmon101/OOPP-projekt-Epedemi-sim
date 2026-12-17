package oopp.project.epedemic_simulation.model.person;

/**
 * Interface for a state pattern. An object behaves differently depending on what activity-object it
 * has
 */
public interface Activity {
  /**
   * Moves a person and could also update to another activity depending on the outcome
   *
   * @param person the person object to move
   * @param world the world that the person is inside
   * @return the same activity object if the person did not change state, otherwise returns the new
   *     activity
   */
  Activity update(Person person, World world);
}
