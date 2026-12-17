package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

/** Draws each location as a circle if location is open, otherwise as a square */
public class LocationRenderer {
  private static final int FONT_SIZE = 14;
  private static final int MIN_RADIUS = 3; // pixels so that small locations are viewed

  /**
   * Draws the location
   *
   * @param name the name of the location
   * @param x x-coordinate of the location in screen pixels
   * @param y y-coordinate of the location in screen pixels
   * @param radius the size of the location
   * @param open {@code true} if it is an open location {@code false} otherwise
   */
  public void draw(String name, int x, int y, int radius, boolean open) {
    int r = Math.max(MIN_RADIUS, radius);
    if (open) {
      DrawCircleLines(x, y, r, GREEN);
    } else {
      DrawRectangleLines(x - radius, y - radius, r * 2, r * 2, ORANGE);
      DrawText(name, x - radius + 4, y - radius + 4, FONT_SIZE, DARKGRAY);
    }
  }
}
