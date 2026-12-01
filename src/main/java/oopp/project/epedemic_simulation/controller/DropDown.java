package oopp.project.epedemic_simulation.controller;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import java.util.function.Consumer;

public class DropDown extends Widget {
  private static final int FONT_SIZE = 16;

  private final String[] options;
  private final Consumer<Integer> onSelect;
  private int selected = 0;
  private boolean open = false;

  public DropDown(Consumer<Integer> onSelect, String... options) {
    this.onSelect = onSelect;
    this.options = options;
  }

  @Override
  public int preferredHeight() {
    return 30;
  }

  @Override
  public void handleInput() {
    if (!IsMouseButtonPressed(MOUSE_BUTTON_LEFT)) return;

    int mx = GetMouseX();
    int my = GetMouseY();

    if (inside(mx, my, y)) {
      open = !open;
    } else if (open) {
      for (int i = 0; i < options.length; i++) {
        if (inside(mx, my, optionY(i))) {
          if (i != selected) {
            selected = i;
            onSelect.accept(selected);
          }
          break;
        }
      }
      open = false;
    }
  }

  /** Header only. The open list is drawn in drawOverlay() so it ends up on top. */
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

    int mx = GetMouseX();
    int my = GetMouseY();

    for (int i = 0; i < options.length; i++) {
      int oy = optionY(i);
      boolean hover = inside(mx, my, oy);
      DrawRectangle(x, oy, width, height, hover ? SKYBLUE : LIGHTGRAY);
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

  private boolean inside(int mx, int my, int boxY) {
    return mx >= x && mx < x + width && my >= boxY && my < boxY + height;
  }
}
