package oopp.project.epedemic_simulation.model.person;

import java.util.Random;
import oopp.project.epedemic_simulation.model.location.OpenLocation;

/**
 * A state in the state pattern
 * <p>An object with this state is wandering with the movement in the world, it is also a singelton object as it
 * does not differ from what object is using it and it avoids unnecessary memory usage</p>
 */
public class Wandering implements Activity {
  public static final Wandering INSTANCE = new Wandering();

  private static final double WORK_CHANCE = 0.002;
  private static final double SHOP_CHANCE = 0.0007;

  /**
   * private constructor to be a Singelton
   */
  private Wandering() {}

  @Override
  public Activity update(Person person, World world) {
    person.move(world.getWanderMovement());

    Random random = world.getRandom();
    if (person.getWorkplace() != null && random.nextDouble() < WORK_CHANCE) {
      return new Commuting(person.getWorkplace(), random, world.getTravelSpeed());
    }
    if (random.nextDouble() < SHOP_CHANCE) {
      OpenLocation shop =
          world.getLocationPicker().pickNerbyOpen(person.getX(), person.getY(), random);
      if (shop != null) return new Commuting(shop, random, world.getTravelSpeed());
    }
    return this;
  }
}
