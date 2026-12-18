package oopp.project.epedemic_simulation.model.geometry;

/**
 * Receives the outlines of an area, one ring at a time.
 *
 * <p>Passed to {@link Area#forEachRing(RingVisitor)} which describes what ring it is. Lets other
 * classes read the boundary of an area without getting direct access to it
 *
 * <pre>{@code area.forEachRing((xs, ys) -> renderer.draw(xs, ys))}
 * </pre>
 */
@FunctionalInterface
public interface RingVisitor {
  /**
   * Receives one ring
   *
   * @param xs the list of x-coordinates in the ring (dm)
   * @param ys the list of y-coordinates in the ring (dm), same length as {@code xs}
   */
  void visit(int[] xs, int[] ys);
}
