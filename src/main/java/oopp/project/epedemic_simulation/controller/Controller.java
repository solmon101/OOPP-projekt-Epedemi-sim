package oopp.project.epedemic_simulation.controller;

import static com.raylib.Raylib.*;

public abstract class Controller {
  private Bounds bounds = new Bounds(0, 0, 0, 0);

  public Bounds bounds() {
    return bounds;
  }

  public void setBounds(Bounds bounds) {
    this.bounds = bounds;
  }

  public abstract void handleInput(Mouse mouse);
}
