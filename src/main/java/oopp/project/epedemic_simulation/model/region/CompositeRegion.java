package oopp.project.epedemic_simulation.model.region;

import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.geometry.RingVisitor;

public class CompositeRegion implements Region {
  private final String name;
  private final List<Region> children;

  public CompositeRegion(String name, List<Region> children) {
    this.name = name;
    this.children = List.copyOf(children);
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
    for (Region child : children) {
      District c = child.findDistrictAt(x, y);
      if (c != null) {
        return c;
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
    throw new UnsupportedOperationException();
  }

  @Override
  public int[] randomPoint(Random random) {
    throw new UnsupportedOperationException();
  }

  @Override
  public Bounds getBoundingBox() {
    throw new UnsupportedOperationException();
  }

  @Override
  public void forEachRing(RingVisitor visitor) {}
}
