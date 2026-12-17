package oopp.project.epedemic_simulation.model.movement;

import java.awt.*;
import java.util.Random;
import oopp.project.epedemic_simulation.model.geometry.Area;

/**
 * A movement strategy. An object with this as its movement will be moving randomly with a base speed +- a random amount
 */
public class RandomWalk implements Movement {
  private final int maxStep;
  private final Area bounds;
  private final Random random;

  private static final int MAX_TRIES = 5;

  /**
   * Initiates all parameters needed
   * @param ms the speed in meters/second the person should move
   * @param rand the {@link Random} object to calculate the random pickings
   * @param bounds the bounds so the object does not travel outside tha area
   */
  public RandomWalk(int ms, Random rand, Area bounds) {
    this.maxStep = ms;
    this.random = rand;
    this.bounds = bounds;
  }

  @Override
  public Point nextPosition(int x, int y) {
    for (int i = 0; i < MAX_TRIES; i++) {
      double distance = random.nextDouble() * maxStep;
      double angle = random.nextDouble() * 2 * Math.PI;
      int nx = x + (int) Math.round(Math.cos(angle) * distance);
      int ny = y + (int) Math.round(Math.sin(angle) * distance);
      if (bounds.contains(nx, ny)) {
        return new Point(nx, ny);
      }
    }
    return new Point(x, y);
  }
}
