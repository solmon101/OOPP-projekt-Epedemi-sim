package oopp.project.epedemic_simulation.model;

public class Infection {
  private int radius;
  private int incubationPeriod;
  public Infectivity infectivity = new Infectivity(100);
  private int sickTime;

  public Infection() {
    this.radius = 20;
  }

  // Sannolikhet att en person blir infekterad, maten i Infectivity
  public boolean infect() {
    return (int) (Math.random() * 1000) <= this.infectivity.infectionRate;
  }

  public int getRadius() {
    return this.radius;
  }

  public int getIncubationPeriod() {
    return this.incubationPeriod;
  }

  public int getSickTime() {
    return this.sickTime;
  }
}
