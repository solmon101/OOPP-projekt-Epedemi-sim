package oopp.project.epedemic_simulation.model.picking;

/**
 * Decides how much distance lowers a candidate’s chance of being picked (a Strategy).
 *
 * <p>The decay determines how distance affects the choosing of a {@link
 * oopp.project.epedemic_simulation.model.location.CentralLocation}
 */
@FunctionalInterface
public interface DistanceDecay {
  /**
   * How the distance should affect the choosing
   *
   * @param distance the distance in world units (dm)
   * @return @return a weight >= 0, 0 means never picked, and a higher weight means picked more
   *     often
   */
  double weight(double distance);
}
