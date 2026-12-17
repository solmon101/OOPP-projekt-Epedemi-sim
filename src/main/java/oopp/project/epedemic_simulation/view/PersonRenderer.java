package oopp.project.epedemic_simulation.view;

import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.model.infection.HealthState;

/**
 * Draws each {@code Person} as a pixel, can use {@link com.raylib.Raylib#DrawCircle(int, int,
 * float, Color)} if size of population is not too big
 */
public class PersonRenderer {
  private ColorScheme colorScheme = new ColorScheme();
  private int SIZE = 1;

  /**
   * Draw one person as a pixel
   *
   * @param x the x-coordinate of the person
   * @param y the y-coordinate of the person
   * @param state what state the person has
   */
  public void draw(int x, int y, HealthState state) {
    DrawPixel(x, y, colorScheme.getColor(state));
  }
}
