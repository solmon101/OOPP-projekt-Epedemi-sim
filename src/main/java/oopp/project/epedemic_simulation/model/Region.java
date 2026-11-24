package oopp.project.epedemic_simulation.model;

import java.awt.*;
import java.util.*;
import java.util.List;

public class Region implements Simulation {

  public HashMap<Point, HashSet<Person>> coords = new HashMap<>();
  public int width;
  public int height;
  private final List<SetEntry> infected = new ArrayList<>();
  public HashSet<SetEntry> exposed = new HashSet<>();
  public HashSet<Person> risked = new HashSet<>();
  public int population;
  public int dead = 0;
  public Infection infection;
  private final List<SimulationListener> listeners = new ArrayList<>();
  private Random random = new Random();
  private QuadTree quadTree;
  private final List<Person> people = new ArrayList<>();
  private final HashSet<Person> sus = new HashSet<>();
  int QUADTREE_CAPACITY = 8;

  public Region(int width, int height, int population, Infection infection) {
    this.width = width;
    this.height = height;
    this.population = population;
    this.infection = infection;
  }

  public void checkInfected() {
    List<Person> newInfectied = new ArrayList<>();
    for (SetEntry infected : this.infected) {
      for (Person person :
          quadTree.findClose(
              infected.person, this.infection.getRadius(), new ArrayList<Person>(), null)) {
        if (person.infect(this.infection)) {
          newInfectied.add(person);
          sus.remove(person);
        }
      }
    }
    for (Person newInfected : newInfectied) {
      infected.add(new SetEntry(newInfected, this.infection.getSickTime()));
    }
  }

  // Uppdaterar tiden som alla infekterade har kvar tills de blir friska
  // Ändrar deras state om deras sjuktid har tagit slut, tar bort dem från infected
  private void updateInfected() {
    Iterator<SetEntry> it = infected.iterator();
    while (it.hasNext()) {
      SetEntry entry = it.next();
      entry.time--;
      if (entry.time <= 0) {
        entry.person.changeState();
        it.remove();
      }
    }
  }

  // Uppdaterar tiden som alla exposed har kvar tills de blir sjuka
  // Ändrar deras state om tiden har tagit slut, flyttar dem till infected
  public void updateExposed() {
    for (SetEntry entry : exposed) {
      entry.time--;
      if (entry.time <= 0) {
        exposed.remove(entry);
        entry.time = infection.getSickTime();
        infected.add(entry);
        entry.person.changeState();
      }
    }
  }

  @Override
  public void forEachPerson(PersonVisitor personVisitor) {
    for (Person person : people) {
      personVisitor.visit(person.getX(), person.getY(), person.getState());
    }
  }

  @Override
  public int getPopulation() {
    return this.population;
  }

  @Override
  public int getNrDead() {
    return this.dead;
  }

  @Override
  public void addListener(SimulationListener listener) {
    listeners.add(listener);
  }

  private void notifyListeners() {
    for (SimulationListener l : this.listeners) {
      l.onSimulationUpdated();
    }
  }

  @Override
  public void tick() {
    for (Person person : people) {
      person.move(width, height);
    }
    rebuildQuadTree();
    checkInfected();
    updateInfected();
    notifyListeners();
  }

  @Override
  public void reset() {
    people.clear();
    infected.clear();
    Person patient0 = new Person(400, 400, HealthState.Infected);
    people.add(patient0);
    this.infected.add(new SetEntry(patient0, this.infection.getSickTime()));
    this.coords.put(
        new Point(patient0.getX(), patient0.getY()), new HashSet<>(patient0.hashCode()));
    for (int i = 0; i < this.population - 1; i++) {
      Person temp =
          new Person(random.nextInt(width), random.nextInt(height), HealthState.Susceptible);
      people.add(temp);
      sus.add(temp);
    }
    rebuildQuadTree();
    notifyListeners();
  }

  public void rebuildQuadTree() {
    quadTree = new QuadTree(QUADTREE_CAPACITY, new Rectangle(0, 0, width + 1, height + 1));
    for (Person person : sus) {
      quadTree.insert(person);
    }
  }
}
