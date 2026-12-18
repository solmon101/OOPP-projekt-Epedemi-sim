package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.model.simulation.HealthStatisticsHistory;
import oopp.project.epedemic_simulation.model.simulation.ReadableSimulation;

/**
 * The application window, the control panel on the left, the map in the middle and the health
 * statistics on the right.
 *
 * <p>Opens the raylib window when it is created, and draws everything once per call to {@link
 * #update()}. The map is drawn in world coordinates converted to the screen by a {@link Viewport},
 * so the whole simulated area always fits the middle part of the window.
 *
 * <p>Only reads the simulation, it never changes it.
 */
public class SimulationWindow {
  private final PersonRenderer personRenderer;
  private final LocationRenderer locationRenderer;
  private final AreaRenderer areaRenderer;
  private final ReadableSimulation simulation;
  private final int mainWidth;
  private final int height;
  private final ControlWindow controlWindow;
  private final HealthStatisticsHistory statisticsHistory;
  private final HealthChartRenderer chartRenderer;
  private final LegendRenderer legendRenderer;

  private final Viewport viewport;
  private static final int MARGIN = 20;

  /**
   * Opens the window and prepares the map's scaling.
   *
   * <p>The window is laid out as three parts side by side. The left and right parts are both as
   * wide as the control panel, and the middle part is {@code mainWidth} wide.
   *
   * <p>Opening the window is a side effect: create only one {@code SimulationWindow}, and close it
   * with {@code CloseWindow()} when the program ends.
   *
   * @param height the window's height in pixels
   * @param mainWidth the width of the map in pixels
   * @param personRenderer draws each person
   * @param locationRenderer draws each location
   * @param region the simulation to show
   * @param controlWindow the control panel; its width also sets the width of the right panel
   * @param areaRenderer draws the outline of the simulated area
   * @param statisticsHistory the health statistics over time, shown as a chart
   */
  public SimulationWindow(
      int height,
      int mainWidth,
      PersonRenderer personRenderer,
      LocationRenderer locationRenderer,
      ReadableSimulation region,
      ControlWindow controlWindow,
      AreaRenderer areaRenderer,
      HealthStatisticsHistory statisticsHistory) {
    int offset = controlWindow.getWidth();

    // Left panel + map + right panel, where both panels are as wide as the control panel
    InitWindow(offset + mainWidth + offset, height, "Epidemic Simulator");
    SetTargetFPS(60);
    this.mainWidth = mainWidth;
    this.height = height;
    this.personRenderer = personRenderer;
    this.locationRenderer = locationRenderer;
    this.areaRenderer = areaRenderer;
    this.simulation = region;
    this.controlWindow = controlWindow;
    // The world never changes size, so the scaling is computed once
    this.viewport = new Viewport(region.getWorldBounds(), offset, 0, mainWidth, height, MARGIN);
    this.statisticsHistory = statisticsHistory;
    this.chartRenderer = new HealthChartRenderer();
    this.legendRenderer = new LegendRenderer(new ColorScheme());
  }

  /** Draws one frame, call once per iteration of the main loop */
  public void update() {
    draw();
  }

  /** Draws one frame with all renderers */
  private void draw() {
    BeginDrawing();
    ClearBackground(RAYWHITE);

    int offset = controlWindow.getWidth();

    // Clip to the map so nothing drawn near its edge spills onto the panels
    BeginScissorMode(offset, 0, mainWidth, height);

    // Drawn back to front: outline, then locations, then people on top
    simulation.forEachBoundaryRing(this::drawRing);
    // for fewer locations you can uncomment this, but it becomes really cluttered when there are
    // many locations
    /*region.forEachLocation(
    (name, x, y, radius, open) ->
        locationRenderer.draw(
            name,
            viewport.toScreenX(x),
            viewport.toScreenY(y),
            viewport.toScreenLength(radius),
            open));*/
    simulation.forEachPerson(
        (x, y, state) -> personRenderer.draw(viewport.toScreenX(x), viewport.toScreenY(y), state));
    EndScissorMode();

    legendRenderer.draw(offset + 15, 15);

    // Required by the OpenStreetMap licence whenever map data is shown
    DrawText("MapData: © OpenStreetMap contributors", offset + 10, height - 18, 12, GRAY);

    controlWindow.draw();

    drawRightPanel(offset);

    DrawLine(offset, 0, offset, height, LIGHTGRAY);
    DrawLine(offset + mainWidth, 0, offset + mainWidth, height, LIGHTGRAY);
    EndDrawing();
  }

  /**
   * Converts a ring from world coordinates to screen and then draws it
   *
   * @param xs all x-coordinates of the ring in world units
   * @param ys all y-coordinates of the ring in world units
   */
  private void drawRing(int[] xs, int[] ys) {
    int[] sx = new int[xs.length];
    int[] sy = new int[ys.length];
    for (int i = 0; i < xs.length; i++) {
      sx[i] = viewport.toScreenX(xs[i]);
      sy[i] = viewport.toScreenY(ys[i]);
    }
    areaRenderer.draw(sx, sy);
  }

  /**
   * Draws the title and the health chart in the right panel.
   *
   * @param offset the width of each side panel, in pixels
   */
  private void drawRightPanel(int offset) {

    int panelX = offset + mainWidth;

    DrawText("Health Statistics", panelX + 20, 40, 20, BLACK);

    // 20 px padding on each side; room for the title above and a margin below
    int chartX = panelX + 20;
    int chartY = 100;
    int chartWidth = offset - 40;
    int chartHeight = height - 140;

    chartRenderer.draw(
        statisticsHistory.getHistory(),
        chartX,
        chartY,
        chartWidth,
        chartHeight,
        simulation.getPopulation());
  }
}
