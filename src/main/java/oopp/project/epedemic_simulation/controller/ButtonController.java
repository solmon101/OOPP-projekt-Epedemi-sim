package oopp.project.epedemic_simulation.controller;

import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.view.ButtonView;

/**
 * Controller for a clickable button widget.
 *
 * <p>Each frame, this controller polls the mouse position to update the hover state of its {@link
 * ButtonView}, and runs a callback when the left mouse button is pressed while the cursor is over
 * the button.
 *
 * @see ButtonView
 * @see WidgetController
 */
public class ButtonController implements WidgetController {
  private final ButtonView view;
  private final Runnable onClick;

  /**
   * Creates a controller that binds a button view to a click action.
   *
   * @param view the button view whose hover state is updated and which is used for hit testing
   * @param onClick the action to run each time the button is clicked
   */
  public ButtonController(ButtonView view, Runnable onClick) {
    this.view = view;
    this.onClick = onClick;
  }


  @Override
  public void handleInput() {
    boolean over = view.contains(GetMouseX(), GetMouseY());
    view.setHovered(over);
    if (over && IsMouseButtonPressed(MOUSE_BUTTON_LEFT)) onClick.run();
  }
}
