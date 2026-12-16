package oopp.project.epedemic_simulation.model.region;

import java.util.function.Consumer;
import oopp.project.epedemic_simulation.model.geometry.Area;

public interface Region extends Area {
  String getName();

  double getArea();

  int[] getLabelPoint();

  District findDistrictAt(int x, int y);

  void forEachDistrict(Consumer<District> action);
}
