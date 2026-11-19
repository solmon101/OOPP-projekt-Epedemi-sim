package oopp.project.epedemic_simulation.model;

public interface PersonVisitor {
  public void visit(int x, int y, PersonState.state state);
}
