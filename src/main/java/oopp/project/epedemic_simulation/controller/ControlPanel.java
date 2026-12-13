package oopp.project.epedemic_simulation.controller;

import java.util.List;

public class ControlPanel {
  private final List<Controller> controllers;

  public ControlPanel(List<Controller> controllers) {
    this.controllers = controllers;
  }

  public void update(Mouse mouse) {
    controllers.forEach(c -> c.handleInput(mouse));
  }
}
