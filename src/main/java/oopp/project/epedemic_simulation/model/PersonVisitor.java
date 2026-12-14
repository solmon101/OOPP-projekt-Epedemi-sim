package oopp.project.epedemic_simulation.model;

import oopp.project.epedemic_simulation.model.infection.HealthState;

public interface PersonVisitor {
  public void visit(int x, int y, HealthState state);
}
