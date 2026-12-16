package oopp.project.epedemic_simulation.controller;

import java.util.ArrayList;
import java.util.List;

/** Class for creating a list of controllers */
public class ControlPanelController {
  private final List<WidgetController> controllers = new ArrayList<>();

  public ControlPanelController add(WidgetController controller) {
    controllers.add(controller);
    return this;
  }

  public void handleInput() {
    controllers.forEach(WidgetController::handleInput);
  }
}
