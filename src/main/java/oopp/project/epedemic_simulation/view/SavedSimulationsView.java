package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import java.util.List;
import java.util.function.Supplier;


/** Widget that draws the list of saved simulations and finds which item is clicked. */
public class SavedSimulationsView extends WidgetView {
  private static final int FONT_SIZE = 18;
  private static final int ITEM_HEIGHT = 24;
  private static final int ITEM_STEP = 30;
  private static final int LIST_TOP = 45;
  private static final int INNER_PADDING = 10;

  private final Supplier<List<String>> items;

  public SavedSimulationsView(Supplier<List<String>> items) {
    this.items = items;
  }

  @Override
  public int preferredHeight() {
    return 250;
  }

  /** Returns the index of the list item under the point, or -1 if none. */
  public int itemAt(int px, int py) {
    for (int i = 0; i < items.get().size(); i++) {
      int itemX = x + INNER_PADDING;
      int itemY = y + LIST_TOP + i * ITEM_STEP;
      int itemWidth = width - 2 * INNER_PADDING;
      if (px >= itemX && px <= itemX + itemWidth && py >= itemY && py <= itemY + ITEM_HEIGHT) {
        return i;
      }
    }
    return -1;
  }

  @Override
  public void draw() {
    DrawRectangle(x, y, width, height, RAYWHITE);
    DrawRectangleLines(x, y, width, height, DARKGRAY);
    DrawText("Saved simulations", x + INNER_PADDING, y + 10, FONT_SIZE, BLACK);

    List<String> list = items.get();
    if (list.isEmpty()) {
      DrawText("No saved simulations yet", x + INNER_PADDING, y + LIST_TOP, 14, DARKGRAY);
      return;
    }
    for (int i = 0; i < list.size(); i++) {
      int itemX = x + INNER_PADDING;
      int itemY = y + LIST_TOP + i * ITEM_STEP;
      int itemWidth = width - 2 * INNER_PADDING;

      DrawRectangle(itemX, itemY, itemWidth, ITEM_HEIGHT, LIGHTGRAY);
      DrawRectangleLines(itemX, itemY, itemWidth, ITEM_HEIGHT, DARKGRAY);
      DrawText("Simulation " + (i + 1) + " - Open CSV", itemX + 5, itemY + 5, 14, BLACK);
    }
  }
}
