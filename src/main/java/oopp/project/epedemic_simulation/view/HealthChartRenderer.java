package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import com.raylib.Raylib.Vector2;
import java.util.List;
import oopp.project.epedemic_simulation.model.infection.HealthState;

public class HealthChartRenderer {

  private final ColorScheme colorScheme = new ColorScheme();

  public void draw(List<int[]> history, int x, int y, int width, int height, int population) {

    if (history.size() <= 1) {
      DrawText("Waiting for simulation...", x + 10, y + 20, 15, GRAY);
      return;
    }

    int chartBottom = y + height;
    int numberOfStates = HealthState.values().length;

    DrawLine(x, y, x, chartBottom, BLACK);
    DrawLine(x, chartBottom, x + width, chartBottom, BLACK);

    for (int i = 0; i < history.size() - 1; i++) {

      int[] current = history.get(i);
      int[] next = history.get(i + 1);
      int x1 = x + i * width / (history.size() - 1);
      int x2 = x + (i + 1) * width / (history.size() - 1);
      int bottom1 = chartBottom;
      int bottom2 = chartBottom;

      for (int state = 0; state < numberOfStates; state++) {

        int top1 = chartBottom - cumulative(current, state) * height / population;
        int top2 = chartBottom - cumulative(next, state) * height / population;

        DrawTriangle(
            new Vector2().x(x1).y(top1),
            new Vector2().x(x1).y(bottom1),
            new Vector2().x(x2).y(top2),
            colorScheme.getColor(HealthState.values()[state]));

        DrawTriangle(
            new Vector2().x(x2).y(top2),
            new Vector2().x(x1).y(bottom1),
            new Vector2().x(x2).y(bottom2),
            colorScheme.getColor(HealthState.values()[state]));

        bottom1 = top1;
        bottom2 = top2;
      }
    }
  }

  private int cumulative(int[] counts, int state) {

    int total = 0;
    for (int i = 0; i <= state; i++) {
      total += counts[i];
    }

    return total;
  }
}
