package oopp.project.epedemic_simulation;

import static com.raylib.Raylib.*;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import oopp.project.epedemic_simulation.controller.*;
import oopp.project.epedemic_simulation.map.CityLoader;
import oopp.project.epedemic_simulation.model.SavedSimulations;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.infection.AllSymptom;
import oopp.project.epedemic_simulation.model.infection.Infection;
import oopp.project.epedemic_simulation.model.location.CentralLocation;
import oopp.project.epedemic_simulation.model.location.Locations;
import oopp.project.epedemic_simulation.model.picking.DistanceDecay;
import oopp.project.epedemic_simulation.model.picking.ExponentialDecay;
import oopp.project.epedemic_simulation.model.region.CompositeRegion;
import oopp.project.epedemic_simulation.model.region.District;
import oopp.project.epedemic_simulation.model.region.LocationPlanner;
import oopp.project.epedemic_simulation.model.region.Region;
import oopp.project.epedemic_simulation.model.simulation.HealthStatisticsHistory;
import oopp.project.epedemic_simulation.model.simulation.Simulation;
import oopp.project.epedemic_simulation.model.simulation.SimulationClock;
import oopp.project.epedemic_simulation.model.simulation.SimulationModel;
import oopp.project.epedemic_simulation.view.*;

/**
 * Starts the epidemic simulator: loads a city, builds the model, view and controllers, and runs
 * the main loop.
 *
 * <p>This is the only place where the parts are created and connected. The model, view and
 * controllers never create each other; they get what they need from here.
 *
 * <p>All distances are in decimetres (dm) and all times in ticks. One tick is one simulated
 * minute.
 */
public class Main {

  // --- Population and window ---
  private static final int POPULATION = 50_000;

  private static final int MAIN_WIDTH = 800; // pixels
  private static final int HEIGHT = 600; // pixels
  private static final int CONTROL_PANEL_WIDTH = 250; // pixels

  // --- Map ---
  private static final int FALLBACK_WIDTH_DM = 10_000; // rectangle used when no city is given
  private static final int FALLBACK_HEIGHT_DM = 7_500;
  private static final Path CACHE_DIR = Path.of("cache");
  private static final int ADMIN_LEVEL = 10; // OpenStreetMap level for Swedish city districts

  // --- Locations ---
  private static final double WORKPLACES_PER_KM2 = 0.2;
  private static final double SHOPS_PER_KM2 = 0.3;
  private static final int WORK_STAY_TICKS = 480; // 8 hours
  private static final int SHOP_STAY_TICKS = 30;
  private static final int LOCATION_RADIUS_DM = 300; // 30 m

  // How far people are willing to go: at the scale distance, a place is picked about a third
  // as often as one next door; beyond the max, never
  private static final int SHOPPING_DISTANCE_SCALE_DM = 30_000; // 3 km
  private static final int COMMUTING_DISTANCE_SCALE_DM = 50_000; // 5 km
  private static final int MAX_COMMUTE_DM = 600_000; // 60 km

  // --- Infection ---
  private static final int INFECTION_RADIUS_DM = 800; // 80 m
  private static final int SICK_TIME_TICKS = 10_080; // 7 days
  private static final double INFECTION_CHANCE = 0.005; // per contact and tick
  private static final int INCUBATION_TICKS = 4_320; // 3 days

  // --- Movement ---
  private static final int WANDER_STEP_DM_PER_TICK = 200; // longest step, 20 m per minute
  private static final int TRAVEL_SPEED_DM_PER_TICK = 4_000; // about 24 km/h

  // --- Main loop ---
  private static final int TICKS_PER_FRAME = 1;
  private static final int FRAMES_PER_RECORD = 120; // record statistics every 2 s at 60 FPS

