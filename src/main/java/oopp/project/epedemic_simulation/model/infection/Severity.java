package oopp.project.epedemic_simulation.model.infection;

import java.util.List;

/**
 * Not yet implemented
 * A class that handles the math behind someone getting severely sick and having to go to the hospital
 */
public class Severity {
  private double severityRate;

  /**
   * Creates an object of the class Severity
   * @param rate the odds of a person getting severely sick
   */
  public Severity(double rate) {
    setSeverityRate(rate);
  }

  /**
   * Sets the odds of a person getting severely sick
   * @param rate the odds of a person getting severely sick, between 0-1
   * @throws IllegalArgumentException if the rate is less than 0 or more than 1
   */
  public void setSeverityRate(double rate) {
    if (rate < 0.0 || rate > 1.0) {
      throw new IllegalArgumentException("rate needs to be 0-1, got " + rate);
    }
    this.severityRate = rate;
  }

  /**
   * Gets the odds of a person getting severely sick
   * @param symptoms the list of symptoms the infection has
   * @return the odds of a person getting severely sick
   */
  public double getSeverityRate(List<Symptom> symptoms) {
    double rate = this.severityRate;
    for (Symptom symptom : symptoms) {
      rate = rate * symptom.getSeverityMultiplier();
    }
    return Math.min(1.0, Math.max(0.0, rate));
  }
}
