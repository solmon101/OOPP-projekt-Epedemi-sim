package oopp.project.epedemic_simulation.view;

public abstract class WidgetView {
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

  public boolean contains(int px, int py) {
    return px >= x && px < x + width && py >= y && py < y + height;
  }

  public abstract void draw();

  public void drawOverlay() {}
}
