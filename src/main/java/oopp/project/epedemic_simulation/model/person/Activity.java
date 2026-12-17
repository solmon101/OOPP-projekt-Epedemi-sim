package oopp.project.epedemic_simulation.model.person;

/** What a person is doing right now, such as wandering or working (a State). */
public interface Activity {
  /**
   * Updates the person for one tick and returns the activity for the next tick.
   *
   * @param person the person object to move
   * @param world the world that the person is inside
   * @return the same activity object if the person did not change state, otherwise returns the new
   *     activity, must never return {@code null}
   */
  Activity update(Person person, World world);
}
