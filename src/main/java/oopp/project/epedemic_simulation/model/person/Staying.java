package oopp.project.epedemic_simulation.model.person;

import oopp.project.epedemic_simulation.model.location.CentralLocation;

/**
 * A state in state pattern
 *
 * <p>An object with this state is inside a {@link CentralLocation} and moves according to that
 * locations movement. It keeps track how long a person has been inside the location
 */
public class Staying implements Activity {
  private final CentralLocation location;
  private int ticksLeft;

  /**
   * Initializes the parameters
   *
   * @param location the location the object is staying inside
   * @param stayTime how long the object should stay
   */
  public Staying(CentralLocation location, int stayTime) {
    this.location = location;
    this.ticksLeft = stayTime;
  }

  @Override
  public Activity update(Person person, World world) {
    person.move(location.getInteriorMovement());
    ticksLeft--;
    return ticksLeft <= 0 ? Returning.from(person, world.getTravelSpeed()) : this;
  }
}
