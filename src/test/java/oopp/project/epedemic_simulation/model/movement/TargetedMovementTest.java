package oopp.project.epedemic_simulation.model.movement;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Point;
import org.junit.jupiter.api.Test;

class TargetedMovementTest {

  @Test
  void rejectsSpeedZeroOrLess() {
    assertThrows(IllegalArgumentException.class, () -> new TargetedMovement(0, 0, 0));
    assertThrows(IllegalArgumentException.class, () -> new TargetedMovement(0, 0, -5));
  }

  @Test
  void eachStepIsAboutSpeedLong() {
    TargetedMovement path = new TargetedMovement(1000, 0, 10);
    Point next = path.nextPosition(0, 0);
    assertEquals(10, next.x);
    assertEquals(0, next.y);
  }

  @Test
  void landsExactlyOnTargetWhenClose() {
    TargetedMovement path = new TargetedMovement(5, 5, 100);
    Point next = path.nextPosition(0, 0);
    assertEquals(new Point(5, 5), next);
    assertTrue(path.hasArrived(next.x, next.y));
  }

  @Test
  void reachesTargetWithoutOvershooting() {
    TargetedMovement path = new TargetedMovement(-317, 842, 7);
    int x = 0;
    int y = 0;
    double startDistance = Math.hypot(-317, 842);
    int steps = 0;
    while (!path.hasArrived(x, y)) {
      Point next = path.nextPosition(x, y);
      // Never further away than before
      assertTrue(
          Math.hypot(-317 - next.x, 842 - next.y) < Math.hypot(-317 - x, 842 - y),
          "a step moved away from the target");
      x = next.x;
      y = next.y;
      steps++;
      assertTrue(steps < 1000, "never arrived");
    }
    // Rounding to whole dm makes each step 6–8 dm long instead of exactly 7
    assertTrue(steps >= startDistance / 8 && steps <= startDistance / 6 + 1, "steps: " + steps);
  }

  @Test
  void worksOverCityDistancesWithoutOverflow() {
    // 300 km apart: dx * dx does not fit in an int
    TargetedMovement path = new TargetedMovement(3_000_000, 3_000_000, 4_000);
    Point next = path.nextPosition(0, 0);
    assertTrue(next.x > 0 && next.y > 0, "moved the wrong way: " + next);
    assertEquals(4_000, Math.hypot(next.x, next.y), 2);
  }

  @Test
  void hasArrivedOnlyAtTheTarget() {
    TargetedMovement path = new TargetedMovement(10, 20, 5);
    assertTrue(path.hasArrived(10, 20));
    assertFalse(path.hasArrived(10, 21));
  }
}
