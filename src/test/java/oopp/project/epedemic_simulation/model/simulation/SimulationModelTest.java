package oopp.project.epedemic_simulation.model.simulation;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Random;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.infection.HealthState;
import oopp.project.epedemic_simulation.model.infection.Infection;
import oopp.project.epedemic_simulation.model.location.CentralLocation;
import oopp.project.epedemic_simulation.model.location.Locations;
import oopp.project.epedemic_simulation.model.location.OpenLocation;
import oopp.project.epedemic_simulation.model.picking.ExponentialDecay;
import oopp.project.epedemic_simulation.model.region.CompositeRegion;
import oopp.project.epedemic_simulation.model.region.District;
import oopp.project.epedemic_simulation.model.region.Region;
import org.junit.jupiter.api.Test;

class SimulationModelTest {

  private static final int POPULATION = 5;
  private static final int SICK_TIME = 3;
  private static final int INCUBATION = 2;

  private final Random random = new Random(1);

  /** A small city where everyone is within the infection radius of everyone else. */
  private final Region city =
      new CompositeRegion("City", List.of(new District("Only", new Bounds(0, 100, 0, 100))));

  private static Locations locations(List<CentralLocation> all) {
    return new Locations(all, new ExponentialDecay(1000), new ExponentialDecay(1000));
  }

  private SimulationModel model(double infectionRate) {
    Infection infection = new Infection(1000, SICK_TIME, infectionRate, INCUBATION, random);
    return new SimulationModel(city, POPULATION, infection, locations(List.of()), random, 5, 10);
  }

  /** Counts the people in each health state, indexed by ordinal. */
  private static int[] count(ReadableSimulation simulation) {
    int[] counts = new int[HealthState.values().length];
    simulation.forEachPerson((x, y, state) -> counts[state.ordinal()]++);
    return counts;
  }

  private static int count(ReadableSimulation simulation, HealthState state) {
    return count(simulation)[state.ordinal()];
  }

  @Test
  void rejectsEmptyPopulation() {
    Infection infection = new Infection(10, SICK_TIME, 0.5, INCUBATION, random);
    assertThrows(
        IllegalArgumentException.class,
        () -> new SimulationModel(city, 0, infection, locations(List.of()), random, 5, 10));
  }

  @Test
  void resetCreatesThePopulationWithOneInfected() {
    SimulationModel model = model(0.0);
    model.reset();
    assertEquals(POPULATION, model.getPopulation());
    assertEquals(1, count(model, HealthState.Infected));
    assertEquals(POPULATION - 1, count(model, HealthState.Susceptible));
  }

  @Test
  void everyoneLivesInsideTheCity() {
    SimulationModel model = model(0.0);
    model.reset();
    model.forEachPerson((x, y, state) -> assertTrue(city.contains(x, y), "home outside the city"));
  }

  @Test
  void everyoneStaysInsideTheCity() {
    SimulationModel model = model(0.5);
    model.reset();
    for (int i = 0; i < 200; i++) {
      model.tick();
    }
    model.forEachPerson((x, y, state) -> assertTrue(city.contains(x, y), "walked out of the city"));
  }

  @Test
  void resetStartsOver() {
    SimulationModel model = model(1.0);
    model.reset();
    model.tick();
    model.reset();
    assertEquals(POPULATION - 1, count(model, HealthState.Susceptible));
    assertEquals(0, count(model, HealthState.Exposed));
  }

  @Test
  void diseaseGoesThroughTheStatesInOrder() {
    SimulationModel model = model(1.0); // everyone nearby is infected at once
    model.reset();

    model.tick();
    assertEquals(POPULATION - 1, count(model, HealthState.Exposed), "tick 1: all others exposed");
    assertEquals(1, count(model, HealthState.Infected));

    model.tick();
    assertEquals(POPULATION, count(model, HealthState.Infected), "tick 2: incubation is over");

    model.tick();
    assertEquals(1, count(model, HealthState.Removed), "tick 3: the first case has recovered");

    model.tick();
    model.tick();
    assertEquals(POPULATION, count(model, HealthState.Removed), "tick 5: everyone has recovered");
  }

  @Test
  void nothingSpreadsWithZeroInfectionRate() {
    SimulationModel model = model(0.0);
    model.reset();
    for (int i = 0; i < 10; i++) {
      model.tick();
    }
    assertEquals(POPULATION - 1, count(model, HealthState.Susceptible));
    assertEquals(1, count(model, HealthState.Removed));
  }

  @Test
  void populationIsConstant() {
    SimulationModel model = model(0.7);
    model.reset();
    for (int i = 0; i < 20; i++) {
      model.tick();
      int total = 0;
      for (int n : count(model)) {
        total += n;
      }
      assertEquals(POPULATION, total);
    }
  }

  @Test
  void listenersAreToldAfterResetAndEachTick() {
    SimulationModel model = model(0.5);
    int[] calls = {0};
    model.addListener(() -> calls[0]++);
    model.reset();
    model.tick();
    model.tick();
    assertEquals(3, calls[0]);
  }

  @Test
  void passesOnLocationsAndBoundary() {
    OpenLocation shop = new OpenLocation("Shop", 50, 50, 10, 30, 1, random);
    Infection infection = new Infection(10, SICK_TIME, 0.5, INCUBATION, random);
    SimulationModel model =
        new SimulationModel(city, POPULATION, infection, locations(List.of(shop)), random, 5, 10);

    int[] locations = {0};
    model.forEachLocation((name, x, y, radius, open) -> locations[0]++);
    assertEquals(1, locations[0]);

    int[] rings = {0};
    model.forEachBoundaryRing((xs, ys) -> rings[0]++);
    assertEquals(1, rings[0]);

    assertSame(city.getBoundingBox(), model.getWorldBounds());
  }

  @Test
  void noDeathsYet() {
    SimulationModel model = model(1.0);
    model.reset();
    for (int i = 0; i < 10; i++) {
      model.tick();
    }
    assertEquals(0, model.getNrDead(), "deaths are not modelled yet");
  }
}
