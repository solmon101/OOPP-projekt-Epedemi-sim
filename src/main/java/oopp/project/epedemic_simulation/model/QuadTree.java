package oopp.project.epedemic_simulation.model;

import java.awt.*;
import java.util.ArrayList;

public class QuadTree {
    private int capacity;

    private ArrayList<Person> personList = new ArrayList<>();

    private QuadTree topLeft;
    private QuadTree topRight;
    private QuadTree bottomLeft;
    private QuadTree bottomRight;

    private Rectangle boundary;

    private boolean divided;

    public QuadTree(int capacity, Rectangle boundary) {
        this.capacity = capacity;
        this.boundary = boundary;
        this.divided = false;
    }

    private boolean isTooSmallToSplit() {
        return boundary.width <= 1 || boundary.height <= 1;
    }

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

    public void subdivide() {
        int x = boundary.x;
        int y = boundary.y;
        int leftW = boundary.width / 2;
        int topH = boundary.height / 2;
        int rightW = boundary.width - leftW; // takes the "extra" pixel with odd sizes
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

    public ArrayList<Person> findClose(
            Person center, int radius, ArrayList<Person> found, Rectangle range) {
        if (range == null) {
            range =
                    new Rectangle(
                            center.getX() - radius, center.getY() - radius, 2 * radius + 1, 2 * radius + 1);
        }

        if (!boundary.intersects(range)) {
            return found;
        }

        for (Person person : this.personList) {
            int dx = person.getX() - center.getX();
            int dy = person.getY() - center.getY();
            if (person != center
                    && person.getState().equals(HealthState.Susceptible)
                    && dx * dx + dy * dy <= radius * radius) {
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
