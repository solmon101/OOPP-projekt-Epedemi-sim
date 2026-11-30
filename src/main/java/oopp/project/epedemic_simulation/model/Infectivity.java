package oopp.project.epedemic_simulation.model;

import java.util.ArrayList;

public class Infectivity {
    private int infectionRate;

    public Infectivity(int rate) {
        this.infectionRate = rate;
    }

    // Någonstans här ska matten in (antagligen setInfectionRate())

    public void setInfectionRate(int rate) {
        this.infectionRate = rate;
    }

    public int getInfectionRate(ArrayList<Symptom> symptoms) {
        int temp = 0;
        for (Symptom symptom : symptoms) {
            temp += symptom.getSpecialInfectivity();
        }
        return this.infectionRate + temp;
    }
}
