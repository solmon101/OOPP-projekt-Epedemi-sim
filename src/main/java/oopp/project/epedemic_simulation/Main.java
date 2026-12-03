package oopp.project.epedemic_simulation;

// javax.swing.Timer, NOT java.util.Timer
import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.model.*;
import oopp.project.epedemic_simulation.view.PersonRenderer;
import oopp.project.epedemic_simulation.view.SimulationWindow;

import java.util.Random;

public class Main {

  private static final int POPULATION = 1000;
  private static final int TICK_MS = 40; // about 25 updates per second
  private static final int PANEL_WIDTH = 800;
  private static final int PANEL_HEIGHT = 600;

  public static void main(String[] args) {
    PersonRenderer renderer = new PersonRenderer();
    Random random = new Random();
    Simulation region =
        new Region(PANEL_WIDTH, PANEL_HEIGHT, POPULATION, new Infection(20, 100, 50, 20, random));
    SimulationWindow window = new SimulationWindow(PANEL_WIDTH, PANEL_HEIGHT, renderer, region);

    region.reset();

    while (!WindowShouldClose()) {
      region.tick();
      window.update();
    }

    CloseWindow();
  }
}
