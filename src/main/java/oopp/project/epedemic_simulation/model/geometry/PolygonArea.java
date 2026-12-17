package oopp.project.epedemic_simulation.model.geometry;

import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * An area of polygons
 *
 * <p>A polygon is represented by world a list of coordinates (dm). Each coordinate pair {@code
 * (x,y)} is a corner in the polygon and then uses {@link Path2D} to connect each corner
 *
 * <p>An area can consist of multiple polygons, either that the polygons are not connected or that
 * there is a hole in the area (e.g. lakes). The class then uses {@link Path2D#WIND_EVEN_ODD} to
 * determine if a coordinate is inside or outside the polygon area
 */
public class PolygonArea implements Area {
  private final Path2D shape = new Path2D.Double(Path2D.WIND_EVEN_ODD);
  private final List<int[]> ringXs = new ArrayList<>();
  private final List<int[]> ringYs = new ArrayList<>();
  private final Bounds boundingBox;

  private static final int MAX_TRIES = 100000;

  private static final int GRID_SIZE = 256;
  private static final byte OUTSIDE = 0;
  private static final byte INSIDE = 1;
  private static final byte EDGE = 2;

  private final byte[][] grid;
  private final int cellSize;

  /**
   * Gets all the world coordinates (dm) and stores them as well as creates a bounding box that fits
   * all polygons
   *
   * <p>It also creates a grid the size of the bounding box and then stores rectangles. The
   * rectangles store whether it is fully inside, fully outside or both inside and outside the area.
   * This is done to speed up the {@link PolygonArea#contains(int, int)} method
   *
   * <p>Throws {@link IllegalArgumentException} if there are no coordinates or if the area has no
   * width or height
   *
   * @param polygons the list of rings containing coordinates {@code (x,y)}
   */
  public PolygonArea(List<List<double[]>> polygons) {
    int minX = Integer.MAX_VALUE,
        minY = Integer.MAX_VALUE,
        maxX = Integer.MIN_VALUE,
        maxY = Integer.MIN_VALUE;
    for (List<double[]> polygon : polygons) {
      if (polygon.size() <= 2) {
        continue;
      }
      int[] xs = new int[polygon.size()];
      int[] ys = new int[polygon.size()];
      for (int i = 0; i < polygon.size(); i++) {
        int x = (int) Math.round(polygon.get(i)[0]);
        int y = (int) Math.round(polygon.get(i)[1]);
        if (i == 0) {
          shape.moveTo(x, y);
        } else {
          shape.lineTo(x, y);
        }
        xs[i] = x;
        ys[i] = y;
        minX = Math.min(x, minX);
        maxX = Math.max(x, maxX);
        minY = Math.min(y, minY);
        maxY = Math.max(y, maxY);
      }
      shape.closePath();
      ringXs.add(xs);
      ringYs.add(ys);
    }
    if (ringXs.isEmpty()) {
      throw new IllegalArgumentException("The polygon has no coordinates");
    }
    boundingBox = new Bounds(minX, maxX, minY, maxY);
    int width = boundingBox.getWidth();
    int height = boundingBox.getHeigth();
    if (width == 0 || height == 0) {
      throw new IllegalArgumentException("The polygon has no area");
    }
    this.cellSize = Math.max(width, height) / GRID_SIZE + 1;
    int cols = width / cellSize + 1;
    int rows = height / cellSize + 1;
    this.grid = new byte[cols][rows];
    buildGrid(cols, rows);
  }

  /**
   * Helper method to build the grid of rectangles to help the {@link PolygonArea#contains(int,
   * int)} method
   *
   * @param cols number of coloumns in the grid
   * @param rows number of rows in the grid
   */
  private void buildGrid(int cols, int rows) {

    for (int c = 0; c < cols; c++) {
      for (int r = 0; r < rows; r++) {
        double x = boundingBox.getMinX() + (double) c * cellSize;
        double y = boundingBox.getMinY() + (double) r * cellSize;
        if (shape.contains(x, y, cellSize, cellSize)) {
          grid[c][r] = INSIDE;
        } else if (shape.intersects(x - 1, y - 1, cellSize + 2, cellSize + 2)) {
          grid[c][r] = EDGE;
        } else {
          grid[c][r] = OUTSIDE;
        }
      }
    }
  }

  @Override
  public boolean contains(int x, int y) {
    int c = Math.floorDiv(x - boundingBox.getMinX(), cellSize);
    int r = Math.floorDiv(y - boundingBox.getMinY(), cellSize);
    if (c < 0 || r < 0 || c >= grid.length || r >= grid[0].length) {
      return false;
    }
    byte state = grid[c][r];
    if (state == EDGE) {
      return shape.contains(x, y);
    }
    return state == INSIDE;
  }

  /**
   * {@inheritDoc} Uses rejection sampling, by probability an area should take up most of its
   * bounding box if it can't find any point by trying maximum {@link PolygonArea#MAX_TRIES} the
   * polygon is most likely broken and an {@link IllegalStateException} is thrown
   *
   * @param random the {@link Random} that is source for creating the random coordinates
   * @return
   */
  @Override
  public int[] randomPoint(Random random) {
    for (int i = 0; i < MAX_TRIES; i++) {
      int[] point = boundingBox.randomPoint(random);
      if (this.contains(point[0], point[1])) {
        return point;
      }
    }
    throw new IllegalStateException("Could not find any point inside polygon");
  }

  @Override
  public Bounds getBoundingBox() {
    return boundingBox;
  }

  @Override
  public void forEachRing(RingVisitor visitor) {
    for (int i = 0; i < ringXs.size(); i++) {
      visitor.visit(ringXs.get(i).clone(), ringYs.get(i).clone());
    }
  }
}
