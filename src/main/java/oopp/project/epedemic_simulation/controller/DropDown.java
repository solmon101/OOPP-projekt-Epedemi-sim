package oopp.project.epedemic_simulation.controller;

import java.util.List;
import java.util.function.Consumer;

public class DropDown<T> extends Controller {
  private final List<T> items;
  ;
  private final Consumer<T> onSelect;
  private int selected = 0;
  private int hovered = -1;
  private boolean open = false;

  public DropDown(List<T> items, Consumer<T> onSelect) {
    this.items = items;
    this.onSelect = onSelect;
  }

  @Override
  public void handleInput(Mouse mouse) {
    hovered = -1;

    if (open) {
      for (int i = 0; i < items.size(); i++) {
        if (optionBounds(i).contains(mouse.x(), mouse.y())) hovered = i;
      }
    }
    if (!mouse.pressed()) return;

    if (bounds().contains(mouse.x(), mouse.y())) {
      open = !open;
    } else if (open) {
      if (hovered >= 0 && hovered != selected) {
        selected = hovered;
        onSelect.accept(items.get(selected));
      }
      open = false;
    }
  }

  public Bounds optionBounds(int index) {
    Bounds b = bounds();
    return new Bounds(b.x(), b.y() + b.height() * (index + 1), b.width(), b.height());
  }

  public List<T> getItems() {
    return items;
  }

  public T getSelected() {
    return items.get(selected);
  }

  public int getHovered() {
    return hovered;
  }

  public boolean isOpen() {
    return open;
  }
}
