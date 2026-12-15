package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

public class DropDownView extends WidgetView {
  private static final int FONT_SIZE = 16;

  private final String[] options;
  private int selected = 0;
  private boolean open = false;
  private int hoveredOption = -1;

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

  /** Returns the index of the option under the point, or -1 if none. */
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



  private int optionY(int index) {
    return y + height * (index + 1);
  }

  private int textY(int boxY) {
    return boxY + (height - FONT_SIZE) / 2;
  }
}
