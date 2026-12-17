package oopp.project.epedemic_simulation.model.person;

import java.awt.Point;
import java.util.Objects;
import oopp.project.epedemic_simulation.model.infection.HealthState;
import oopp.project.epedemic_simulation.model.infection.Infection;
import oopp.project.epedemic_simulation.model.location.ClosedLocation;
import oopp.project.epedemic_simulation.model.location.Guest;
import oopp.project.epedemic_simulation.model.movement.Movement;
import oopp.project.epedemic_simulation.model.region.District;

/**
 * A person in the simulation: where they live and are, their health state, and what they are doing
 * ({@link Activity}). A person may have a workplace, which works as the key to it
 */
public class Person implements Guest {
  private int x;
  private int y;
  private final int homeX;
  private final int homeY;
  private final District home;

  private HealthState state;
  private int time;

  private final ClosedLocation workplace;
  private Activity activity = Wandering.INSTANCE;

  /**
   * Creates a person who lives at {@code (x,y)}.
   *
   * @param x the x-coordinate of the person in world units (dm)
   * @param y the y-coordinate of the person in world units (dm)
   * @param state what starting health state it should have
   * @param time ticks left in the current health state; 0 if not exposed or infected
   * @param workplace what workplace it has, can be null
   * @param homeDistrict what homedistrict it is part of or {@code null} if the home is outside
   *     every district
   */
  public Person(
      int x, int y, HealthState state, int time, ClosedLocation workplace, District homeDistrict) {
    this.x = x;
    this.y = y;
    this.homeX = x;
    this.homeY = y;
    this.state = state;
    this.time = time;
    this.workplace = workplace;
    this.home = homeDistrict;
  }

  /**
   * The state pattern method, it behaves differently based on what satte the person has
   *
   * @param world the world the person is in, to gain access to information like movement speed
   * @throws NullPointerException if activity is null
   */
  public void update(World world) {
    Activity next = activity.update(this, world);
    activity =
        Objects.requireNonNull(next, () -> activity.getClass().getSimpleName() + " returned null");
  }

  /**
   * Move the person based on the movement (strategy pattern)
   *
   * @param movement what movement the person should move according to
   */
  void move(Movement movement) {
    Point next = movement.nextPosition(x, y);
    x = next.x;
    y = next.y;
  }

  /**
   * @return the home position {@code (x,y)} in world units (dm)
   */
  Point getHome() {
    return new Point(homeX, homeY);
  }

  /**
   * Tries to infect a susceptible person.
   *
   * @param infection what infection the person has a risk of getting
   * @return {@code true} if the person was susceptible and is now exposed
   */
  public boolean infect(Infection infection) {
    if (state == HealthState.Susceptible && infection.infect()) {
      changeState(infection);
      return true;
    }
    return false;
  }

  /**
   * Moves to the next health state: susceptible -> exposed -> infected -> removed, and resets the
   * time left. Removed stays removed.
   *
   * @param infection what infection is passed on, used for sick time or incubation period
   */
  public void changeState(Infection infection) {
    switch (state) {
      case Susceptible:
        state = HealthState.Exposed;
        time = infection.getIncubationPeriod();
        break;
      case Exposed:
        state = HealthState.Infected;
        time = infection.getSickTime();
        break;
      case Infected:
        state = HealthState.Removed;
        break;
      default:
        break;
    }
  }

  /** Counts down one tick of the time left in the current state. */
  public void updateTime() {
    time--;
  }

  /**
   * @return the x-coordinate of the person in world units (dm)
   */
  public int getX() {
    return x;
  }

  /**
   * @return the y-coordinate of the person in world units (dm)
   */
  public int getY() {
    return y;
  }

  /**
   * @return the health state of the person in current time
   */
  public HealthState getState() {
    return state;
  }

  /**
   * @return what sick/incubation time the person has left
   */
  public int getTime() {
    return time;
  }

  /**
   * @return the district the person lives in, or {@code null}
   */
  public District getHomeDistrict() {
    return home;
  }

  @Override
  public ClosedLocation getWorkplace() {
    return workplace;
  }
}
