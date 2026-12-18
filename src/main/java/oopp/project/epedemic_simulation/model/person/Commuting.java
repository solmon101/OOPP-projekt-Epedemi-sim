package oopp.project.epedemic_simulation.model.person;

import java.awt.*;
import java.util.Random;
import oopp.project.epedemic_simulation.model.location.CentralLocation;
import oopp.project.epedemic_simulation.model.movement.TargetedMovement;

/**
 * A state in the state pattern. An object with this state is traveling to a location, such as work
 * or a shop.
 */
public class Commuting implements Activity {
  private final CentralLocation target;
  private final TargetedMovement path;

  /**
   * Starts a trip to a random spot inside the target.
   *
   * @param target a central location to move towards
   * @param random the {@link Random} object to generate random pickings
   * @param speed what speed to move with (dm/tick)
   */
  public Commuting(CentralLocation target, Random random, int speed) {
    this.target = target;
    Point p = target.randomSpot(random);
    this.path = new TargetedMovement((int) p.getX(), (int) p.getY(), speed);
  }

  /**
   * {@inheritDoc}
   *
   * <p>On arrival: {@link Staying} if allowed in, otherwise {@link Returning}
   */
  @Override
  public Activity update(Person person, World world) {
    person.move(path);
    if (!path.hasArrived(person.getX(), person.getY())) return this;
    if (!target.canEnter(person)) return Returning.from(person, world.getTravelSpeed());
    return new Staying(target, target.getStayTime(world.getRandom()));
  }
}
