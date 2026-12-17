package oopp.project.epedemic_simulation.model.simulation;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import oopp.project.epedemic_simulation.model.infection.HealthState;
import oopp.project.epedemic_simulation.model.person.Person;
import org.junit.jupiter.api.Test;

class QuadTreeTest {

  private static Person susceptible(int x, int y) {
    return new Person(x, y, HealthState.Susceptible, 0, null, null);
  }

  private static QuadTree tree(int size) {
    return new QuadTree(8, new Rectangle(0, 0, size, size));
  }

  private static List<Person> close(QuadTree tree, Person center, int radius) {
    return tree.findClose(center, radius, new ArrayList<>(), null);
  }

  @Test
  void rejectsCapacityZero() {
    assertThrows(
        IllegalArgumentException.class, () -> new QuadTree(0, new Rectangle(0, 0, 10, 10)));
  }

  @Test
  void doesNotStorePeopleOutsideItsBoundary() {
    assertFalse(tree(100).insert(susceptible(500, 500)));
    assertTrue(tree(100).insert(susceptible(50, 50)));
  }

  @Test
  void findsPeopleWithinTheRadiusOnly() {
    QuadTree tree = tree(1000);
    Person center = susceptible(500, 500);
    Person near = susceptible(503, 504); // distance 5
    Person edge = susceptible(510, 500); // distance 10, on the radius
    Person outside = susceptible(511, 500); // distance 11
    for (Person p : List.of(center, near, edge, outside)) {
      tree.insert(p);
    }
    List<Person> found = close(tree, center, 10);
    assertTrue(found.contains(near));
    assertTrue(found.contains(edge));
    assertFalse(found.contains(outside));
    assertFalse(found.contains(center), "the person in the centre should not find themselves");
  }

  @Test
  void onlyFindsSusceptiblePeople() {
    QuadTree tree = tree(1000);
    Person center = new Person(500, 500, HealthState.Infected, 5, null, null);
    Person exposed = new Person(501, 500, HealthState.Exposed, 5, null, null);
    Person healthy = susceptible(502, 500);
    tree.insert(exposed);
    tree.insert(healthy);
    assertEquals(List.of(healthy), close(tree, center, 10));
  }

  @Test
  void matchesBruteForceSearch() {
    Random random = new Random(1);
    QuadTree tree = tree(10_000);
    List<Person> people = new ArrayList<>();
    for (int i = 0; i < 3000; i++) {
      Person p = susceptible(random.nextInt(10_000), random.nextInt(10_000));
      people.add(p);
      tree.insert(p);
    }
    for (int c = 0; c < 50; c++) {
      Person center = people.get(c);
      Set<Person> expected = new HashSet<>();
      for (Person p : people) {
        if (p != center && Math.hypot(p.getX() - center.getX(), p.getY() - center.getY()) <= 300) {
          expected.add(p);
        }
      }
      assertEquals(expected, new HashSet<>(close(tree, center, 300)));
    }
  }

  @Test
  void manyPeopleOnTheSameSpotDoNotOverflowTheStack() {
    QuadTree tree = tree(100_000);
    Person center = susceptible(5, 5);
    tree.insert(center);
    for (int i = 0; i < 2000; i++) {
      assertTrue(tree.insert(susceptible(5, 5)));
    }
    assertEquals(2000, close(tree, center, 1).size());
  }

  @Test
  void farAwayPeopleAreNotCloseInASparseTree() {
    // 65 536² = 2³², which wraps to 0 in int arithmetic
    QuadTree tree = tree(1_000_000);
    Person center = susceptible(0, 0);
    Person far = susceptible(65_536, 0);
    tree.insert(center);
    tree.insert(far);
    assertTrue(close(tree, center, 10).isEmpty(), "someone 6.5 km away was counted as close");
  }

  @Test
  void deleteRemovesAPerson() {
    QuadTree tree = tree(1000);
    Person center = susceptible(500, 500);
    Person other = susceptible(505, 500);
    tree.insert(other);
    assertTrue(tree.delete(other));
    assertFalse(tree.delete(other), "already removed");
    assertTrue(close(tree, center, 10).isEmpty());
  }
}
