package oopp.project.epedemic_simulation.model.location;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Point;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Tests the shared behaviour in AbstractLocation through its two subclasses. */
class LocationTest {

  private final Random random = new Random(1);

  /** A guest with a given workplace, standing in for a Person. */
  private static Guest guestWorkingAt(ClosedLocation workplace) {
    return () -> workplace;
  }

  @Test
  void closedLocationOnlyLetsInItsOwnWorkers() {
    ClosedLocation office = new ClosedLocation("Office", 0, 0, 100, 480, random);
    ClosedLocation school = new ClosedLocation("School", 500, 0, 100, 480, random);
    assertTrue(office.canEnter(guestWorkingAt(office)));
    assertFalse(office.canEnter(guestWorkingAt(school)));
    assertFalse(office.canEnter(guestWorkingAt(null)), "someone without a job may not enter");
  }

  @Test
  void openLocationLetsEveryoneIn() {
    OpenLocation shop = new OpenLocation("Shop", 0, 0, 100, 30, 1.0, random);
    ClosedLocation office = new ClosedLocation("Office", 0, 0, 100, 480, random);
    assertTrue(shop.canEnter(guestWorkingAt(office)));
    assertTrue(shop.canEnter(guestWorkingAt(null)));
  }

  @Test
  void openLocationRejectsNegativeAttractiveness() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new OpenLocation("Shop", 0, 0, 100, 30, -0.1, random));
  }

  @Test
  void keepsItsValues() {
    OpenLocation shop = new OpenLocation("Shop", 12, 34, 56, 30, 1.5, random);
    assertEquals("Shop", shop.getName());
    assertEquals(12, shop.getX());
    assertEquals(34, shop.getY());
    assertEquals(56, shop.getRadius());
    assertEquals(1.5, shop.getAttractiveness(), 0);
  }

  @Test
  void randomSpotsAreInsideTheCircle() {
    ClosedLocation office = new ClosedLocation("Office", 1000, 2000, 300, 480, random);
    for (int i = 0; i < 5000; i++) {
      Point p = office.randomSpot(random);
      // +1 for rounding to whole dm
      assertTrue(Math.hypot(p.x - 1000, p.y - 2000) <= 301, "spot outside: " + p);
    }
  }

  @Test
  void stayTimeVariesByAtMostAQuarter() {
    ClosedLocation office = new ClosedLocation("Office", 0, 0, 100, 480, random);
    int min = Integer.MAX_VALUE;
    int max = Integer.MIN_VALUE;
    for (int i = 0; i < 5000; i++) {
      int stay = office.getStayTime(random);
      min = Math.min(min, stay);
      max = Math.max(max, stay);
    }
    assertEquals(360, min);
    assertEquals(600, max);
  }

  @Test
  void stayTimeZeroIsAllowed() {
    ClosedLocation office = new ClosedLocation("Office", 0, 0, 100, 0, random);
    assertEquals(0, office.getStayTime(random));
  }

  @Test
  void interiorMovementStaysNearTheLocation() {
    ClosedLocation office = new ClosedLocation("Office", 0, 0, 300, 480, random);
    Point p = new Point(0, 0);
    for (int i = 0; i < 5000; i++) {
      p = office.getInteriorMovement().nextPosition(p.x, p.y);
      // Interior walks are limited to the square around the circle
      assertTrue(Math.abs(p.x) <= 300 && Math.abs(p.y) <= 300, "walked out to " + p);
    }
  }
}
