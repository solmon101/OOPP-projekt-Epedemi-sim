package oopp.project.epedemic_simulation;

import static com.raylib.Raylib.*;

import java.util.Random;
import oopp.project.epedemic_simulation.controller.ControlPanelFactory;
import oopp.project.epedemic_simulation.controller.ControlSetup;
import oopp.project.epedemic_simulation.controller.InputMouse;
import oopp.project.epedemic_simulation.controller.Mouse;
import oopp.project.epedemic_simulation.model.*;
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
    Infection infection = new Infection(20, 100, 0.5, 20, random);

    SimulationClock clock = new SimulationClock();

    ControlSetup controls =
        ControlPanelFactory.create(CONTROL_PANEL_WIDTH, HEIGHT, infection, clock);
    Mouse mouse = new InputMouse();

    Simulation region =
        new Region(MAIN_WIDTH, HEIGHT, WORLD_WIDTH, POPULATION, infection, locations, random);

    SimulationWindow window =
        new SimulationWindow(
            HEIGHT,
            MAIN_WIDTH,
            new PersonRenderer(),
            new LocationRenderer(),
            region,
            controls.window());

    region.reset();
    while (!WindowShouldClose()) {
      controls.panel().update(mouse);
      if (clock.isRunning()) {
        region.tick();
      }
      window.update();
    }
    CloseWindow();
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
