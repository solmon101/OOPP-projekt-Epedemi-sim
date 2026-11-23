package oopp.project.epedemic_simulation.model;

import java.awt.*;
import java.util.EnumMap;

public class PersonState {
  HealthState state;
  public EnumMap<HealthState, Color> colorScheme = new EnumMap<>(HealthState.class);

  public PersonState() {
    colorScheme.put(HealthState.Susceptible, new Color(0, 0, 255));
    colorScheme.put(HealthState.Exposed, new Color(63, 190, 0));
    colorScheme.put(HealthState.Infected, new Color(255, 0, 0));
    colorScheme.put(HealthState.Removed, new Color(148, 147, 149));
  }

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

  public Color getColor(HealthState state) {
    return colorScheme.get(state);
  }
}
