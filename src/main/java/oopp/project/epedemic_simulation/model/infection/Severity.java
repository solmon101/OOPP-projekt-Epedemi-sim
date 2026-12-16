package oopp.project.epedemic_simulation.model.infection;

import java.util.List;

public class Severity {
    private double severityRate;

    public Severity(double rate) {
        setSeverityRate(rate);
    }

    public void setSeverityRate(double rate) {
        if (rate < 0.0 || rate > 1.0) {
            throw new IllegalArgumentException("rate needs to be 0-1, got " + rate);
        }
        this.severityRate = rate;
    }

    public double getSeverityRate(List<Symptom> symptoms) {
        double rate = this.severityRate;
        for (Symptom symptom : symptoms) {
            rate = rate * symptom.getSeverityMultiplier();
        }
        return Math.min(1.0, Math.max(0.0, rate));
    }
}
