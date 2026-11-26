package oopp.project.epedemic_simulation.model;

import java.util.ArrayList;

public class Infectivity {
  public int infectionRate;

  public Infectivity(int rate) {
    this.infectionRate = rate;
  }

  // Någonstans här ska matten in (antagligen setInfectionRate())

  public void setInfectionRate(int rate) {
    this.infectionRate = rate;
  }

  public int getInfectionRate(ArrayList<Symptom> symptoms) {
    return this.infectionRate;
  }
}
