package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.RAYWHITE;
import static com.raylib.Raylib.DrawRectangle;

public class ControllWindow {
  private final int width;
  private final int height;

  public ControllWindow(int width, int height) {
    this.width = width;
    this.height = height;
  }

  public int getWidth() {
    return width;
  }

  public void draw() {
    DrawRectangle(0, 0, width, height, RAYWHITE);
  }
}
