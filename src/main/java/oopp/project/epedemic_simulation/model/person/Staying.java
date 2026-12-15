package oopp.project.epedemic_simulation.model.person;

import oopp.project.epedemic_simulation.model.location.CentralLocation;
import oopp.project.epedemic_simulation.model.simulation.World;

public class Staying implements Activity {
  private final CentralLocation location;
  private int ticksLeft;

  public Staying(CentralLocation location, int stayTime) {
    this.location = location;
    this.ticksLeft = stayTime;
  }

  @Override
  public Activity update(Person person, World world) {
    person.move(location.getInteriorMovement());
    ticksLeft--;
    return ticksLeft <= 0 ? Returning.from(person, world.getTravelSpeed()) : this;
  }
}
