package oopp.project.epedemic_simulation.model.infection;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The infection being simulated inthe program
 */
public class Infection {
  private final int radius;
  private final int incubationPeriod;
  private final Infectivity infectivity;
  private final int sickTime;
  private final List<Symptom> symptoms = new ArrayList<>();
  private final Random random;
  private final DeathRate deathRate;
  private final Severity severity;

  /**
   * Creates an infection object
   * @param radius the distance between two people that can infect each other in world units (dm)
   * @param sickTime the amount of ticks a person is infected (1 tick = 1 world minute)
   * @param infectionRate the odds of a person getting infected when in the radius of a sick person (0-1)
   * @param incubationPeriod the amount of ticks a person is exposed before they get sick ( 1 tick = 1 world minute)
   * @param random {@link Random} object used for random pickings
   * @throws IllegalArgumentException if any of the parameters are less than 0
   */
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

  /**
   * Creates a new infection from different parameters
   * @param r0 the amount of people a sick person infects on avarage
   * @param density the amount of people per km^2
   * @param radius the distance between two people that can infect each other in world units (dm)
   * @param sickTime the amount of ticks a person is infected (1 tick = 1 world minute)
   * @param incubationPeriod the amount of ticks a person is exposed before they get sick ( 1 tick = 1 world minute)
   * @param random {@link Random} object used for random pickings
   * @return a new infection with these parameters
   */
  public static Infection fromR0(
      double r0, double density, int radius, int sickTime, int incubationPeriod, Random random) {
    double c = InfectionMath.expectedContacts(density, radius);
    double p = InfectionMath.probabilityFromR0(r0, c, sickTime);
    return new Infection(radius, sickTime, p, incubationPeriod, random);
  }

  // If the person going to get infected

  /**
   * Says if the person is going to be infected
   * @return a boolean that says if the person is getting infected or not
   */
  public boolean infect() {
    return random.nextDouble() < this.infectivity.getInfectionRate(symptoms);
  }

  // If the person going to hospital

  /**
   * Says if the person is becoming sick enough to go to the hospital
   * @return a boolean that says if the person has to go to the hospital or not
   */
  public boolean rollSeverity() {
    return random.nextDouble() < this.severity.getSeverityRate(symptoms);
  }

  // If the person going to DIE
  /**
   * Says if the person is becoming sick enough to go die
   * @return a boolean that says if the person dies or not
   */
  public boolean rollDeath() {
    return random.nextDouble() < this.deathRate.getDeathRate(symptoms);
  }

  /**
   * Gets the radius, the distance two people need to be apart to get each other infected
   * @return the distance two people need to be apart to get each other infected
   */
  public int getRadius() {
    int r = this.radius;
    for (Symptom symptom : symptoms) {
      r += symptom.getRadiusIncrease();
    }
    return Math.max(0, r);
  }

  /**
   * Gets the amount of ticks a person is exposed, before getting sick
   * @return the amount of ticks a person is exposed, before getting sick
   */
  public int getIncubationPeriod() {
    return this.incubationPeriod;
  }

  /**
   * The probability of someone getting infected, between 0-1
   * @return The probability of someone getting infected, between 0-1
   */
  public double getInfectionProbability() {
    return infectivity.getInfectionRate(symptoms);
  }

  /**
   * Gets the amount of ticks a person is sick
   * @return the amount of ticks a person is sick
   */
  public int getSickTime() {
    return this.sickTime;
  }

  /**
   * Sets the odds of a person getting infected when in the proximity of an infected person
   * @param rate the odds of a person getting infected when in the proximity of an infected person, between 0-1
   */
  public void setInfectionRate(double rate) {
    infectivity.setInfectionRate(rate);
  }

  /**
   * Adds a symptom to the list of symptoms that the infection gives
   * @param symptom the symptom being added to the infection
   */
  public void addSymptom(Symptom symptom) {
    this.symptoms.add(symptom);
  }

  /**
   * Removes a symptom from the list of symptoms the infection gives
   * @param symptom the symptom being removed
   */
  public void removeSymptom(Symptom symptom) {
    this.symptoms.remove(symptom);
  }

  /**
   * Removes all symptoms from the list of symptoms the infection gives
   */
  public void clearSymptoms() {
    symptoms.clear();
  }

  /**
   * Removes all symptoms from the list of symptoms the infection gives, and adds the choice as its only symptom
   * @param choice the symptom to be the only symptom for the infection
   */
  public void setSymptom(AllSymptom choice) {
    symptoms.clear();
    Symptom symptom = choice.create(); // null för NONE
    if (symptom != null) {
      symptoms.add(symptom);
    }
  }
}
