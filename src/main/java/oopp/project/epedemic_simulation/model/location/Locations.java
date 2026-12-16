package oopp.project.epedemic_simulation.model.location;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import oopp.project.epedemic_simulation.model.picking.DistanceDecay;
import oopp.project.epedemic_simulation.model.picking.WeightedPicker;

public class Locations implements LocationPicker {
  private static final double DISTANCE_SCALE = 150;

  private final List<OpenLocation> open = new ArrayList<>();
  private final List<ClosedLocation> closed = new ArrayList<>();

  private final DistanceDecay shopDecay;
  private final DistanceDecay workDecay;

  public Locations(List<CentralLocation> all, DistanceDecay shopDecay, DistanceDecay workDecay) {
    this.shopDecay = shopDecay;
    this.workDecay = workDecay;
    for (CentralLocation loc : all) {
      if (loc instanceof OpenLocation o) {
        open.add(o);
      } else if (loc instanceof ClosedLocation c) {
        closed.add(c);
      }
    }
  }

  public void add(OpenLocation location) {
    open.add(location);
  }

  public void add(ClosedLocation location) {
    closed.add(location);
  }

  @Override
  public OpenLocation pickNerbyOpen(int x, int y, Random random) {
    return WeightedPicker.pick(open, x, y, shopDecay, OpenLocation::getAcctractivness, random);
  }

  public ClosedLocation pickNerbyClosed(int x, int y, Random random) {
    return WeightedPicker.pick(closed, x, y, workDecay, loc -> 1.0, random);
  }

  public void forEach(LocationVisitor visitor) {
    for (OpenLocation loc : open)
      visitor.visit(loc.getName(), loc.getX(), loc.getY(), loc.getRadius(), true);
    for (ClosedLocation loc : closed)
      visitor.visit(loc.getName(), loc.getX(), loc.getY(), loc.getRadius(), false);
  }
}
