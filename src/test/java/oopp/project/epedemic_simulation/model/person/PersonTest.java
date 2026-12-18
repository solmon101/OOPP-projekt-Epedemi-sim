package oopp.project.epedemic_simulation.model.person;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Point;
import java.util.Random;
import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.infection.HealthState;
import oopp.project.epedemic_simulation.model.infection.Infection;
import oopp.project.epedemic_simulation.model.location.ClosedLocation;
import oopp.project.epedemic_simulation.model.movement.TargetedMovement;
import oopp.project.epedemic_simulation.model.region.District;
import org.junit.jupiter.api.Test;

class PersonTest {

  private static final int SICK_TIME = 10;
  private static final int INCUBATION = 4;

  /** An infection that always (rate 1) or never (rate 0) spreads. */
  private static Infection infection(double rate) {
    return new Infection(50, SICK_TIME, rate, INCUBATION, new Random(1));
  }

  private static Person susceptibleAt(int x, int y) {
    return new Person(x, y, HealthState.Susceptible, 0, null, null);
  }

  @Test
  void startsAtHome() {
    Person person = susceptibleAt(120, 340);
    assertEquals(120, person.getX());
    assertEquals(340, person.getY());
    assertEquals(new Point(120, 340), person.getHome());
  }

  @Test
  void homeStaysWhenThePersonMoves() {
    Person person = susceptibleAt(0, 0);
    person.move(new TargetedMovement(500, 0, 100));
    assertEquals(100, person.getX());
    assertEquals(new Point(0, 0), person.getHome());
  }

  @Test
  void infectionMakesTheSusceptibleExposed() {
    Person person = susceptibleAt(0, 0);
    assertTrue(person.infect(infection(1.0)));
    assertEquals(HealthState.Exposed, person.getState());
    assertEquals(INCUBATION, person.getTime());
  }

  @Test
  void zeroRateNeverInfects() {
    Person person = susceptibleAt(0, 0);
    for (int i = 0; i < 100; i++) {
      assertFalse(person.infect(infection(0.0)));
    }
    assertEquals(HealthState.Susceptible, person.getState());
  }

  @Test
  void onlySusceptiblePeopleCanBeInfected() {
    Person sick = new Person(0, 0, HealthState.Infected, SICK_TIME, null, null);
    assertFalse(sick.infect(infection(1.0)));
    assertEquals(HealthState.Infected, sick.getState());
  }

  @Test
  void goesThroughTheStatesInOrder() {
    Infection infection = infection(1.0);
    Person person = susceptibleAt(0, 0);

    person.changeState(infection);
    assertEquals(HealthState.Exposed, person.getState());
    assertEquals(INCUBATION, person.getTime());

    person.changeState(infection);
    assertEquals(HealthState.Infected, person.getState());
    assertEquals(SICK_TIME, person.getTime());

    person.changeState(infection);
    assertEquals(HealthState.Removed, person.getState());

    person.changeState(infection);
    assertEquals(HealthState.Removed, person.getState(), "removed should stay removed");
  }

  @Test
  void updateTimeCountsDown() {
    Person person = new Person(0, 0, HealthState.Infected, 3, null, null);
    person.updateTime();
    person.updateTime();
    assertEquals(1, person.getTime());
  }

  @Test
  void keepsWorkplaceAndHomeDistrict() {
    Random random = new Random(1);
    ClosedLocation office = new ClosedLocation("Office", 0, 0, 50, 480, random);
    District home = new District("Home", new Bounds(0, 100, 0, 100));
    Person person = new Person(10, 10, HealthState.Susceptible, 0, office, home);
    assertSame(office, person.getWorkplace());
    assertSame(home, person.getHomeDistrict());
  }

  @Test
  void workplaceAndHomeDistrictMayBeMissing() {
    Person person = susceptibleAt(0, 0);
    assertNull(person.getWorkplace());
    assertNull(person.getHomeDistrict());
  }
}
