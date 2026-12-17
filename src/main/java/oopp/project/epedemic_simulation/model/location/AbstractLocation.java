package oopp.project.epedemic_simulation.model.location;

import java.awt.*;
import java.util.Random;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.movement.Movement;
import oopp.project.epedemic_simulation.model.movement.RandomWalk;

/**
 * The parts all locations share: name, position, size, stay time and how people move inside.
 *
 * <p>Has a position {@code (x,y)} in world units (dm), a name, a radius (dm), a stay time and a
 * {@link Movement} that says how a person is to move inside the location
 */
public abstract class AbstractLocation implements CentralLocation {
  private final String name;
  private final int x;
  private final int y;
  private final int radius;
  private final int stayTime;
  private final Movement interiorMovement;

  /**
   * Creates a location. People inside move in steps of up to radius / 15 dm. Creates a {@link
   * Bounds} object that stretches over the location
   *
   * @param name the name of the location
   * @param x the x-coordinate of the location in world units (dm)
   * @param y the y-coordinate of the location in world units (dm)
   * @param radius the radius of the location in world units (dm)
   * @param stayTime the typical stay in ticks; each visit varies by up to +-25%
   * @param random the {@link Random} object to give the {@link RandomWalk} object
   */
  protected AbstractLocation(String name, int x, int y, int radius, int stayTime, Random random) {
    this.name = name;
    this.x = x;
    this.y = y;
    this.radius = radius;
    this.stayTime = stayTime;
    Bounds area = new Bounds(x - radius, x + radius, y - radius, y + radius);
    // Limited to a square but randomSpot uses a circle, accepting this as a limitation as it won't
    // affect a lot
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
    // Vary the stay by up to +-25% sp everyone doesn't leave at the same tick
    return stayTime - spread + random.nextInt(2 * spread + 1);
  }

  @Override
  public Point randomSpot(Random random) {
    double angle = random.nextDouble() * 2 * Math.PI;
    // sqrt spreads points evenly over the disc instead of bunching them in teh center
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
