package oopp.project.epedemic_simulation.model;

import java.util.Random;

public interface Area {
    public boolean contains(int x, int y);
    double[] randomPoint(Random random);
    Bounds getBoundingBox();
    void forEachRing(RingVisitor visitor);
}
