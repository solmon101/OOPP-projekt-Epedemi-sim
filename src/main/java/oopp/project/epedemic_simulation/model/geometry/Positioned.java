package oopp.project.epedemic_simulation.model.geometry;

/**
 * Something with a position in world coordinates (dm). Lets {@link
 * oopp.project.epedemic_simulation.model.picking.WeightedPicker} measure distances to any kind of
 * object.
 */
public interface Positioned {
  /**
   * @return the x value in world coordinates (dm)
   */
  int getX();

  /**
   * @return the y value in world coordinates (dm)
   */
  int getY();
}
