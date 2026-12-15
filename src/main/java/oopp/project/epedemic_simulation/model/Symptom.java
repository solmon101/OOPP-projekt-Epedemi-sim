package oopp.project.epedemic_simulation.model;

public interface Symptom {
  public double getInfectivityMultiplier();


  //Go to hospital multiplier
  public double getSeverityMultiplier();

  public double getDeathMultiplier();

  public int getRadiusIncrease();
}
