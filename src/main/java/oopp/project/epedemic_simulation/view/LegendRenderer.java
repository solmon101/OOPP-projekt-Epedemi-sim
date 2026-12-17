package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.model.infection.HealthState;

/** Draws a small box explaining what each person color on the map means. */
public class LegendRenderer {
  private static final String TITLE = "Health status";
  private static final int FONT_SIZE = 16;
  private static final int ROW_HEIGHT = 22;
  private static final int SWATCH_SIZE = 12;
  private static final int PADDING = 10;
  private static final int TEXT_OFFSET = SWATCH_SIZE + 8;

  private final ColorScheme colorScheme;

  public LegendRenderer(ColorScheme colorScheme) {
    this.colorScheme = colorScheme;
  }

  /** Draws the legend with its top-left corner at (x, y) in screen coordinates. */
  public void draw(int x, int y) {
    HealthState[] states = HealthState.values();
    int width = boxWidth(states);
    int height = 2 * PADDING + ROW_HEIGHT * (1 + states.length);

    DrawRectangle(x, y, width, height, RAYWHITE);
    DrawRectangleLines(x, y, width, height, DARKGRAY);

    int textX = x + PADDING;
    int rowY = y + PADDING;
    DrawText(TITLE, textX, textY(rowY), FONT_SIZE, BLACK);
    rowY += ROW_HEIGHT;

    for (HealthState state : states) {
      int swatchY = rowY + (ROW_HEIGHT - SWATCH_SIZE) / 2;
      DrawRectangle(textX, swatchY, SWATCH_SIZE, SWATCH_SIZE, colorScheme.getColor(state));
      DrawRectangleLines(textX, swatchY, SWATCH_SIZE, SWATCH_SIZE, DARKGRAY);
      DrawText(state.name(), textX + TEXT_OFFSET, textY(rowY), FONT_SIZE, BLACK);
      rowY += ROW_HEIGHT;
    }
  }

  private int boxWidth(HealthState[] states) {
    int widest = MeasureText(TITLE, FONT_SIZE);
    for (HealthState state : states) {
      widest = Math.max(widest, TEXT_OFFSET + MeasureText(state.name(), FONT_SIZE));
    }
    return widest + 2 * PADDING;
  }

  private int textY(int rowY) {
    return rowY + (ROW_HEIGHT - FONT_SIZE) / 2;
  }
}
