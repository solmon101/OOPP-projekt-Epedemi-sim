package oopp.project.epedemic_simulation.model.infection;

public abstract class Cough implements Symptom {
  // Detta är ett exempel på hur ett symptom kan se ut i koden

  private final double specialInfectivity = 1.3;
  private final int severity = 1;
  private final int radiusIncrease = 10;

  public double getInfectivityMultiplier() {
    return this.specialInfectivity;
  }

  public int getSeverity() {
    return this.severity;
  }

  public int getRadiusIncrease() {
    return this.radiusIncrease;
  }
}
