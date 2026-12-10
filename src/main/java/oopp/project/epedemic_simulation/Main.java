package oopp.project.epedemic_simulation;

import static com.raylib.Raylib.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Random;
import oopp.project.epedemic_simulation.controller.Button;
import oopp.project.epedemic_simulation.controller.DropDown;
import oopp.project.epedemic_simulation.controller.Slider;
import oopp.project.epedemic_simulation.map.NominatimClient;
import oopp.project.epedemic_simulation.model.*;
import oopp.project.epedemic_simulation.view.ControlWindow;
import oopp.project.epedemic_simulation.view.LocationRenderer;
import oopp.project.epedemic_simulation.view.PersonRenderer;
import oopp.project.epedemic_simulation.view.SimulationWindow;

public class Main {

  private static final int POPULATION = 1000;

  private static final int MAIN_WIDTH = 800;
  private static final int SIDE_WIDTH = 200;
  private static final int WORLD_WIDTH = MAIN_WIDTH + SIDE_WIDTH;
  private static final int HEIGHT = 600;
  private static final int CONTROL_PANEL_WIDTH = 250;

  public static void main(String[] args) {
    PersonRenderer renderer = new PersonRenderer();
    Random random = new Random();
    Locations locations = createLocations(random);
    Infection infection = new Infection(20, 100, 0.005, 20, random);

    SimulationClock clock = new SimulationClock();

    ControlWindow controlWindow = new ControlWindow(CONTROL_PANEL_WIDTH, HEIGHT);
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
        .add(new Button(() -> clock.isRunning() ? "Pause" : "Start", clock::toggle));

    Simulation region =
        new Region(MAIN_WIDTH, HEIGHT, WORLD_WIDTH, POPULATION, infection, locations, random);

    SimulationWindow window =
        new SimulationWindow(
            HEIGHT,
            MAIN_WIDTH,
            new PersonRenderer(),
            new LocationRenderer(),
            region,
            controlWindow);

    region.reset();
    while (!WindowShouldClose()) {
      region.tick();
      window.update();
    }
    CloseWindow();
    NominatimClient client = new NominatimClient(Path.of("cashe"));
    try {
      String respense = client.FetchBoundary("Göteborg");
      IO.println(respense.length());
      IO.println(respense.substring(0, 300));
    } catch (IOException | InterruptedException e) {
      IO.println(e);
    }
  }

  private static Locations createLocations(Random random) {
    Locations locations = new Locations();

    String[] closedNames = {"Skola", "Kontor", "Sjukhus"};
    int slotHeight = HEIGHT / closedNames.length;
    int radius = Math.min(SIDE_WIDTH / 2 - 20, slotHeight / 2 - 20);
    int x = MAIN_WIDTH + SIDE_WIDTH / 2;
    for (int i = 0; i < closedNames.length; i++) {
      int y = slotHeight * i + slotHeight / 2;
      locations.add(new ClosedLocation(closedNames[i], x, y, radius, 150, random));
    }

    locations.add(new OpenLocation("Affär", 400, 450, 20, 30, 1.0, random));
    locations.add(new OpenLocation("Köpcentrum", 650, 450, 40, 60, 3.0, random));

    return locations;
  }
}
