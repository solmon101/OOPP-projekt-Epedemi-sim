package oopp.project.epedemic_simulation.model.location;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Random;
import oopp.project.epedemic_simulation.model.picking.ExponentialDecay;
import org.junit.jupiter.api.Test;

class LocationsTest {

  private final Random random = new Random(1);

  private final OpenLocation nearShop = new OpenLocation("Near shop", 100, 0, 50, 30, 1.0, random);
  private final OpenLocation farShop = new OpenLocation("Far shop", 50_000, 0, 50, 30, 1.0, random);
  private final ClosedLocation nearOffice =
      new ClosedLocation("Near office", 0, 200, 50, 480, random);
  private final ClosedLocation farOffice =
      new ClosedLocation("Far office", 0, 900_000, 50, 480, random);

  private Locations locations() {
    return new Locations(
        List.of(nearShop, farShop, nearOffice, farOffice),
        new ExponentialDecay(1_000),
        new ExponentialDecay(50_000, 600_000));
  }

  @Test
  void sortsLocationsIntoOpenAndClosed() {
    int[] open = {0};
    int[] closed = {0};
    locations().forEach((name, x, y, radius, isOpen) -> (isOpen ? open : closed)[0]++);
    assertEquals(2, open[0]);
    assertEquals(2, closed[0]);
  }

  @Test
  void visitorGetsTheLocationsData() {
    locations()
        .forEach(
            (name, x, y, radius, isOpen) -> {
              if (name.equals("Near shop")) {
                assertEquals(100, x);
                assertEquals(0, y);
                assertEquals(50, radius);
                assertTrue(isOpen);
              }
            });
  }

  @Test
  void picksTheNearShopFarMoreOften() {
    Locations locations = locations();
    int near = 0;
    for (int i = 0; i < 1000; i++) {
      if (locations.pickNearbyOpen(0, 0, random) == nearShop) near++;
    }
    assertTrue(near > 990, "near shop picked " + near + " times of 1000");
  }

  @Test
  void neverPicksAWorkplaceBeyondTheMaxCommute() {
    Locations locations = locations();
    for (int i = 0; i < 1000; i++) {
      assertSame(nearOffice, locations.pickNerbyClosed(0, 0, random));
    }
  }

  @Test
  void noWorkplaceWhenAllAreTooFar() {
    Locations locations =
        new Locations(
            List.of(farOffice), new ExponentialDecay(1_000), new ExponentialDecay(50_000, 600_000));
    assertNull(locations.pickNerbyClosed(0, 0, random));
  }

  @Test
  void noShopWhenThereAreNone() {
    Locations locations =
        new Locations(
            List.of(nearOffice), new ExponentialDecay(1_000), new ExponentialDecay(1_000));
    assertNull(locations.pickNearbyOpen(0, 0, random));
  }
}
