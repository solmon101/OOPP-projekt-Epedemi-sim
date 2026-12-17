package oopp.project.epedemic_simulation.model.geometry;

import java.util.Random;

/**
 * Interface describing an area, e.g. a city or a suburb
 */
public interface Area {
  /**
   * Determine if point (x,y) is inside area
   *
   * @param x the x coordinate in world units (dm)
   * @param y the y coordinate in world units(dm)
   * @return true if point is inside area otherwise false
   */
  boolean contains(int x, int y);

  /**
   * Creates a random point inside area with world coordinates (dm)
   *
   * @param random the {@link Random} that is source for creating the random coordinates
   * @return the world coordinates as an {@code int[]} (x, y)
   */
  int[] randomPoint(Random random);

  /**
   * Returns the bounding box ({@link Bounds} of the area, a reactangle that covers the whole area
   *
   * @return the bounding box
   */
  Bounds getBoundingBox();

  /**
   * Calls the visitor once for each ring that makes up the boundary of this area.
   *
   * <p>A ring is a closed outline, given as two arrays of world coordinates (dm): {@code xs[i]} and
   * {@code ys[i]} are point {@code i}, and both arrays have the same length.
   *
   * <p>Outer boundaries and holes (such as lakes) are both reported as rings, with nothing to tell
   * them apart. An area made of several parts reports the rings of every part. Rings are combined
   * with the even-odd rule: a point is inside if it lies inside an odd number of rings.
   *
   * <p>The arrays are copies, so the visitor may modify them without affecting this area. The order
   * of the rings is unspecified.
   *
   * @param visitor receives each ring as {@code (xs, ys)}; must not be {@code null}
   */
  void forEachRing(RingVisitor visitor);
}
