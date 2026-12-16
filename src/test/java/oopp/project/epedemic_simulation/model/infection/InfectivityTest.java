package oopp.project.epedemic_simulation.model.infection;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class InfectivityTest {

    private static Symptom symptomWithFactor(double factor) {
        return new Symptom() {
            public double getInfectivityMultiplier() { return factor; }
            public double getSeverityMultiplier() { return 0; }
            public int getRadiusIncrease() { return 0; }
            public double getDeathMultiplier() { return 0; }
        };
    }

    @Test
    void noSymptomsGivesBase() {
        Infectivity inf = new Infectivity(0.1);
        assertEquals(0.1, inf.getInfectionRate(List.of()), 1e-9);
    }

    @Test
    void oneSymptomGivesBaseMultiplied() {
        Infectivity inf = new Infectivity(0.5);
        List<Symptom> symptoms = List.of(symptomWithFactor(1.3));
        assertEquals(0.5*1.3, inf.getInfectionRate(symptoms), 1e-9);
    }

    @Test
    void twoSymptomsMultiply() {
        Infectivity inf = new Infectivity(0.1);
        List<Symptom> symptoms = List.of(symptomWithFactor(1.3), symptomWithFactor(1.4));
        assertEquals(0.1*1.3*1.4, inf.getInfectionRate(symptoms),1e-9);
    }

    @Test
    void rateIsNeverAboveOne() {
        Infectivity inf = new Infectivity(0.9);
        List<Symptom> symptoms = List.of(symptomWithFactor(2.0), symptomWithFactor(2.0));
        assertEquals(1.0, inf.getInfectionRate(symptoms),1e-9 );
    }

    @Test
    void factorZeroGivesZero() {
        Infectivity inf = new Infectivity(0.5);
        List<Symptom> symptoms = List.of(symptomWithFactor(0.0));
        assertEquals(0.0, inf.getInfectionRate(symptoms), 1e-9);
    }

    @Test
    void baseAboveOneIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Infectivity(1.2));
    }

    @Test
    void negativeBaseIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Infectivity(-0.1));
    }
}
