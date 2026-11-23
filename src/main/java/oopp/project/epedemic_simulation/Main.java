package oopp.project.epedemic_simulation;

import java.awt.*;
import javax.swing.SwingUtilities;
import javax.swing.Timer; // javax.swing.Timer, NOT java.util.Timer
import oopp.project.epedemic_simulation.model.*;
import oopp.project.epedemic_simulation.view.ColorScheme;
import oopp.project.epedemic_simulation.view.PersonRenderer;
import oopp.project.epedemic_simulation.view.SimulationPanel;
import oopp.project.epedemic_simulation.view.SimulationWindow;

public class Main {

  private static final int POPULATION = 1000;
  private static final int TICK_MS = 40; // about 25 updates per second
  private static final int PANEL_WIDTH = 800;
  private static final int PANEL_HEIGHT = 600;

  public static void main(String[] args) {
    // All Swing code should run on Swing's own thread
    SwingUtilities.invokeLater(Main::start);
  }

  private static void start() {
    // ---- Model ----
    // Swap this line for the real Region when it's done; nothing in view needs to change.
    Simulation region =
        new Region(PANEL_WIDTH, PANEL_HEIGHT, POPULATION, new Infection(20, 70, 50));

    // ---- View ----
    ColorScheme colors = new ColorScheme();
    PersonRenderer renderer = new PersonRenderer(colors);

    SimulationPanel simulationPanel =
        new SimulationPanel(region, renderer, PANEL_WIDTH, PANEL_HEIGHT);

    // Observer: the panels want to know when the model changes
    region.addListener(simulationPanel);

    SimulationWindow window = new SimulationWindow(simulationPanel);
    window.setVisible(true);

    // ---- Temporary "controller" ----
    // Moves the simulation one step every TICK_MS milliseconds.
    region.reset();
    Timer timer = new Timer(TICK_MS, e -> region.tick());
    timer.start();
  }
}
