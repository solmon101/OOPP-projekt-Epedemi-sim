package oopp.project.epedemic_simulation.model.region;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import org.junit.jupiter.api.Test;

class CompositeRegionTest {

  // Two districts side by side: the big one has 4 times the area of the small one
  private final District small = new District("Small", new Bounds(0, 100, 0, 100));
  private final District big = new District("Big", new Bounds(101, 301, 0, 200));
  private final CompositeRegion city = new CompositeRegion("City", List.of(small, big));

  @Test
  void rejectsEmptyListAndNullName() {
    assertThrows(IllegalArgumentException.class, () -> new CompositeRegion("Empty", List.of()));
    assertThrows(NullPointerException.class, () -> new CompositeRegion(null, List.of(small)));
  }

  @Test
  void copiesTheListOfChildren() {
    List<Region> children = new ArrayList<>(List.of(small));
    CompositeRegion region = new CompositeRegion("Copy", children);
    children.add(big);
    List<District> seen = new ArrayList<>();
    region.forEachDistrict(seen::add);
    assertEquals(List.of(small), seen, "adding to the original list changed the region");
  }

  @Test
  void findsTheRightDistrict() {
    assertSame(small, city.findDistrictAt(50, 50));
    assertSame(big, city.findDistrictAt(200, 150));
    assertNull(city.findDistrictAt(50, 150), "above the small district, outside both");
    assertNull(city.findDistrictAt(5000, 5000));
  }

  @Test
  void containsMatchesFindDistrictAt() {
    assertTrue(city.contains(50, 50));
    assertTrue(city.contains(250, 150));
    assertFalse(city.contains(50, 150));
  }

  @Test
  void boundingBoxCoversAllChildren() {
    Bounds box = city.getBoundingBox();
    assertEquals(0, box.getMinX());
    assertEquals(301, box.getMaxX());
    assertEquals(0, box.getMinY());
    assertEquals(200, box.getMaxY());
  }

  @Test
  void areaIsTheSumOfTheChildren() {
    assertEquals(small.getArea() + big.getArea(), city.getArea(), 1e-6);
  }

  @Test
  void randomPointsAreWeightedByArea() {
    Random random = new Random(1);
    int inBig = 0;
    for (int i = 0; i < 10_000; i++) {
      int[] p = city.randomPoint(random);
      assertTrue(city.contains(p[0], p[1]), "random point outside the city");
      if (big.contains(p[0], p[1])) inBig++;
    }
    assertEquals(0.8, inBig / 10_000.0, 0.03);
  }

  @Test
  void forEachDistrictReachesEveryLevel() {
    District third = new District("Third", new Bounds(400, 500, 0, 100));
    CompositeRegion county = new CompositeRegion("County", List.of(city, third));
    List<String> names = new ArrayList<>();
    county.forEachDistrict(d -> names.add(d.getName()));
    assertEquals(List.of("Small", "Big", "Third"), names);
    assertSame(third, county.findDistrictAt(450, 50));
    assertSame(small, county.findDistrictAt(50, 50));
  }

  @Test
  void reportsTheRingsOfAllChildren() {
    int[] rings = {0};
    city.forEachRing((xs, ys) -> rings[0]++);
    assertEquals(2, rings[0]);
  }

  @Test
  void labelPointIsTheCentreOfTheBoundingBox() {
    assertArrayEquals(new int[] {150, 100}, city.getLabelPoint());
  }
}
