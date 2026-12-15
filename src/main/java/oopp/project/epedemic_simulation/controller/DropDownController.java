package oopp.project.epedemic_simulation.controller;

import static com.raylib.Raylib.*;

import java.util.function.Consumer;
import oopp.project.epedemic_simulation.view.DropDownView;

public class DropDownController implements WidgetController {
  private final DropDownView view;
  private final Consumer<Integer> onSelect;

  public DropDownController(DropDownView view, Consumer<Integer> onSelect) {
    this.view = view;
    this.onSelect = onSelect;
  }

  @Override
  public void handleInput() {
    int mx = GetMouseX();
    int my = GetMouseY();

    view.setHoveredOption(view.isOpen() ? view.optionAt(mx, my) : -1);

    if (!IsMouseButtonPressed(MOUSE_BUTTON_LEFT)) return;

    if (view.contains(mx, my)) {
      view.setOpen(!view.isOpen());
    } else if (view.isOpen()) {
      int i = view.optionAt(mx, my);
      if (i >= 0 && i != view.getSelected()) {
        view.setSelected(i);
        onSelect.accept(i);
      }
      view.setOpen(false);
    }
  }
}
