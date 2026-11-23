package oopp.project.epedemic_simulation.model;

import java.awt.*;

public class PersonState {

  public static void changeState(Person person) {
    switch (person.state) {
      case HealthState.Susceptible:
        person.state = HealthState.Infected;
        break;
      case HealthState.Exposed:
        person.state = HealthState.Infected;
        break;
      case HealthState.Infected:
        person.state = HealthState.Removed;
        break;
    }
  }
}
