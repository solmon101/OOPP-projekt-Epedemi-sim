package oopp.project.epedemic_simulation.model.person;

import java.awt.Point;
import java.util.Objects;
import oopp.project.epedemic_simulation.model.infection.HealthState;
import oopp.project.epedemic_simulation.model.infection.Infection;
import oopp.project.epedemic_simulation.model.location.ClosedLocation;
import oopp.project.epedemic_simulation.model.location.Guest;
import oopp.project.epedemic_simulation.model.movement.Movement;
import oopp.project.epedemic_simulation.model.region.District;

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

  public void update(World world) {
    Activity next = activity.update(this, world);
    activity =
        Objects.requireNonNull(
            next, () -> activity.getClass().getSimpleName() + " returnerade null");
  }

  void move(Movement movement) {
    Point next = movement.nextPosition(x, y);
    x = next.x;
    y = next.y;
  }

  Point getHome() {
    return new Point(homeX, homeY);
  }

  public boolean infect(Infection infection) {
    if (state == HealthState.Susceptible && infection.infect()) {
      changeState(infection);
      return true;
    }
    return false;
  }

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

  public void updateTime() {
    time--;
  }

  public int getX() {
    return x;
  }

  public int getY() {
    return y;
  }

  public HealthState getState() {
    return state;
  }

  public int getTime() {
    return time;
  }

  public District getGomeDistrict() {
    return home;
  }

  @Override
  public ClosedLocation getWorkplace() {
    return workplace;
  }
}
