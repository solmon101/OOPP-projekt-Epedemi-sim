package oopp.project.epedemic_simulation.controller;

import java.util.ArrayList;
import java.util.List;

/**
 * Groups several {@link WidgetController}s so they can be driven together.
 *
 * <p>Controllers are registered with {@link #add(WidgetController)} and are polled in the order
 * they were added whenever {@link #handleInput()} is called.
 *
 * <p>This is the input-side counterpart of {@link
 * oopp.project.epedemic_simulation.view.ControlWindow}, which holds the widgets' views.
 */
public class ControlPanelController {
  private final List<WidgetController> controllers = new ArrayList<>();

  /**
   * Registers a controller with this panel.
   *
   * @param controller the controller to add
   * @return this panel, to allow method chaining
   */
  public ControlPanelController add(WidgetController controller) {
    controllers.add(controller);
    return this;
  }

  /**
   * Polls every registered controller for input, in the order they were added.
   */
  public void handleInput() {
    controllers.forEach(WidgetController::handleInput);
  }
}
