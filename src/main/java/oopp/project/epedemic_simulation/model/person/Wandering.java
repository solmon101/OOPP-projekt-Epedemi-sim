package oopp.project.epedemic_simulation.model.person;

import java.util.Random;
import oopp.project.epedemic_simulation.model.location.OpenLocation;
import oopp.project.epedemic_simulation.model.simulation.World;

public class Wandering implements Activity {
  public static final Wandering INSTANCE = new Wandering();

  private static final double WORK_CHANCE = 0.01;
  private static final double SHOP_CHANCE = 0.0002;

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
