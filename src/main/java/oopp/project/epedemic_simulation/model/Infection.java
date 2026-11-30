package oopp.project.epedemic_simulation.model;

import java.util.ArrayList;

public class Infection {
    private int radius;
    private int incubationPeriod;
    public Infectivity infectivity;
    private int sickTime;
    private ArrayList<Symptom> symptoms = new ArrayList<>();

    public Infection(int radius, int sickTime, int infectionRate, int incubationPeriod) {
        this.radius = radius;
        this.sickTime = sickTime;
        this.infectivity = new Infectivity(infectionRate);
        this.incubationPeriod = incubationPeriod;
    }

    // Sannolikhet att en person blir infekterad, maten i Infectivity
    public boolean infect() {
        return (int) (Math.random() * 1000) <= this.infectivity.getInfectionRate(symptoms);
    }

    public int getRadius() {
        int temp = 0;
        for (Symptom symptom : symptoms) {
            temp += symptom.getRadiusIncrease();
        }
        return this.radius + temp;
    }

    public int getIncubationPeriod() {
        return this.incubationPeriod;
    }

    public int getSickTime() {
        return this.sickTime;
    }

    public void addSymptom(Symptom symptom) {
        this.symptoms.add(symptom);
    }

    public void removeSymptom(Symptom symptom) {
        this.symptoms.remove(symptom);
    }
}
