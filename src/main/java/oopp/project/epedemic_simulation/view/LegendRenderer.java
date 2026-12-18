package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.model.infection.HealthState;


/**
 * Draws a small box explaining what each person color on the map means.
 *
 * <p>The legend consists of a title followed by one row per {@link HealthState}, each showing a
 * color swatch and the name of the state. The swatch colors come from the {@link ColorScheme} given
 * at construction, so the legend always matches the colors used on the map. The box is sized to fit
 * its widest line of text.
 *
 * @see ColorScheme
 * @see HealthState
 */
public class LegendRenderer {
  private static final String TITLE = "Health status";
  private static final int FONT_SIZE = 16;
  private static final int ROW_HEIGHT = 22;
  private static final int SWATCH_SIZE = 12;
  private static final int PADDING = 10;
  private static final int TEXT_OFFSET = SWATCH_SIZE + 8;

  private final ColorScheme colorScheme;

  /**
   * Creates a legend renderer.
   *
   * @param colorScheme the color scheme used to look up the swatch color of each health state
   */
  public LegendRenderer(ColorScheme colorScheme) {
    this.colorScheme = colorScheme;
  }

  /**
   * Draws the legend with its top-left corner at (x, y) in screen coordinates.
   *
   * <p>The box contains the title and then one row for every health state, in the order returned by
   * {@link HealthState#values()}.
   *
   * @param x the x coordinate of the top-left corner, in pixels
   * @param y the y coordinate of the top-left corner, in pixels
   */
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

  /**
   * Computes the width of the legend box so that all text fits.
   *
   * @param states the health states shown in the legend
   * @return the width of the box, in pixels, including padding on both sides
   */
  private int boxWidth(HealthState[] states) {
    int widest = MeasureText(TITLE, FONT_SIZE);
    for (HealthState state : states) {
      widest = Math.max(widest, TEXT_OFFSET + MeasureText(state.name(), FONT_SIZE));
    }
    return widest + 2 * PADDING;
  }

  /**
   * Returns the y coordinate at which text should be drawn to be vertically centered in a row.
   *
   * @param rowY the y coordinate of the top edge of the row
   * @return the y coordinate for the text, in pixels
   */
  private int textY(int rowY) {
    return rowY + (ROW_HEIGHT - FONT_SIZE) / 2;
  }
}
