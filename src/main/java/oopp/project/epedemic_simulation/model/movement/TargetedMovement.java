package oopp.project.epedemic_simulation.model.movement;

import java.awt.*;

/**
 * A movement strategy. An object with this strategy moves to a target position {@code (x,y)} with a
 * set speed. Moves the shortest path from position to target
 */
public class TargetedMovement implements Movement {
  private final int targetX;
  private final int targetY;
  private final int speed;

  /**
   * Initiates the parameters
   *
   * @param x the x-coordinate of the target in world units (dm)
   * @param y the y-coordinate of the target in world units (dm)
   * @param speed the speed to move (dm/tick) must be greater than 0
   * @throws IllegalArgumentException if speed is less or equal to 0
   */
  public TargetedMovement(int x, int y, int speed) {
    this.targetX = x;
    this.targetY = y;
    if (speed <= 0) {
      throw new IllegalArgumentException("Speed must be greater than 0");
    }
    this.speed = speed;
  }

  @Override
  public Point nextPosition(int x, int y) {
    int dx = targetX - x;
    int dy = targetY - y;
    double distance = Math.hypot(dx, dy);
    if (distance <= speed) {
      return new Point(targetX, targetY);
    }
    // If the object is close enough, land exactly on the target, so hasArrived becomes true
    return new Point(
        x + (int) Math.round(dx / distance * speed), y + (int) Math.round(dy / distance * speed));
  }

  /**
   * Determines if the object has arrived to the target
   *
   * @param x the x-coordinate of the person in world units (dm)
   * @param y the y-coordinate of the person in world units (dm)
   * @return {@code true} if the object has arrived, {@code false} otherwise
   */
  public boolean hasArrived(int x, int y) {
    return (x == targetX && y == targetY);
  }
}
