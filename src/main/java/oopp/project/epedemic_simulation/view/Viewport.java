package oopp.project.epedemic_simulation.view;

import oopp.project.epedemic_simulation.model.geometry.Bounds;

/**
 * Class to convert world units (dm) to pixels
 */
public class Viewport {
  final double scale;
  final double offsetX;
  final double offsetY;
  final int worldMinX;
  final int worldMinY;


  public Viewport(Bounds world, int left, int top, int screenWidth, int screenHeight, int margin) {
    this.worldMinX = world.getMinX();
    this.worldMinY = world.getMinY();
    int usableWidth = screenWidth - 2 * margin;
    int usableHeight = screenHeight - 2 * margin;

    this.scale =
        Math.min(
            (double) usableWidth / world.getWidth(), (double) usableHeight / world.getHeigth());
    this.offsetX = left + margin + (usableWidth - world.getWidth() * scale) / 2;
    this.offsetY = top + margin + (usableHeight - world.getHeigth() * scale) / 2;
  }

  public int toScreenX(double x) {
    return (int) Math.round(offsetX + (x - worldMinX) * scale);
  }

  public int toScreenY(double y) {
    return (int) Math.round(offsetY + (y - worldMinY) * scale);
  }

  public int toScreenLength(double length) {
    return (int) Math.round(length * scale);
  }
}
