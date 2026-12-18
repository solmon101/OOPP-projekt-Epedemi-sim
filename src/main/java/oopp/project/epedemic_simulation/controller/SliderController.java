package oopp.project.epedemic_simulation.controller;

import static com.raylib.Raylib.*;

import java.util.function.Consumer;
import oopp.project.epedemic_simulation.view.SliderView;

/**
 * Controller for a slider widget.
 *
 * <p>Each frame, this controller polls the mouse to start and stop dragging the handle of its
 * {@link SliderView}, and while dragging it updates the slider's value from the horizontal mouse
 * position. A callback is run whenever the value changes.
 *
 * @see SliderView
 * @see WidgetController
 */
public class SliderController implements WidgetController {
  private final SliderView view;
  private final Consumer<Float> onChange;

  /**
   * Creates a controller that binds a slider view to a value-change callback.
   *
   * @param view the slider view whose state is updated and which is used for hit testing and for
   *     converting mouse positions to values
   * @param onChange the action to run with the new value each time the slider's value changes
   */
  public SliderController(SliderView view, Consumer<Float> onChange) {
    this.view = view;
    this.onChange = onChange;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Dragging starts when the left mouse button is pressed while the cursor is over the slider's
   * track, and stops when the button is released. While dragging, the value is taken from the
   * mouse's horizontal position. The view is updated and the change callback is run only if the
   * value differs from the current one, so the callback is not run on frames where the value stays
   * the same.
   */
  @Override
  public void handleInput() {
    int mx = GetMouseX();
    int my = GetMouseY();

    if (IsMouseButtonPressed(MOUSE_BUTTON_LEFT) && view.onTrack(mx, my)) {
      view.setDragging(true);
    }
    if (IsMouseButtonReleased(MOUSE_BUTTON_LEFT)) {
      view.setDragging(false);
    }

    if (view.isDragging()) {
      float newValue = view.valueAt(mx);
      if (newValue != view.getValue()) {
        view.setValue(newValue);
        onChange.accept(newValue);
      }
    }
  }
}
