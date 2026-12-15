package oopp.project.epedemic_simulation;

import static com.raylib.Raylib.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import oopp.project.epedemic_simulation.controller.Button;
import oopp.project.epedemic_simulation.controller.DropDown;
import oopp.project.epedemic_simulation.controller.SavedSimulationsPanel;
import oopp.project.epedemic_simulation.controller.Slider;
import oopp.project.epedemic_simulation.map.GeoJsonParser;
import oopp.project.epedemic_simulation.map.MapProjection;
import oopp.project.epedemic_simulation.map.NominatimClient;
import oopp.project.epedemic_simulation.map.OverPassClient;
import oopp.project.epedemic_simulation.model.geometry.Area;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.geometry.PolygonArea;
import oopp.project.epedemic_simulation.model.infection.Infection;
import oopp.project.epedemic_simulation.model.location.*;
import oopp.project.epedemic_simulation.model.simulation.Simulation;
import oopp.project.epedemic_simulation.model.simulation.SimulationClock;
import oopp.project.epedemic_simulation.model.simulation.SimulationModel;
import oopp.project.epedemic_simulation.view.*;

public class Main {

  private static final int POPULATION = 10000;

  private static final int MAIN_WIDTH = 800;
  private static final int HEIGHT = 600;
  private static final int CONTROL_PANEL_WIDTH = 250;

  private static final double SIDE_SHARE = 0.25;
  private static final int FALLBACK_WIDTH = 10000;
  private static final int FALLBACK_HEIGHT = 7500;
  private static final Path CACHE_DIR = Path.of("cache");

  public static void main(String[] args) {
    String city = args.length > 0 ? String.join(" ", args) : askForCity();

    Area livingArea;
    try {
      livingArea = loadArea(city);
    } catch (IOException | IllegalArgumentException e) {
      System.err.println("Could not fetch \"" + city + "\": " + e.getMessage());
      return;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      return;
    }

    Bounds box = livingArea.getBoundingBox();
    int sideWidth = (int) Math.round(box.getWidth() * SIDE_SHARE);
    Bounds world =
        new Bounds(box.getMinX(), box.getMaxX() + sideWidth, box.getMinY(), box.getMaxY());

    double scale = Math.max(box.getWidth(), box.getHeigth()) / 1000.0;

    Random random = new Random();
    Locations locations = createLocations(livingArea, sideWidth, scale, random);
    Infection infection = new Infection(scaled(5, scale), 300, 0.005, 20, random);
    Simulation region =
        new SimulationModel(
            livingArea,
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
                  SimulationStatistics.saveToCSV(fileName, region);
                  savedPanel.addSavedSimulation(fileName);
                }))
        .add(savedPanel);

    SimulationWindow window =
        new SimulationWindow(
            HEIGHT,
            MAIN_WIDTH,
            new PersonRenderer(),
            new LocationRenderer(),
            region,
            controlWindow,
            new AreaRenderer());

    region.reset();
    while (!WindowShouldClose()) {
      if (clock.isRunning()) {
        region.tick();
      }
      window.update();
    }
    CloseWindow();
    OverPassClient overPassClient = new OverPassClient();
    try {
      overPassClient.findSubareas(935611, 10);
    } catch (IOException | InterruptedException e) {
      IO.println(e);
    }
  }

  private static String askForCity() {
    IO.print(" What city do you want to simulate (empty = rectangle): ");
    return new Scanner(System.in).nextLine().trim();
  }

  private static Area loadArea(String city) throws IOException, InterruptedException {
    if (city.isBlank()) {
      return new Bounds(0, FALLBACK_WIDTH, 0, FALLBACK_HEIGHT);
    }
    IO.println("Fetching " + city + " ...");
    String geoJson = new NominatimClient(CACHE_DIR).FetchBoundary(city);
    List<List<double[]>> rings = new GeoJsonParser().firstBoundary(geoJson);
    MapProjection projection = new MapProjection(rings);
    return new PolygonArea(projection.toWorld(rings));
  }

  private static Locations createLocations(Area area, int sideWidth, double scale, Random random) {
    Locations locations = new Locations(150 * scale);
    Bounds box = area.getBoundingBox();

    String[] closedNames = {"Skola", "Kontor", "Sjukhus"};
    int slotHeight = box.getHeigth() / closedNames.length;
    int radius = (int) (Math.min(sideWidth, slotHeight) / 2 * 0.8);
    int x = box.getMaxX() + sideWidth / 2;
    for (int i = 0; i < closedNames.length; i++) {
      int y = box.getMinY() + slotHeight * i + slotHeight / 2;
      locations.add(new ClosedLocation(closedNames[i], x, y, radius, 150, random));
    }

    for (int i = 1; i <= 3; i++) {
      int[] p = area.randomPoint(random);
      double attractiveness = (i == 3) ? 3.0 : 1.0;
      locations.add(
          new OpenLocation("Shop " + i, p[0], p[1], scaled(20, scale), 30, attractiveness, random));
    }
    return locations;
  }

  private static int scaled(int value, double scale) {
    return Math.max(1, (int) Math.round(value * scale));
  }
}
