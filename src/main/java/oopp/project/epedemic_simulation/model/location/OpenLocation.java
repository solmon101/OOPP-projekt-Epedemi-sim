package oopp.project.epedemic_simulation.model.location;

import java.util.Random;

/** A location anyone may enter, such as a shop */
public class OpenLocation extends AbstractLocation {

  private final double acctractivness;

  /**
   * Creates a shop
   *
   * @param name the name of the location
   * @param x the x-coordinate of the location's center in world units (dm)
   * @param y the y-coordinate of the location's center in world units (dm)
   * @param radius the radius of the location in world units (dm)
   * @param stayTime how long a person is to stay (ticks)
   * @param attractiveness a relative weight: a shop with 3 is picked 3 times as often as one with 1
   *     at the same distance; must be >= 0
   * @param random the {@link Random} object to base all the random pickings with
   * @throws IllegalArgumentException if attractiveness is negative
   */
  public OpenLocation(
      String name, int x, int y, int radius, int stayTime, double attractiveness, Random random) {
    super(name, x, y, radius, stayTime, random);
    if (attractiveness < 0) {
      throw new IllegalArgumentException("Attractiveness must not be negative");
    }
    this.acctractivness = attractiveness;
  }

  @Override
  public boolean canEnter(Guest guest) {
    return true;
  }

  /**
   * @return the shop's relative attractiveness, >= 0
   */
  public double getAttractiveness() {
    return acctractivness;
  }
}
