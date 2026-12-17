package oopp.project.epedemic_simulation.model.location;

import java.awt.*;
import java.util.Random;
import oopp.project.epedemic_simulation.model.geometry.Positioned;
import oopp.project.epedemic_simulation.model.movement.Movement;

/** A place people travel to and stay at for a while, such as a workplace or a shop */
public interface CentralLocation extends Positioned {
  /**
   * @return the name of the location
   */
  String getName();

  @Override
  int getX();

  @Override
  int getY();

  /**
   * @return the radius of the location in world units (dm)
   */
  int getRadius();

  /**
   * Determines whether a person can enter the location e.g. a store or if it is forbidden like a
   * restricted workplace
   *
   * @param guest the person to check if it can enter
   * @return true if the person is allowed, false otherwise
   */
  boolean canEnter(Guest guest);

  /**
   * Returns how long a person stays this visit, in ticks: varies around the typical stay time.
   *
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
   * Returns how people move while inside. Shared by everyone at the location.
   *
   * @return the movement
   */
  Movement getInteriorMovement();
}
