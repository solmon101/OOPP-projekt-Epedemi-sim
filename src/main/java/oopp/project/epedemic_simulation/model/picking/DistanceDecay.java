package oopp.project.epedemic_simulation.model.picking;

@FunctionalInterface
public interface DistanceDecay {
  double weight(double distance);
}
