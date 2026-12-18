package oopp.project.epedemic_simulation.model.movement;

import java.awt.*;

/**
 * Decides where a person moves next (a Strategy). Implemented by {@link RandomWalk} and {@link
 * TargetedMovement}.
 */
public interface Movement {
  /**
   * Gets the next position based on what position the object has now
   *
   * @param x the x-coordinate of the person in world units (dm)
   * @param y the y-coordinate of the person in world units (dm)
   * @return a {@link Point} with the {@code (x,y)} coordinates in world units (dm)
   */
  Point nextPosition(int x, int y);
}
