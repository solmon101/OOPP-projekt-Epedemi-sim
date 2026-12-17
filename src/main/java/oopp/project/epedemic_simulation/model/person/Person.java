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
 * An object of a person, a person represented by a position {@code (x,y)} in world units (dm) and a
 * {@link HealthState}
 *
 * <p>Each person object has a home position {@code (x,y)} which is the position it is initialized
 * with and its current position {@code (x,y)}. It also has a {@link HealthState} to determine if
 * it, healthy etc
 *
 * <p>A person can also have a workplace as a {@link ClosedLocation} and this works as a key to that
 * location It also has a time which is counting how long it has been sick or infected
 *
 * <p>The person is driven by state pattern by the {@link Activity} each Person object has an
 * activity and based on the activity it behaves differently A person also has a home district, this
 * can be used for example to get statistics for each district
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
   * Initializes the parameters, sets home position to the x- and y-coordinates
   *
   * @param x the x-coordinate of the person in world units (dm)
   * @param y the y-coordinate of the person in world units (dm)
   * @param state what starting health state it should have
   * @param time what start time it should have, can be 0
   * @param workplace what workplace it has, can be null
   * @param homeDistrict what homedistrict it is part of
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
   * The state pattern method, it behaves differently based on what sate the person has
   *
   * @param world the world the person is in, to gain access to information like movement speed
   */
  public void update(World world) {
    Activity next = activity.update(this, world);
    activity =
        Objects.requireNonNull(
            next, () -> activity.getClass().getSimpleName() + " returnerade null");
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
   * If a person has risk to be infected, this is based on what infection is put in
   *
   * @param infection what infection the person has a risk of getting
   * @return {@code true} if the person is infected, {@code} false otherwise
   */
  public boolean infect(Infection infection) {
    if (state == HealthState.Susceptible && infection.infect()) {
      changeState(infection);
      return true;
    }
    return false;
  }

  /**
   * change {@link HealthState} and set time to the infections incubation period or sick time if
   * needed if it is needed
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

  /** Decrease the time, either sick time or incubation time */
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
   * @return the home district, the district the person was with
   */
  public District getGomeDistrict() {
    return home;
  }

  @Override
  public ClosedLocation getWorkplace() {
    return workplace;
  }
}
