package oopp.project.epedemic_simulation.model.person;

import java.util.Random;
import oopp.project.epedemic_simulation.model.location.OpenLocation;

/**
 * A state in the state pattern
 *
 * <p>Moving around near home. One shared instance (a singleton), since it holds no per-person data.
 */
public class Wandering implements Activity {
  public static final Wandering INSTANCE = new Wandering();

  // Chance per tick: 0.002 about once every 500 ticks (about 8 hours)
  private static final double WORK_CHANCE = 0.002;
  private static final double SHOP_CHANCE = 0.0007;

  /** Private: use {@link #INSTANCE}. */
  private Wandering() {}

  /**
   * {@inheritDoc}
   *
   * <p>Sometimes leaves for work or a nearby shop.
   */
  @Override
  public Activity update(Person person, World world) {
    person.move(world.getWanderMovement());

    Random random = world.getRandom();
    if (person.getWorkplace() != null && random.nextDouble() < WORK_CHANCE) {
      return new Commuting(person.getWorkplace(), random, world.getTravelSpeed());
    }
    if (random.nextDouble() < SHOP_CHANCE) {
      OpenLocation shop =
          world.getLocationPicker().pickNearbyOpen(person.getX(), person.getY(), random);
      if (shop != null) return new Commuting(shop, random, world.getTravelSpeed());
    }
    return this;
  }
}
