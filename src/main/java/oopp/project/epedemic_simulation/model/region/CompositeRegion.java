package oopp.project.epedemic_simulation.model.region;

import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.geometry.RingVisitor;

/**
 * This is part of the tree structure (composite pattern) in {@link Region}. A composite region
 * contains a {@code Region} either another {@code ComositeRegion} (tree) or a {@link District}
 * (leaf)
 */
public class CompositeRegion implements Region {
  private final String name;
  private final List<Region> children;
  private final Bounds boundingBox;
  private final double[] cumulative;

  /**
   * Initializes parameters and create a bounding box that stretches over all children Also
   * initializes a cumulative array that stores the areas of all children in a cumulative way
   *
   * @param name name of the region
   * @param children a list of {@code Region} which is its child objects, must not be empty
   */
  public CompositeRegion(String name, List<Region> children) {
    this.name = name;
    this.children = List.copyOf(children);
    if (this.children.isEmpty()) {
      throw new IllegalArgumentException(name + ": a region must have at least 1 child");
    }
    this.boundingBox = computeBoundingBox();
    this.cumulative = computeCumulativeAreas();
  }

  /**
   * Helper method to create the bounding box, goes through all children and get the max/min x and y
   * values in order for the bounding box to cover the whole region
   *
   * @return the created bounding box
   */
  private Bounds computeBoundingBox() {
    int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
    int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
    for (Region child : children) {
      Bounds b = child.getBoundingBox();
      minX = Math.min(minX, b.getMinX());
      maxX = Math.max(maxX, b.getMaxX());
      minY = Math.min(minY, b.getMinY());
      maxY = Math.max(maxY, b.getMaxY());
    }
    return new Bounds(minX, maxX, minY, maxY);
  }

  /**
   * Helper method for creating the cumulative array. The areas(dm^2) of the children are stored and
   * so that {@code cumulative[i]} is the area of child at position {@code i} + the areas from
   * position {@code 0} to {@code i-1}
   *
   * @return the created array
   */
  private double[] computeCumulativeAreas() {
    double[] sums = new double[children.size()];
    double sum = 0;
    for (int i = 0; i < children.size(); i++) {
      sum += children.get(i).getArea();
      sums[i] = sum;
    }
    return sums;
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public double getArea() {
    return cumulative[cumulative.length - 1];
  }

  @Override
  public int[] getLabelPoint() {
    return new int[] {
      (boundingBox.getMinX() + boundingBox.getMaxX()) / 2,
      (boundingBox.getMinY() + boundingBox.getMaxY()) / 2
    };
  }

  @Override
  public District findDistrictAt(int x, int y) {
    if (!boundingBox.contains(x, y)) {
      return null;
    }
    for (Region child : children) {
      if (!child.getBoundingBox().contains(x, y)) {
        continue;
      }
      District found = child.findDistrictAt(x, y);
      if (found != null) {
        return found;
      }
    }
    return null;
  }

  @Override
  public void forEachDistrict(Consumer<District> action) {
    for (Region child : children) {
      child.forEachDistrict(action);
    }
  }

  @Override
  public boolean contains(int x, int y) {
    return findDistrictAt(x, y) != null;
  }

  @Override
  public int[] randomPoint(Random random) {
    double roll = random.nextDouble() * getArea();
    for (int i = 0; i < cumulative.length; i++) {
      if (roll < cumulative[i]) {
        return children.get(i).randomPoint(random);
      }
    }
    return children.getLast().randomPoint(random);
  }

  @Override
  public Bounds getBoundingBox() {
    return boundingBox;
  }

  @Override
  public void forEachRing(RingVisitor visitor) {
    for (Region child : children) {
      child.forEachRing(visitor);
    }
  }
}
