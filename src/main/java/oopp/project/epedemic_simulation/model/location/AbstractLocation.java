package oopp.project.epedemic_simulation.model.location;

import java.awt.*;
import java.util.Random;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.movement.Movement;
import oopp.project.epedemic_simulation.model.movement.RandomWalk;

/**
 * An abstraction with the all similar parts of a {@link CentralLocation}
 *
 * <p>Has a coordinates {@code (x,y)} int world units (dm), a name, a radius (dm), a stay time and a
 * {@link Movement} that says how a person is to move inside the location
 */
public abstract class AbstractLocation implements CentralLocation {
  private static final int INTERIOR_STEP = 2;

  private final String name;
  private final int x;
  private final int y;
  private final int radius;
  private final int stayTime;
  private final Movement interiorMovement;

  /**
   * Stores all instance variables, calculates the speed to move inside the location based on its
   * size , and creates a {@link Bounds} object that stretches over the location
   *
   * @param name the name of the location
   * @param x the x-coordinate of the location in world units (dm)
   * @param y the y-coordinate of the location in world units (dm)
   * @param radius the radius of the location in world units (dm)
   * @param stayTime how long a person is to stay inside the location (minutes)
   * @param random the {@link Random} object to give the {@link RandomWalk} object
   */
  protected AbstractLocation(String name, int x, int y, int radius, int stayTime, Random random) {
    this.name = name;
    this.x = x;
    this.y = y;
    this.radius = radius;
    this.stayTime = stayTime;
    Bounds area = new Bounds(x - radius, x + radius, y - radius, y + radius);
    this.interiorMovement = new RandomWalk(Math.max(1, radius / 15), random, area);
  }

  @Override
  public String getName() {
    return this.name;
  }

  @Override
  public int getX() {
    return this.x;
  }

  @Override
  public int getY() {
    return this.y;
  }

  @Override
  public int getRadius() {
    return this.radius;
  }

  @Override
  public int getStayTime(Random random) {
    int spread = stayTime / 4;
    return stayTime - spread + random.nextInt(2 * spread + 1);
  }

  @Override
  public Point randomSpot(Random random) {
    double angle = random.nextDouble() * 2 * Math.PI;
    double distance = Math.sqrt(random.nextDouble()) * radius;
    return new Point(
        x + (int) Math.round(Math.cos(angle) * distance),
        y + (int) Math.round(Math.sin(angle) * distance));
  }

  @Override
  public Movement getInteriorMovement() {
    return interiorMovement;
  }
}
