package oopp.project.epedemic_simulation.model;

import java.awt.*;

public class Person {
  private int x;
  private int y;
  private final int homeX;
  private final int homeY;

  public HealthState state;
  public int time;

  // Konstruktor
  public Person(int x, int y, HealthState state) {
    if (state.equals(HealthState.Infected)) {
      this.state = HealthState.Infected;
    } else {
      this.state = HealthState.Susceptible;
    }
    this.x = x;
    this.y = y;
    this.homeX = x;
    this.homeY = y;
  }

  public Person(int x, int y, HealthState state, int time) {
    this(x, y, state);
    this.time = time;
  }

  // getters
  public int getX() {
    return this.x;
  }

  public int getY() {
    return this.y;
  }

  public Point getHome(){ return new Point(homeX, homeY); }

  public HealthState getState() {
    return this.state;
  }

  // gör personen sjuk om matten tillåter
  public boolean infect(Infection infection) {
    if (infection.infect() && this.state == HealthState.Susceptible) {
      this.time = infection.getIncubationPeriod();
      this.changeState(infection);
      return true;
    }
    return false;
  }

  // ändrar state
  public void changeState(Infection infection) {
    switch (this.state) {
      case HealthState.Susceptible:
        this.state = HealthState.Exposed;
        this.time = infection.getIncubationPeriod();
        break;
      case HealthState.Exposed:
        this.state = HealthState.Infected;
        this.time = infection.getSickTime();
        break;
      case HealthState.Infected:
        this.state = HealthState.Removed;
        break;
    }
  }

  // flyttar på personen
  public void move(Movement movement) {
    Point nextPoint = movement.nextPosition(x,y);
    x = nextPoint.x;
    y = nextPoint.y;
  }

  public void updateTime() {
    this.time--;
  }

  public int getTime() {
    return this.time;
  }
  public ClosedLocation getWorkplace() { return null; }

}
