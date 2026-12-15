package oopp.project.epedemic_simulation.model.location;

import java.util.Random;
import oopp.project.epedemic_simulation.model.person.Person;

public class OpenLocation extends AbstractLocation {

  private final double acctractivness;

  public OpenLocation(
      String name, int x, int y, int radius, int stayTime, double acctractivness, Random random) {
    super(name, x, y, radius, stayTime, random);
    this.acctractivness = acctractivness;
  }

  @Override
  public boolean canEnter(Person person) {
    return true;
  }

  public double getAcctractivness() {
    return acctractivness;
  }
}
