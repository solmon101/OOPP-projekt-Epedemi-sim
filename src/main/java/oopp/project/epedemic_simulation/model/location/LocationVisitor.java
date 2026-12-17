package oopp.project.epedemic_simulation.model.location;

import oopp.project.epedemic_simulation.model.geometry.Area;
import oopp.project.epedemic_simulation.model.geometry.RingVisitor;

/**
 * Receives the name, x-position, y-position, radius (in world coordinates, dm) and type of the location
 *
 *<p>Passed to {@link oopp.project.epedemic_simulation.model.simulation.SimulationModel#forEachLocation(LocationVisitor)} which describes what ring it is
 * Lets other classes read the parameters of a location without gaining direct access to it</p>
 *
 * <pre>{@code simulation.forEachLocation((name, x, y, radius, open) -> renderer.draw(...))}
 * </pre>
 */
@FunctionalInterface
public interface LocationVisitor {
  /**
   * Reicives one location
   * @param name the name of the location
   * @param x the x-coordinate of the person in world units (dm)
   * @param y the y-coordinate of the person in world units (dm)
   * @param radius the radius of the location in world units (dm)
   * @param open {@code true} for en {@link OpenLocation} such as a store, {@code false} for a
   * {@link ClosedLocation} like a workplace
   */
  void visit(String name, int x, int y, int radius, boolean open);
}
