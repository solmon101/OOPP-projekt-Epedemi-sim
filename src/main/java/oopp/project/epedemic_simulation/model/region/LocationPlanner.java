package oopp.project.epedemic_simulation.model.region;

import java.util.Objects;
import java.util.Random;
import oopp.project.epedemic_simulation.model.location.ClosedLocation;
import oopp.project.epedemic_simulation.model.location.OpenLocation;

/**
 * Places workplaces and shops in every district of a region, in proportion to each district's area.
 *
 * <p>Deciding how many locations a district gets is planning, not a property of the district
 * itself, so it lives here rather than in {@link District}. Every district gets at least one
 * workplace and one shop, however small it is.
 */
public class LocationPlanner {
  private final double closedPerKm2;
  private final double openPerKm2;
  private final int radius;
  private final Random random;
  private final int closedStayTime;
  private final int openStayTime;

  /**
   * Creates a planner with the given densities and location settings.
   *
   * @param closedPerKm2 workplaces per km², must be >= 0
   * @param openPerKm2 shops per km², must be >= 0
   * @param radius radius of each location in dm, must be > 0
   * @param random decides where locations are placed and how attractive shops are
   * @param closedStayTime typical time spent at a workplace, in ticks, must be >= 0
   * @param openStayTime typical time spent in a shop, in ticks, must be >= 0
   * @throws IllegalArgumentException if a density, the radius or a stay time is out of range
   * @throws NullPointerException if {@code random} is null
   */
  public LocationPlanner(
      double closedPerKm2,
      double openPerKm2,
      int radius,
      Random random,
      int closedStayTime,
      int openStayTime) {
    if (closedPerKm2 < 0 || openPerKm2 < 0) {
      throw new IllegalArgumentException("Density must be >= 0");
    }
    if (radius <= 0) {
      throw new IllegalArgumentException("Radius must be greater than 0");
    }
    if (openStayTime < 0 || closedStayTime < 0) {
      throw new IllegalArgumentException("Staytime must be >= 0");
    }
    this.closedPerKm2 = closedPerKm2;
    this.openPerKm2 = openPerKm2;
    this.radius = radius;
    this.random = Objects.requireNonNull(random, "random");
    this.closedStayTime = closedStayTime;
    this.openStayTime = openStayTime;
  }

  /**
   * Adds workplaces and shops to every district in the region.
   *
   * <p>Each location is placed at a random point inside its district and named after it, for
   * example "Workplace Askim 1". Calling this twice adds a second set of locations.
   *
   * @param region the region to plan; a single district, a city or larger
   */
  public void plan(Region region) {
    region.forEachDistrict(this::planDistrict);
  }

  /**
   * Adds the share of shops and workplaces to one district
   *
   * @param district the district to distribute shops/workplaces
   */
  private void planDistrict(District district) {
    int closedCount = countFor(district, closedPerKm2);
    for (int i = 0; i < closedCount; i++) {
      int[] p = district.randomPoint(random);
      String name = "Workplace " + district.getName() + " " + (i + 1);
      district.addLocation(new ClosedLocation(name, p[0], p[1], radius, closedStayTime, random));
    }

    int openCount = countFor(district, openPerKm2);
    for (int i = 0; i < openCount; i++) {
      int[] p = district.randomPoint(random);
      String name = "Store " + district.getName() + " " + (i + 1);
      district.addLocation(
          new OpenLocation(name, p[0], p[1], radius, openStayTime, randomAttractiveness(), random));
    }
  }

  /**
   * Calculates how many locations a district should have.
   *
   * @param district the district to calculate for.
   * @param perKm2 the density of locations.
   * @return how many locations to be created.
   */
  private int countFor(District district, double perKm2) {
    // Every district should have at least one location
    return Math.max(1, (int) Math.round(district.getAreaKm2() * perKm2));
  }

  /**
   * @return a random attractiveness number between 0.5 and 1.5
   */
  private double randomAttractiveness() {
    return 0.5 + random.nextDouble();
  }
}
