package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import oopp.project.epedemic_simulation.model.ReadableRegion;

public class SimulationWindow {
    private final PersonRenderer personRenderer;
    private final LocationRenderer locationRenderer;
    private final ReadableRegion region;
    private final int mainWidth;
    private final int height;

    public SimulationWindow(
            int worldWidth,
            int height,
            int mainWidth,
            PersonRenderer personRenderer,
            LocationRenderer locationRenderer,
            ReadableRegion region) {
        InitWindow(worldWidth, height, "EpedemiSimulator");
        SetTargetFPS(60);
        this.mainWidth = mainWidth;
        this.height = height;
        this.personRenderer = personRenderer;
        this.locationRenderer = locationRenderer;
        this.region = region;
    }

    public void update() {
        draw();
    }

    private void draw() {
        BeginDrawing();
        ClearBackground(RAYWHITE);

        DrawRectangleLines(0, 0, mainWidth, height, GRAY);
        region.forEachLocation(locationRenderer::draw);
        region.forEachPerson(personRenderer::draw);

        EndDrawing();
    }
}
