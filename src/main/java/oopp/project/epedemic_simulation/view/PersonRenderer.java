package oopp.project.epedemic_simulation.view;

import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.model.infection.HealthState;

public class PersonRenderer {
  private ColorScheme colorScheme = new ColorScheme();
  private int SIZE = 1;

  public void draw(int x, int y, HealthState state) {
    DrawCircle(x, y, SIZE, colorScheme.getColor(state));
  }
}
