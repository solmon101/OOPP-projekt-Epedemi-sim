package oopp.project.epedemic_simulation.model.picking;

public class ExponentialDecay implements DistanceDecay {
  private final double scale;
  private final double maxDistance;

  public ExponentialDecay(double scale, double maxDistance) {
    if (scale <= 0) {
      throw new IllegalArgumentException("Scale must be greater than 0");
    }
    if (maxDistance <= 0) {
      throw new IllegalArgumentException("MaxDistance must be greater than 0");
    }
    this.scale = scale;
    this.maxDistance = maxDistance;
  }

  public ExponentialDecay(double scale) {
    this(scale, Double.POSITIVE_INFINITY);
  }

  @Override
  public double weight(double distance) {
    if (distance > maxDistance) {
      return 0;
    }
    return Math.exp(-distance / scale);
  }
}
