package oopp.project.epedemic_simulation.model;

import java.awt.*;
import java.util.ArrayList;

public class QuadTree {
  private int capacity;

  private ArrayList<Person> personList;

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

  public boolean insert(Person person) {
    if (!this.boundary.contains(new Point(person.getX(), person.getY()))) {
      return false;
    }
    if (this.personList.size() < this.capacity && !this.divided) {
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
    int x = this.boundary.x;
    int y = this.boundary.y;
    int width = (int) this.boundary.width / 2;
    int height = (int) this.boundary.height / 2;

    this.topLeft = new QuadTree(this.capacity, new Rectangle(x, y, width, height));
    this.topRight = new QuadTree(this.capacity, new Rectangle(x + width, y, width, height));
    this.bottomLeft = new QuadTree(this.capacity, new Rectangle(x, y + height, width, height));
    this.bottomRight =
        new QuadTree(this.capacity, new Rectangle(x + width, y + height, width, height));

    this.divided = true;

    for (Person person : this.personList) {
      insertToChildern(person);
    }

    this.personList.clear();
  }

  public ArrayList<Person> findClose(Person infected, int radius, ArrayList<Person> found) {

    Rectangle range = new Rectangle(infected.x, infected.y, radius, radius);
    if (!this.boundary.intersects(range)) {
      return found;
    }

    for (Person person : this.personList) {
      if (range.contains(new Point(person.getX(), person.getY()))) {
        found.add(person);
      }
    }

    if (this.divided) {
      this.topLeft.findClose(infected, radius, found);
      this.topRight.findClose(infected, radius, found);
      this.bottomLeft.findClose(infected, radius, found);
      this.bottomRight.findClose(infected, radius, found);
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
