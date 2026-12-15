package oopp.project.epedemic_simulation.model.location;

import java.awt.*;
import java.util.Random;
import oopp.project.epedemic_simulation.model.movement.Movement;

public interface CentralLocation {
  String getName();

  int getX();

  int getY();

  int getRadius();

  boolean canEnter(Guest guest);

  int getStayTime(Random random);

  Point randomSpot(Random random);

  Movement getInteriorMovement();
}
