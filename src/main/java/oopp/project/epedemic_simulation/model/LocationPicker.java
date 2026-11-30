package oopp.project.epedemic_simulation.model;

import java.util.Random;

public interface LocationPicker {
    OpenLocation pickNerbyOpen(int x, int y, Random random);
}
