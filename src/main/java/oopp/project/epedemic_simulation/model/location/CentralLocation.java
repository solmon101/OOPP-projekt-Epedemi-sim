package oopp.project.epedemic_simulation.model.location;

import java.awt.*;
import java.util.Random;
import oopp.project.epedemic_simulation.model.geometry.Positioned;
import oopp.project.epedemic_simulation.model.movement.Movement;

/**
 * A location where people gather, has a stay-time to indicate how long a person is to stay, a x and
 * y coordinate in world units (dm), a radius on how big it is (dm), as well as a name
 */
public interface CentralLocation extends Positioned {
  /**
   * @return the name of the location
   */
  String getName();

  /***
   * @return the x-coordinate in world units (dm)
   */
  int getX();

  /**
   * @return the y-coordinate in world units (dm)
   */
  int getY();

  /**
   * @return the radius of the location in world units (dm)
   */
  int getRadius();

  /**
   * Determines wheter a person can enter the location lika a store or if it is forbidden like a
   * restricted workplace
   *
   * @param guest the person to check if it can enter
   * @return true if the person is allowed, false otherwise
   */
  boolean canEnter(Guest guest);

  /**
   * @param random the random object to generate a random stay time
   * @return the time a person is to spend inside the location
   */
  int getStayTime(Random random);

  /**
   * Calculates a random spot inside the location
   *
   * @param random the random object to generate random coordinates
   * @return a {@link Point} with the coordinates {@code (x,y)} in world units (dm)
   */
  Point randomSpot(Random random);

  /**
   * @return what movement a person should have inside the location
   */
  Movement getInteriorMovement();
}
