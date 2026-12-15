package oopp.project.epedemic_simulation.model.geometry;

import java.util.Random;

public interface Area {
  boolean contains(int x, int y);

  int[] randomPoint(Random random);

  Bounds getBoundingBox();

  void forEachRing(RingVisitor visitor);
}
