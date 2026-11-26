package oopp.project.epedemic_simulation.model;

public class Person {
  public int x;
  public int y;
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
  }

  public Person(int x, int y, HealthState state, int time) {
    if (state.equals(HealthState.Infected)) {
      this.state = HealthState.Infected;
    } else {
      this.state = HealthState.Susceptible;
    }
    this.x = x;
    this.y = y;
    this.time = time;
  }

  // getters
  public int getX() {
    return this.x;
  }

  public int getY() {
    return this.y;
  }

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
  public void move(int width, int heigth) {
    double distance = Math.random() * 10;
    double angle = Math.random() * 2 * Math.PI;
    this.x += (int) Math.round(Math.cos(angle) * distance);
    this.y += (int) Math.round(Math.sin(angle) * distance);
    this.x = Math.min(Math.max(0, this.x), width);
    this.y = Math.min(Math.max(0, this.y), heigth);
  }

  public void updateTime() {
    this.time--;
  }

  public int getTime() {
    return this.time;
  }
}
