package oopp.project.epedemic_simulation.model.person;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Point;
import java.util.Random;
import oopp.project.epedemic_simulation.model.infection.HealthState;
import oopp.project.epedemic_simulation.model.location.ClosedLocation;
import oopp.project.epedemic_simulation.model.location.LocationPicker;
import oopp.project.epedemic_simulation.model.location.OpenLocation;
import oopp.project.epedemic_simulation.model.movement.Movement;
import org.junit.jupiter.api.Test;

/** Tests the states (Wandering, Commuting, Staying, Returning) and the transitions between them. */
class ActivityTest {

  private static final int SPEED = 100;

  /**
   * A Random whose nextDouble is fixed, so the chance-based choices in Wandering are predictable.
   */
  private static class FixedRandom extends Random {
    private final double value;

    FixedRandom(double value) {
      super(1);
      this.value = value;
    }

    @Override
    public double nextDouble() {
      return value;
    }
  }

  /** A World with a fixed random value; wandering does not move, so positions stay predictable. */
  private static World world(double randomValue, LocationPicker picker) {
    Random random = new FixedRandom(randomValue);
    Movement standStill = (x, y) -> new Point(x, y);
    return new World() {
      @Override
      public Movement getWanderMovement() {
        return standStill;
      }

      @Override
      public Random getRandom() {
        return random;
      }

      @Override
      public LocationPicker getLocationPicker() {
        return picker;
      }

      @Override
      public int getTravelSpeed() {
        return SPEED;
      }
    };
  }

  private static final LocationPicker NO_SHOPS = (x, y, random) -> null;

  private final Random random = new Random(1);
  private final ClosedLocation office = new ClosedLocation("Office", 1000, 0, 50, 6, random);

  private Person workerAtHome() {
    return new Person(0, 0, HealthState.Susceptible, 0, office, null);
  }

  /** Updates until the activity changes type, with a cap so a broken state cannot loop forever. */
  private static Activity runUntilChange(Activity activity, Person person, World world) {
    for (int i = 0; i < 1000; i++) {
      Activity next = activity.update(person, world);
      assertNotNull(next, "an activity returned null");
      if (next.getClass() != activity.getClass()) {
        return next;
      }
      activity = next;
    }
    fail("the activity never changed");
    return null;
  }

  @Test
  void wanderingIsShared() {
    assertSame(
        Wandering.INSTANCE, Wandering.INSTANCE.update(workerAtHome(), world(0.99, NO_SHOPS)));
  }

  @Test
  void workerLeavesForWorkWhenTheChanceHits() {
    Activity next = Wandering.INSTANCE.update(workerAtHome(), world(0.0, NO_SHOPS));
    assertTrue(next instanceof Commuting);
  }

  @Test
  void personWithoutJobDoesNotCommuteToWork() {
    Person unemployed = new Person(0, 0, HealthState.Susceptible, 0, null, null);
    assertSame(Wandering.INSTANCE, Wandering.INSTANCE.update(unemployed, world(0.0, NO_SHOPS)));
  }

  @Test
  void goesShoppingWhenAShopIsPicked() {
    OpenLocation shop = new OpenLocation("Shop", 300, 0, 50, 30, 1.0, random);
    Person unemployed = new Person(0, 0, HealthState.Susceptible, 0, null, null);
    Activity next = Wandering.INSTANCE.update(unemployed, world(0.0, (x, y, r) -> shop));
    assertTrue(next instanceof Commuting);
  }

  @Test
  void commuterArrivesAndStaysAtWork() {
    Person person = workerAtHome();
    World world = world(0.0, NO_SHOPS);
    Activity next = runUntilChange(new Commuting(office, world.getRandom(), SPEED), person, world);
    assertTrue(next instanceof Staying);
    // FixedRandom(0) gives the centre of the office as the random spot
    assertEquals(1000, person.getX());
    assertEquals(0, person.getY());
  }

  @Test
  void someoneWithoutAccessTurnsBackAtTheDoor() {
    ClosedLocation otherOffice = new ClosedLocation("Other", 500, 0, 50, 6, random);
    Person person = workerAtHome();
    World world = world(0.0, NO_SHOPS);
    Activity next =
        runUntilChange(new Commuting(otherOffice, world.getRandom(), SPEED), person, world);
    assertTrue(next instanceof Returning);
  }

  @Test
  void stayingEndsAfterTheStayTime() {
    Person person = workerAtHome();
    World world = world(0.0, NO_SHOPS);
    Activity activity = new Staying(office, 3);
    activity = activity.update(person, world);
    assertTrue(activity instanceof Staying);
    activity = activity.update(person, world);
    assertTrue(activity instanceof Staying);
    activity = activity.update(person, world);
    assertTrue(activity instanceof Returning, "should head home after 3 ticks");
  }

  @Test
  void returningEndsAtHomeAndStartsWandering() {
    Person person = workerAtHome();
    person.move((x, y) -> new Point(2000, 1500)); // somewhere away from home
    World world = world(0.0, NO_SHOPS);
    Activity next = runUntilChange(Returning.from(person, SPEED), person, world);
    assertSame(Wandering.INSTANCE, next);
    assertEquals(new Point(0, 0), new Point(person.getX(), person.getY()));
  }

  @Test
  void fullWorkdayEndsBackAtHome() {
    Person person = workerAtHome();
    World world = world(0.0, NO_SHOPS);
    Activity activity = Wandering.INSTANCE.update(person, world); // leaves for work
    activity = runUntilChange(activity, person, world); // arrives
    assertTrue(activity instanceof Staying);
    activity = runUntilChange(activity, person, world); // work is over
    assertTrue(activity instanceof Returning);
    activity = runUntilChange(activity, person, world); // home again
    assertSame(Wandering.INSTANCE, activity);
    assertEquals(new Point(0, 0), new Point(person.getX(), person.getY()));
  }

  @Test
  void personUpdateUsesTheCurrentActivity() {
    Person person = workerAtHome();
    World world = world(0.0, NO_SHOPS);
    person.update(world); // wandering: decides to go to work
    person.update(world); // commuting: first step towards the office
    assertEquals(SPEED, person.getX());
  }
}
