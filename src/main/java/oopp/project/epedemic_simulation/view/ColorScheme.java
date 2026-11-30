package oopp.project.epedemic_simulation.view;

import static com.raylib.Colors.*;

import com.raylib.Raylib;

import java.awt.*;
import java.util.EnumMap;

import oopp.project.epedemic_simulation.model.HealthState;

public class ColorScheme {
    EnumMap<HealthState, Raylib.Color> colorScheme = new EnumMap<>(HealthState.class);

    public ColorScheme() {
        colorScheme.put(HealthState.Susceptible, BLUE);
        colorScheme.put(HealthState.Exposed, GREEN);
        colorScheme.put(HealthState.Infected, RED);
        colorScheme.put(HealthState.Removed, GRAY);
    }

    public Raylib.Color getColor(HealthState state) {
        return colorScheme.get(state);
    }
}
