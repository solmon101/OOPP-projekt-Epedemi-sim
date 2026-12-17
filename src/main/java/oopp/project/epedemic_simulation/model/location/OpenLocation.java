package oopp.project.epedemic_simulation.model.location;

import java.util.Random;

/**
 * A {@link CentralLocation} that only people with access can enter, such as a workplace
 */
public class OpenLocation extends AbstractLocation {

  private final double acctractivness;

  /**
   * Passes parameters to {@link AbstractLocation} to initialize them and also stores how attractive the location is
   * the higher, the more people gathers inside it
   * @param name the name of the location
   * @param x the x-coordinate of the person in world units (dm)
   * @param y the y-coordinate of the person in world units (dm)
   * @param radius the radius of the location in world units (dm)
   * @param stayTime how long a person is to stay (minutes
   * @param acctractivness a scaled factor to determine what locations should gather more people, 3 times higher value
   *                       means it will be 3 times more attractive
   * @param random the {@link Random} object to base all the random pickings with
   */
  public OpenLocation(
      String name, int x, int y, int radius, int stayTime, double acctractivness, Random random) {
    super(name, x, y, radius, stayTime, random);
    this.acctractivness = acctractivness;
  }

  @Override
  public boolean canEnter(Guest guest) {
    return true;
  }

  public double getAcctractivness() {
    return acctractivness;
  }
}
