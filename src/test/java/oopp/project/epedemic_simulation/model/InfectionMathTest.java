package oopp.project.epedemic_simulation.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class InfectionMathTest {
    @Test
    void r0RoundTrip() {
        double c = InfectionMath.expectedContacts(0.5, 2);
        double p = InfectionMath.probabilityFromR0(2.5, c, 168);
        assertEquals(2.5, InfectionMath.r0(p, c, 168), 1e-9);
    }

    @Test
    void probabilityMatchesHandCalculation() {
        double c = InfectionMath.expectedContacts(0.5, 2);          // ca 6.283
        assertEquals(0.00237, InfectionMath.probabilityFromR0(2.5, c, 168), 1e-5);
    }

    @Test
    void ticksToDaysKeepsFractions() {
        assertEquals(1.5, InfectionMath.ticksToDays(36), 1e-9);
    }

    @Test
    void dailyProbabilityRoundTrips() {
        double pTick = InfectionMath.dailyToTickProbability(0.1);
        assertEquals(0.1, 1.0 - Math.pow(1.0 - pTick, 24), 1e-9);
    }

    @Test
    void daysToTicksGives24PerDay() {
        int days = 7;
        int ticks = InfectionMath.daysToTicks(days);
        assertEquals(168, ticks);
    }

    @Test
    void probabilityIsCappedAtOne() {
        assertEquals(1.0, InfectionMath.probabilityFromR0(100, 0.01, 1), 1e-9);
    }

    @Test
    void negativeRadiusIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> InfectionMath.expectedContacts(0.5, -1));
    }
}
