package oopp.project.epedemic_simulation.model.location;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import oopp.project.epedemic_simulation.model.picking.DistanceDecay;
import oopp.project.epedemic_simulation.model.picking.WeightedPicker;

/** All workplaces and shops in the simulation, and how a nearby one is chosen */
public class Locations implements LocationPicker {

  private final List<OpenLocation> open = new ArrayList<>();
  private final List<ClosedLocation> closed = new ArrayList<>();

  private final DistanceDecay shopDecay;
  private final DistanceDecay workDecay;

  /**
   * Sorts the locations into shops and workplaces.
   *
   * @param all a list of {@link CentralLocation}, the list containing all starting locations
   * @param shopDecay what {@link DistanceDecay} wanted to pick nearby {@link OpenLocation}
   * @param workDecay how distance affects the choice of {@link ClosedLocation workplace}
   */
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

  /**
   * Adds a {@link OpenLocation}
   *
   * @param location the location to add
   */
  public void add(OpenLocation location) {
    open.add(location);
  }

  /**
   * Adds a {@link ClosedLocation}
   *
   * @param location the location to add
   */
  public void add(ClosedLocation location) {
    closed.add(location);
  }

  @Override
  public OpenLocation pickNearbyOpen(int x, int y, Random random) {
    return WeightedPicker.pick(open, x, y, shopDecay, OpenLocation::getAttractiveness, random);
  }

  /**
   * Pick based on a persons position {@code (x,y)} in world coordinates (dm) and on the objects
   * distance decay
   *
   * @param x the x-coordinate of the person in world units (dm)
   * @param y the y-coordinate of the person in world units (dm)
   * @param random the {@link Random} object to generate random pickings
   * @return the {@link ClosedLocation} picked {@code null} if all are beyond the maximum commute
   */
  public ClosedLocation pickNerbyClosed(int x, int y, Random random) {
    return WeightedPicker.pick(closed, x, y, workDecay, loc -> 1.0, random);
  }

  /**
   * Lets a class access all locations without gaining direct access to the locations
   *
   * @param visitor the visitor object
   * @see LocationVisitor
   */
  public void forEach(LocationVisitor visitor) {
    for (OpenLocation loc : open) {
      visitor.visit(loc.getName(), loc.getX(), loc.getY(), loc.getRadius(), true);
    }
    for (ClosedLocation loc : closed) {
      visitor.visit(loc.getName(), loc.getX(), loc.getY(), loc.getRadius(), false);
    }
  }
}
