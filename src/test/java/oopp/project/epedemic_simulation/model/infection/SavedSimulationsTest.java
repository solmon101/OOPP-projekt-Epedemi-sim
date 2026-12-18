package oopp.project.epedemic_simulation.model.infection;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import oopp.project.epedemic_simulation.model.SavedSimulations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SavedSimulationsTest {

  private SavedSimulations saved;

  @BeforeEach
  void setUp() {
    saved = new SavedSimulations();
  }

  @Test
  void startsEmpty() {
    assertEquals(0, saved.getCount());
    assertTrue(saved.getAll().isEmpty());
  }

  @Test
  void addIncreasesCount() {
    saved.add("simulation-1.csv");
    assertEquals(1, saved.getCount());

    saved.add("simulation-2.csv");
    assertEquals(2, saved.getCount());
  }

  @Test
  void getAllReturnsFileNamesInInsertionOrder() {
    saved.add("simulation-1.csv");
    saved.add("simulation-2.csv");
    saved.add("simulation-3.csv");

    assertEquals(
        List.of("simulation-1.csv", "simulation-2.csv", "simulation-3.csv"), saved.getAll());
  }

  @Test
  void getAllCannotBeModifiedFromOutside() {
    saved.add("simulation-1.csv");
    List<String> all = saved.getAll();

    assertThrows(UnsupportedOperationException.class, () -> all.add("hack.csv"));
    assertThrows(UnsupportedOperationException.class, () -> all.remove(0));
    assertThrows(UnsupportedOperationException.class, all::clear);
    assertEquals(1, saved.getCount());
  }

  @Test
  void getAllReflectsLaterAdds() {
    List<String> all = saved.getAll();
    assertTrue(all.isEmpty());

    saved.add("simulation-1.csv");

    assertEquals(1, all.size());
    assertEquals("simulation-1.csv", all.get(0));
  }

  @Test
  void countMatchesNextFileNameUsedInMain() {
    for (int i = 1; i <= 3; i++) {
      String fileName = "simulation-" + (saved.getCount() + 1) + ".csv";
      assertEquals("simulation-" + i + ".csv", fileName);
      saved.add(fileName);
    }
    assertEquals(3, saved.getCount());
  }
}
