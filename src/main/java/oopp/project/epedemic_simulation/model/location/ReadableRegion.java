package oopp.project.epedemic_simulation.model.location;

import oopp.project.epedemic_simulation.model.person.PersonVisitor;
import oopp.project.epedemic_simulation.model.simulation.SimulationListener;

public interface ReadableRegion {
  void forEachPerson(PersonVisitor personVisitor);

  void forEachLocation(LocationVisitor visitor);

  int getPopulation();

  int getNrDead();

  void addListener(SimulationListener listener);

  void forEachBoundaryRing(RingVisitor visitor);

  Bounds getWorldBounds();
}
