package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.LIGHTGRAY;
import static com.raylib.Colors.RAYWHITE;
import static com.raylib.Raylib.DrawLine;
import static com.raylib.Raylib.DrawRectangle;

import java.util.ArrayList;
import java.util.List;
import oopp.project.epedemic_simulation.controller.Widget;

public class ControlWindow {
  private static final int TOP_MARGIN = 40;
  private static final int PADDING = 10;
  private static final int SPACING = 30;

  private final List<Widget> widgets = new ArrayList<>();
  private final int width;
  private final int height;
  private int nextY = TOP_MARGIN;

  public ControlWindow(int width, int height) {
    this.width = width;
    this.height = height;
  }

  /** Adds a widget below the previous one. Returns this so calls can be chained. */
  public ControlWindow add(Widget widget) {
    widget.setBounds(PADDING, nextY, width - 2 * PADDING, widget.preferredHeight());
    nextY += widget.preferredHeight() + SPACING;
    widgets.add(widget);
    return this;
  }

  public int getWidth() {
    return width;
  }

  /** Input pass: call once per frame, before draw(). */
  public void update() {
    widgets.forEach(Widget::handleInput);
  }

  /** Draw pass: only draws, never handles input. */
  public void draw() {
    DrawRectangle(0, 0, width, height, RAYWHITE);
    widgets.forEach(Widget::draw);
    widgets.forEach(Widget::drawOverlay); // open dropdown lists end up on top
    DrawLine(width, 0, width, height, LIGHTGRAY);
  }
}
