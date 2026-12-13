package oopp.project.epedemic_simulation.controller;

import static com.raylib.Raylib.*;

/* Class that reads input from raylib*/
public class InputMouse implements Mouse {
  @Override
  public int x() {
    return GetMouseX();
  }

  @Override
  public int y() {
    return GetMouseY();
  }

  @Override
  public boolean pressed() {
    return IsMouseButtonPressed(MOUSE_BUTTON_LEFT);
  }

  @Override
  public boolean released() {
    return IsMouseButtonReleased(MOUSE_BUTTON_LEFT);
  }
}
