package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.model.simulation.ReadableSimulation;

public class SimulationWindow {
  private final PersonRenderer personRenderer;
  private final LocationRenderer locationRenderer;
  private final AreaRenderer areaRenderer;
  private final ReadableSimulation region;
  private final int mainWidth;
  private final int height;
  private final ControlWindow controlWindow;

  private final Viewport viewport;
  private static final int MARGIN = 20;

  public SimulationWindow(
      int height,
      int mainWidth,
      PersonRenderer personRenderer,
      LocationRenderer locationRenderer,
      ReadableSimulation region,
      ControlWindow controlWindow,
      AreaRenderer areaRenderer) {
    int offset = controlWindow.getWidth();

    InitWindow(offset + mainWidth, height, "EpedemiSimulator");
    SetTargetFPS(60);
    this.mainWidth = mainWidth;
    this.height = height;
    this.personRenderer = personRenderer;
    this.locationRenderer = locationRenderer;
    this.areaRenderer = areaRenderer;
    this.region = region;
    this.controlWindow = controlWindow;
    this.viewport = new Viewport(region.getWorldBounds(), offset, 0, mainWidth, height, MARGIN);
  }

  public void update() {
    controlWindow.update();
    draw();
  }

  private void draw() {
    BeginDrawing();
    ClearBackground(RAYWHITE);

    int offset = controlWindow.getWidth();

    BeginScissorMode(offset, 0, mainWidth, height);
    region.forEachBoundaryRing(this::drawRing);
    region.forEachLocation(
        (name, x, y, radius, open) ->
            locationRenderer.draw(
                name,
                viewport.toScreenX(x),
                viewport.toScreenY(y),
                viewport.toScreenLength(radius),
                open));
    region.forEachPerson(
        (x, y, state) -> personRenderer.draw(viewport.toScreenX(x), viewport.toScreenY(y), state));
    EndScissorMode();

    DrawText("MapData: OpenStreetMao contributors", offset + 10, height - 18, 12, GRAY);

    controlWindow.draw();
    DrawLine(offset, 0, offset, height, LIGHTGRAY);

    EndDrawing();
  }

  private void drawRing(int[] xs, int[] ys) {
    int[] sx = new int[xs.length];
    int[] sy = new int[ys.length];
    for (int i = 0; i < xs.length; i++) {
      sx[i] = viewport.toScreenX(xs[i]);
      sy[i] = viewport.toScreenY(ys[i]);
    }
    areaRenderer.draw(sx, sy);
  }
}
