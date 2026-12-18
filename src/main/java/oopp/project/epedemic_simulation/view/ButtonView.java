package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import java.util.function.Supplier;

/**
 * View for a clickable button.
 *
 * <p>Draws a filled rectangle with a border and a centered text label. The button is highlighted
 * while it is hovered. The label is obtained from a {@link Supplier} each time the button is drawn,
 * so it can change over time without the view being
 * recreated. Mouse handling is done by {@code ButtonController}.
 *
 * @see WidgetView
 */
public class ButtonView extends WidgetView {
  private static final int FONT_SIZE = 16;
  private final Supplier<String> labelSupplier;
  private boolean hovered;

  /**
   * Creates a button view with a dynamic label.
   *
   * @param labelSupplier supplies the label text; it is called each time the button is drawn
   */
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
