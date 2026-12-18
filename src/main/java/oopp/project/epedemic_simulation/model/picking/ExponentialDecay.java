package oopp.project.epedemic_simulation.model.picking;

/**
 * A {@link DistanceDecay} strategy where the weight falls off exponentially with distance, with an
 * optional hard limit.
 *
 * <pre>
 * weight = e^(-distance / scale)   if distance &lt;= maxDistance
 * weight = 0                       otherwise
 * </pre>
 *
 * <p>At distance 0 the weight is 1, at {@code scale} it is about 0.37, and at three times {@code
 * scale} about 0.05. A larger scale means people are more willing to travel far.
 */
public class ExponentialDecay implements DistanceDecay {
  private final double scale;
  private final double maxDistance;

  /**
   * Creates a decay with a hard limit.
   *
   * @param scale how quickly the weight falls, in dm; must be > 0
   * @param maxDistance beyond this distance, in dm, the weight is 0 must be > 0
   * @throws IllegalArgumentException if {@code scale} or {@code maxDistance} is not positive
   */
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

  /**
   * Creates a decay without a limit: every distance gets a weight above 0.
   *
   * @param scale how quickly the weight falls, in dm; must be > 0
   * @throws IllegalArgumentException if {@code scale} is not positive
   */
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
