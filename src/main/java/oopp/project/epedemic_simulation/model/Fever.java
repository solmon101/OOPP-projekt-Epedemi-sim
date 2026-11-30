package oopp.project.epedemic_simulation.model;

public abstract class Fever implements Symptom {
    int radiusIncrease = 0;
    int severity = 10;
    int specialInfectivity = 0;

    @Override
    public int getRadiusIncrease() {
        return this.radiusIncrease;
    }

    @Override
    public int getSeverity() {
        return this.severity;
    }

    @Override
    public int getSpecialInfectivity() {
        return this.specialInfectivity;
    }
}
