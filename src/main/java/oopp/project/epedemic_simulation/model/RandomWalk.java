package oopp.project.epedemic_simulation.model;

import java.awt.*;
import java.awt.desktop.AboutEvent;
import java.util.Random;

public class RandomWalk implements Movement{
    private final int maxStep;
    private final Bounds bounds;
    private final Random random;

    public RandomWalk(int ms, Random rand, Bounds bounds){
        this.maxStep = ms;
        this.random = rand;
        this.bounds = bounds;
    }

    @Override
    public Point nextPosition(int x, int y) {
        double distance = random.nextDouble() * maxStep;
        double angle = random.nextDouble()*2*Math.PI;
        int nx = x + (int) Math.round(Math.cos(angle) * distance);
        int ny = y + (int) Math.round(Math.sin(angle) * distance);
        return bounds.clamp(nx, ny);
    }
}
