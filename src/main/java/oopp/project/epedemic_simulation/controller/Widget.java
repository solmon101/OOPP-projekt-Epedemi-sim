package oopp.project.epedemic_simulation.controller;

public abstract class Widget {
  protected int x, y, width, height;

  public void setBounds(int x, int y, int width, int height) {
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
  }

  public int preferredHeight() {
    return 30;
  }

  public abstract void handleInput();

  public abstract void draw();

  /** Drawn after every widget, for things that must appear on top. */
  public void drawOverlay() {}
}
