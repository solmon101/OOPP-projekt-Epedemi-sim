package oopp.project.epedemic_simulation.model.simulation;

import java.awt.*;
import java.util.ArrayList;

import oopp.project.epedemic_simulation.model.infection.HealthState;
import oopp.project.epedemic_simulation.model.person.Person;

/**
 * A spatial index that quickly finds the people near a point.
 *
 * <p>Each node covers a rectangle and holds up to {@code capacity} people. When it gets full,
 * it splits into four equal quarters and moves its people down into them. A search then only
 * visits the quarters that overlap the search area, instead of checking every person.
 *
 * <p>The simulation rebuilds the tree every tick with only the susceptible people, since they
 * are the only ones who can be infected.
 */
public class QuadTree {
    private int capacity;

    private ArrayList<Person> personList = new ArrayList<>();

    private QuadTree topLeft;
    private QuadTree topRight;
    private QuadTree bottomLeft;
    private QuadTree bottomRight;

    private Rectangle boundary;

    private boolean divided;

    /**
     * Creates an empty tree covering a rectangle.
     *
     * @param capacity how many people a node holds before it splits, must be > 0
     * @param boundary the area covered (dm), people outside it are not stored
     */
    public QuadTree(int capacity, Rectangle boundary) {
        this.capacity = capacity;
        this.boundary = boundary;
        this.divided = false;
    }

    // Stop splitting at 1 dm: many people on the same point would otherwise recurse forever
    private boolean isTooSmallToSplit() {
        return boundary.width <= 1 || boundary.height <= 1;
    }

    /**
     * Adds a person at their current position.
     *
     * @param person the person to add
     * @return {@code true} if added, {@code false} if the person is outside this tree's boundary
     */
    public boolean insert(Person person) {
        if (!this.boundary.contains(new Point(person.getX(), person.getY()))) {
            return false;
        }
        if (!this.divided && (this.personList.size() < this.capacity || isTooSmallToSplit())) {
            this.personList.add(person);
            return true;
        }

        if (!this.divided) {
            subdivide();
        }

        if (this.topLeft.insert(person)) return true;
        if (this.topRight.insert(person)) return true;
        if (this.bottomLeft.insert(person)) return true;
        if (this.bottomRight.insert(person)) return true;
        return false;
    }

    /**
     * Splits this node into four quarters and moves its people into them.
     *
     * <p>Called by {@link #insert(Person)} when the node is full
     */
    private void subdivide() {
        int x = boundary.x;
        int y = boundary.y;
        int leftW = boundary.width / 2;
        int topH = boundary.height / 2;
        int rightW = boundary.width - leftW; // takes the "extra" unit with odd sizes
        int bottomH = boundary.height - topH;

        topLeft = new QuadTree(capacity, new Rectangle(x, y, leftW, topH));
        topRight = new QuadTree(capacity, new Rectangle(x + leftW, y, rightW, topH));
        bottomLeft = new QuadTree(capacity, new Rectangle(x, y + topH, leftW, bottomH));
        bottomRight = new QuadTree(capacity, new Rectangle(x + leftW, y + topH, rightW, bottomH));
        divided = true;

        for (Person person : personList) {
            insertToChildern(person);
        }
        personList.clear();
    }

    /**
     * Finds the susceptible people within a distance of a person.
     * <p>Only searches the parts of the tree that overlap the square around {@code center}, then
     * checks the exact distance. The person in the center is never included.
     * @param center the person to search around
     * @param radius the search distance in dm
     * @param found the list to add the results to, returned for convenience
     * @param range the square to search, or {@code null} to compute it from {@code center} and
     *     {@code radius}, pass {@code null} when calling from outside
     * @return {@code found}, with the susceptible people within {@code radius} added
     */
    public ArrayList<Person> findClose(
            Person center, int radius, ArrayList<Person> found, Rectangle range) {
        if (range == null) {
            range =
                    new Rectangle(
                            center.getX() - radius, center.getY() - radius, 2 * radius + 1, 2 * radius + 1);
        }

        // This node is entirely outside the search square: nothing here can be close
        if (!boundary.intersects(range)) {
            return found;
        }


        for (Person person : this.personList) {
            // long, not int: a large, sparse node can hold people far away, and dx * dx then
            // overflows int and can wrongly look small
            long dx = person.getX() - center.getX();
            long dy = person.getY() - center.getY();
            // Compare squared distances to avoid a square root
            if (person != center
                    && person.getState().equals(HealthState.Susceptible)
                    && dx * dx + dy * dy <= (long) radius * radius) {
                found.add(person);
            }
        }

        if (divided) {
            topLeft.findClose(center, radius, found, range);
            topRight.findClose(center, radius, found, range);
            bottomLeft.findClose(center, radius, found, range);
            bottomRight.findClose(center, radius, found, range);
        }
        return found;
    }

    private boolean insertToChildern(Person person) {
        return topLeft.insert(person)
                || topRight.insert(person)
                || bottomLeft.insert(person)
                || bottomRight.insert(person);
    }

    /**
     * Joins the four quarters back into this node if they hold few enough people.
     *
     * <p>Only merges one level: the quarters must not be divided themselves. Called by {@link
     * #delete(Person)}.
     */
    public void merge() {

        if (!this.divided) {
            return;
        }

        ArrayList<Person> allPersons = new ArrayList<>();

        allPersons.addAll(this.topLeft.personList);
        allPersons.addAll(this.topRight.personList);
        allPersons.addAll(this.bottomLeft.personList);
        allPersons.addAll(this.bottomRight.personList);

        if (allPersons.size() <= this.capacity) {
            this.personList.addAll(allPersons);

            this.topLeft = null;
            this.topRight = null;
            this.bottomLeft = null;
            this.bottomRight = null;

            this.divided = false;
        }
    }

    /**
     * Removes a person, looking for them at their current position.
     *
     * <p>A person who has moved since being inserted may not be found.
     *
     * @param person the person to remove
     * @return {@code true} if the person was found and removed
     */
    public boolean delete(Person person) {
        if (!this.boundary.contains(new Point(person.getX(), person.getY()))) {
            return false;
        }
        if (personList.remove(person)) {
            return true;
        }
        if (this.divided) {
            boolean removed =
                    this.topLeft.delete(person)
                            || this.topRight.delete(person)
                            || this.bottomLeft.delete(person)
                            || this.bottomRight.delete(person);

            if (removed) {
                this.merge();
            }

            return removed;
        }
        return false;
    }
}
