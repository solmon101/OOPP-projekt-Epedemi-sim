package oopp.project.epedemic_simulation.model.simulation;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import oopp.project.epedemic_simulation.model.geometry.Area;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.geometry.RingVisitor;
import oopp.project.epedemic_simulation.model.infection.HealthState;
import oopp.project.epedemic_simulation.model.infection.Infection;
import oopp.project.epedemic_simulation.model.location.*;
import oopp.project.epedemic_simulation.model.movement.Movement;
import oopp.project.epedemic_simulation.model.movement.RandomWalk;
import oopp.project.epedemic_simulation.model.person.*;

public class SimulationModel implements Simulation, World {
  private static final int QUADTREE_CAPACITY = 8;
  private static final int WANDER_STEP = 10;
  private static final double WORKER_SHARE = 0.8;

  private final Area livingArea;
  private final Bounds world;

  private final int population;
  private final Infection infection;
  private final Locations locations;
  private final Random random;
  private final Movement wanderMovement;
  private final int travelSpeed;

  private final List<Person> people = new ArrayList<>();
  private final List<Person> exposed = new ArrayList<>();
  private final List<Person> infected = new ArrayList<>();
  private final Set<Person> susceptible = new HashSet<>();
  private final List<SimulationListener> listeners = new ArrayList<>();

  private QuadTree quadTree;
  private int dead = 0;

  public SimulationModel(
      Area livingArea,
      Bounds world,
      int population,
      Infection infection,
      Locations locations,
      Random random,
      int wanderStep,
      int travelSpeed) {
    this.livingArea = livingArea;
    this.world = world;
    this.population = population;
    this.infection = infection;
    this.locations = locations;
    this.random = random;
    this.wanderMovement = new RandomWalk(wanderStep, random, livingArea);
    this.travelSpeed = travelSpeed;
  }

  @Override
  public void reset() {
    people.clear();
    exposed.clear();
    infected.clear();
    susceptible.clear();
    dead = 0;

    int[] point0 = livingArea.randomPoint(random);

    infected.add(addPerson(point0[0], point0[1], HealthState.Infected));

    for (int i = 0; i < population - 1; i++) {
      int[] point = livingArea.randomPoint(random);

      susceptible.add(addPerson(point[0], point[1], HealthState.Susceptible));
    }
    rebuildQuadTree();
    notifyListeners();
  }

  private Person addPerson(int x, int y, HealthState state) {
    ClosedLocation workplace =
        random.nextDouble() < WORKER_SHARE ? locations.randomClosed(random) : null;
    int time = (state == HealthState.Infected) ? infection.getSickTime() : 0;
    Person person = new Person(x, y, state, time, workplace);
    people.add(person);
    return person;
  }

  @Override
  public void tick() {
    for (Person person : people) {
      person.update(this);
    }
    rebuildQuadTree();
    checkInfected();
    updateInfected();
    updateExposed();
    notifyListeners();
  }

  private void rebuildQuadTree() {
    quadTree =
        new QuadTree(
            QUADTREE_CAPACITY,
            new Rectangle(
                world.getMinX(), world.getMinY(), world.getWidth() + 1, world.getHeigth() + 1));
    for (Person person : susceptible) {
      quadTree.insert(person);
    }
  }

  private void checkInfected() {
    if (susceptible.isEmpty()) return;
    List<Person> newlyExposed = new ArrayList<>();
    ArrayList<Person> close = new ArrayList<>();
    for (Person sick : infected) {
      close.clear();
      for (Person person : quadTree.findClose(sick, infection.getRadius(), close, null)) {
        if (person.infect(infection)) {
          newlyExposed.add(person);
          susceptible.remove(person);
        }
      }
    }
    exposed.addAll(newlyExposed);
  }

  private void updateInfected() {
    Iterator<Person> it = infected.iterator();
    while (it.hasNext()) {
      Person person = it.next();
      person.updateTime();
      if (person.getTime() <= 0) {
        person.changeState(infection);
        it.remove();
      }
    }
  }

  private void updateExposed() {
    Iterator<Person> it = exposed.iterator();
    while (it.hasNext()) {
      Person person = it.next();
      person.updateTime();
      if (person.getTime() <= 0) {
        person.changeState(infection);
        infected.add(person);
        it.remove();
      }
    }
  }

  @Override
  public Movement getWanderMovement() {
    return wanderMovement;
  }

  @Override
  public LocationPicker getLocationPicker() {
    return locations;
  }

  @Override
  public int getTravelSpeed() {
    return travelSpeed;
  }

  @Override
  public Random getRandom() {
    return random;
  }

  @Override
  public void forEachPerson(PersonVisitor visitor) {
    for (Person person : people) {
      visitor.visit(person.getX(), person.getY(), person.getState());
    }
  }

  @Override
  public void forEachLocation(LocationVisitor visitor) {
    locations.forEach(visitor);
  }

  @Override
  public int getPopulation() {
    return population;
  }

  @Override
  public int getNrDead() {
    return dead;
  }

  @Override
  public void addListener(SimulationListener listener) {
    listeners.add(listener);
  }

  @Override
  public void forEachBoundaryRing(RingVisitor visitor) {
    livingArea.forEachRing(visitor);
  }

  @Override
  public Bounds getWorldBounds() {
    return world;
  }

  private void notifyListeners() {
    for (SimulationListener listener : listeners) {
      listener.onSimulationUpdated();
    }
  }
}
