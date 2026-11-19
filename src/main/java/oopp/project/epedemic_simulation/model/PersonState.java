package oopp.project.epedemic_simulation.model;

import java.awt.*;
import java.util.EnumMap;

public class PersonState {
  public EnumMap<state, Color> colorScheme = new EnumMap<>(state.class);

  public enum state {
    Susceptible,
    Exposed,
    Infected,
    Removed
  }

  public PersonState() {
    colorScheme.put(state.Susceptible, new Color(0, 0, 255));
    colorScheme.put(state.Exposed, new Color(63, 190, 0));
    colorScheme.put(state.Infected, new Color(255, 0, 0));
    colorScheme.put(state.Removed, new Color(148, 147, 149));
  }

  public static void changeState(Person person) {
    switch (person.state) {
      case PersonState.state.Susceptible:
        person.state = state.Infected;
        break;
      case PersonState.state.Exposed:
        person.state = PersonState.state.Infected;
        break;
      case PersonState.state.Infected:
        person.state = PersonState.state.Removed;
        break;
    }
  }

  public Color getColor(state state) {
    return colorScheme.get(state);
  }
}
