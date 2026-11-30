package oopp.project.epedemic_simulation.model;

public interface ReadableRegion {
    void forEachPerson(PersonVisitor personVisitor);

    void forEachLocation(LocationVisitor visitor);

    int getPopulation();

    int getNrDead();

    void addListener(SimulationListener listener);
}
