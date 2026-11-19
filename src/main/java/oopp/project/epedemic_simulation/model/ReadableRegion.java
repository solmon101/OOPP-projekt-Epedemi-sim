package oopp.project.epedemic_simulation.model;

public interface ReadableRegion {
  void forEachPerson(PersonVisitor personVisitor);

  int getPopulation();

  int getNrDead();

  void addListener(SimulationListener listener);
}
