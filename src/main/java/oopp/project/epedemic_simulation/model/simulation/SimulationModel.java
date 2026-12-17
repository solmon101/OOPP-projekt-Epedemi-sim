package oopp.project.epedemic_simulation.model.simulation;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.geometry.RingVisitor;
import oopp.project.epedemic_simulation.model.infection.HealthState;
import oopp.project.epedemic_simulation.model.infection.Infection;
import oopp.project.epedemic_simulation.model.location.*;
import oopp.project.epedemic_simulation.model.movement.Movement;
import oopp.project.epedemic_simulation.model.movement.RandomWalk;
import oopp.project.epedemic_simulation.model.person.*;
import oopp.project.epedemic_simulation.model.region.Region;

/**
 * The epidemic simulation: owns the people, moves them each tick and spreads the infection.
 *
 * <p>Each person goes through the states susceptible, exposed, infected and removed. In each tick,
 * every person first updates their activity and moves, then every infected person may infect
 * susceptible people within the infection radius, then exposed and infected people count down
 * towards their next state.
 *
 * <p>Also implements {@link World}, the narrow view of the simulation that a person's activity gets
 * while it runs.
 */
public class SimulationModel implements Simulation, World {
  // People per quadtree node before it spills
  private static final int QUADTREE_CAPACITY = 8;
  private static final double WORKER_SHARE = 0.8; // share of people with a workplace

  private final Region city;
  private final Bounds world;

  private final int population;
  private final Infection infection;
  private final Locations locations;
  private final Random random;
  private final Movement wanderMovement;
  private final int travelSpeed;

  // Every person is in people, and also in exactly one of the lists below by health state
  // (removed people are only in people)
  private final List<Person> people = new ArrayList<>();
  private final List<Person> exposed = new ArrayList<>();
  private final List<Person> infected = new ArrayList<>();
  private final Set<Person> susceptible = new HashSet<>();
  private final List<SimulationListener> listeners = new ArrayList<>();

  private QuadTree quadTree;
  // Not implemented yet but is on standby
  private int dead = 0;

  /**
   * Creates a simulation of a city. Call {@link #reset()} to create the population before the first
   * tick.
   *
   * @param city the area people live and wander in
   * @param population the number of people
   * @param infection how the disease spreads and progresses
   * @param locations the workplaces and shops
   * @param random used for everything random in the simulation, a fixed seed gives repeatable runs
   * @param wanderStep the longest step a wandering person takes in one tick, in dm
   * @param travelSpeed how far a person travels in one tick when going somewhere, in dm
   * @throws IllegalArgumentException if population is 0 or less or speed is negative
   */
  public SimulationModel(
      Region city,
      int population,
      Infection infection,
      Locations locations,
      Random random,
      int wanderStep,
      int travelSpeed) {
    if (population <= 0) {
      throw new IllegalArgumentException("Population must be at least 1");
    }
    if (travelSpeed < 0) {
      throw new IllegalArgumentException("Speed must be greater or equal to 0");
    }
    this.city = city;
    this.world = city.getBoundingBox();
    this.population = population;
    this.infection = infection;
    this.locations = locations;
    this.random = random;
    this.wanderMovement = new RandomWalk(wanderStep, random, city);
    this.travelSpeed = travelSpeed;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Homes are spread evenly over the city's area. One person starts infected.
   */
  @Override
  public void reset() {
    people.clear();
    exposed.clear();
    infected.clear();
    susceptible.clear();
    dead = 0;

    int[] point0 = city.randomPoint(random);

    infected.add(addPerson(point0[0], point0[1], HealthState.Infected));

    for (int i = 0; i < population - 1; i++) {
      int[] point = city.randomPoint(random);

      susceptible.add(addPerson(point[0], point[1], HealthState.Susceptible));
    }
    rebuildQuadTree();
    notifyListeners();
  }

  /**
   * Creates a person living at the given point and adds them to {@code people}.
   *
   * <p>Most people get a workplace near home. The caller adds the person to the list for their
   * health state.
   */
  private Person addPerson(int x, int y, HealthState state) {
    ClosedLocation workplace =
        random.nextDouble() < WORKER_SHARE ? locations.pickNerbyClosed(x, y, random) : null;
    int time = (state == HealthState.Infected) ? infection.getSickTime() : 0;
    Person person = new Person(x, y, state, time, workplace, city.findDistrictAt(x, y));
    people.add(person);
    return person;
  }

  @Override
  public void tick() {
    for (Person person : people) {
      person.update(this);
    }
    // need to rebuild the quadTree since people have moved
    rebuildQuadTree();
    checkInfected();
    updateInfected();
    updateExposed();
    notifyListeners();
  }

  /**
   * Builds a new quadtree of the susceptible people at their current positions.
   *
   * <p>Only susceptible people are inserted, since they are the only ones who can be infected.
   */
  private void rebuildQuadTree() {
    // +1 because the edges of the world are inside it
    quadTree =
        new QuadTree(
            QUADTREE_CAPACITY,
            new Rectangle(
                world.getMinX(), world.getMinY(), world.getWidth() + 1, world.getHeight() + 1));
    for (Person person : susceptible) {
      quadTree.insert(person);
    }
  }

  /** Lets every infected person try to infect the susceptible people nearby */
  private void checkInfected() {
    if (susceptible.isEmpty()) return;
    // Collected first and moved afterwards, so the lists do not change during the loop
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

  /** Decreases the time left of the sick people, if the time reaches 0 they become removed */
  private void updateInfected() {
    Iterator<Person> it = infected.iterator();
    while (it.hasNext()) {
      Person person = it.next();
      person.updateTime();
      if (person.getTime() <= 0) {
        person.changeState(infection);
        it.remove(); // the iterator's remove is safe during the loop
      }
    }
  }

  /** Decreases the time left on the incubation time, if the time reaches 0, they become infected */
  private void updateExposed() {
    Iterator<Person> it = exposed.iterator();
    while (it.hasNext()) {
      Person person = it.next();
      person.updateTime();
      if (person.getTime() <= 0) {
        person.changeState(infection);
        infected.add(person);
        it.remove(); // the iterator's remove is safe during the loop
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
    city.forEachRing(visitor);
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
