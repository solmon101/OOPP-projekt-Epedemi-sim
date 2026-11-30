package oopp.project.epedemic_simulation.model;

import java.util.Random;

public class ClosedLocation extends AbstractLocation {

    public ClosedLocation(String name, int x, int y, int radius, int stayTime, Random ranodm) {
        super(name, x, y, radius, stayTime, ranodm);
    }

    @Override
    public boolean canEnter(Person person) {
        return person.getWorkplace() == this;
    }
}
