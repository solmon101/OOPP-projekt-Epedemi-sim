package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

/** Draw each location as a circle if location is open, otherwise as a square */
public class LocationRenderer {
  private static final int FONT_SIZE = 14;

  /**
   * Draws the location
   *
   * @param name the name of the location
   * @param x x-coordinate of the location
   * @param y y-coordinate of the location
   * @param radius the size of the location
   * @param open {@code true} if it is an open location {@code false} otherwise
   */
  public void draw(String name, int x, int y, int radius, boolean open) {
    if (open) {
      DrawCircleLines(x, y, Math.max(3, radius), GREEN);
    } else {
      DrawRectangleLines(x - radius, y - radius, 2 * radius, 2 * radius, ORANGE);
      DrawText(name, x - radius + 4, y - radius + 4, FONT_SIZE, DARKGRAY);
    }
  }
}
