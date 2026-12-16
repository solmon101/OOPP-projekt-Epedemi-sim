package oopp.project.epedemic_simulation.model.infection;

import java.util.List;

public class DeathRate {
    private double deathRate;

    public DeathRate(double rate) {
        setDeathRate(rate);
    }


    public void setDeathRate(double rate) {
        if (rate < 0.0 || rate > 1.0) {
            throw new IllegalArgumentException("rate needs to be 0-1, got " + rate);
        }
        this.deathRate = rate;
    }

    public double getDeathRate(List<Symptom> symptoms) {
        double rate = this.deathRate;
        for (Symptom symptom : symptoms) {
            rate = rate * symptom.getDeathMultiplier();
        }
        return Math.min(1.0, Math.max(0.0, rate));
    }
}