  /**
   * Runs the simulator.
   *
   * @param args an optional city name, e.g. {@code Göteborg}; if left out, the user is asked.
   *     An empty name gives a plain rectangle instead of a city.
   */
  public static void main(String[] args) {
    String cityName = args.length > 0 ? String.join(" ", args) : askForCity();
    // Fixed seed: the same city and settings give the same run every time
    Random random = new Random(1234);

    // --- Map: load the city and its districts ---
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

    // --- Model: locations, infection and the simulation ---
    new LocationPlanner(
            WORKPLACES_PER_KM2,
            SHOPS_PER_KM2,
            LOCATION_RADIUS_DM,
            random,
            WORK_STAY_TICKS,
            SHOP_STAY_TICKS)
            .plan(city);
    printDistricts(city);

    List<CentralLocation> allLocations = new ArrayList<>();
    city.forEachDistrict(d -> d.forEachLocation(allLocations::add));

    DistanceDecay shoppingDistance = new ExponentialDecay(SHOPPING_DISTANCE_SCALE_DM);
    DistanceDecay commutingDistance =
            new ExponentialDecay(COMMUTING_DISTANCE_SCALE_DM, MAX_COMMUTE_DM);
    Locations locations = new Locations(allLocations, shoppingDistance, commutingDistance);

    Infection infection =
            new Infection(
                    INFECTION_RADIUS_DM, SICK_TIME_TICKS, INFECTION_CHANCE, INCUBATION_TICKS, random);
    Simulation simulation =
            new SimulationModel(
                    city,
                    POPULATION,
                    infection,
                    locations,
                    random,
                    WANDER_STEP_DM_PER_TICK,
                    TRAVEL_SPEED_DM_PER_TICK);

    SimulationClock clock = new SimulationClock();
    SavedSimulations saved = new SavedSimulations();
    HealthStatisticsHistory statisticsHistory = new HealthStatisticsHistory();

    // --- View: the widgets in the control panel ---
    String[] symptomLabels =
            Arrays.stream(AllSymptom.values()).map(AllSymptom::getLabel).toArray(String[]::new);
    DropDownView symptomView = new DropDownView(symptomLabels);
    SliderView rView = new SliderView("Infection rate", 0f, 1f, 0.3f);
    ButtonView toggleView = new ButtonView(() -> clock.isRunning() ? "Pause" : "Start");
    ButtonView saveView = new ButtonView(() -> "Save");
    SavedSimulationsView savedView = new SavedSimulationsView(saved::getAll);

    ControlWindow controlWindow = new ControlWindow(CONTROL_PANEL_WIDTH, HEIGHT);
    controlWindow.add(symptomView).add(rView).add(toggleView).add(saveView).add(savedView);

    // --- Controllers: what each widget does ---
    ControlPanelController controlPanel = new ControlPanelController();
    controlPanel
            .add(new DropDownController(symptomView, i -> infection.setSymptom(AllSymptom.values()[i])))
            .add(new SliderController(rView, v -> infection.setInfectionRate(v)))
            .add(new ButtonController(toggleView, clock::toggle))
            .add(new ButtonController(saveView, () -> saveStatistics(simulation, saved)))
            .add(new SavedSimulationsController(savedView, saved::getAll, Main::openFile));

    //Opens the window, so it must come before anything that draws
    SimulationWindow window =
            new SimulationWindow(
                    HEIGHT,
                    MAIN_WIDTH,
                    new PersonRenderer(),
                    new LocationRenderer(),
                    simulation,
                    controlWindow,
                    new AreaRenderer(),
                    statisticsHistory);

    simulation.reset();

    statisticsHistory.clear();
    statisticsHistory.record(simulation);

    // --- Main loop: input, then simulation, then drawing; once per frame ---
    int framesSinceRecord = 0;
    while (!WindowShouldClose()) {
      controlPanel.handleInput();

      if (clock.isRunning()) {
        for (int i = 0; i < TICKS_PER_FRAME; i++) {
          simulation.tick();
        }
        //Recording every frame would make the chart's history grow very fast
        framesSinceRecord++;
        if (framesSinceRecord == FRAMES_PER_RECORD) {
          statisticsHistory.record(simulation);
          framesSinceRecord = 0;
        }
      }
      window.update();
    }
    CloseWindow();
  }

  /**
   * Asks the user for a city name in the terminal. An empty answer gives the rectangle.
   */
  private static String askForCity() {
    IO.print(" What city do you want to simulate (empty = rectangle): ");
    return new Scanner(System.in).nextLine().trim();
  }

  /**
   * Loads a city with its districts, or a plain rectangle if no name is given.
   *
   * <p>The rectangle is wrapped as a city with a single district, so the rest of the program
   * does not need to know which one it got.
   * @throws IOException if the map services cannot be reached
   * @throws IllegalArgumentException if the city is not found
   */
  private static Region loadCity(String cityName) throws IOException, InterruptedException {
    if (cityName.isBlank()) {
      District rect =
              new District("Rektangel", new Bounds(0, FALLBACK_WIDTH_DM, 0, FALLBACK_HEIGHT_DM));
      return new CompositeRegion("Rektangel", List.of(rect));
    }
    IO.println("Fetching " + cityName + " ...");
    return new CityLoader(CACHE_DIR).load(cityName, ADMIN_LEVEL);
  }

  /**
   * Prints each district's area and number of locations, to check that the city loaded right
   */
  private static void printDistricts(Region city) {
    city.forEachDistrict(
            d -> {
              int[] count = {0}; // an array, since a lambda cannot change a local int
              d.forEachLocation(loc -> count[0]++);
              System.out.printf(
                      "%-25s %7.2f km²  %3d platser%n", d.getName(), d.getAreaKm2(), count[0]);
            });
  }

  /**
   * Saves the current statistics to a new numbered CSV file and remembers its name.
   * @param simulation the {@code Simulation} to get statistcs from
   * @param saved used to get correct filename
   */
  private static void saveStatistics(Simulation simulation, SavedSimulations saved) {
    String fileName = "simulation-" + (saved.getCount() + 1) + ".csv";
    SimulationStatistics.saveToCSV(fileName, simulation);
    saved.add(fileName);
  }

  /**
   Opens a file in the program the operating system uses for its type, e.g. Excel for CSV.
   @param fileName name of the file
   */
  private static void openFile(String fileName) {
    try {
      Desktop.getDesktop().open(new File(fileName));
    } catch (IOException e) {
      System.out.println("Could not open CSV file: " + e.getMessage());
    }
  }
}
