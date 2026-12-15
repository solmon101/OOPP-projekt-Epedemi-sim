package oopp.project.epedemic_simulation.model;

import java.util.Random;

public interface World {
  Movement getWanderMovement();

  Random getRandom();

  LocationPicker getLocationPicker();

  public int getTravelSpeed();
}
