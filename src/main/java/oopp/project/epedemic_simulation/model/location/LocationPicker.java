package oopp.project.epedemic_simulation.model.location;

import java.util.Random;

/**
 * Interface to help with {@link oopp.project.epedemic_simulation.model.person.Wandering} class to
 * determine what {@link OpenLocation} to pick
 */
public interface LocationPicker {
  /**
   * Based on the position of a person, pick a nearby {@link OpenLocation} (or none)
   *
   * @param x the x-coordinate of the person in world units (dm)
   * @param y the y-coordinate of the person in world units (dm)
   * @param random the random object for random pickings
   * @return the {@link OpenLocation}, can return null if no nerby position was picked
   */
  OpenLocation pickNerbyOpen(int x, int y, Random random);
}
