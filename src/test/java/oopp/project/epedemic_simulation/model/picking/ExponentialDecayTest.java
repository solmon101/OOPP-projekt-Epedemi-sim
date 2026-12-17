package oopp.project.epedemic_simulation.model.picking;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ExponentialDecayTest {

  @Test
  void weightIsOneAtDistanceZero() {
    assertEquals(1.0, new ExponentialDecay(100).weight(0), 1e-12);
  }

  @Test
  void weightIsAboutAThirdAtScale() {
    assertEquals(Math.exp(-1), new ExponentialDecay(100).weight(100), 1e-12);
  }

  @Test
  void weightFallsWithDistance() {
    ExponentialDecay decay = new ExponentialDecay(100);
    assertTrue(decay.weight(10) > decay.weight(50));
    assertTrue(decay.weight(50) > decay.weight(200));
  }

  @Test
  void weightIsZeroBeyondMaxDistance() {
    ExponentialDecay decay = new ExponentialDecay(100, 500);
    assertTrue(decay.weight(500) > 0, "exactly at the limit is still allowed");
    assertEquals(0.0, decay.weight(500.1), 0);
    assertEquals(0.0, decay.weight(1_000_000), 0);
  }

  @Test
  void withoutLimitFarAwayStillHasWeight() {
    assertTrue(new ExponentialDecay(50_000).weight(600_000) > 0);
  }

  @Test
  void rejectsNonPositiveArguments() {
    assertThrows(IllegalArgumentException.class, () -> new ExponentialDecay(0));
    assertThrows(IllegalArgumentException.class, () -> new ExponentialDecay(-1));
    assertThrows(IllegalArgumentException.class, () -> new ExponentialDecay(100, 0));
  }
}
