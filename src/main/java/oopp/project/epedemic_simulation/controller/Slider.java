package oopp.project.epedemic_simulation.controller;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import java.util.function.Consumer;

public class Slider extends Controller {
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
  public void handleInput(Mouse mouse) {
    Bounds b = bounds();
    if (mouse.pressed() && b.contains(mouse.x(), mouse.y())) dragging = true;
    if (mouse.released()) dragging = false;

    if (dragging) {
      float t = (mouse.x() - b.x()) / (float) b.width();
      t = Math.max(0f, Math.min(1f, t));
      float newValue = min + t * (max - min);
      if (newValue != value) {
        value = newValue;
        onChange.accept(value);
      }
    }
  }

  public String label() {
    return label;
  }

  public float getValue() {
    return value;
  }

  public boolean isDragging() {
    return dragging;
  }

  /*Position of the circle)*/
  public float fraction() {
    return (value - min) / (max - min);
  }
}
