package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

public class SliderView extends WidgetView {
  private static final int HANDLE_RADIUS = 8;
  private static final int LABEL_HEIGHT = 20;

  private final String label;
  private final float min, max;
  private float value;
  private boolean dragging = false;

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

  /** True if the point is on the slider track/handle area. */
  public boolean onTrack(int px, int py) {
    int cy = trackCenterY();
    return px >= x - HANDLE_RADIUS
        && px <= x + width + HANDLE_RADIUS
        && py >= cy - HANDLE_RADIUS
        && py <= cy + HANDLE_RADIUS;
  }

  /** Converts an x coordinate to a value within [min, max]. */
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
