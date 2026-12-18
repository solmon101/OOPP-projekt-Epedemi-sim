package oopp.project.epedemic_simulation.model.infection;

import java.util.List;

/**
 * This is not yet fully implemented
 */
public class DeathRate {
  private double deathRate;

  /**
   * Creates a DeathRate object
   * @param rate the odds of a person dying from the infection
   */
  public DeathRate(double rate) {
    setDeathRate(rate);
  }

  /**
   * Controls the odds of a sick person dying from the infection
   * @param rate the odds of a person dying from an infection, between 0-1
   */
  public void setDeathRate(double rate) {
    if (rate < 0.0 || rate > 1.0) {
      throw new IllegalArgumentException("rate needs to be 0-1, got " + rate);
    }
    this.deathRate = rate;
  }

  /**
   * Gets the odds of a person dying from the infection
   * @param symptoms a list of symptoms that the infection has
   * @return the odds of a person dying from the infection
   */
  public double getDeathRate(List<Symptom> symptoms) {
    double rate = this.deathRate;
    for (Symptom symptom : symptoms) {
      rate = rate * symptom.getDeathMultiplier();
    }
    return Math.min(1.0, Math.max(0.0, rate));
  }
}
