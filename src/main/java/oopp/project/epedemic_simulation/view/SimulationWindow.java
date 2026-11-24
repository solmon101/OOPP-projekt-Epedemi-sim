package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.model.ReadableRegion;

public class SimulationWindow {
  private final PersonRenderer renderer;
  private final ReadableRegion region;

  public SimulationWindow(int width, int heigth, PersonRenderer renderer, ReadableRegion region) {
    InitWindow(width, heigth, "EpedemiSimulator");
    SetTargetFPS(60);
    this.renderer = renderer;
    this.region = region;
  }

  public void update() {
    draw();
  }

  private void draw() {
    BeginDrawing();
    ClearBackground(RAYWHITE);
    region.forEachPerson((x, y, state) -> renderer.draw(x, y, state));
    EndDrawing();
  }
}
