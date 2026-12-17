package oopp.project.epedemic_simulation.model.picking;

import java.util.List;
import java.util.Random;
import java.util.function.ToDoubleFunction;
import oopp.project.epedemic_simulation.model.geometry.Positioned;

/**
 * Picks one of several positioned candidates at random, where nearer and more attractive
 * candidates are picked more often.
 *
 * <p>Used both for choosing a shop and for choosing a workplace. The same algorithm serves
 * any type that has a position, which is why it is generic.
 */
public class WeightedPicker {
  private WeightedPicker() {}

  /**
   * Picks one candidate at random, weighted by distance and by a weight of its own.
   *
   * <p>Each candidate gets the weight {@code decay.weight(distance) * baseWeight(candidate)},
   * where distance is measured from {@code (x, y)}. A candidate is then picked with a
   * probability proportional to its weight: one with twice the weight is picked twice as
   * often. Candidates with weight 0 are never picked</p>
   *
   * <p>Runs in time proportional to the number of candidates</p>
   *
   * @param <T>        the type of candidate the returned candidate has the same type
   * @param candidates the candidates to choose among; not modified
   * @param x          x-coordinate to measure distance from, in dm
   * @param y          y-coordinate to measure distance from, in dm
   * @param decay      how distance affects the weight
   * @param baseWeight a weight per candidate regardless of distance, such as a shop's
   *     attractiveness; must be >= 0 for every candidate
   * @param random     decides the pick
   * @return the picked candidate, or {@code null} if the list is empty or every candidate
   *     has weight 0, for example because all are farther away than the decay allows
   */
  public static <T extends Positioned> T pick(
      List<T> candidates,
      int x,
      int y,
      DistanceDecay decay,
      ToDoubleFunction<T> baseWeight,
      Random random) {
    double[] weights = new double[candidates.size()];
    double total = 0;
    for (int i = 0; i < candidates.size(); i++) {
      T c = candidates.get(i);
      double distance = Math.hypot(c.getX() - x, c.getY() - y);
      weights[i] = decay.weight(distance) * baseWeight.applyAsDouble(c);
      total += weights[i];
    }
    if (total <= 0) return null;

    double roll = random.nextDouble() * total;
    for (int i = 0; i < candidates.size(); i++) {
      roll -= weights[i];
      if (roll < 0) return candidates.get(i);
    }
    for (int i = candidates.size() - 1; i >= 0; i--) {
      if (weights[i] > 0) return candidates.get(i);
    }
    return null;
  }
}
