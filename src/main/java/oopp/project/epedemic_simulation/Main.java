package oopp.project.epedemic_simulation;

import static com.raylib.Raylib.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import oopp.project.epedemic_simulation.controller.Button;
import oopp.project.epedemic_simulation.controller.DropDown;
import oopp.project.epedemic_simulation.controller.SavedSimulationsPanel;
import oopp.project.epedemic_simulation.controller.Slider;
import oopp.project.epedemic_simulation.map.CityLoader;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.infection.Infection;
import oopp.project.epedemic_simulation.model.location.CentralLocation;
import oopp.project.epedemic_simulation.model.location.Locations;
import oopp.project.epedemic_simulation.model.region.CompositeRegion;
import oopp.project.epedemic_simulation.model.region.District;
import oopp.project.epedemic_simulation.model.region.LocationPlanner;
import oopp.project.epedemic_simulation.model.region.Region;
import oopp.project.epedemic_simulation.model.simulation.Simulation;
import oopp.project.epedemic_simulation.model.simulation.SimulationClock;
import oopp.project.epedemic_simulation.model.simulation.SimulationModel;
import oopp.project.epedemic_simulation.view.*;

public class Main {

  private static final int POPULATION = 10000;

  private static final int MAIN_WIDTH = 800;
  private static final int HEIGHT = 600;
  private static final int CONTROL_PANEL_WIDTH = 250;

  private static final int FALLBACK_WIDTH = 10000;
  private static final int FALLBACK_HEIGHT = 7500;
  private static final Path CACHE_DIR = Path.of("cache");
  private static final int ADMIN_LEVEL = 10;

  private static final double WORKPLACES_PER_KM2 = 0.5;
  private static final double SHOPS_PER_KM2 = 1.0;
  private static final int WORK_STAY = 300;
  private static final int SHOP_STAY = 60;

  public static void main(String[] args) {
    String cityName = args.length > 0 ? String.join(" ", args) : askForCity();
    Random random = new Random(1234);

    Region city;
    try {
      city = loadCity(cityName);
    } catch (IOException | IllegalArgumentException e) {
      System.err.println("Could not fetch \"" + cityName + "\": " + e.getMessage());
      return;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return;
    }

    Bounds world = city.getBoundingBox();
    double scale = Math.max(world.getWidth(), world.getHeigth()) / 1000.0;

    new LocationPlanner(
            WORKPLACES_PER_KM2, SHOPS_PER_KM2, scaled(15, scale), random, WORK_STAY, SHOP_STAY)
        .plan(city);
    printDistricts(city);

    List<CentralLocation> allLocations = new ArrayList<>();
    city.forEachDistrict(d -> d.forEachLocation(allLocations::add));
    Locations locations = new Locations(allLocations, 150 * scale);

    Infection infection = new Infection(scaled(5, scale), 300, 0.005, 20, random);
    Simulation simulation =
        new SimulationModel(
            city,
            world,
            POPULATION,
            infection,
            locations,
            random,
            scaled(10, scale),
            scaled(8, scale));

    SimulationClock clock = new SimulationClock();
    ControlWindow controlWindow = new ControlWindow(CONTROL_PANEL_WIDTH, HEIGHT);
    SavedSimulationsPanel savedPanel = new SavedSimulationsPanel();
    controlWindow
        .add(
            new DropDown(
                i -> System.out.println("symptom " + i),
                "Fever",
                "Cough",
                "Vomit",
                "Rash",
                "Sneeze"))
        .add(new Slider("Infection rate", 0f, 1f, 0.3f, v -> System.out.println("rate " + v)))
        .add(new Button(() -> clock.isRunning() ? "Pause" : "Start", clock::toggle))
        .add(
            new Button(
                () -> "Save",
                () -> {
                  String fileName = "simulation-" + (savedPanel.getSavedCount() + 1) + ".csv";
                  SimulationStatistics.saveToCSV(fileName, simulation);
                  savedPanel.addSavedSimulation(fileName);
                }))
        .add(savedPanel);

    SimulationWindow window =
        new SimulationWindow(
            HEIGHT,
            MAIN_WIDTH,
            new PersonRenderer(),
            new LocationRenderer(),
            simulation,
            controlWindow,
            new AreaRenderer());

    simulation.reset();
    while (!WindowShouldClose()) {
      if (clock.isRunning()) {
        simulation.tick();
      }
      window.update();
    }
    CloseWindow();
  }

  private static String askForCity() {
    IO.print(" What city do you want to simulate (empty = rectangle): ");
    return new Scanner(System.in).nextLine().trim();
  }

  private static Region loadCity(String cityName) throws IOException, InterruptedException {
    if (cityName.isBlank()) {
      District rect = new District("Rektangel", new Bounds(0, FALLBACK_WIDTH, 0, FALLBACK_HEIGHT));
      return new CompositeRegion("Rektangel", List.of(rect));
    }
    IO.println("Fetching " + cityName + " ...");
    return new CityLoader(CACHE_DIR).load(cityName, ADMIN_LEVEL);
  }

  private static void printDistricts(Region city) {
    city.forEachDistrict(
        d -> {
          int[] count = {0};
          d.forEachLocation(loc -> count[0]++);
          System.out.printf(
              "%-25s %7.2f km²  %3d platser%n", d.getName(), d.getAreaKm2(), count[0]);
        });
  }

  private static int scaled(int value, double scale) {
    return Math.max(1, (int) Math.round(value * scale));
  }
}
