package oopp.project.epedemic_simulation.model.geometry;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Random;
import org.junit.jupiter.api.Test;

class BoundsTest {

  @Test
  void rejectsMinGreaterThanMax() {
    assertThrows(IllegalArgumentException.class, () -> new Bounds(10, 0, 0, 10));
    assertThrows(IllegalArgumentException.class, () -> new Bounds(0, 10, 10, 0));
  }

  @Test
  void allowsZeroSizedBox() {
    Bounds point = new Bounds(5, 5, 7, 7);
    assertEquals(0, point.getWidth());
    assertEquals(0, point.getHeight());
    assertTrue(point.contains(5, 7));
  }

  @Test
  void widthAndHeightAreMaxMinusMin() {
    Bounds box = new Bounds(-10, 30, 5, 25);
    assertEquals(40, box.getWidth());
    assertEquals(20, box.getHeight());
  }

  @Test
  void edgesAreInside() {
    Bounds box = new Bounds(0, 10, 0, 20);
    assertTrue(box.contains(0, 0));
    assertTrue(box.contains(10, 20));
    assertTrue(box.contains(5, 10));
    assertFalse(box.contains(-1, 5));
    assertFalse(box.contains(11, 5));
    assertFalse(box.contains(5, 21));
  }

  @Test
  void randomPointsAreInsideAndReachBothEdges() {
    Bounds box = new Bounds(0, 3, 0, 3);
    Random random = new Random(1);
    boolean sawMin = false;
    boolean sawMax = false;
    for (int i = 0; i < 1000; i++) {
      int[] p = box.randomPoint(random);
      assertTrue(box.contains(p[0], p[1]), "point outside the box");
      sawMin |= p[0] == 0;
      sawMax |= p[0] == 3;
    }
    assertTrue(sawMin && sawMax, "both edges should be possible, since they are inside");
  }

  @Test
  void boundingBoxIsItself() {
    Bounds box = new Bounds(0, 10, 0, 10);
    assertSame(box, box.getBoundingBox());
  }

  @Test
  void reportsFourCornersAsOneRing() {
    Bounds box = new Bounds(1, 4, 2, 8);
    int[] rings = {0};
    box.forEachRing(
        (xs, ys) -> {
          rings[0]++;
          assertArrayEquals(new int[] {1, 4, 4, 1}, xs);
          assertArrayEquals(new int[] {2, 2, 8, 8}, ys);
        });
    assertEquals(1, rings[0]);
  }
}
