package oopp.project.epedemic_simulation.model.person;

import java.awt.*;
import java.util.Random;
import oopp.project.epedemic_simulation.model.location.CentralLocation;
import oopp.project.epedemic_simulation.model.movement.TargetedMovement;

public class Commuting implements Activity {
  private final CentralLocation target;
  private final TargetedMovement path;

  public Commuting(CentralLocation target, Random random, int speed) {
    this.target = target;
    Point p = target.randomSpot(random);
    this.path = new TargetedMovement((int) p.getX(), (int) p.getY(), speed);
  }

  @Override
  public Activity update(Person person, World world) {
    person.move(path);
    if (!path.hasArrived(person.getX(), person.getY())) return this;
    if (!target.canEnter(person)) return Returning.from(person, world.getTravelSpeed());
    return new Staying(target, target.getStayTime(world.getRandom()));
  }
}
