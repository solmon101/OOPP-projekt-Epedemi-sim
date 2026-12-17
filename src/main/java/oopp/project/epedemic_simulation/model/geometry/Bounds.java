package oopp.project.epedemic_simulation.model.geometry;

import java.awt.*;
import java.util.Random;

/** A rectangle that keeps track of the for corners of the rectangle */
public class Bounds implements Area {
  private final int minX;
  private final int minY;
  private final int maxX;
  private final int maxY;

  /**
   * Initializes the corners of the rectangle {@code x0} must not be greater than {@code x1} and
   * {@code y0} must not be greater than{@code y1}
   *
   * @param x0 the minimum x coordinate in world units (dm)
   * @param x1 the maximum x coordinate in world units (dm)
   * @param y0 the minimum y coordinate in world units (dm)
   * @param y1 the maximum y coordinate in world units (dm)
   */
  public Bounds(int x0, int x1, int y0, int y1) {
    if (x0 > x1 || y0 > y1) {
      throw new IllegalArgumentException("min needs to be smaller than max");
    }
    this.minX = x0;
    this.minY = y0;
    this.maxX = x1;
    this.maxY = y1;
  }

  /**
   * Takes in x and y coordinates and makes sure they are inside the rectangle
   *
   * @param x the x coorinate in world units (dm)
   * @param y the y coordinate in world units (dm)
   * @return the clamped point
   */
  public Point clamp(int x, int y) {
    return new Point(Math.max(minX, Math.min(maxX, x)), Math.max(minY, Math.min(maxY, y)));
  }

  /**
   * @return the maximum x coordinate of the rectangle
   */
  public int getMaxX() {
    return maxX;
  }

  /**
   * @return the minimum x coordinate of the rectangle
   */
  public int getMinX() {
    return minX;
  }

  /**
   * @return the maximum y coordinate of the rectangle
   */
  public int getMaxY() {
    return maxY;
  }

  /**
   * @return the minimumy coordinate of the rectangle
   */
  public int getMinY() {
    return minY;
  }

  /**
   * @return the width of the rectangle
   */
  public int getWidth() {
    return maxX - minX;
  }

  /**
   * @return the height of the rectangle
   */
  public int getHeigth() {
    return maxY - minY;
  }

  @Override
  public boolean contains(int x, int y) {
    return minX <= x && x <= maxX && minY <= y && y <= maxY;
  }

  @Override
  public int[] randomPoint(Random random) {
    int x = minX + random.nextInt(this.getWidth() + 1);
    int y = minY + random.nextInt(this.getHeigth() + 1);
    return new int[] {x, y};
  }

  @Override
  public Bounds getBoundingBox() {
    return this;
  }

  @Override
  public void forEachRing(RingVisitor visitor) {
    int[] xs = {minX, maxX, maxX, minX};
    int[] ys = {minY, minY, maxY, maxY};
    visitor.visit(xs, ys);
  }
}
