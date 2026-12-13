package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.controller.Bounds;
import oopp.project.epedemic_simulation.controller.Controller;
import oopp.project.epedemic_simulation.controller.Slider;

public class SliderView implements ControlView {
  private static final int LABEL_HEIGT = 20;

  private static final int HANDLE_RADIUS = 8;

  private final Slider slider;

  public SliderView(Slider slider) {
    this.slider = slider;
  }

  @Override
  public Controller control() {
    return slider;
  }

  @Override
  public int preferredHeight() {
    return LABEL_HEIGT + 2 * HANDLE_RADIUS + 4;
  }

  @Override
  public void draw() {
    Bounds b = slider.bounds();
    DrawText(
        slider.label() + ":" + String.format("%.1f", slider.getValue()), b.x(), b.y(), 16, BLACK);

    int trackY = b.y() + LABEL_HEIGT + HANDLE_RADIUS;
    int handleX = b.x() + Math.round(slider.fraction() * b.width());

    DrawRectangle(b.x(), trackY - 2, b.width(), 4, LIGHTGRAY);
    DrawRectangle(b.x(), trackY - 2, handleX - b.x(), 4, SKYBLUE);
    DrawCircle(handleX, trackY, HANDLE_RADIUS, slider.isDragging() ? BLUE : DARKGRAY);
  }
}
