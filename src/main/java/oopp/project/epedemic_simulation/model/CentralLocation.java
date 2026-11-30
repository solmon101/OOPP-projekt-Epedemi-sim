package oopp.project.epedemic_simulation.model;

import java.awt.*;
import java.util.Random;

public interface CentralLocation {
    String getName();

    int getX();

    int getY();

    int getRadius();

    boolean canEnter(Person person);

    int getStayTime(Random random);

    Point randomSpot(Random random);

    Movement getInteriorMovement();
}
