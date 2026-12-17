package oopp.project.epedemic_simulation.model.person;

import oopp.project.epedemic_simulation.model.movement.TargetedMovement;

/**
 * A state in the state pattern.
 *
 * <p>When an object is in this state it is returning from a position (a location) to its home
 * position {@code (x,y)}
 */
public class Returning implements Activity {
  private final TargetedMovement path;

  /**
   * Private constructor used by {@link Returning#from(Person, int)} with a {@link TargetedMovement}
   * which says how the person should move to its home position
   *
   * @param path how the person should move to its home position
   * @see TargetedMovement
   */
  private Returning(TargetedMovement path) {
    this.path = path;
  }

  /**
   * Creates a trip back to the person’s home.
   *
   * @param person the person to move
   * @param speed the speed to move (dm/tick)
   * @return the new {@code Returning} object
   */
  public static Returning from(Person person, int speed) {
    return new Returning(
        new TargetedMovement((int) person.getHome().getX(), (int) person.getHome().getY(), speed));
  }

  @Override
  public Activity update(Person person, World world) {
    person.move(path);
    if (path.hasArrived(person.getX(), person.getY())) {
      return Wandering.INSTANCE;
    }
    return this;
  }
}
