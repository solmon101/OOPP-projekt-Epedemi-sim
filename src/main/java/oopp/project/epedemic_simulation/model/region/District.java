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

public class District implements Region {
  private final String name;
  private final Area boundary;
  private double area;
  private int[] labelPoint;

  private final List<CentralLocation> locations = new ArrayList<>();

  private static final int SAMPLES = 20000;

  public District(String name, Area boundary) {
    this.name = Objects.requireNonNull(name, "name");
    this.boundary = Objects.requireNonNull(boundary, "boundary");
    measure();
  }

  private void measure() {
    List<int[]> hits = new ArrayList<>();
    double sumX = 0, sumY = 0;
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
    this.area = (double) box.getWidth() * box.getHeigth() * hits.size() / SAMPLES;

    int cx = (int) Math.round(sumX / hits.size());
    int cy = (int) Math.round(sumY / hits.size());
    if (boundary.contains(cx, cy)) {
      labelPoint = new int[] {cx, cy};
      return;
    }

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

  void addLocation(CentralLocation location) {
    locations.add(location);
  }

  public void forEachLocation(Consumer<CentralLocation> action) {
    for (CentralLocation location : locations) {
      action.accept(location);
    }
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public double getArea() {
    return area;
  }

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
