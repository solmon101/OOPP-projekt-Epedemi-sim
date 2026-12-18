package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

/**
 * View for a drop-down list.
 *
 * <p>When closed, it shows a box containing the currently selected option and an arrow. When open,
 * the list of options is drawn below the box as an overlay, with the hovered option highlighted.
 * Each option is as tall as the box itself. Mouse handling is done by {@code DropDownController}.
 *
 * @see WidgetView
 */
public class DropDownView extends WidgetView {
  private static final int FONT_SIZE = 16;

  private final String[] options;
  private int selected = 0;
  private boolean open = false;
  private int hoveredOption = -1;

  /**
   * Creates a drop-down view with the given options. The first option is selected initially.
   *
   * @param options the labels of the options, in display order
   */
  public DropDownView(String... options) {
    this.options = options;
  }


  public boolean isOpen() {
    return open;
  }
  public void setOpen(boolean open) {
    this.open = open;
  }
  public int getSelected() {
    return selected;
  }
  public void setSelected(int index) {
    this.selected = index;
  }
  public void setHoveredOption(int index) {
    this.hoveredOption = index;
  }

  /**
   * Returns the index of the option under the point, or -1 if none. Only the option list is
   * considered, not the box that shows the selected option.
   *
   * @param px the x coordinate of the point, in pixels
   * @param py the y coordinate of the point, in pixels
   * @return the index of the option at the point, or -1 if there is none
   */
  public int optionAt(int px, int py) {
    for (int i = 0; i < options.length; i++) {
      int oy = optionY(i);
      if (px >= x && px < x + width && py >= oy && py < oy + height) {
        return i;
      }
    }
    return -1;
  }

  @Override
  public void draw() {
    DrawRectangle(x, y, width, height, WHITE);
    DrawRectangleLines(x, y, width, height, DARKGRAY);
    DrawText(options[selected], x + 8, textY(y), FONT_SIZE, BLACK);
    DrawText(open ? "^" : "v", x + width - 18, textY(y), FONT_SIZE, DARKGRAY);
  }

  @Override
  public void drawOverlay() {
    if (!open) return;
    for (int i = 0; i < options.length; i++) {
      int oy = optionY(i);
      DrawRectangle(x, oy, width, height, i == hoveredOption ? SKYBLUE : LIGHTGRAY);
      DrawRectangleLines(x, oy, width, height, DARKGRAY);
      DrawText(options[i], x + 8, textY(oy), FONT_SIZE, BLACK);
    }
  }

  /**
   * Returns the y coordinate of the top edge of an option in the list.
   *
   * @param index the index of the option
   * @return the y coordinate, in pixels
   */
  private int optionY(int index) {
    return y + height * (index + 1);
  }

  /**
   * Returns the y coordinate at which text should be drawn to be vertically centered in a box.
   *
   * @param boxY the y coordinate of the top edge of the box
   * @return the y coordinate for the text, in pixels
   */
  private int textY(int boxY) {
    return boxY + (height - FONT_SIZE) / 2;
  }
}
