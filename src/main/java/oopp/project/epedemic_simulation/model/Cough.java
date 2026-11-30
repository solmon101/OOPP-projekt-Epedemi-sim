package oopp.project.epedemic_simulation.model;

public abstract class Cough implements Symptom {
    // Detta är ett exempel på hur ett symptom kan se ut i koden

    private final int specialInfectivity = 10;
    private final int severity = 1;
    private final int radiusIncrease = 10;

    public int getSpecialInfectivity() {
        return this.specialInfectivity;
    }

    public int getSeverity() {
        return this.severity;
    }

    public int getRadiusIncrease() {
        return this.radiusIncrease;
    }
}
