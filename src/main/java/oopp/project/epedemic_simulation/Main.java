package oopp.project.epedemic_simulation;

import static com.raylib.Raylib.*;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import oopp.project.epedemic_simulation.controller.*;
import oopp.project.epedemic_simulation.model.*;
import oopp.project.epedemic_simulation.view.*;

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
    Infection infection = new Infection(20, 100, 0.3, 20, random);

    SimulationClock clock = new SimulationClock();

    Simulation region =
        new Region(MAIN_WIDTH, HEIGHT, WORLD_WIDTH, POPULATION, infection, locations, random);

    SavedSimulations saved = new SavedSimulations();

    String[] symptomLabels =
        java.util.Arrays.stream(AllSymptom.values())
            .map(AllSymptom::getLabel)
            .toArray(String[]::new);
    DropDownView symptomView = new DropDownView(symptomLabels);
    SliderView rView = new SliderView("Infection rate", 0f, 1f, 0.3f);
    ButtonView toggleView = new ButtonView(() -> clock.isRunning() ? "Pause" : "Start");
    ButtonView saveView = new ButtonView(() -> "Save");
    SavedSimulationsView savedView = new SavedSimulationsView(saved::getAll);

    /*ControlPanel*/
    ControlWindow controlWindow = new ControlWindow(CONTROL_PANEL_WIDTH, HEIGHT);
    controlWindow.add(symptomView).add(rView).add(toggleView).add(saveView).add(savedView);

    ControlPanelController controlPanel = new ControlPanelController();
    controlPanel
        .add(new DropDownController(symptomView, i -> infection.setSymptom(AllSymptom.values()[i])))
        .add(new SliderController(rView, v -> infection.setInfectionRate(v)))
        .add(new ButtonController(toggleView, clock::toggle))
        .add(
            new ButtonController(
                saveView,
                () -> {
                  String fileName = "simulation-" + (saved.getCount() + 1) + ".csv";
                  SimulationStatistics.saveToCSV(fileName, region);
                  saved.add(fileName);
                }))
        .add(new SavedSimulationsController(savedView, saved::getAll, Main::openFile));

    // Simulation region =
    // new Region(MAIN_WIDTH, HEIGHT, WORLD_WIDTH, POPULATION, infection, locations, random);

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
      controlPanel.handleInput();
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

  private static void openFile(String fileName) {
    try {
      Desktop.getDesktop().open(new File(fileName));
    } catch (IOException e) {
      System.out.println("Could not open CSV file: " + e.getMessage());
    }
  }
}
