package oopp.project.epedemic_simulation;

// javax.swing.Timer, NOT java.util.Timer
import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.model.*;
import oopp.project.epedemic_simulation.view.ControllWindow;
import oopp.project.epedemic_simulation.view.PersonRenderer;
import oopp.project.epedemic_simulation.view.SimulationWindow;

public class Main {

  private static final int POPULATION = 1000;
  private static final int TICK_MS = 40; // about 25 updates per second
  private static final int PANEL_WIDTH = 800;
  private static final int PANEL_HEIGHT = 600;
  private static final int CONTROL_PANEL_WIDTH = 250;

  public static void main(String[] args) {
    PersonRenderer renderer = new PersonRenderer();
    ControllWindow controllWindow = new ControllWindow(CONTROL_PANEL_WIDTH, PANEL_HEIGHT);
    Simulation region =
        new Region(PANEL_WIDTH, PANEL_HEIGHT, POPULATION, new Infection(20, 100, 50, 20));
    SimulationWindow window =
        new SimulationWindow(PANEL_WIDTH, PANEL_HEIGHT, renderer, region, controllWindow);

    region.reset();

    while (!WindowShouldClose()) {
      region.tick();
      window.update();
    }

    CloseWindow();
  }
}
