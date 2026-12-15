package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import java.util.function.Supplier;

public class ButtonView extends WidgetView {
  private static final int FONT_SIZE = 16;
  private final Supplier<String> labelSupplier;
  private boolean hovered;

  public ButtonView(Supplier<String> labelSupplier) {
    this.labelSupplier = labelSupplier;
  }

  public void setHovered(boolean hovered) {
    this.hovered = hovered;
  }

  @Override
  public void draw() {
    String label = labelSupplier.get();
    DrawRectangle(x, y, width, height, hovered ? SKYBLUE : LIGHTGRAY);
    DrawRectangleLines(x, y, width, height, DARKGRAY);
    int textWidth = MeasureText(label, FONT_SIZE);
    DrawText(label, x + (width - textWidth) / 2, y + (height - FONT_SIZE) / 2, FONT_SIZE, BLACK);
  }
}
