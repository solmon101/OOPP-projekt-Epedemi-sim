package oopp.project.epedemic_simulation.model.infection;

public interface Symptom {
  public double getInfectivityMultiplier();

  public int getSeverity();

  public int getRadiusIncrease();
}
