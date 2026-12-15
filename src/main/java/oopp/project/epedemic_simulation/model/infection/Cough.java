package oopp.project.epedemic_simulation.model.infection;

public abstract class Cough implements Symptom {

  int radiusIncrease = 2;
  double severity = 0.02;
  double specialInfectivity = 1.10;
  double deathMultiplier = 1.0;

  public double getInfectivityMultiplier() {
    return this.specialInfectivity;
  }

  public double getSeverityMultiplier() {
    return this.severity;
  }

  public double getDeathMultiplier() {return this.deathMultiplier;}

  public int getRadiusIncrease() {
    return this.radiusIncrease;
  }
}
