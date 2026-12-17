package oopp.project.epedemic_simulation.model.movement;

import java.awt.*;

/**
 * A movement strategy. An object with this strategy moves to a target position {@code (x,y)} with a
 * set speed. Moves the shortest path from position to target
 */
public class TargetedMovement implements Movement {
  private static final int DEFAULT_SPEED = 5;

  private final int targetX;
  private final int targetY;
  private final int speed;

  /**
   * Initiates the parameters
   *
   * @param x the x-coordinate of the person in world units (dm)
   * @param y the y-coordinate of the person in world units (dm)
   * @param speed the speed to move (dm/tick)
   */
  public TargetedMovement(int x, int y, int speed) {
    this.targetX = x;
    this.targetY = y;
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
    return new Point(
        x + (int) Math.round(dx / distance * speed), y + (int) Math.round(dy / distance * speed));
  }

  /**
   * Determines if the object ha arrived to the target
   *
   * @param x the x-coordinate of the person in world units (dm)
   * @param y the y-coordinate of the person in world units (dm)
   * @return {@code true} if the object has arrived, {@code false} otherwise
   */
  public boolean hasArrived(int x, int y) {
    return (x == targetX && y == targetY);
  }
}
