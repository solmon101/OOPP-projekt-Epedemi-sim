package oopp.project.epedemic_simulation.model.location;

public interface LocationVisitor {
  void visit(String name, int x, int y, int radius, boolean open);
}
