package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import java.util.function.Function;
import oopp.project.epedemic_simulation.controller.Bounds;
import oopp.project.epedemic_simulation.controller.Controller;
import oopp.project.epedemic_simulation.controller.DropDown;

public class DropDownView<T> implements ControlView {
  private static final int FONT_SIZE = 16;

  private final DropDown<T> dropDown;
  private final Function<T, String> labelOf;

  public DropDownView(DropDown<T> dropDown, Function<T, String> labelOf) {
    this.dropDown = dropDown;
    this.labelOf = labelOf;
  }

  @Override
  public Controller control() {
    return dropDown;
  }

  @Override
  public int preferredHeight() {
    return 30;
  }

  @Override
  public void draw() {
    Bounds b = dropDown.bounds();
    DrawRectangle(b.x(), b.y(), b.width(), b.height(), WHITE);
    DrawRectangleLines(b.x(), b.y(), b.width(), b.height(), DARKGRAY);
    DrawText(labelOf.apply(dropDown.getSelected()), b.x() + 8, textY(b), FONT_SIZE, BLACK);
    DrawText(dropDown.isOpen() ? "^" : "v", b.x() + b.width() - 18, textY(b), FONT_SIZE, DARKGRAY);
  }

  @Override
  public void drawOverlay() {
    if (!dropDown.isOpen()) return;
    for (int i = 0; i < dropDown.getItems().size(); i++) {
      Bounds o = dropDown.optionBounds(i);
      DrawRectangle(
          o.x(), o.y(), o.width(), o.height(), i == dropDown.getHovered() ? SKYBLUE : LIGHTGRAY);
      DrawRectangleLines(o.x(), o.y(), o.width(), o.height(), DARKGRAY);
      DrawText(labelOf.apply(dropDown.getItems().get(i)), o.x() + 8, textY(o), FONT_SIZE, BLACK);
    }
  }

  private int textY(Bounds b) {
    return b.y() + (b.height() - FONT_SIZE) / 2;
  }
}
