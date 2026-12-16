package oopp.project.epedemic_simulation.model.infection;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class InfectionTest {

    private static Infection infectionWith(double p, Random random) {
        return new Infection(3, 168, p, 72, random);
    }

    private static Symptom symptom(double factor, int radiusIncrease) {
        return new Symptom() {
            public double getInfectivityMultiplier() { return factor; }
            public double getSeverityMultiplier() { return 0; }
            public int getRadiusIncrease() { return radiusIncrease; }
            public double getDeathMultiplier() { return 0; }
        };
    }

    @Test
    void pIsZeroNeverTrue() {
        Infection infection = infectionWith(0.0, new Random(42));
        for (int i = 0; i < 1000; i++) {
            assertFalse(infection.infect());
        }
    }

    @Test
    void pIsOneAlwaysTrue() {
        Infection infection = infectionWith(1.0, new Random(42));
        for (int i = 0; i < 1000; i++) {
            assertTrue(infection.infect());
        }
    }

    @Test
    void sameSeedSameSequence() {
        Infection a = infectionWith(0.5, new Random(42));
        Infection b = infectionWith(0.5, new Random(42));
        for (int i = 0; i < 1000; i++) {
            assertEquals(a.infect(), b.infect());
        }
    }

    @Test
    void radiusIsNeverNegative() {
        Infection infection = new Infection(1, 168, 0.1, 72, new Random(42));
        infection.addSymptom(symptom(1,-5));  // 1 + (-5) = -4 utan skydd
        assertEquals(0, infection.getRadius());
    }

    @Test
    void zeroSickTimeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Infection(3, 0, 0.1, 72, new Random(42)));
    }

    @Test void negativeIncubationPeriodRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Infection(3, -1, 0.1, -1, new Random(42)));
    }

    @Test
    void fromR0GivesPThatReproducesR0() {
        Infection inf = Infection.fromR0(2.5, 0.5, 2, 168, 72, new Random(1));
        double c = InfectionMath.expectedContacts(0.5, 2);
        double r0 = InfectionMath.r0(inf.getInfectionProbability(), c, 168);
        assertEquals(2.5, r0, 1e-9);
    }

    @Test
    void fromR0MatchesHandCalculation() {
        Infection inf = Infection.fromR0(2.5, 0.5, 2, 168, 72, new Random(1));
        assertEquals(0.00237, inf.getInfectionProbability(), 1e-5);
    }

}
