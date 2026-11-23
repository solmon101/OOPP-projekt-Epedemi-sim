package oopp.project.epedemic_simulation.view;

import java.awt.*;
import oopp.project.epedemic_simulation.model.HealthState;
import oopp.project.epedemic_simulation.model.PersonState;

public class PersonRenderer {
  private final PersonState colors;
  private static int SIZE = 5;

  public PersonRenderer(PersonState colorShema) {
    this.colors = colorShema;
  }

  public void draw(Graphics2D g, int x, int y, HealthState state) {
    g.setColor(colors.getColor(state));
    g.fillOval(x - SIZE / 2, y - SIZE / 2, SIZE, SIZE);
  }
}
