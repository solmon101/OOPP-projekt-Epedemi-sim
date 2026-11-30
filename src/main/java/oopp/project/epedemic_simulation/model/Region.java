package oopp.project.epedemic_simulation.model;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Region implements Simulation, World {
    private static final int QUADTREE_CAPACITY = 8;
    private static final int WANDER_STEP = 10;
    private static final double WORKER_SHARE = 0.8;

    private final int width;
    private final int height;
    private final int population;
    private final Infection infection;
    private final Locations locations;
    private final Random random;
    private final Movement wanderMovement;
    private final int worldWidth;

    private final List<Person> people = new ArrayList<>();
    private final List<Person> exposed = new ArrayList<>();
    private final List<Person> infected = new ArrayList<>();
    private final Set<Person> susceptible = new HashSet<>();
    private final List<SimulationListener> listeners = new ArrayList<>();

    private QuadTree quadTree;
    private int dead = 0;

    public Region(
            int width,
            int height,
            int worldWidth,
            int population,
            Infection infection,
            Locations locations,
            Random random) {
        this.width = width;
        this.height = height;
        this.worldWidth = worldWidth;
        this.population = population;
        this.infection = infection;
        this.locations = locations;
        this.random = random;
        this.wanderMovement = new RandomWalk(WANDER_STEP, random, new Bounds(0, width, 0, height));
    }

    @Override
    public void reset() {
        people.clear();
        exposed.clear();
        infected.clear();
        susceptible.clear();
        dead = 0;

        Person patient0 =
                new Person(width / 2, height / 2, HealthState.Infected, infection.getSickTime());
        addPerson(patient0);
        infected.add(patient0);

        for (int i = 0; i < population - 1; i++) {
            Person person =
                    new Person(random.nextInt(width), random.nextInt(height), HealthState.Susceptible);
            addPerson(person);
            susceptible.add(person);
        }
        rebuildQuadTree();
        notifyListeners();
    }

    private void addPerson(Person person) {
        if (random.nextDouble() < WORKER_SHARE) {
            person.setWorkplace(locations.randomClosed(random));
        }
        people.add(person);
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
        quadTree = new QuadTree(QUADTREE_CAPACITY, new Rectangle(0, 0, worldWidth + 1, height + 1));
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

    private void notifyListeners() {
        for (SimulationListener listener : listeners) {
            listener.onSimulationUpdated();
        }
    }
}
