package oopp.project.epedemic_simulation.model.infection;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import oopp.project.epedemic_simulation.SimulationStatistics;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.geometry.RingVisitor;
import oopp.project.epedemic_simulation.model.location.LocationVisitor;
import oopp.project.epedemic_simulation.model.person.PersonVisitor;
import oopp.project.epedemic_simulation.model.simulation.ReadableSimulation;
import oopp.project.epedemic_simulation.model.simulation.SimulationListener;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class SimulationStatisticsTest {

  private static ReadableSimulation simulationWith(HealthState... states) {
    return new ReadableSimulation() {
      public void forEachPerson(PersonVisitor v) {
        for (HealthState s : states) v.visit(0, 0, s);
      }

      public void forEachLocation(LocationVisitor visitor) {}

      public int getPopulation() {
        return states.length;
      }

      public int getNrDead() {
        return 0;
      }

      public void addListener(SimulationListener listener) {}

      public void forEachBoundaryRing(RingVisitor visitor) {}

      public Bounds getWorldBounds() {
        return null;
      }
    };
  }

  @Test
  void savesCountsPerHealthState(@TempDir Path dir) throws IOException {
    Path file = dir.resolve("simulation-1.csv");

    SimulationStatistics.saveToCSV(
        file.toString(),
        simulationWith(
            HealthState.Susceptible,
            HealthState.Susceptible,
            HealthState.Susceptible,
            HealthState.Infected,
            HealthState.Removed,
            HealthState.Removed));

    List<String> lines = Files.readAllLines(file);
    assertEquals(
        List.of(
            "Health State : Number",
            "Susceptible : 3",
            "Exposed : 0",
            "Infected : 1",
            "Removed : 2"),
        lines);
  }

  @Test
  void savesZeroCountsForEmptySimulation(@TempDir Path dir) throws IOException {
    Path file = dir.resolve("empty.csv");

    SimulationStatistics.saveToCSV(file.toString(), simulationWith());

    List<String> lines = Files.readAllLines(file);
    assertEquals(HealthState.values().length + 1, lines.size());
    assertTrue(lines.stream().skip(1).allMatch(l -> l.endsWith(" : 0")));
  }
}
