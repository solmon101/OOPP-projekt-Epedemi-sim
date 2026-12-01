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
  private final PersonRenderer renderer;
  private final ReadableRegion region;
  private final int height;
  private final ControllWindow controllWindow;

  public SimulationWindow(
      int panelWidth,
      int height,
      PersonRenderer renderer,
      ReadableRegion region,
      ControllWindow controllWindow) {
    InitWindow(panelWidth + controllWindow.getWidth(), height, "EpedemiSimulator");
    SetTargetFPS(60);
    this.renderer = renderer;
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
    region.forEachPerson((x, y, state) -> renderer.draw(x + controllWindow.getWidth(), y, state));
    DrawLine(controllWindow.getWidth(), 0, controllWindow.getWidth(), height, LIGHTGRAY);
    EndDrawing();
  }
}
