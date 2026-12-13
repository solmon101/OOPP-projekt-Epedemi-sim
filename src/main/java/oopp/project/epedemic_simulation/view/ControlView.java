package oopp.project.epedemic_simulation.view;

import oopp.project.epedemic_simulation.controller.Controller;

public interface ControlView {
  Controller control();

  int preferredHeight();

  void draw();

  default void drawOverlay() {}
}
