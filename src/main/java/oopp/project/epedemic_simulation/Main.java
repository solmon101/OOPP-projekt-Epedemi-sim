package oopp.project.epedemic_simulation;

import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.controller.Controller;
import oopp.project.epedemic_simulation.model.Model;
import oopp.project.epedemic_simulation.view.View;

public class Main {
  private static final int SCREEN_WIDTH = 800;
  private static final int SCREEN_HEIGHT = 450;
  private static final int FRAMES_PER_SECOND = 60;
  private static final String TITLE = "Epedemic Simulator";

  public static void main(String[] args) {
    InitWindow(SCREEN_WIDTH, SCREEN_HEIGHT, TITLE);
    SetTargetFPS(FRAMES_PER_SECOND);

    Model model = new Model();
    View view = new View(model);
    Controller controller = new Controller(model);

    while (!WindowShouldClose()) {
      model.update(GetFrameTime());
      view.update();
      controller.update();
    }

    CloseWindow();
  }
}
