package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

public class AreaRenderer {
  public void draw(int[] xs, int[] ys) {
    if (xs.length < 3) {
      return;
    }
    for (int i = 0; i < xs.length - 1; i++) {
      DrawLine(xs[i], ys[i], xs[i + 1], ys[i + 1], BLACK);
    }
    DrawLine(xs[xs.length - 1], ys[ys.length - 1], xs[0], ys[0], BLACK);
  }
}
