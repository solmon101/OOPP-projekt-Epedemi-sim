package oopp.project.epedemic_simulation.model.picking;

/**
 * An interface for strategy pattern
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
   * @return weight on the affect
   */
  double weight(double distance);
}
