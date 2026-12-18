package oopp.project.epedemic_simulation.model.picking;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Random;
import oopp.project.epedemic_simulation.model.geometry.Positioned;
import org.junit.jupiter.api.Test;

class WeightedPickerTest {

  /** A minimal Positioned, which also shows that the picker works for any such type. */
  private record Spot(String name, int x, int y, double appeal) implements Positioned {
    @Override
    public int getX() {
      return x;
    }

    @Override
    public int getY() {
      return y;
    }
  }

  private static final DistanceDecay NO_DECAY = distance -> 1.0;

  @Test
  void emptyListGivesNull() {
    assertNull(WeightedPicker.pick(List.<Spot>of(), 0, 0, NO_DECAY, s -> 1.0, new Random(1)));
  }

  @Test
  void returnsTheOnlyCandidate() {
    Spot only = new Spot("only", 10, 10, 1);
    assertSame(only, WeightedPicker.pick(List.of(only), 0, 0, NO_DECAY, s -> 1.0, new Random(1)));
  }

  @Test
  void nullWhenEverythingIsTooFar() {
    List<Spot> far = List.of(new Spot("a", 5000, 0, 1), new Spot("b", 0, 9000, 1));
    DistanceDecay decay = new ExponentialDecay(100, 1000);
    assertNull(WeightedPicker.pick(far, 0, 0, decay, s -> 1.0, new Random(1)));
  }

  @Test
  void neverPicksBeyondMaxDistanceAndPrefersNear() {
    Spot near = new Spot("near", 10, 0, 1);
    Spot middle = new Spot("middle", 100, 0, 1);
    Spot far = new Spot("far", 10_000, 0, 1);
    List<Spot> spots = List.of(near, middle, far);
    DistanceDecay decay = new ExponentialDecay(100, 1000);
    Random random = new Random(5);

    int nearCount = 0;
    int middleCount = 0;
    for (int i = 0; i < 10_000; i++) {
      Spot picked = WeightedPicker.pick(spots, 0, 0, decay, s -> 1.0, random);
      assertNotSame(far, picked);
      if (picked == near) nearCount++;
      if (picked == middle) middleCount++;
    }
    assertTrue(nearCount > middleCount, "the nearest should be picked most often");
    // Expected share for near: e^-0.1 / (e^-0.1 + e^-1) ≈ 0.711
    assertEquals(0.711, nearCount / 10_000.0, 0.02);
  }

  @Test
  void baseWeightScalesTheChance() {
    // Same distance, one is three times as appealing
    Spot plain = new Spot("plain", 100, 0, 1);
    Spot popular = new Spot("popular", 0, 100, 3);
    List<Spot> spots = List.of(plain, popular);
    Random random = new Random(6);

    int popularCount = 0;
    for (int i = 0; i < 20_000; i++) {
      if (WeightedPicker.pick(spots, 0, 0, NO_DECAY, Spot::appeal, random) == popular) {
        popularCount++;
      }
    }
    assertEquals(0.75, popularCount / 20_000.0, 0.02);
  }

  @Test
  void zeroBaseWeightIsNeverPicked() {
    Spot closed = new Spot("closed", 0, 0, 0);
    Spot open = new Spot("open", 500, 0, 1);
    Random random = new Random(7);
    for (int i = 0; i < 1000; i++) {
      assertSame(
          open, WeightedPicker.pick(List.of(closed, open), 0, 0, NO_DECAY, Spot::appeal, random));
    }
  }

  @Test
  void doesNotChangeTheList() {
    List<Spot> spots = List.of(new Spot("a", 1, 1, 1), new Spot("b", 2, 2, 1));
    WeightedPicker.pick(spots, 0, 0, NO_DECAY, s -> 1.0, new Random(1));
    assertEquals(2, spots.size());
  }
}
