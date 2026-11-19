package oopp.project.epedemic_simulation.model;

public class Person {
  public int x;
  public int y;
  public PersonState.state state;

  // Konstruktor
  public Person(int x, int y, PersonState.state state) {
    if (state.equals(state.Infected)) {
      this.state = PersonState.state.Infected;
    } else {
      this.state = PersonState.state.Susceptible;
    }
    this.x = x;
    this.y = y;
  }

  // getters
  public int getX() {
    return this.x;
  }

  public int getY() {
    return this.y;
  }

  public PersonState.state getState() {
    return this.state;
  }

  // gör personen sjuk om matten tillåter
  public boolean infect(Infection infection) {
    if (infection.infect() && this.state == PersonState.state.Susceptible) {
      this.changeState();
      return true;
    }
    return false;
  }

  // ändrar state
  public void changeState() {
    PersonState.changeState(this);
  }

  // flyttar på personen
  public void move() {
    double distance = Math.random() * 10;
    double angle = Math.random() * 2 * Math.PI;
    this.x += (int) Math.round(Math.cos(angle) * distance);
    this.y += (int) Math.round(Math.sin(angle) * distance);
    this.x = Math.min(Math.max(0, this.x), 800);
    this.y = Math.min(Math.max(0, this.y), 600);
  }
}
