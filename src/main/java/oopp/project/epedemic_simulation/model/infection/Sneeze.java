package oopp.project.epedemic_simulation.model.infection;

public abstract class Sneeze implements Symptom {
  int radiusIncrease = 3;
  double severity = 1.10;
  double specialInfectivity = 1.20;
  double deathMultiplier = 1.0;

  @Override
  public int getRadiusIncrease() {
    return this.radiusIncrease;
  }

  @Override
  public double getSeverityMultiplier() {
    return this.severity;
  }

  @Override
  public double getDeathMultiplier() {return this.deathMultiplier;}

  @Override
  public double getInfectivityMultiplier() {
    return this.specialInfectivity;
  }
}
