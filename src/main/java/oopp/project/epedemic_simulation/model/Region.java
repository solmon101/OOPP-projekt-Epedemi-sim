package oopp.project.epedemic_simulation.model;

import java.awt.*;
import java.util.*;
import java.util.List;

public class Region implements Simulation {

  public HashMap<Point, HashSet<Person>> coords = new HashMap<>();
  public int width;
  public int height;
  public HashSet<SetEntry> infected = new HashSet<>();
  public HashSet<SetEntry> exposed = new HashSet<>();
  public HashSet<Person> risked = new HashSet<>();
  public int population;
  public int dead = 0;
  public Infection infection;
  private final List<SimulationListener> listeners = new ArrayList<>();
  private List<Person> personList = new ArrayList<>();
  private Random random = new Random();

  public Region(int width, int height, int population, Infection infection) {
    this.width = width;
    this.height = height;
    this.population = population;
    this.infection = infection;
  }

  // Kollar alla personer som är tillräckligt nära en smittad person
  // och kör person.infect(inferction) på dem
  // lägger till i exposed om person.infect(person) "lyckades"
  /*public void checkInfected() {
    for (SetEntry entry : infected) {
      for (int i = entry.person.getX() - infection.getRadius();
          i <= entry.person.getX() + infection.getRadius();
          i++) {
        if (i < 0 || i > width) {
          continue;
        }
        for (int j = entry.person.getY() - infection.getRadius();
            i <= entry.person.getY() + infection.getRadius();
            i++) {
          if (j < 0 || j > height) {
            continue;
          }
          Point point = new Point(i, j);
          if (coords.get(point) == null) {
            continue;
          }
          for (Person person : coords.get(point)) {
            if (person.getState() != PersonState.state.Susceptible) {
              continue;
            }
            if (person.infect(infection)) {
              exposed.add(new SetEntry(person, infection.getIncubationPeriod()));
            }
          }
        }
      }
    }
  }*/
  public void checkInfected() {
    for (SetEntry infected : this.infected) {
      for (Person person : personList) {
        if (Math.pow((infected.person.getX() - person.getX()), 2)
                + Math.pow(infected.person.getY() - person.getY(), 2)
            <= infection.getRadius()) {
          person.infect(infection);
        }
      }
    }
  }

  // Uppdaterar tiden som alla infekterade har kvar tills de blir friska
  // Ändrar deras state om deras sjuktid har tagit slut, tar bort dem från infected
  public void updateInfected() {
    List<SetEntry> a = new ArrayList<>();
    for (SetEntry entry : infected) {
      entry.time--;
      if (entry.time <= 0) {
        a.add(entry);
        entry.person.changeState();
      }
    }
    for (SetEntry entry : a) {
      infected.remove(entry);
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
    for (Person person : this.personList) {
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
    for (Person person : personList) {
      person.move(width, height);
    }
    this.checkInfected();
    // this.updateExposed();
    this.updateInfected();
    for (Person person : this.personList) {
      if (person.getState() == HealthState.Infected) {
        this.infected.add(new SetEntry(person, this.infection.getSickTime()));
      }
    }
    notifyListeners();
  }

  @Override
  public void reset() {
    Person patient0 = new Person(400, 400, HealthState.Infected);
    this.personList.add(patient0);
    this.infected.add(new SetEntry(patient0, this.infection.getSickTime()));
    this.coords.put(
        new Point(patient0.getX(), patient0.getY()), new HashSet<>(patient0.hashCode()));
    for (int i = 0; i < this.population - 1; i++) {
      Person person =
          new Person(
              random.nextInt(this.width), random.nextInt(this.height), HealthState.Susceptible);
      this.personList.add(person);
      this.coords.put(new Point(person.getX(), person.getY()), new HashSet<>(person.hashCode()));
    }
    notifyListeners();
  }
}
