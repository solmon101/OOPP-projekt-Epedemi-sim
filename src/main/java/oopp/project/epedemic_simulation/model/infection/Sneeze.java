package oopp.project.epedemic_simulation.model.infection;

public abstract class Sneeze implements Symptom {
  int radiusIncrease = 0;
  int severity = 10;
  double specialInfectivity = 1.0;

  @Override
  public int getRadiusIncrease() {
    return this.radiusIncrease;
  }

  @Override
  public int getSeverity() {
    return this.severity;
  }

  @Override
  public double getInfectivityMultiplier() {
    return this.specialInfectivity;
  }
}
