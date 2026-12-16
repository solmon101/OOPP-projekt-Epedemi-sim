package oopp.project.epedemic_simulation.model.infection;

import java.util.List;

public class Infectivity {
    private double infectionRate;

    public Infectivity(double rate) {
        setInfectionRate(rate);
    }

    public void setInfectionRate(double rate) {
        if (rate < 0.0 || rate > 1.0) {
            throw new IllegalArgumentException("rate needs to be 0-1, got " + rate);
        }
        this.infectionRate = rate;
    }

    public double getInfectionRate(List<Symptom> symptoms) {
        double rate = this.infectionRate;
        for (Symptom symptom : symptoms) {
            rate = rate * symptom.getInfectivityMultiplier();
        }
        return Math.min(1.0, Math.max(0.0, rate));
    }
}
