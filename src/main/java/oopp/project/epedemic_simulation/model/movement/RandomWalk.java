package oopp.project.epedemic_simulation.model.movement;

import java.awt.*;
import java.util.Random;
import oopp.project.epedemic_simulation.model.geometry.Area;

/**
 * Moves in steps of random length (0 to maxStep) in a random direction, without leaving the area.
 * If no step stays inside after 5 tries, the person stays put. Holds no per-person state, so one
 * instance can be shared
 */
public class RandomWalk implements Movement {
  private final int maxStep;
  private final Area bounds;
  private final Random random;

  // Give up and stay put, e.g. in a narrow corner
  private static final int MAX_TRIES = 5;

  /**
   * Creates a random walk inside an area
   *
   * @param maxStep the longest step in one tick, in dm
   * @param random the {@link Random} object to calculate the random pickings
   * @param bounds the bounds so the object does not travel outside the area
   */
  public RandomWalk(int maxStep, Random random, Area bounds) {
    this.maxStep = maxStep;
    this.random = random;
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
