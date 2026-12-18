package oopp.project.epedemic_simulation.model.location;

import java.util.Random;

/** Chooses a shop for a person to visit. */
public interface LocationPicker {
  /**
   * Based on the position of a person, pick a nearby {@link OpenLocation} (or none)
   *
   * @param x the x-coordinate of the person in world units (dm)
   * @param y the y-coordinate of the person in world units (dm)
   * @param random the random object for random pickings
   * @return the {@link OpenLocation} or {@code null} if no shop is within reach
   */
  OpenLocation pickNearbyOpen(int x, int y, Random random);
}
