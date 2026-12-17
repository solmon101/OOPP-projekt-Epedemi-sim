package oopp.project.epedemic_simulation.model.region;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;
import oopp.project.epedemic_simulation.model.geometry.Area;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.geometry.RingVisitor;
import oopp.project.epedemic_simulation.model.location.CentralLocation;

/**
 * The leaf of the composite pattern: one district, such as Askim.
 *
 * <p>Each district has a name, a boundary ({@link Area}) and its own locations
 */
public class District implements Region {
  private final String name;
  private final Area boundary;
  private double area;
  private int[] labelPoint;

  private final List<CentralLocation> locations = new ArrayList<>();

  private static final int SAMPLES = 20000;

  /**
   * Creates a district and estimates its area and label point.
   *
   * @param name the name of the region
   * @param boundary the boundary of the region
   * @throws NullPointerException if name or boundary is {@code null}
   * @throws IllegalArgumentException if the boundary is too thin to measure
   */
  public District(String name, Area boundary) {
    this.name = Objects.requireNonNull(name, "name");
    this.boundary = Objects.requireNonNull(boundary, "boundary");
    measure();
  }

  /**
   * Estimates this district's area and label point, and stores them in {@code area} and {@code
   * labelPoint}.
   *
   * <p>Uses Monte Carlo sampling: random points are drawn in the bounding box, and the share that
   * lands inside the boundary gives the area. This handles holes and multi-part boundaries without
   * any special cases.
   *
   * @throws IllegalArgumentException if no sample lands inside, which means the boundary is too
   *     thin or broken to use
   */
  private void measure() {
    // Keeps the hits stored as they are needed later
    List<int[]> hits = new ArrayList<>();
    double sumX = 0, sumY = 0;

    // Fixed seed to make the same boundary always get the same area
    Random random = new Random(42);
    Bounds box = boundary.getBoundingBox();

    for (int i = 0; i < SAMPLES; i++) {
      int[] p = box.randomPoint(random);
      if (boundary.contains(p[0], p[1])) {
        hits.add(p);
        sumX += p[0];
        sumY += p[1];
      }
    }
    if (hits.isEmpty()) {
      throw new IllegalArgumentException(name + ": no points found inside");
    }
    // Area: area of box * hits / samples made, cast into double first as big areas could lead to
    // overflow
    this.area = (double) box.getWidth() * box.getHeight() * hits.size() / SAMPLES;

    // The average of the hits estimates the center point of the area
    int cx = (int) Math.round(sumX / hits.size());
    int cy = (int) Math.round(sumY / hits.size());
    if (boundary.contains(cx, cy)) {
      labelPoint = new int[] {cx, cy};
      return;
    }

    // for certain areas like U-shaped areas the centerpoint could be outside the area
    // instead we use the closest hit to the center
    int[] best = hits.getFirst();
    double bestDist = Double.MAX_VALUE;
    for (int[] p : hits) {
      double d = Math.hypot(p[0] - cx, p[1] - cy);
      if (d < bestDist) {
        bestDist = d;
        best = p;
      }
    }
    labelPoint = best;
  }

  /**
   * Adds a location. Package-private so that only {@link LocationPlanner} can add locations.
   *
   * @param location adds a {@link CentralLocation}
   */
  void addLocation(CentralLocation location) {
    locations.add(location);
  }

  /**
   * Calls the action once for each location in this district, in the order they were added.
   *
   * <p>Locations are placed by {@link LocationPlanner}. To go through every location in a whole
   * city, combine this with {@link Region#forEachDistrict}:
   *
   * <pre>{@code
   * city.forEachDistrict(d -> d.forEachLocation(allLocations::add));
   * }</pre>
   *
   * <p>The action gets the location objects themselves and is meant for the model. The view reads
   * locations through {@link
   * oopp.project.epedemic_simulation.model.simulation.ReadableSimulation#forEachLocation(oopp.project.epedemic_simulation.model.location.LocationVisitor)}
   * instead. The action must not add locations to this district while it runs.
   *
   * @param action what to do with each location
   */
  public void forEachLocation(Consumer<CentralLocation> action) {
    for (CentralLocation location : locations) {
      action.accept(location);
    }
  }

  @Override
  public String getName() {
    return name;
  }

  /**
   * {@inheritDoc}
   *
   * <p>An estimate (about 1 % error), including water inside the boundary.
   */
  @Override
  public double getArea() {
    return area;
  }

  /**
   * @return the area in km^2, for printing and densities.
   */
  public double getAreaKm2() {
    return area / 1e8;
  }

  @Override
  public int[] getLabelPoint() {
    return labelPoint.clone();
  }

  @Override
  public District findDistrictAt(int x, int y) {
    return contains(x, y) ? this : null;
  }

  @Override
  public void forEachDistrict(Consumer<District> action) {
    action.accept(this);
  }

  @Override
  public boolean contains(int x, int y) {
    return boundary.contains(x, y);
  }

  @Override
  public int[] randomPoint(Random random) {
    return boundary.randomPoint(random);
  }

  @Override
  public Bounds getBoundingBox() {
    return boundary.getBoundingBox();
  }

  @Override
  public void forEachRing(RingVisitor visitor) {
    boundary.forEachRing(visitor);
  }
}
