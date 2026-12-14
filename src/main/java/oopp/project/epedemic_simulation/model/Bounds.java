package oopp.project.epedemic_simulation.model;

import java.awt.*;
import java.util.Random;

public class Bounds implements Area {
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

    public int getMaxX() {
        return maxX;
    }

    public int getMinX() {
        return minX;
    }

    public int getMaxY() {
        return maxY;
    }

    public int getMinY() {
        return minY;
    }

    public int getWidth() {
        return maxX - minX;
    }

    public int getHeigth() {
        return maxY - minY;
    }

    @Override
    public boolean contains(int x, int y) {
        return minX <= x && x <= maxX && minY <= y && y <= maxY;
    }

    @Override
    public int[] randomPoint(Random random) {
        int x = minX + random.nextInt(this.getWidth() + 1);
        int y = minY + random.nextInt(this.getHeigth() + 1);
        return new int[]{x, y};
    }

    @Override
    public Bounds getBoundingBox() {
        return this;
    }

    @Override
    public void forEachRing(RingVisitor visitor) {
        int[] xs = {minX, maxX, maxX, minX};
        int[] ys = {minY, minY, maxY, maxY};
        visitor.visit(xs, ys);
    }
}
