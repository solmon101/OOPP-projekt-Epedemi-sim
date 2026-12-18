package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.LIGHTGRAY;
import static com.raylib.Colors.RAYWHITE;
import static com.raylib.Raylib.DrawLine;
import static com.raylib.Raylib.DrawRectangle;

import java.util.ArrayList;
import java.util.List;

/**
 * A panel that holds and lays out a vertical stack of {@link WidgetView}s.
 *
 * <p>Widgets are placed one below the other, starting below a top margin. Each widget is given the
 * full width of the panel minus padding on both sides, and its own preferred height. Drawing the
 * window draws a background, then all widgets, then all widget overlays, and finally a separator
 * line along the right edge.
 *
 * <p>Input for the widgets in this window is handled separately by a {@link
 * oopp.project.epedemic_simulation.controller.ControlPanelController}.
 *
 * @see WidgetView
 */
public class ControlWindow {
  private static final int TOP_MARGIN = 40;
  private static final int PADDING = 10;
  private static final int SPACING = 30;

  private final List<WidgetView> widgets = new ArrayList<>();
  private final int width;
  private final int height;
  private int nextY = TOP_MARGIN;

  /**
   * Creates an empty control window.
   *
   * @param width the width of the window, in pixels
   * @param height the height of the window, in pixels
   */
  public ControlWindow(int width, int height) {
    this.width = width;
    this.height = height;
  }

  /**
   * Adds a widget below the previous one. Returns this so calls can be chained.
   *
   * <p>The widget's bounds are set so that it fills the window's width minus padding, uses its
   * preferred height, and starts at the next free vertical position.
   *
   * @param widget the widget to add
   * @return this window, to allow method chaining
   */
  public ControlWindow add(WidgetView widget) {
    widget.setBounds(PADDING, nextY, width - 2 * PADDING, widget.preferredHeight());
    nextY += widget.preferredHeight() + SPACING;
    widgets.add(widget);
    return this;
  }

  public int getWidth() {
    return width;
  }

  public void draw() {
    DrawRectangle(0, 0, width, height, RAYWHITE);
    widgets.forEach(WidgetView::draw);
    widgets.forEach(WidgetView::drawOverlay); // open dropdown lists end up on top
    DrawLine(width, 0, width, height, LIGHTGRAY);
  }
}
