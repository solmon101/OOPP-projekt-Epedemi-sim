package oopp.project.epedemic_simulation.model.region;

import java.util.Objects;
import java.util.Random;
import oopp.project.epedemic_simulation.model.location.ClosedLocation;
import oopp.project.epedemic_simulation.model.location.OpenLocation;

public class LocationPlanner {
  private final double closedPerKm2;
  private final double openPerKm2;
  private final int radius;
  private final Random random;
  private final int closedStayTime;
  private final int openStayTime;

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

  public void plan(Region region) {
    region.forEachDistrict(this::planDistrict);
  }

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

  private int countFor(District district, double perKm2) {
    return Math.max(1, (int) Math.round(district.getAreaKm2() * perKm2));
  }

  private double randomAttractiveness() {
    return 0.5 + random.nextDouble();
  }
}
