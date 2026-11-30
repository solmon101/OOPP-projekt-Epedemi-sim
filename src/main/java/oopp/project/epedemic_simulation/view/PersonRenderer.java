package oopp.project.epedemic_simulation.view;

import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.model.HealthState;

public class PersonRenderer {
    private ColorScheme colorScheme = new ColorScheme();
    private int SIZE = 5;

    public void draw(int x, int y, HealthState state) {
        DrawCircle(x, y, SIZE, colorScheme.getColor(state));
    }
}
