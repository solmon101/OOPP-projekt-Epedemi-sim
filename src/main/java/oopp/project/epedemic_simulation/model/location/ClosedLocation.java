package oopp.project.epedemic_simulation.model.location;

import java.util.Random;

public class ClosedLocation extends AbstractLocation {

  public ClosedLocation(String name, int x, int y, int radius, int stayTime, Random ranodm) {
    super(name, x, y, radius, stayTime, ranodm);
  }

  @Override
  public boolean canEnter(Guest guest) {
    return guest.getWorkplace() == this;
  }
}
