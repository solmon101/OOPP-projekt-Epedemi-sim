package oopp.project.epedemic_simulation.model;

import java.awt.*;

public class Bounds {
    private final int minX;
    private final int minY;
    private final int maxX;
    private final int maxY;

    public Bounds(int x0, int x1, int y0, int y1) {
        if (x0 > x1 || y0 > y1) {
            throw new IllegalArgumentException("min needs to be smaller than max");
        }
        this.minX = x0;
        this.minY = y0;
        this.maxX = x1;
        this.maxY = y1;
    }

    public Point clamp(int x, int y) {
        return new Point(Math.max(minX, Math.min(maxX, x)), Math.max(minY, Math.min(maxY, y)));
    }
}
