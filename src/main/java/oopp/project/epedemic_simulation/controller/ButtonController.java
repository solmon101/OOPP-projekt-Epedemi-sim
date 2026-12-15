package oopp.project.epedemic_simulation.controller;

import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.view.ButtonView;

public class ButtonController implements WidgetController {
  private final ButtonView view;
  private final Runnable onClick;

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
