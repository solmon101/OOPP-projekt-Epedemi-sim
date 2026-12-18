package oopp.project.epedemic_simulation.controller;

import static com.raylib.Raylib.*;

import java.util.function.Consumer;
import oopp.project.epedemic_simulation.view.DropDownView;
/**
 * Controller for a drop-down widget.
 *
 * <p>Each frame, this controller polls the mouse to update which option of its {@link DropDownView}
 * is hovered, to open or close the list when the header is clicked, and to select an option when
 * one is clicked while the list is open. A callback is run whenever the selection changes.
 *
 * @see DropDownView
 * @see WidgetController
 */
public class DropDownController implements WidgetController {
  private final DropDownView view;
  private final Consumer<Integer> onSelect;

  /**
   * Creates a controller that binds a drop-down view to a selection callback.
   *
   * @param view the drop-down view whose state is updated and which is used for hit testing
   * @param onSelect the action to run with the index of the newly selected option; it is not run
   *     when the already selected option is clicked again
   */
  public DropDownController(DropDownView view, Consumer<Integer> onSelect) {
    this.view = view;
    this.onSelect = onSelect;
  }

  /**
   * {@inheritDoc}
   *
   * <p>While the list is open, the option under the mouse cursor is marked as hovered; otherwise no
   * option is hovered. When the left mouse button is pressed:
   *
   * <ul>
   *   <li>if the cursor is over the drop-down itself, the list is toggled open or closed;
   *   <li>if the list is open and the cursor is over an option that differs from the current
   *       selection, that option is selected and the selection callback is run;
   *   <li>if the list is open, it is closed after any click that is not on the drop-down itself.
   * </ul>
   */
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
