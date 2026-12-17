package oopp.project.epedemic_simulation.model.movement;

import java.awt.*;

/**
 * An interface for a strategy pattern. It is passed to for example {@link
 * oopp.project.epedemic_simulation.model.location.CentralLocation} to determine the movement a
 * person should have inside
 */
public interface Movement {
  /**
   * gets the next position based on what position the object has now
   *
   * @param x the x-coordinate of the person in world units (dm)
   * @param y the y-coordinate of the person in world units (dm)
   * @return a {@link Point} with the {@code (x,y)} coordinates in world units (dm)
   */
  public Point nextPosition(int x, int y);
}
