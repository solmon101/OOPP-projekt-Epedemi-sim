package oopp.project.epedemic_simulation.view;

import java.awt.*;
import java.util.EnumMap;
import oopp.project.epedemic_simulation.model.HealthState;

public class ColorScheme {
  EnumMap<HealthState, Color> colorScheme = new EnumMap<>(HealthState.class);

  public ColorScheme() {
    colorScheme.put(HealthState.Susceptible, new Color(0, 0, 255));
    colorScheme.put(HealthState.Exposed, new Color(63, 190, 0));
    colorScheme.put(HealthState.Infected, new Color(255, 0, 0));
    colorScheme.put(HealthState.Removed, new Color(148, 147, 149));
  }

  public Color getColor(HealthState state) {
    return colorScheme.get(state);
  }
}
