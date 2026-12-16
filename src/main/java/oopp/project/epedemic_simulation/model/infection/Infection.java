package oopp.project.epedemic_simulation.model.infection;


import oopp.project.epedemic_simulation.model.infection.InfectionMath;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Infection {
  private final int radius;
  private final int incubationPeriod;
  private final Infectivity infectivity;
  private final int sickTime;
  private final List<Symptom> symptoms = new ArrayList<>();
  private final Random random;
  private final DeathRate deathRate;
  private final Severity severity;

    public Infection(
      int radius, int sickTime, double infectionRate, int incubationPeriod, Random random) {

    if (radius < 0) {
      throw new IllegalArgumentException("radius needs to be >= 0, got " + radius);
    }
    if (sickTime <= 0) {
      throw new IllegalArgumentException("sickTime needs to be > 0, got " + sickTime);
    }
    if (incubationPeriod <= 0) {
      throw new IllegalArgumentException(
          "incubationPeriod needs to be > 0, got " + incubationPeriod);
    }

    this.radius = radius;
    this.sickTime = sickTime;
    this.infectivity = new Infectivity(infectionRate);
    this.incubationPeriod = incubationPeriod;
    this.random = random;
    this.deathRate = new DeathRate(0.01);
    this.severity = new Severity(0.05);
  }

  // Make a new infection from inserting r0, density, etc.
  public static Infection fromR0(
      double r0, double density, int radius, int sickTime, int incubationPeriod, Random random) {
    double c = InfectionMath.expectedContacts(density, radius);
    double p = InfectionMath.probabilityFromR0(r0, c, sickTime);
    return new Infection(radius, sickTime, p, incubationPeriod, random);
  }

  // If the person going to get infected
  public boolean infect() {
    return random.nextDouble() < this.infectivity.getInfectionRate(symptoms);
  }

  // If the person going to hospital
  public boolean rollSeverity() {
    return random.nextDouble() < this.severity.getSeverityRate(symptoms);
  }

  // If the person going to DIE
  public boolean rollDeath() {
    return random.nextDouble() < this.deathRate.getDeathRate(symptoms);
  }

  public int getRadius() {
    int r = this.radius;
    for (Symptom symptom : symptoms) {
      r += symptom.getRadiusIncrease();
    }
    return Math.max(0, r);
  }

  public int getIncubationPeriod() {
    return this.incubationPeriod;
  }

  public double getInfectionProbability() {
    return infectivity.getInfectionRate(symptoms);
  }

  public int getSickTime() {
    return this.sickTime;
  }

  public void setInfectionRate(double rate) {
    infectivity.setInfectionRate(rate);
  }

  public void addSymptom(Symptom symptom) {
    this.symptoms.add(symptom);
  }

  public void removeSymptom(Symptom symptom) {
    this.symptoms.remove(symptom);
  }

  public void clearSymptoms() {
    symptoms.clear();
  }

  public void setSymptom(AllSymptom choice) {
    symptoms.clear();
    Symptom symptom = choice.create(); // null för NONE
    if (symptom != null) {
      symptoms.add(symptom);
    }
  }
}
