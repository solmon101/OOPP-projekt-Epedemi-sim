package oopp.project.epedemic_simulation;

import java.io.FileWriter;
import java.io.IOException;
import oopp.project.epedemic_simulation.model.infection.HealthState;
import oopp.project.epedemic_simulation.model.simulation.ReadableSimulation;

/** Collects statistics from a simulation and saves them to a file. */
public class SimulationStatistics {

  /** Writes the number of persons in each health state to a CSV file. */
  public static void saveToCSV(String fileName, ReadableSimulation region) {

    int[] counts = new int[HealthState.values().length];

    region.forEachPerson(
        (x, y, state) -> {
          counts[state.ordinal()]++;
        });

    try (FileWriter writer = new FileWriter(fileName)) {

      writer.write("Health State : Number\n");

      for (HealthState state : HealthState.values()) {
        writer.write(state + " : " + counts[state.ordinal()] + "\n");
      }

      System.out.println("Saved statistics to " + fileName);

    } catch (IOException e) {
      System.out.println("Could not save CSV file: " + e.getMessage());
    }
  }
}
