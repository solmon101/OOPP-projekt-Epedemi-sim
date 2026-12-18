package oopp.project.epedemic_simulation.model.region;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.location.CentralLocation;
import oopp.project.epedemic_simulation.model.location.ClosedLocation;
import oopp.project.epedemic_simulation.model.location.OpenLocation;
import org.junit.jupiter.api.Test;

class LocationPlannerTest {

  private final Random random = new Random(1);

  /** 2 km × 1 km = 2 km² (10 000 dm = 1 km). */
  private final District twoKm2 = new District("Big", new Bounds(0, 20_000, 0, 10_000));

  /** 100 m × 100 m = 0.01 km². */
  private final District tiny = new District("Tiny", new Bounds(30_000, 31_000, 0, 1_000));

  private static List<CentralLocation> locationsIn(District district) {
    List<CentralLocation> list = new ArrayList<>();
    district.forEachLocation(list::add);
    return list;
  }

  private static long count(List<CentralLocation> list, Class<?> type) {
    return list.stream().filter(type::isInstance).count();
  }

  @Test
  void numberOfLocationsFollowsTheArea() {
    new LocationPlanner(1.5, 2.0, 300, random, 480, 30).plan(twoKm2);
    List<CentralLocation> locations = locationsIn(twoKm2);
    assertEquals(3, count(locations, ClosedLocation.class), "1.5 per km² × 2 km²");
    assertEquals(4, count(locations, OpenLocation.class), "2 per km² × 2 km²");
  }

  @Test
  void everyDistrictGetsAtLeastOneOfEach() {
    new LocationPlanner(1.0, 1.0, 300, random, 480, 30).plan(tiny);
    List<CentralLocation> locations = locationsIn(tiny);
    assertEquals(1, count(locations, ClosedLocation.class));
    assertEquals(1, count(locations, OpenLocation.class));
  }

  @Test
  void plansEveryDistrictInACity() {
    CompositeRegion city = new CompositeRegion("City", List.of(twoKm2, tiny));
    new LocationPlanner(1.0, 1.0, 300, random, 480, 30).plan(city);
    assertFalse(locationsIn(twoKm2).isEmpty());
    assertFalse(locationsIn(tiny).isEmpty());
  }

  @Test
  void locationsLieInsideTheirDistrict() {
    new LocationPlanner(5, 5, 300, random, 480, 30).plan(twoKm2);
    for (CentralLocation location : locationsIn(twoKm2)) {
      assertTrue(twoKm2.contains(location.getX(), location.getY()), location.getName());
      assertEquals(300, location.getRadius());
    }
  }

  @Test
  void locationsAreNamedAfterTheirDistrict() {
    new LocationPlanner(1, 1, 300, random, 480, 30).plan(tiny);
    List<String> names = locationsIn(tiny).stream().map(CentralLocation::getName).toList();
    assertTrue(names.contains("Workplace Tiny 1"), names.toString());
    assertTrue(names.contains("Store Tiny 1"), names.toString());
  }

  @Test
  void shopsGetAttractivenessBetweenHalfAndOneAndAHalf() {
    new LocationPlanner(0, 20, 300, random, 480, 30).plan(twoKm2);
    for (CentralLocation location : locationsIn(twoKm2)) {
      if (location instanceof OpenLocation shop) {
        assertTrue(shop.getAttractiveness() >= 0.5 && shop.getAttractiveness() < 1.5);
      }
    }
  }

  @Test
  void planningTwiceAddsASecondSet() {
    LocationPlanner planner = new LocationPlanner(1, 1, 300, random, 480, 30);
    planner.plan(tiny);
    planner.plan(tiny);
    assertEquals(4, locationsIn(tiny).size());
  }

  @Test
  void rejectsBadSettings() {
    assertThrows(
        IllegalArgumentException.class, () -> new LocationPlanner(-1, 1, 300, random, 480, 30));
    assertThrows(
        IllegalArgumentException.class, () -> new LocationPlanner(1, 1, 0, random, 480, 30));
    assertThrows(
        IllegalArgumentException.class, () -> new LocationPlanner(1, 1, 300, random, -1, 30));
    assertThrows(NullPointerException.class, () -> new LocationPlanner(1, 1, 300, null, 480, 30));
  }
}
