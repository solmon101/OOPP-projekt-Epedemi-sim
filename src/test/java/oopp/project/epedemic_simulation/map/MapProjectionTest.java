package oopp.project.epedemic_simulation.map;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class MapProjectionTest {

  // A box around Göteborg, (lon, lat) in degrees
  private static final List<List<double[]>> BOX =
      List.of(
          List.of(
              new double[] {11.8, 57.6},
              new double[] {12.1, 57.6},
              new double[] {12.1, 57.8},
              new double[] {11.8, 57.8}));

  private final MapProjection projection = new MapProjection(BOX);

  @Test
  void rejectsEmptyList() {
    assertThrows(IllegalArgumentException.class, () -> new MapProjection(List.of()));
  }

  @Test
  void northWestCornerIsTheOrigin() {
    double[] origin = projection.toWorld(11.8, 57.8);
    assertEquals(0, origin[0], 1e-6);
    assertEquals(0, origin[1], 1e-6);
  }

  @Test
  void xGrowsEastAndYGrowsSouth() {
    double[] southEast = projection.toWorld(12.1, 57.6);
    assertTrue(southEast[0] > 0, "east should give a larger x");
    assertTrue(southEast[1] > 0, "south should give a larger y");
  }

  @Test
  void oneDegreeOfLatitudeIsAbout111Km() {
    double[] a = projection.toWorld(11.8, 57.8);
    double[] b = projection.toWorld(11.8, 56.8);
    // 1 km = 10 000 dm
    assertEquals(1_110_000, b[1] - a[1], 10_000);
  }

  @Test
  void longitudeShrinksWithLatitude() {
    // At about 57.7° a degree of longitude is cos(57.7°) ≈ 0.534 of a degree at the equator
    double[] a = projection.toWorld(11.8, 57.7);
    double[] b = projection.toWorld(12.8, 57.7);
    assertEquals(1_113_200 * Math.cos(Math.toRadians(57.7)), b[0] - a[0], 1_000);
  }

  @Test
  void projectsEveryPointOfEveryRing() {
    List<List<double[]>> world = projection.toWorld(BOX);
    assertEquals(1, world.size());
    assertEquals(4, world.get(0).size());
    double[] southEast = world.get(0).get(1);
    assertArrayEquals(projection.toWorld(12.1, 57.6), southEast, 1e-9);
  }

  @Test
  void sharedProjectionKeepsNeighboursApart() {
    // Two districts projected with one shared projection must not overlap
    List<double[]> west = List.of(new double[] {11.8, 57.7}, new double[] {11.9, 57.7});
    List<double[]> east = List.of(new double[] {11.9, 57.7}, new double[] {12.0, 57.7});
    MapProjection shared = new MapProjection(List.of(west, east));
    double westStart = shared.toWorld(List.of(west)).get(0).get(0)[0];
    double eastStart = shared.toWorld(List.of(east)).get(0).get(0)[0];
    assertTrue(eastStart > westStart + 1000, "east district should start east of the west one");
  }
}
