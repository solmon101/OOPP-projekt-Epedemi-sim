package oopp.project.epedemic_simulation.model.infection;

import java.util.List;

/**
 * The class handling the calculations of how contagious an infection is
 */
public class Infectivity {
  private double infectionRate;

  /**
   * creates an object of the class Infectivity
   * @param rate the odds of a person getting sick when coming in contact with an infected person
   */
  public Infectivity(double rate) {
    setInfectionRate(rate);
  }

  /**
   * Sets the odds of a person getting infected when in contact with an infected person
   * @param rate the odds of getting infected
   * @throws IllegalArgumentException if the odds are less than 0 or more than 1
   */
  public void setInfectionRate(double rate) {
    if (rate < 0.0 || rate > 1.0) {
      throw new IllegalArgumentException("rate needs to be 0-1, got " + rate);
    }
    this.infectionRate = rate;
  }

  /**
   * Gets the odds of a person gettinf infected
   * @param symptoms the list of symptoms an infection has
   * @return the odds of a person getting infected
   */
  public double getInfectionRate(List<Symptom> symptoms) {
    double rate = this.infectionRate;
    for (Symptom symptom : symptoms) {
      rate = rate * symptom.getInfectivityMultiplier();
    }
    return Math.min(1.0, Math.max(0.0, rate));
  }
}
