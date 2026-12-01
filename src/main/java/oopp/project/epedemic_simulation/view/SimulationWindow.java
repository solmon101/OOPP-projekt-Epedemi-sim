package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.LIGHTGRAY;
import static com.raylib.Colors.RAYWHITE;
import static com.raylib.Raylib.BeginDrawing;
import static com.raylib.Raylib.ClearBackground;
import static com.raylib.Raylib.DrawLine;
import static com.raylib.Raylib.EndDrawing;
import static com.raylib.Raylib.InitWindow;
import static com.raylib.Raylib.SetTargetFPS;

import oopp.project.epedemic_simulation.model.ReadableRegion;

public class SimulationWindow {
  private final PersonRenderer personRenderer;
  private final LocationRenderer locationRenderer;
  private final ReadableRegion region;
  private final int mainWidth;
  private final int height;
  private final ControllWindow controllWindow;

  public SimulationWindow(
      int worldWidth,
      int height,
      int mainWidth,
      PersonRenderer personRenderer,
      LocationRenderer locationRenderer,
      ReadableRegion region, 
      ControllWindow controllWindow) {
    InitWindow(worldWidth + controllWindow.getWidth(), height, "EpedemiSimulator");
    SetTargetFPS(60);
    this.mainWidth = mainWidth;
    this.height = height;
    this.personRenderer = personRenderer;
    this.locationRenderer = locationRenderer;
    this.region = region;
    this.height = height;
    this.controllWindow = controllWindow;
  }

  public void update() {
    draw();
  }

  private void draw() {
    BeginDrawing();
    ClearBackground(RAYWHITE);

    controllWindow.draw();
    DrawRectangleLines(0, 0, mainWidth, height, GRAY);
    region.forEachLocation(locationRenderer::draw);
    region.forEachPerson(personRenderer::draw);
    DrawLine(controllWindow.getWidth(), 0, controllWindow.getWidth(), height, LIGHTGRAY);

    EndDrawing();
  }
}
