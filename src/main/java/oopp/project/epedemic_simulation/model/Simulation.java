package oopp.project.epedemic_simulation.model;

public interface Simulation extends ReadableRegion {
    public void tick();

    public void reset();
}
