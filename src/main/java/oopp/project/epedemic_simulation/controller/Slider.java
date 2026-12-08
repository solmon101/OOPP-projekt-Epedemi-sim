package oopp.project.epedemic_simulation.controller;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import java.util.function.Consumer;

public class Slider extends Widget {
  private static final int HANDLE_RADIUS = 8;
  private static final int LABEL_HEIGHT = 20;

  private final float min, max;
  private final String label;
  private final Consumer<Float> onChange;
  private float value;
  private boolean dragging = false;

  public Slider(String label, float min, float max, float start, Consumer<Float> onChange) {
    this.label = label;
    this.min = min;
    this.max = max;
    this.value = start;
    this.onChange = onChange;
  }

  @Override
  public int preferredHeight() {
    return LABEL_HEIGHT + 2 * HANDLE_RADIUS + 4;
  }

  @Override
  public void handleInput() {
    int mx = GetMouseX();
    int my = GetMouseY();

    if (IsMouseButtonPressed(MOUSE_BUTTON_LEFT) && inside(mx, my)) {
      dragging = true;
    }
    if (IsMouseButtonReleased(MOUSE_BUTTON_LEFT)) {
      dragging = false;
    }

    if (dragging) {
      float t = (mx - x) / (float) width;
      t = Math.max(0f, Math.min(1f, t));
      float newValue = min + t * (max - min);
      if (newValue != value) {
        value = newValue;
        onChange.accept(value);
      }
    }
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

  private boolean inside(int mx, int my) {
    int cy = trackCenterY();
    return mx >= x - HANDLE_RADIUS
        && mx <= x + width + HANDLE_RADIUS
        && my >= cy - HANDLE_RADIUS
        && my <= cy + HANDLE_RADIUS;
  }
}
