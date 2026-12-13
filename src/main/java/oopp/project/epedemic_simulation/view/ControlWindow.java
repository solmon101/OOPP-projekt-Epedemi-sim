package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.LIGHTGRAY;
import static com.raylib.Colors.RAYWHITE;
import static com.raylib.Raylib.DrawLine;
import static com.raylib.Raylib.DrawRectangle;

import java.util.ArrayList;
import java.util.List;
import oopp.project.epedemic_simulation.controller.Bounds;

public class ControlWindow {
  private static final int TOP_MARGIN = 40;
  private static final int PADDING = 10;
  private static final int SPACING = 30;

  private final List<ControlView> widgets = new ArrayList<>();
  private final int width;
  private final int height;
  private int nextY = TOP_MARGIN;

  public ControlWindow(int width, int height) {
    this.width = width;
    this.height = height;
  }

  /** Adds a widget below the previous one. Returns this so calls can be chained. */
  public ControlWindow add(ControlView widget) {
    System.out.println("add called: " + widget);
    int h = widget.preferredHeight();
    widget.control().setBounds(new Bounds(PADDING, nextY, width - 2 * PADDING, h));
    nextY += h + SPACING;
    return this;
  }

  public int getWidth() {
    return width;
  }

  public void draw() {
    DrawRectangle(0, 0, width, height, RAYWHITE);
    System.out.println("views: " + widgets.size());
    widgets.forEach(ControlView::draw);
    widgets.forEach(ControlView::drawOverlay); // open dropdown lists end up on top
    DrawLine(width, 0, width, height, LIGHTGRAY);
  }
}
