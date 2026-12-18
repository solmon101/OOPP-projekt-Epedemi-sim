package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

/**
 * A class to render areas as their boundaries with {@link com.raylib.Raylib#DrawLine(int, int, int,
 * int, Color)}
 */
public class AreaRenderer {
  /**
   * Draw the boundaries as lines
   *
   * @param xs all x-coordinates of the polygon corners in screen pixels
   * @param ys all y-coordinates of the polygon corners in screen pixels, should be same length as
   *     xs
   */
  public void draw(int[] xs, int[] ys) {
    // If there are fewer than 3 corners it is not a valid polygon
    if (xs.length < 3) {
      return;
    }
    for (int i = 0; i < xs.length - 1; i++) {
      DrawLine(xs[i], ys[i], xs[i + 1], ys[i + 1], BLACK);
    }
    DrawLine(xs[xs.length - 1], ys[ys.length - 1], xs[0], ys[0], BLACK);
  }
}
