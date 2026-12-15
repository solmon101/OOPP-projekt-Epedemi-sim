package oopp.project.epedemic_simulation.model.infection;

public abstract class Vomit implements Symptom {
  int radiusIncrease = 1;
  double severity = 2.5;
  double specialInfectivity = 1.15;
  double deathMultiplier = 1.25;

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
