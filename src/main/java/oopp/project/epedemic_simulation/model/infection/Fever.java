package oopp.project.epedemic_simulation.model.infection;

public abstract class Fever implements Symptom {
  int radiusIncrease = 0;
  double severity = 2.0;
  double specialInfectivity = 1.0;
  double deathMultiplier = 1.15;

  @Override
  public int getRadiusIncrease() {
    return this.radiusIncrease;
  }

  @Override
  public double getSeverityMultiplier() {
    return this.severity;
  }

  @Override
  public double getDeathMultiplier() { return this.deathMultiplier; }

  @Override
  public double getInfectivityMultiplier() {
    return this.specialInfectivity;
  }
}
