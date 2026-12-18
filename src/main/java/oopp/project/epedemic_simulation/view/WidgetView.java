package oopp.project.epedemic_simulation.view;

/**
 * Base class for all UI widget views.
 *
 * <p>A widget view stores its rectangular bounds on screen, supports hit testing against those
 * bounds, and knows how to draw itself. Subclasses implement {@link #draw()} to render the widget
 * and may override {@link #drawOverlay()} for content that must appear on top of other widgets.
 * Input handling is not done here; it belongs to the matching {@link
 * oopp.project.epedemic_simulation.controller.WidgetController}.
 */
public abstract class WidgetView {
  protected int x, y, width, height;

  /**
   * Sets the position and size of this widget.
   *
   * @param x the x coordinate of the left edge, in pixels
   * @param y the y coordinate of the top edge, in pixels
   * @param width the width of the widget, in pixels
   * @param height the height of the widget, in pixels
   */
  public void setBounds(int x, int y, int width, int height) {
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
  }

  /**
   * Returns the height this widget would like to have, which can be used when laying out widgets.
   * The default is 30 pixels; subclasses may override it.
   *
   * @return the preferred height, in pixels
   */
  public int preferredHeight() {
    return 30;
  }

  /**
   * Tests whether a point lies inside this widget's bounds. The left and top edges are inclusive,
   * and the right and bottom edges are exclusive.
   *
   * @param px the x coordinate of the point, in pixels
   * @param py the y coordinate of the point, in pixels
   * @return {@code true} if the point is inside the widget, {@code false} otherwise
   */
  public boolean contains(int px, int py) {
    return px >= x && px < x + width && py >= y && py < y + height;
  }

  /** Draws the widget within its current bounds. */
  public abstract void draw();

  /**
   * Draws content that should appear on top of other widgets, such as an open drop-down list. This
   * is intended to be called after all widgets have been drawn. The default implementation draws
   * nothing.
   */
  public void drawOverlay() {}
}
