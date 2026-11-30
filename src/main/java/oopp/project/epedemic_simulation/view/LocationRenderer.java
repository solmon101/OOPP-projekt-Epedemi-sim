package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

public class LocationRenderer {
    private static final int FONT_SIZE = 14;

    public void draw(String name, int x, int y, int radius, boolean open) {
        if (open) {
            DrawCircleLines(x, y, radius, GREEN);
        } else {
            DrawRectangleLines(x - radius, y - radius, 2 * radius, 2 * radius, ORANGE);
            DrawText(name, x - radius + 4, y - radius + 4, FONT_SIZE, DARKGRAY);
        }
    }
}
