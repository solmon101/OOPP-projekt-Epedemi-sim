package oopp.project.epedemic_simulation.model.person;

import java.util.Random;
import oopp.project.epedemic_simulation.model.location.LocationPicker;
import oopp.project.epedemic_simulation.model.movement.Movement;

public interface World {
  Movement getWanderMovement();

  Random getRandom();

  LocationPicker getLocationPicker();

  public int getTravelSpeed();
}
