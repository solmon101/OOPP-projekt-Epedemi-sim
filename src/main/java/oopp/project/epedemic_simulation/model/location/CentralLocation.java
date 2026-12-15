package oopp.project.epedemic_simulation.model.location;

import java.awt.*;
import java.util.Random;
import oopp.project.epedemic_simulation.model.person.Movement;
import oopp.project.epedemic_simulation.model.person.Person;

public interface CentralLocation {
  String getName();

  int getX();

  int getY();

  int getRadius();

  boolean canEnter(Person person);

  int getStayTime(Random random);

  Point randomSpot(Random random);

  Movement getInteriorMovement();
}
