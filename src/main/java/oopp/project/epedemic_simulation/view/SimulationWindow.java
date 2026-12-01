package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.model.ReadableRegion;

public class SimulationWindow {
  private final PersonRenderer personRenderer;
  private final LocationRenderer locationRenderer;
  private final ReadableRegion region;
  private final int mainWidth;
  private final int height;
  private final ControlWindow controlWindow;

  public SimulationWindow(
      int height,
      int mainWidth,
      PersonRenderer personRenderer,
      LocationRenderer locationRenderer,
      ReadableRegion region,
      ControlWindow controlWindow) {
    InitWindow(controlWindow.getWidth() + mainWidth, height, "EpedemiSimulator");
    SetTargetFPS(60);
    this.mainWidth = mainWidth;
    this.height = height;
    this.personRenderer = personRenderer;
    this.locationRenderer = locationRenderer;
    this.region = region;
    this.controlWindow = controlWindow;
  }

  public void update() {
    controlWindow.update();
    draw();
  }

  private void draw() {
    BeginDrawing();
    ClearBackground(RAYWHITE);

    int offset = controlWindow.getWidth();

    DrawRectangleLines(offset, 0, mainWidth, height, GRAY);
    region.forEachLocation(locationRenderer::draw);
    region.forEachPerson(personRenderer::draw);
    EndScissorMode();

    DrawRectangle(0, 0, offset, height, RAYWHITE);
    controlWindow.draw();
    DrawLine(offset, 0, offset, height, LIGHTGRAY);

    EndDrawing();
  }
}
