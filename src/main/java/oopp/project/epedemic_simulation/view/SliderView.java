package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

/**
 * View for a slider.
 *
 * <p>Draws a text label with the current value, a track, and a circular handle. The part of the
 * track up to the handle is highlighted, and the handle changes color while it is being dragged.
 * The value ranges between a minimum and a maximum given at construction. Mouse handling is done by
 * {@code SliderController}.
 *
 * @see WidgetView
 */
public class SliderView extends WidgetView {
  private static final int HANDLE_RADIUS = 8;
  private static final int LABEL_HEIGHT = 20;

  private final String label;
  private final float min, max;
  private float value;
  private boolean dragging = false;

  /**
   * Creates a slider view.
   *
   * @param label the text shown above the track
   * @param min the smallest value of the slider
   * @param max the largest value of the slider
   * @param start the initial value of the slider
   */
  public SliderView(String label, float min, float max, float start) {
    this.label = label;
    this.min = min;
    this.max = max;
    this.value = start;
  }

  public float getValue() {
    return value;
  }

  public void setValue(float value) {
    this.value = value;
  }

  public boolean isDragging() {
    return dragging;
  }

  public void setDragging(boolean dragging) {
    this.dragging = dragging;
  }

  @Override
  public int preferredHeight() {
    return LABEL_HEIGHT + 2 * HANDLE_RADIUS + 4;
  }

  /**
   * Returns whether the point is on the slider track/handle area. The area extends a handle radius
   * beyond the track on every side, so the handle can be grabbed at either end.
   *
   * @param px the x coordinate of the point, in pixels
   * @param py the y coordinate of the point, in pixels
   * @return {@code true} if the point is on the track or handle area, {@code false} otherwise
   */
  public boolean onTrack(int px, int py) {
    int cy = trackCenterY();
    return px >= x - HANDLE_RADIUS
        && px <= x + width + HANDLE_RADIUS
        && py >= cy - HANDLE_RADIUS
        && py <= cy + HANDLE_RADIUS;
  }

  /**
   * Converts an x coordinate to a value within [min, max]. Coordinates outside the track are
   * clamped to the nearest end.
   *
   * @param px the x coordinate, in pixels
   * @return the corresponding value, between the minimum and the maximum
   */
  public float valueAt(int px) {
    float t = (px - x) / (float) width;
    t = Math.max(0f, Math.min(1f, t));
    return min + t * (max - min);
  }

  @Override
  public void draw() {
    DrawText(label + ": " + String.format("%.1f", value), x, y, 16, BLACK);

    int trackY = trackCenterY();
    int handleX = valueToX(value);

    DrawRectangle(x, trackY - 2, width, 4, LIGHTGRAY);
    DrawRectangle(x, trackY - 2, handleX - x, 4, SKYBLUE);
    DrawCircle(handleX, trackY, HANDLE_RADIUS, dragging ? BLUE : DARKGRAY);
  }

  private int trackCenterY() {
    return y + LABEL_HEIGHT + HANDLE_RADIUS;
  }

  private int valueToX(float v) {
    float t = (v - min) / (max - min);
    return x + Math.round(t * width);
  }
}
