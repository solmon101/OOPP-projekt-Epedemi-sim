package oopp.project.epedemic_simulation.model.location;

import java.util.Random;

public interface LocationPicker {
  OpenLocation pickNerbyOpen(int x, int y, Random random);
}
