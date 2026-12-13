package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.controller.Bounds;
import oopp.project.epedemic_simulation.controller.Button;
import oopp.project.epedemic_simulation.controller.Controller;

public class ButtonView implements ControlView {
  public static final int FONT_SIZE = 16;

  private final Button button;

  public ButtonView(Button button) {
    this.button = button;
  }

  @Override
  public Controller control() {
    return button;
  }

  @Override
  public int preferredHeight() {
    return 30;
  }

  @Override
  public void draw() {
    Bounds b = button.bounds();
    String label = button.label();

    DrawRectangle(b.x(), b.y(), b.width(), b.height(), button.isHovered() ? SKYBLUE : LIGHTGRAY);
    DrawRectangleLines(b.x(), b.y(), b.width(), b.height(), DARKGRAY);
    int textWidth = MeasureText(label, FONT_SIZE);
    DrawText(
        label,
        b.x() + (b.width() - textWidth) / 2,
        b.y() + (b.height() - FONT_SIZE) / 2,
        FONT_SIZE,
        BLACK);
  }
}
