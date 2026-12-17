package oopp.project.epedemic_simulation.model.geometry;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class PolygonAreaTest {

  /** A ring of corners given as x1, y1, x2, y2, ... */
  private static List<double[]> ring(double... coords) {
    List<double[]> ring = new ArrayList<>();
    for (int i = 0; i < coords.length; i += 2) {
      ring.add(new double[] {coords[i], coords[i + 1]});
    }
    return ring;
  }

  private static List<double[]> square(double x0, double y0, double size) {
    return ring(x0, y0, x0 + size, y0, x0 + size, y0 + size, x0, y0 + size);
  }

  @Test
  void squareContainsItsInsideButNotOutside() {
    PolygonArea area = new PolygonArea(List.of(square(0, 0, 1000)));
    assertTrue(area.contains(500, 500));
    assertTrue(area.contains(1, 1));
    assertFalse(area.contains(-1, 500));
    assertFalse(area.contains(500, 1001));
    assertFalse(area.contains(50_000, 50_000));
  }

  @Test
  void holeIsNotInside() {
    // A lake in the middle: the even-odd rule makes the inner ring a hole
    PolygonArea area = new PolygonArea(List.of(square(0, 0, 1000), square(400, 400, 200)));
    assertTrue(area.contains(100, 100));
    assertFalse(area.contains(500, 500), "the lake should not be inside");
    assertTrue(area.contains(700, 700));
  }

  @Test
  void separatePartsAreBothInside() {
    PolygonArea area = new PolygonArea(List.of(square(0, 0, 100), square(500, 0, 100)));
    assertTrue(area.contains(50, 50));
    assertTrue(area.contains(550, 50));
    assertFalse(area.contains(300, 50), "the gap between the parts is outside");
  }

  @Test
  void gridAnswersMatchTheExactPolygon() {
    // An L-shape, so many grid cells lie on an edge
    List<double[]> shape =
        ring(0, 0, 10_000, 0, 10_000, 3_000, 3_000, 3_000, 3_000, 10_000, 0, 10_000);
    PolygonArea area = new PolygonArea(List.of(shape));

    Path2D exact = new Path2D.Double(Path2D.WIND_EVEN_ODD);
    exact.moveTo(0, 0);
    for (double[] p : shape.subList(1, shape.size())) {
      exact.lineTo(p[0], p[1]);
    }
    exact.closePath();

    Random random = new Random(7);
    for (int i = 0; i < 50_000; i++) {
      int x = random.nextInt(10_200) - 100;
      int y = random.nextInt(10_200) - 100;
      assertEquals(exact.contains(x, y), area.contains(x, y), "mismatch at " + x + ", " + y);
    }
  }

  @Test
  void randomPointsAreInside() {
    PolygonArea area = new PolygonArea(List.of(square(0, 0, 1000), square(400, 400, 200)));
    Random random = new Random(3);
    for (int i = 0; i < 2000; i++) {
      int[] p = area.randomPoint(random);
      assertTrue(area.contains(p[0], p[1]));
    }
  }

  @Test
  void boundingBoxCoversAllRings() {
    PolygonArea area = new PolygonArea(List.of(square(0, 0, 100), square(500, 200, 100)));
    Bounds box = area.getBoundingBox();
    assertEquals(0, box.getMinX());
    assertEquals(600, box.getMaxX());
    assertEquals(0, box.getMinY());
    assertEquals(300, box.getMaxY());
  }

  @Test
  void ringsAreReportedAsCopies() {
    PolygonArea area = new PolygonArea(List.of(square(0, 0, 100)));
    area.forEachRing((xs, ys) -> xs[0] = 999);
    area.forEachRing(
        (xs, ys) -> assertEquals(0, xs[0], "changing a reported ring changed the area"));
    assertTrue(area.contains(50, 50));
  }

  @Test
  void skipsRingsWithTooFewCorners() {
    PolygonArea area = new PolygonArea(List.of(ring(0, 0, 5, 5), square(0, 0, 100)));
    int[] rings = {0};
    area.forEachRing((xs, ys) -> rings[0]++);
    assertEquals(1, rings[0]);
  }

  @Test
  void rejectsNoUsableRings() {
    assertThrows(IllegalArgumentException.class, () -> new PolygonArea(List.of()));
    assertThrows(IllegalArgumentException.class, () -> new PolygonArea(List.of(ring(0, 0, 5, 5))));
  }

  @Test
  void rejectsShapeWithoutArea() {
    // Three corners on a horizontal line
    assertThrows(
        IllegalArgumentException.class, () -> new PolygonArea(List.of(ring(0, 0, 5, 0, 10, 0))));
  }
}
