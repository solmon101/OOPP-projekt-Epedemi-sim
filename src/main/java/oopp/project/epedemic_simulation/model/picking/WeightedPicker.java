package oopp.project.epedemic_simulation.model.picking;

import java.util.List;
import java.util.Random;
import java.util.function.ToDoubleFunction;
import oopp.project.epedemic_simulation.model.geometry.Positioned;

public class WeightedPicker {
  private WeightedPicker() {}

  public static <T extends Positioned> T pick(
      List<T> candidates,
      int x,
      int y,
      DistanceDecay decay,
      ToDoubleFunction<T> baseWeight,
      Random random) {
    double[] weigths = new double[candidates.size()];
    double total = 0;
    for (int i = 0; i < candidates.size(); i++) {
      T c = candidates.get(i);
      double distance = Math.hypot(c.getX() - x, c.getY() - y);
      weigths[i] = decay.weight(distance) * baseWeight.applyAsDouble(c);
      total += weigths[i];
    }
    if (total <= 0) return null;

    double roll = random.nextDouble() * total;
    for (int i = 0; i < candidates.size(); i++) {
      roll -= weigths[i];
      if (roll < 0) return candidates.get(i);
    }
    for (int i = candidates.size() - 1; i >= 0; i--) {
      if (weigths[i] > 0) return candidates.get(i);
    }
    return null;
  }
}
