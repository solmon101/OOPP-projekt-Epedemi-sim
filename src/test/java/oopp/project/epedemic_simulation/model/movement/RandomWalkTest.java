package oopp.project.epedemic_simulation.model.movement;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Point;
import java.util.Random;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import org.junit.jupiter.api.Test;

class RandomWalkTest {

  @Test
  void stepsAreNeverLongerThanMaxStep() {
    RandomWalk walk =
        new RandomWalk(50, new Random(1), new Bounds(-10_000, 10_000, -10_000, 10_000));
    int x = 0;
    int y = 0;
    for (int i = 0; i < 5000; i++) {
      Point next = walk.nextPosition(x, y);
      // +1 for rounding to whole dm
      assertTrue(Math.hypot(next.x - x, next.y - y) <= 51, "step too long");
      x = next.x;
      y = next.y;
    }
  }

  @Test
  void neverLeavesTheArea() {
    Bounds area = new Bounds(0, 100, 0, 100);
    RandomWalk walk = new RandomWalk(40, new Random(2), area);
    int x = 50;
    int y = 50;
    for (int i = 0; i < 10_000; i++) {
      Point next = walk.nextPosition(x, y);
      assertTrue(area.contains(next.x, next.y), "left the area at " + next);
      x = next.x;
      y = next.y;
    }
  }

  @Test
  void actuallyMoves() {
    RandomWalk walk = new RandomWalk(50, new Random(3), new Bounds(0, 1000, 0, 1000));
    Point p = new Point(500, 500);
    for (int i = 0; i < 20; i++) {
      p = walk.nextPosition(p.x, p.y);
    }
    assertFalse(p.x == 500 && p.y == 500, "did not move in 20 steps");
  }

  @Test
  void staysPutWhenNoStepStaysInside() {
    // Standing far outside the area: every step is rejected
    RandomWalk walk = new RandomWalk(5, new Random(4), new Bounds(1000, 2000, 1000, 2000));
    assertEquals(new Point(0, 0), walk.nextPosition(0, 0));
  }
}
