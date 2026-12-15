package oopp.project.epedemic_simulation.model.simulation;

import oopp.project.epedemic_simulation.model.geometry.Bounds;
import oopp.project.epedemic_simulation.model.geometry.RingVisitor;
import oopp.project.epedemic_simulation.model.location.LocationVisitor;
import oopp.project.epedemic_simulation.model.person.PersonVisitor;

public interface ReadableSimulation {
  void forEachPerson(PersonVisitor personVisitor);

  void forEachLocation(LocationVisitor visitor);

  int getPopulation();

  int getNrDead();

  void addListener(SimulationListener listener);

  void forEachBoundaryRing(RingVisitor visitor);

  Bounds getWorldBounds();
}
