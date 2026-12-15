package oopp.project.epedemic_simulation.model.location;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Locations implements LocationPicker {
  private static final double DISTANCE_SCALE = 150;

  private final List<OpenLocation> open = new ArrayList<>();
  private final List<ClosedLocation> closed = new ArrayList<>();

  private final double distanceScale;

  public Locations(List<CentralLocation> all, double distanceScale) {
    for (CentralLocation loc : all) {
      if (loc instanceof OpenLocation o) {
        open.add(o);
      } else if (loc instanceof ClosedLocation c) {
        closed.add(c);
      }
    }
    this.distanceScale = distanceScale;
  }

  public void add(OpenLocation location) {
    open.add(location);
  }

  public void add(ClosedLocation location) {
    closed.add(location);
  }

  @Override
  public OpenLocation pickNerbyOpen(int x, int y, Random random) {
    if (open.isEmpty()) return null;
    double[] weights = new double[open.size()];
    double total = 0;
    for (int i = 0; i < open.size(); i++) {
      OpenLocation loc = open.get(i);
      double distance = Math.hypot(loc.getX() - x, loc.getY() - y);
      weights[i] = loc.getAcctractivness() * Math.exp(-distance / distanceScale);
      total += weights[i];
    }
    double roll = random.nextDouble() * total;
    for (int i = 0; i < open.size(); i++) {
      roll -= weights[i];
      if (roll <= 0) return open.get(i);
    }
    return open.getLast();
  }

  public ClosedLocation randomClosed(Random random) {
    return closed.isEmpty() ? null : closed.get(random.nextInt(closed.size()));
  }

  public void forEach(LocationVisitor visitor) {
    for (OpenLocation loc : open)
      visitor.visit(loc.getName(), loc.getX(), loc.getY(), loc.getRadius(), true);
    for (ClosedLocation loc : closed)
      visitor.visit(loc.getName(), loc.getX(), loc.getY(), loc.getRadius(), false);
  }
}
