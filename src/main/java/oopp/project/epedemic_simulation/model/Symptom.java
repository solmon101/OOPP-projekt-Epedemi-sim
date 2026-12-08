package oopp.project.epedemic_simulation.model;

public interface Symptom {
  public double getInfectivityMultiplier();

  public int getSeverity();

  public int getRadiusIncrease();
}
