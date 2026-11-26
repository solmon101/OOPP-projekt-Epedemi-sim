package oopp.project.epedemic_simulation.model;

import java.awt.*;
import java.util.*;
import java.util.List;

public class Region implements Simulation {

  private int width;
  private int height;
  private final ArrayList<Person> infected = new ArrayList<>();
  private ArrayList<Person> exposed = new ArrayList<>();
  private int population;
  private int dead = 0;
  private Infection infection;
  private final List<SimulationListener> listeners = new ArrayList<>();
  private Random random = new Random();
  private QuadTree quadTree;
  private final ArrayList<Person> people = new ArrayList<>();
  private final HashSet<Person> sus = new HashSet<>();
  private int QUADTREE_CAPACITY = 8;

  public Region(int width, int height, int population, Infection infection) {
    this.width = width;
    this.height = height;
    this.population = population;
    this.infection = infection;
  }

  // Kollar vilka som är tillräckligt nära för att bli smittade
  public void checkInfected() {
    List<Person> newInfectied = new ArrayList<>();
    for (Person infected : this.infected) {
      for (Person person :
          quadTree.findClose(infected, this.infection.getRadius(), new ArrayList<Person>(), null)) {
        if (person.infect(this.infection)) {
          newInfectied.add(person);
          sus.remove(person);
        }
      }
    }
    exposed.addAll(newInfectied);
  }

  // Uppdaterar tiden som alla infekterade har kvar tills de blir friska
  // Ändrar deras state om deras sjuktid har tagit slut, tar bort dem från infected
  private void updateInfected() {
    Iterator<Person> it = infected.iterator();
    while (it.hasNext()) {
      Person person = it.next();
      person.updateTime();
      if (person.getTime() <= 0) {
        person.changeState(this.infection);
        it.remove();
      }
    }
  }

  // Uppdaterar tiden som alla exposed har kvar tills de blir sjuka
  // Ändrar deras state om tiden har tagit slut, flyttar dem till infected
  public void updateExposed() {
    Iterator<Person> it = exposed.iterator();
    while (it.hasNext()) {
      Person person = it.next();
      person.updateTime();
      if (person.getTime() <= 0) {
        person.changeState(this.infection);
        infected.add(person);
        it.remove();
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
    updateExposed();
    notifyListeners();
  }

  @Override
  public void reset() {
    people.clear();
    infected.clear();
    Person patient0 = new Person(400, 400, HealthState.Infected, infection.getSickTime());
    people.add(patient0);
    this.infected.add(patient0);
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
