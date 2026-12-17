package oopp.project.epedemic_simulation.model.region;

import java.util.function.Consumer;
import oopp.project.epedemic_simulation.model.geometry.Area;

/**
 * A geographic region, a single district or a group of regions such as a city.
 *
 * <p>Regions form a tree (the Composite pattern). A {@link District} is a leaf with its own
 * boundary and locations, a {@link CompositeRegion} is made of other regions. The rest of the
 * program only talks to {@code Region}, so it works the same whether it is given one district, a
 * city or something larger.
 *
 * <p>A region is also an {@link Area}, so it can be used anywhere an area is expected, for example
 * as the area people wander in.
 */
public interface Region extends Area {
  /**
   * @return the name of the region
   */
  String getName();

  /**
   * @return the sum of the parts for a group, water inside the boundary is included
   */
  double getArea();

  /**
   * @return A new array {@code (x,y)}; for a group, the center of the bounding box, which may lie
   *     outside every part.
   */
  int[] getLabelPoint();

  /**
   * Finds the district containing that point
   *
   * @param x the x-coordinate in world units (dm)
   * @param y the y-coordinate in world units (dm)
   * @return the {@link District} found, returns {@code null} if none is found
   */
  District findDistrictAt(int x, int y);

  /**
   * Calls the action once for every district in this region, at every level of the tree.
   *
   * <p>A district calls the action on itself. A group of regions passes the action on to each of
   * its parts, so only districts reach the action, never the groups.
   *
   * @param action what to do with each district
   */
  void forEachDistrict(Consumer<District> action);
}
