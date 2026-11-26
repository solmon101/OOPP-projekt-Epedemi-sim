package oopp.project.epedemic_simulation.model;

public class Cough implements Symptom{
    // Detta är ett exempel på hur ett symptom kan se ut i koden

    private final float specialInfectivity = 10;
    private final float severity = 1;

    public float getSpecialInfectivity(){
        return this.specialInfectivity;
    }

    public float getSeverity(){
        return this.severity;
    }
}
