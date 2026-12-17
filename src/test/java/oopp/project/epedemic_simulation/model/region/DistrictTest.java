package oopp.project.epedemic_simulation.model.region;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.geometry.PolygonArea;
import oopp.project.epedemic_simulation.model.location.CentralLocation;
import oopp.project.epedemic_simulation.model.location.OpenLocation;
import org.junit.jupiter.api.Test;

class DistrictTest {

  @Test
  void rejectsNullArguments() {
    assertThrows(NullPointerException.class, () -> new District(null, new Bounds(0, 10, 0, 10)));
    assertThrows(NullPointerException.class, () -> new District("A", null));
  }

  @Test
  void areaOfSquareIsAboutRight() {
    District district = new District("Square", new Bounds(0, 1000, 0, 1000));
    // Monte Carlo estimate: about 1 % error
    assertEquals(1_000_000, district.getArea(), 20_000);
  }

  @Test
  void areaIgnoresAHole() {
    // 1000 × 1000 with a 500 × 500 lake: 750 000 dm² of land
    List<double[]> outer = List.of(d(0, 0), d(1000, 0), d(1000, 1000), d(0, 1000));
    List<double[]> lake = List.of(d(250, 250), d(750, 250), d(750, 750), d(250, 750));
    District district = new District("Lake", new PolygonArea(List.of(outer, lake)));
    assertEquals(750_000, district.getArea(), 20_000);
  }

  @Test
  void areaInSquareKilometres() {
    // 10 000 dm = 1 km
    District district = new District("1 km²", new Bounds(0, 10_000, 0, 10_000));
    assertEquals(1.0, district.getAreaKm2(), 0.02);
  }

  @Test
  void sameBoundaryGivesSameArea() {
    double first = new District("A", new Bounds(0, 777, 0, 333)).getArea();
    double second = new District("B", new Bounds(0, 777, 0, 333)).getArea();
    assertEquals(first, second, 0, "the fixed seed should make the estimate repeatable");
  }

  @Test
  void labelPointOfSquareIsNearTheCentre() {
    int[] label = new District("Square", new Bounds(0, 1000, 0, 1000)).getLabelPoint();
    assertEquals(500, label[0], 20);
    assertEquals(500, label[1], 20);
  }

  @Test
  void labelPointOfUShapeIsInside() {
    // A U: the average of the points lies in the empty middle
    List<double[]> u =
        List.of(
            d(0, 0),
            d(1000, 0),
            d(1000, 1000),
            d(800, 1000),
            d(800, 200),
            d(200, 200),
            d(200, 1000),
            d(0, 1000));
    PolygonArea shape = new PolygonArea(List.of(u));
    int[] label = new District("U", shape).getLabelPoint();
    assertTrue(shape.contains(label[0], label[1]), "label point outside the U");
  }

  @Test
  void labelPointIsACopy() {
    District district = new District("Square", new Bounds(0, 1000, 0, 1000));
    district.getLabelPoint()[0] = -999;
    assertNotEquals(-999, district.getLabelPoint()[0], "changing the copy changed the district");
  }

  @Test
  void findsItselfOnlyInside() {
    District district = new District("A", new Bounds(0, 100, 0, 100));
    assertSame(district, district.findDistrictAt(50, 50));
    assertNull(district.findDistrictAt(500, 500));
  }

  @Test
  void forEachDistrictGivesOnlyItself() {
    District district = new District("A", new Bounds(0, 100, 0, 100));
    List<District> seen = new ArrayList<>();
    district.forEachDistrict(seen::add);
    assertEquals(List.of(district), seen);
  }

  @Test
  void delegatesTheAreaMethodsToItsBoundary() {
    Bounds boundary = new Bounds(0, 100, 0, 100);
    District district = new District("A", boundary);
    assertSame(boundary, district.getBoundingBox());
    assertTrue(district.contains(100, 100));
    int[] rings = {0};
    district.forEachRing((xs, ys) -> rings[0]++);
    assertEquals(1, rings[0]);
    int[] p = district.randomPoint(new Random(1));
    assertTrue(boundary.contains(p[0], p[1]));
  }

  @Test
  void keepsLocationsInTheOrderAdded() {
    Random random = new Random(1);
    District district = new District("A", new Bounds(0, 1000, 0, 1000));
    OpenLocation first = new OpenLocation("First", 10, 10, 5, 30, 1, random);
    OpenLocation second = new OpenLocation("Second", 20, 20, 5, 30, 1, random);
    district.addLocation(first);
    district.addLocation(second);
    List<CentralLocation> seen = new ArrayList<>();
    district.forEachLocation(seen::add);
    assertEquals(List.of(first, second), seen);
  }

  private static double[] d(double x, double y) {
    return new double[] {x, y};
  }
}
