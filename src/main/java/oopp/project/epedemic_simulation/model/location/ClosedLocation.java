package oopp.project.epedemic_simulation.model.location;

import java.util.Random;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.movement.RandomWalk;

/**
 * A {@link CentralLocation} that is closed for persons without access to it, like a workplace or
 * school
 */
public class ClosedLocation extends AbstractLocation {

  /**
   * Stores all instance variables, calculates the speed to move inside the location based on its
   * size , and creates a {@link Bounds} object that stretches over the location
   *
   * @param name the name of the location
   * @param x the x-coordinate of the location in world units (dm)
   * @param y the y-coordinate of the location in world units (dm)
   * @param radius the radius of the location in world units (dm)
   * @param stayTime how long a person is to stay inside the location (minutes)
   * @param ranodm the {@link Random} object to give the {@link RandomWalk} object
   */
  public ClosedLocation(String name, int x, int y, int radius, int stayTime, Random ranodm) {
    super(name, x, y, radius, stayTime, ranodm);
  }

  @Override
  public boolean canEnter(Guest guest) {
    return guest.getWorkplace() == this; // Checks if the person has access to this location
  }
}
