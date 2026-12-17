package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;

import com.raylib.Raylib;
import java.util.EnumMap;
import oopp.project.epedemic_simulation.model.infection.HealthState;

/**
 * A class for converting {@link HealthState} to a {@link com.raylib.Raylib.Color}
 */
public class ColorScheme {
  EnumMap<HealthState, Raylib.Color> colorScheme = new EnumMap<>(HealthState.class);

  /**
   * Puts each {@code Color} to a {@code HealthState}
   */
  public ColorScheme() {
    colorScheme.put(HealthState.Susceptible, BLUE);
    colorScheme.put(HealthState.Exposed, GREEN);
    colorScheme.put(HealthState.Infected, RED);
    colorScheme.put(HealthState.Removed, GRAY);
  }

  /**
   * @param state the state to get the color from
   * @return the corresponding color
   */
  public Raylib.Color getColor(HealthState state) {
    return colorScheme.get(state);
  }
}
