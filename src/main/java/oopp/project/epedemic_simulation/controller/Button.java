package oopp.project.epedemic_simulation.controller;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

public class Button extends Widget {
  private static final int FONT_SIZE = 16;

  private final Runnable onClick;
  private final java.util.function.Supplier<String> labelSupplier;

  public Button(java.util.function.Supplier<String> labelSupplier, Runnable onClick) {
    this.labelSupplier = labelSupplier;
    this.onClick = onClick;
  }

  @Override
  public int preferredHeight() {
    return 30;
  }

  @Override
  public void handleInput() {
    if (IsMouseButtonPressed(MOUSE_BUTTON_LEFT) && hovered()) {
      onClick.run();
    }
  }

  @Override
  public void draw() {
    String label = labelSupplier.get();
    DrawRectangle(x, y, width, height, hovered() ? SKYBLUE : LIGHTGRAY);
    DrawRectangleLines(x, y, width, height, DARKGRAY);
    int textWidth = MeasureText(label, FONT_SIZE);
    DrawText(label, x + (width - textWidth) / 2, y + (height - FONT_SIZE) / 2, FONT_SIZE, BLACK);
  }

  private boolean hovered() {
    int mx = GetMouseX();
    int my = GetMouseY();
    return mx >= x && mx < x + width && my >= y && my < y + height;
  }
}
