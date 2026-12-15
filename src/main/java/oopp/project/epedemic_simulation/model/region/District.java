package oopp.project.epedemic_simulation.model.region;

import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;
import oopp.project.epedemic_simulation.model.geometry.Area;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.geometry.RingVisitor;

public class District implements Region {
  private final String name;
  private final Area boundary;

  public District(String name, Area boundary) {
    this.name = Objects.requireNonNull(name, "name");
    this.boundary = Objects.requireNonNull(boundary, "boundary");
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public double getArea() {
    throw new UnsupportedOperationException();
  }

  @Override
  public int[] getLabelPoint() {
    throw new UnsupportedOperationException();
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
